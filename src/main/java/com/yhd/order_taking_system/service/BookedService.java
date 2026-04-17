package com.yhd.order_taking_system.service;

import com.yhd.order_taking_system.pojo.dto.BookingDetailQueryDTO;
import com.yhd.order_taking_system.pojo.dto.BookingDetailVO;
import com.yhd.order_taking_system.pojo.dto.BookingRequestDTO;
import com.yhd.order_taking_system.pojo.dto.ScheduleQueryDTO;
import com.yhd.order_taking_system.pojo.vo.BookSuccessMessageVo;
import com.yhd.order_taking_system.pojo.vo.ScheduleVO;

import java.util.List;

public interface BookedService {
    List<ScheduleVO> querySchedules(ScheduleQueryDTO scheduleQueryDTO);

    BookingDetailVO queryBookingDetail(BookingDetailQueryDTO queryDTO);

    BookSuccessMessageVo buildBookSuccessMessage(BookingRequestDTO bookingRequestDTO);
}
