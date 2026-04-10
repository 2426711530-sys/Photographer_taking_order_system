package com.yhd.order_taking_system.service.impl;


import com.yhd.order_taking_system.mapper.*;
import com.yhd.order_taking_system.pojo.dto.BookingDetailQueryDTO;
import com.yhd.order_taking_system.pojo.dto.BookingDetailVO;
import com.yhd.order_taking_system.pojo.dto.ScheduleQueryDTO;
import com.yhd.order_taking_system.pojo.entity.ImageLibrary;
import com.yhd.order_taking_system.pojo.entity.Package;
import com.yhd.order_taking_system.pojo.entity.Photographer;
import com.yhd.order_taking_system.pojo.vo.ScheduleVO;
import com.yhd.order_taking_system.service.BookedService;

import com.yhd.order_taking_system.utils.StaticUtil;
import jodd.typeconverter.impl.LocalDateTimeConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class BookedServiceImpl implements BookedService {

    @Autowired
    private BookedMapper bookedMapper;
    // 需要注入其他相关的Mapper
    @Autowired
    private PackageMapper packageMapper;
    @Autowired
    ImageLibraryMapper imageLibraryMapper;
    @Autowired
    private PhotographerMapper photographerMapper;
    @Autowired
    private UserMapper  userMapper;
    @Override
    public List<ScheduleVO> querySchedules(ScheduleQueryDTO scheduleQueryDTO) {
        Long photographerId = scheduleQueryDTO.getPhotographerId();
        LocalDate startDate = scheduleQueryDTO.getDate();
        LocalDate endDate = startDate.plusDays(6); // 查询一周的数据
        return bookedMapper.findSchedulesByPhotographerIdAndDateRange(photographerId, startDate, endDate);
    }

        @Override
        public BookingDetailVO queryBookingDetail(BookingDetailQueryDTO queryDTO) {
            // 1. 根据套餐ID查询套餐信息
            Package packageInfo = packageMapper.selectById(queryDTO.getPackageId());

            // 2. 根据套餐中的摄影师ID查询摄影师信息
            Photographer photographer = photographerMapper.selectById(packageInfo.getPhotographerId());

            // 3. 查询摄影师未来7天的档期
            ScheduleQueryDTO scheduleQueryDTO = new ScheduleQueryDTO();
            scheduleQueryDTO.setPhotographerId(photographer.getId());
            scheduleQueryDTO.setDate(LocalDate.now());
            List<ScheduleVO> schedules = this.querySchedules(scheduleQueryDTO);

            // 4. 组装返回VO
            BookingDetailVO bookingDetailVO = new BookingDetailVO();
            bookingDetailVO.setPhotographerName(photographer.getRealName());
            bookingDetailVO.setPhotographerPhone(photographer.getPhone());
            //根据userId查询用户信息
            Long userId = photographer.getUserId();
            bookingDetailVO.setPhotographerAvatar(userMapper.getWxAvatar(userId));
            //根据postId和style查询封面照片
            String coverImageUrl = imageLibraryMapper.QueryOneByIdAndStyle(queryDTO.getPackageId(), StaticUtil.RELATED_STYLE_PACKAGE_COVER);
            bookingDetailVO.setPackageCoverImage(coverImageUrl);

            bookingDetailVO.setPackageTitle(packageInfo.getTitle());
            bookingDetailVO.setSchedules(schedules);
            bookingDetailVO.setPhotographerId(photographer.getId());//设置摄影师id
            return bookingDetailVO;
        }


}


