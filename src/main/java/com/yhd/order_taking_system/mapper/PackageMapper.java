package com.yhd.order_taking_system.mapper;

import com.yhd.order_taking_system.pojo.dto.UpdatePackageDto;
import com.yhd.order_taking_system.pojo.entity.Package;
import com.yhd.order_taking_system.pojo.vo.PackagePageVo;
import com.yhd.order_taking_system.pojo.vo.PackageVo;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PackageMapper {
    Long insert(Package pk);
    @Select("select p.id,ph.real_name AS photographer,p.title,p.price,p.original_price" +
            ",p.status,p.sort_order,p.tags,p.create_time,p.update_time " +
            "from packages p left join photographer ph on p.photographer_id = ph.id ")
    List<PackagePageVo> getPage();

    @Select("select p.id, ph.real_name AS photographer , p.title, p.description, p.price, p.original_price, p.status," +
            " p.sort_order, p.valid_days, p.min_people, p.max_people, p.tags, p.create_time, p.update_time," +
            " p.online_time, p.offline_time from packages p left join photographer ph on p.photographer_id = ph.id where p.id = #{id}")
    PackageVo getPackageById(Long id);

    void updatePackage(UpdatePackageDto packageDto);
    @Delete("delete from packages where id = #{id}")
    void deletePackage(Long id);

    List<PackageVo> getPackagesByPhotographerId(Long photographerId);

    @Select("select * from packages where id = #{packageId}")
    Package selectById(Long packageId);
}
