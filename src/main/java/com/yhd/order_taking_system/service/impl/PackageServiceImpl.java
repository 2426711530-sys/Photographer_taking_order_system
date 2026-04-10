package com.yhd.order_taking_system.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.mapper.ImageLibraryMapper;
import com.yhd.order_taking_system.mapper.PackageMapper;
import com.yhd.order_taking_system.mapper.PhotographerMapper;
import com.yhd.order_taking_system.pojo.dto.PackageDto;
import com.yhd.order_taking_system.pojo.dto.UpdatePackageDto;
import com.yhd.order_taking_system.pojo.entity.ImageLibrary;
import com.yhd.order_taking_system.pojo.entity.Package;
import com.yhd.order_taking_system.pojo.vo.PackagePageVo;
import com.yhd.order_taking_system.pojo.vo.PackageVo;
import com.yhd.order_taking_system.pojo.vo.UploadImageFileVo;
import com.yhd.order_taking_system.service.PackageService;
import com.yhd.order_taking_system.utils.OssUtil;
import com.yhd.order_taking_system.utils.StaticUtil;
import com.yhd.order_taking_system.utils.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PackageServiceImpl implements PackageService {
    @Autowired
    PackageMapper packageMapper;
    @Autowired
    private ImageLibraryMapper imageLibraryMapper;
    @Autowired
    private OssUtil ossUtil;
    @Autowired
    private PhotographerMapper photographerMapper;

    @Transactional
    @Override
    public Result addPackage(PackageDto packageDto) {
        //管理员添加套餐//管理员要添加的信息；点击提交之前上传封面照片和批量上传拉单照片。返回了String类型的URL
        //1.处理图片url上传数据库返回id位置 insert into image_library(original_filename,storage_path,file_size,width,height,format,hash,order_num,status,upload_time) values(?,?,?,?,?,?,?,?,?,?)
        //添加套餐记录
        Package pk = new Package();
        BeanUtils.copyProperties(packageDto,pk);//复制对象
        pk.setStatus(0);//上传默认为草稿
        pk.setSortOrder(0);//权重默认为0
        //根据当前threadLocal中的userId查询当前id是否在摄影师表中对应有摄影师
        Map<String, Object> currentUser = UserContext.getCurrentUser();
        Long photographerId = photographerMapper.findIdByUserId(Long.valueOf(currentUser.get("userId").toString()));
        if (photographerId==null){
            return Result.error(400, "添加失败您没有绑定摄影师身份");
        }
        pk.setPhotographerId(photographerId);
        packageMapper.insert(pk);//插入套餐记录拿到coverId
        Long relatedId = pk.getId();
                //存封面图片到图片库
        UploadImageFileVo coverImageInfo = packageDto.getCoverImage();//拿到封面图片的信息
        ImageLibrary CoverImageInfo = new ImageLibrary();
        BeanUtils.copyProperties(coverImageInfo,CoverImageInfo);
        setCoverProperty(CoverImageInfo,relatedId,StaticUtil.RELATED_STYLE_PACKAGE_COVER);
        imageLibraryMapper.insertCoverImage(CoverImageInfo);//封面图片进行入库
        log.info("封面图片上传成功");
        //入库套餐照片
        List<UploadImageFileVo> imageList = packageDto.getImageList();//拿到imageList uploadImage类型
        for (UploadImageFileVo imageInfo : imageList) {
            ImageLibrary image = new ImageLibrary();
            BeanUtils.copyProperties(imageInfo,image);
            //设置照片上传人
            image.setUserId(UserContext.getUserId());
            //设置照片索引
            image.setRelatedId(relatedId);
            image.setRelatedStyle(StaticUtil.RELATED_STYLE_PACKAGE);
            image.setOrderNum(imageList.indexOf(imageInfo));
            image.setStatus(StaticUtil.IMAGE_STATUS_PASS);
            imageLibraryMapper.insertPackageImage(image);
        }
        //将照片全部上传成功
        log.info("套餐图片上传成功");
        return Result.success("套餐上传成功");
    }

    public void setCoverProperty(ImageLibrary CoverImageInfo, Long relatedId,  int relatedStyle) {
        CoverImageInfo.setRelatedId(relatedId);
        CoverImageInfo.setRelatedStyle(relatedStyle);
        CoverImageInfo.setUserId(UserContext.getUserId());
        CoverImageInfo.setStatus(StaticUtil.IMAGE_STATUS_PASS);
    }

    @Override
    public PageResult<PackagePageVo> pagePackageInfo(Integer pageSize, Integer pageNum) {
        //管理员查出这些数据但是展示分页查询不需要详细数据，只做简单展示即可。增加查询效率
        PageHelper.startPage(pageNum,pageSize);
        //进行查询简单的数据
        List<PackagePageVo> list =  packageMapper.getPage();
        PageInfo<PackagePageVo> pageInfo = new PageInfo<>(list);
        return PageResult.build(pageNum,pageSize,pageInfo.getTotal(), list);
    }
    @Transactional
    @Override
    public Result<PackageVo> getPackageById(Long id) {
        //查询详情信息
        //判断id是否存在
        PackageVo pk = packageMapper.getPackageById(id);
        if(pk==null){
            return Result.error(400, "套餐不存在");
        }
        String coverImageUrl = imageLibraryMapper.QueryOneByIdAndStyle(id,StaticUtil.RELATED_STYLE_PACKAGE_COVER);
        //此时list查出的是list数组数组下标就代表了order_num
        List<PackageVo.ImageInfo> packageImageUrls = imageLibraryMapper.QueryListUrlByIdAndStyle(id,StaticUtil.RELATED_STYLE_PACKAGE);
        pk.setCoverImage(coverImageUrl);
        pk.setPackageImages(packageImageUrls);//现在传入能够展示url和orderNum数据
        return Result.success(pk);
    }
//前置条件：上传了修改的封面图片和套餐图片 返回了在oss中的地址。
//规则只允许调用单张图片接口。在前端列举套餐图片->选择套餐图片进行替换（套餐图片上面带有num_order属性）
//当进行点击更新按钮时，将更新的单张
    @Transactional
    @Override
    public Result updatePackage(UpdatePackageDto packageDto) {
        //检查该id的套餐是否存在
        if(packageMapper.getPackageById(packageDto.getId())==null){
            return Result.error(400, "套餐不存在");}
        //改套餐确实存在,检测修改了哪些数据,主要是照片数据会影响
        if(packageDto.getCoverImage()!=null){
            //代表了修改了封面数据进行更新
            String oldCoverUrl = imageLibraryMapper.QueryOneByIdAndStyle(packageDto.getId(),StaticUtil.RELATED_STYLE_PACKAGE_COVER);//图库拿到旧的url用来删除oss的数据
            if(oldCoverUrl!=null && oldCoverUrl.equals(packageDto.getCoverImage().getUrl())) {
                ossUtil.deleteFile(oldCoverUrl);//对oss的数据进行删除
                UploadImageFileVo coverImageDto =  packageDto.getCoverImage();
                ImageLibrary coverImage = new ImageLibrary();
                BeanUtils.copyProperties(coverImageDto,coverImage);
                setCoverProperty(coverImage,packageDto.getId(),StaticUtil.RELATED_STYLE_PACKAGE_COVER);
                imageLibraryMapper.updateCoverImage(coverImage,oldCoverUrl);//更新数据库数据,还有原始的url
            }
            //packageDto中的数据UploadImageFileVo是已经进行插入操作的url
        }
        List<ImageLibrary> newPackageImages = new ArrayList<>();
        //如果套餐图片不为空修改套餐图片
        if(packageDto.getImageList()!=null){
            List<UploadImageFileVo> newImageList = packageDto.getImageList();
            List<Integer> orderNumList = packageDto.getImageList().stream()
                    .map(UploadImageFileVo::getOrderNum)
                    .toList();//根据这个找到原来照片的url //拿到orderNum+对应的url
            List<PackageVo.ImageInfo> newOrderNumAndUrlList = packageDto.getImageList().stream().map(image -> {
                PackageVo.ImageInfo info = new PackageVo.ImageInfo();
                info.setUrl(image.getUrl());
                info.setOrderNum(image.getOrderNum());
                return info;
                })
                .toList();
            //拿到老的order_num和对应的url
            List<PackageVo.ImageInfo> oldOrderNumAndUrlList = imageLibraryMapper
                    .QueryUrlAndOrderNumByOrderNumAndIdAndStyle(packageDto.getId(),StaticUtil.RELATED_STYLE_PACKAGE,orderNumList);
            //现在拿到了一个新的ImageInfo和老的imageInfo
            //喊出oss中的数据
            oldOrderNumAndUrlList.forEach(oldImageInfo -> {
                //拿到新的imageInfo
                PackageVo.ImageInfo newImageInfo = newOrderNumAndUrlList.stream()
                        .filter(newImage -> newImage.getOrderNum().equals(oldImageInfo.getOrderNum()))
                        .findFirst()
                        .orElse(null);
                if(newImageInfo!=null && !newImageInfo.getUrl().equals(oldImageInfo.getUrl())){
                    //将oldUrl数据删除
                    ossUtil.deleteFile(oldImageInfo.getUrl());
                }
            });
            for (UploadImageFileVo uploadImageFileVo : newImageList) {
                ImageLibrary newPacketImageInfo = new ImageLibrary();
                BeanUtils.copyProperties(uploadImageFileVo,newPacketImageInfo);
                setCoverProperty(newPacketImageInfo,packageDto.getId(),StaticUtil.RELATED_STYLE_PACKAGE);
                newPackageImages.add(newPacketImageInfo);
            }
            imageLibraryMapper.updatePackageImagesByNewImageList(packageDto.getId(),StaticUtil.RELATED_STYLE_PACKAGE,newPackageImages);
        }
        //更新套餐数据
        packageMapper.updatePackage(packageDto);
        return Result.success("套餐更新成功");
    }
    @Transactional
    @Override
    public Result deletePackage(Long id) {
        //先查询该id下有无套餐
        if(packageMapper.getPackageById(id)==null){
            return Result.error(400, "套餐不存在");
        }
        //对封面照片和套餐照片进行删除操作.
        //查询封面照片和套餐照片的url
        List<String> images = new ArrayList<>();
        images.add(imageLibraryMapper.QueryOneByIdAndStyle(id,StaticUtil.RELATED_STYLE_PACKAGE_COVER));//添加封面的图片链接
        images.addAll(imageLibraryMapper.QueryListUrlByIdAndStyleAndOrderNumList(id,StaticUtil.RELATED_STYLE_PACKAGE,null));
        for (String image : images) {
            ossUtil.deleteFile(image);
        }
        //1.删除封面照片
        imageLibraryMapper.deleteImage(id,StaticUtil.RELATED_STYLE_PACKAGE_COVER);
        //2.删除套餐照片
        imageLibraryMapper.deleteImage(id,StaticUtil.RELATED_STYLE_PACKAGE);
        //删除套餐
        packageMapper.deletePackage(id);
        return Result.success("套餐删除成功");
    }

    @Override
    public Result<List<PackageVo>> getMyPackages() {
        //根据Threadlocal判断当前用户的id是否和摄影师表中的某个id绑定并查询出pId
        //绑定就查询套餐的pId相符合的接口绑定在帖子上的packageId上
        // 1. 从ThreadLocal获取当前用户ID
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }

        // 2. 查询用户对应的摄影师ID
        Long photographerId = photographerMapper.findIdByUserId(userId);
        if (photographerId == null) {
            return Result.error(400, "您没有绑定摄影师身份");
        }

        // 3. 查询该摄影师创建的所有套餐
        List<PackageVo> packages = packageMapper.getPackagesByPhotographerId(photographerId);

        // 4. 为每个套餐设置封面图片
        for (PackageVo pkg : packages) {
            String coverImageUrl = imageLibraryMapper.QueryOneByIdAndStyle(pkg.getId(), StaticUtil.RELATED_STYLE_PACKAGE_COVER);
            pkg.setCoverImage(coverImageUrl);
        }
        return Result.success(packages);
    }
}
