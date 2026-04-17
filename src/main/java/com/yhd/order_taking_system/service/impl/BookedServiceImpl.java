package com.yhd.order_taking_system.service.impl;

import com.yhd.order_taking_system.mapper.BookedMapper;
import com.yhd.order_taking_system.mapper.ImageLibraryMapper;
import com.yhd.order_taking_system.mapper.PackageMapper;
import com.yhd.order_taking_system.mapper.PhotographerMapper;
import com.yhd.order_taking_system.mapper.UserMapper;
import com.yhd.order_taking_system.pojo.dto.BookingDetailQueryDTO;
import com.yhd.order_taking_system.pojo.dto.BookingDetailVO;
import com.yhd.order_taking_system.pojo.dto.BookingRequestDTO;
import com.yhd.order_taking_system.pojo.dto.ScheduleQueryDTO;
import com.yhd.order_taking_system.pojo.entity.Package;
import com.yhd.order_taking_system.pojo.entity.Photographer;
import com.yhd.order_taking_system.pojo.vo.BookSuccessMessageVo;
import com.yhd.order_taking_system.pojo.vo.ScheduleVO;
import com.yhd.order_taking_system.service.BookedService;
import com.yhd.order_taking_system.utils.StaticUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class BookedServiceImpl implements BookedService {

    @Autowired
    private BookedMapper bookedMapper;
    @Autowired
    private PackageMapper packageMapper;
    @Autowired
    private ImageLibraryMapper imageLibraryMapper;
    @Autowired
    private PhotographerMapper photographerMapper;
    @Autowired
    private UserMapper userMapper;

    @Override
    public List<ScheduleVO> querySchedules(ScheduleQueryDTO scheduleQueryDTO) {
        Long photographerId = scheduleQueryDTO.getPhotographerId();
        LocalDate startDate = scheduleQueryDTO.getDate();
        LocalDate endDate = startDate.plusDays(6);
        return bookedMapper.findSchedulesByPhotographerIdAndDateRange(photographerId, startDate, endDate);
    }

    @Override
    public BookingDetailVO queryBookingDetail(BookingDetailQueryDTO queryDTO) {
        Package packageInfo = packageMapper.selectById(queryDTO.getPackageId());
        Photographer photographer = photographerMapper.selectById(packageInfo.getPhotographerId());

        ScheduleQueryDTO scheduleQueryDTO = new ScheduleQueryDTO();
        scheduleQueryDTO.setPhotographerId(photographer.getId());
        scheduleQueryDTO.setDate(LocalDate.now());
        List<ScheduleVO> schedules = this.querySchedules(scheduleQueryDTO);

        BookingDetailVO bookingDetailVO = new BookingDetailVO();
        bookingDetailVO.setPhotographerName(photographer.getRealName());
        bookingDetailVO.setPhotographerPhone(photographer.getPhone());
        bookingDetailVO.setPhotographerAvatar(userMapper.getWxAvatar(photographer.getUserId()));
        bookingDetailVO.setPackageCoverImage(
                imageLibraryMapper.QueryOneByIdAndStyle(queryDTO.getPackageId(), StaticUtil.RELATED_STYLE_PACKAGE_COVER)
        );
        bookingDetailVO.setPackageTitle(packageInfo.getTitle());
        bookingDetailVO.setSchedules(schedules);
        bookingDetailVO.setPhotographerId(photographer.getId());
        return bookingDetailVO;
    }

    @Override
    public BookSuccessMessageVo buildBookSuccessMessage(BookingRequestDTO bookingRequestDTO) {
        Package packageInfo = packageMapper.selectById(bookingRequestDTO.getPackageId());
        Photographer photographer = photographerMapper.selectById(bookingRequestDTO.getPhotographerId());

        BookSuccessMessageVo vo = new BookSuccessMessageVo();
        vo.setOrderNo(bookingRequestDTO.getOrderOn());
        vo.setPackageTitle(packageInfo != null ? packageInfo.getTitle() : bookingRequestDTO.getPackageTitle());
        vo.setBookingTime(bookingRequestDTO.getBookingTime());
        vo.setPhotographerId(bookingRequestDTO.getPhotographerId());
        vo.setPhotographerUserId(photographer != null ? photographer.getUserId() : null);
        vo.setPhotographerName(bookingRequestDTO.getPhotographerName());
        vo.setNumberOfPeople(bookingRequestDTO.getNumberOfPeople());
        vo.setRemarks(bookingRequestDTO.getRemarks());
        vo.setPhotographerPhone(bookingRequestDTO.getPhotographerPhone());
        vo.setStatus(0);
        vo.setPrice(packageInfo != null ? packageInfo.getPrice() : null);
        vo.setOriginalPrice(packageInfo != null ? packageInfo.getOriginalPrice() : null);
        vo.setServiceLocation(bookingRequestDTO.getServiceLocation());
        vo.setContactName(bookingRequestDTO.getContactName());
        vo.setContactPhone(bookingRequestDTO.getContactPhone());

        try {
            LocalDateTime dateTime = LocalDateTime.parse(
                    bookingRequestDTO.getBookingTime(),
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
            );
            vo.setServiceDate(dateTime.toLocalDate().toString());
            vo.setServiceTime(dateTime.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")));
        } catch (Exception ignored) {
        }
        return vo;
    }
}
