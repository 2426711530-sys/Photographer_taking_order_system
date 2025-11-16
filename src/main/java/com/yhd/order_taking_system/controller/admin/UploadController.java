package com.yhd.order_taking_system.controller.admin;

import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.mapper.ImageLibraryMapper;
import com.yhd.order_taking_system.pojo.entity.ImageLibrary;
import com.yhd.order_taking_system.pojo.vo.UploadImageFileVo;
import com.yhd.order_taking_system.utils.OssUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.support.MultipartFilter;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Iterator;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@RestController
@RequestMapping("/upload")
@Tag(name = "文件上传上传管理", description = "上传相关操作")
public class UploadController {
    @Autowired
    OssUtil  ossUtil;
    @Autowired
    ImageLibraryMapper  imageLibraryMapper;
    @Operation(summary = "单文件上传文件", description = "上传文件")
    @PostMapping("/")
    public Result<UploadImageFileVo> upload(MultipartFile fill, String folder) throws IOException {
        //文件上传

        String url = ossUtil.uploadFile(fill,folder);
        //如果我现在存入数据库，我将来还会再进行io操作存related_id 和 style_id
        //如果我现在只获取url和相关的image库需要的图片数据，返回这个类。
        //在进行packet接口时我就先存
        UploadImageFileVo uploadImageFileVo = saveImageLibrary(fill, url,0);
        return Result.success(uploadImageFileVo);
    }

    @Operation(summary = "多文件上传文件", description = "上传文件")
    @PostMapping("/multi")
    public Result<List<UploadImageFileVo>> uploadMulti(MultipartFile[] fills, String folder) throws IOException {
        //文件上传
        List<UploadImageFileVo> imageList = new ArrayList<>();
//        for (MultipartFile fill : fills) {
//            String url = ossUtil.uploadFile(fill, folder);
//            UploadImageFileVo uploadImageFileVo = saveImageLibrary(fill, url,fills[i]);
//            imageList.add(uploadImageFileVo);
//        }
        int n = fills.length;
        for (int i = 0; i < n; i++) {
            String url = ossUtil.uploadFile(fills[i], folder);
            UploadImageFileVo uploadImageFileVo = saveImageLibrary(fills[i], url, i);//设置返回时的每个url对应的orderNum
            imageList.add(uploadImageFileVo);
        }
        //按照前端传入的fills的顺序进行排序
        return Result.success(imageList);
    }

    private UploadImageFileVo saveImageLibrary(MultipartFile fill, String url, Integer orderNum) throws IOException {
        String contentType = fill.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("文件不是有效的图片类型");
        }

        // 使用更安全的方式读取图片尺寸，避免大图片导致内存溢出
        int width = 0;
        int height = 0;
        try {
            // 通过ImageIO读取图片信息，但使用更节省内存的方式
            ImageInputStream iis = ImageIO.createImageInputStream(fill.getInputStream());
            Iterator<ImageReader> readers = ImageIO.getImageReaders(iis);

            if (readers.hasNext()) {
                ImageReader reader = readers.next();
                try {
                    reader.setInput(iis);
                    width = reader.getWidth(0);
                    height = reader.getHeight(0);
                } finally {
                    reader.dispose();
                }
            }
            iis.close();
        } catch (Exception e) {
            // 如果无法读取图片信息，则使用默认值0
            width = 0;
            height = 0;
        }

        // 存入 VO 对象
        UploadImageFileVo uploadImageFileVo = new UploadImageFileVo();
        uploadImageFileVo.setWidth(width);
        uploadImageFileVo.setHeight(height);
        uploadImageFileVo.setUrl(url);
        uploadImageFileVo.setOriginalFilename(fill.getOriginalFilename());
        uploadImageFileVo.setStoragePath(url);
        uploadImageFileVo.setFileSize(fill.getSize());
        uploadImageFileVo.setFormat(fill.getContentType());
        uploadImageFileVo.setHash(fill.getContentType());
        uploadImageFileVo.setOrderNum(orderNum);
        uploadImageFileVo.setUploadTime(LocalDateTime.now());
        return uploadImageFileVo;
    }

    @Operation(summary = "单文件更新", description = "更新文件")
    @PostMapping("/update")
    public Result<UploadImageFileVo> UpdateUpload(MultipartFile fill, String folder, Integer orderNum) throws IOException {
        //文件上传
        String url = ossUtil.uploadFile(fill, folder);//先直接传上oss
        UploadImageFileVo uploadImageFileVo = saveImageLibrary(fill, url, orderNum);//将要更新的套餐中的orderNum传入返回执行结果以便后端修改数据库
        return Result.success(uploadImageFileVo);
    }


}
