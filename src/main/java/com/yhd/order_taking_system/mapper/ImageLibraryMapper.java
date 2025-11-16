package com.yhd.order_taking_system.mapper;

import com.yhd.order_taking_system.pojo.entity.ContentAudit;
import com.yhd.order_taking_system.pojo.entity.ImageLibrary;
import com.yhd.order_taking_system.pojo.vo.PackageVo;
import com.yhd.order_taking_system.pojo.vo.PostAllInfoVo;
import com.yhd.order_taking_system.pojo.vo.UploadImageFileVo;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ImageLibraryMapper {

    void setStatus(List<Long> imageIdList, int status);

    @Select("select " +
            "id, storage_path " +
            "from image_library " +
            "where post_id = #{postId} " +
            "order by order_num")
    List<PostAllInfoVo.ImageInfo> selectImageInfoByPostId(Long postId);

   @Insert("insert into image_library (user_id, original_filename, storage_path, " +
        "file_size, width, height, format, hash, order_num, status, upload_time, related_id, " +
        "related_style) VALUES (#{userId}, #{originalFilename}, #{storagePath}, " +
        "#{fileSize}, #{width}, #{height}, #{format}, #{hash}, #{orderNum}, #{status}, " +
        "#{uploadTime}, #{relatedId}, #{relatedStyle})")
   void insertCoverImage(ImageLibrary imageLibrary);

    @Insert("insert into image_library (user_id, original_filename, storage_path, " +
        "file_size, width, height, format, hash, order_num, status, upload_time, related_id, " +
        "related_style) VALUES (#{userId}, #{originalFilename}, #{storagePath}, " +
        "#{fileSize}, #{width}, #{height}, #{format}, #{hash}, #{orderNum}, #{status}, " +
        "#{uploadTime}, #{relatedId}, #{relatedStyle})")
    void insertPackageImage(ImageLibrary image);


@Select("SELECT storage_path AS url , order_num AS orderNum " +
        "FROM image_library " +
        "WHERE related_id = #{id} AND related_style = #{relatedStyle}")
List<PackageVo.ImageInfo> QueryListUrlByIdAndStyle(Long id, int relatedStyle);


    @Select("select storage_path from image_library where related_style = #{relatedStyle} and related_id = #{id}")
    String QueryOneByIdAndStyle(Long id, int relatedStyle);


    void updateCoverImage(ImageLibrary coverImage , String oldStoragePath);

    void updatePackageImages(List<UploadImageFileVo> newImageList,Long id);

    List<String> QueryListUrlByIdAndStyleAndOrderNumList(Long id, int relatedStylePackage, List<Integer> orderNumList);

    void updatePackageImagesByNewImageList(Long id, int relatedStylePackage, List<ImageLibrary> newImageList);

    List<PackageVo.ImageInfo> QueryUrlAndOrderNumByOrderNumAndIdAndStyle(Long id, int relatedStylePackage, List<Integer> orderNumList);
    @Delete("delete from image_library where related_style = #{relatedStylePackageCover} and image_library.related_id = #{id}")
    void deleteImage(Long id, int relatedStylePackageCover);
    @Insert("INSERT INTO image_library(user_id, post_id, original_filename, storage_path, file_size, width, height, format, hash, order_num, status, upload_time, related_id, related_style) " +
            "VALUES(#{userId}, #{postId}, #{originalFilename}, #{storagePath}, #{fileSize}, #{width}, #{height}, #{format}, #{hash}, #{orderNum}, #{status}, #{uploadTime}, #{relatedId}, #{relatedStyle})")
    void insertImage(ImageLibrary imageLibrary);
    
    @Insert("INSERT INTO content_audit(post_id, related_image_ids, audit_status, create_time, ext_info) " +
            "VALUES(#{postId}, #{relatedImageIds}, #{auditStatus}, #{createTime}, NULL)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertContentAudit(ContentAudit contentAudit);
}