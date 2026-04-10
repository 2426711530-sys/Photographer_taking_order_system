package com.yhd.order_taking_system.service;
import com.yhd.order_taking_system.pojo.dto.BookingDetailQueryDTO;
import com.yhd.order_taking_system.pojo.dto.BookingDetailVO;
import com.yhd.order_taking_system.pojo.dto.ScheduleQueryDTO;
import com.yhd.order_taking_system.pojo.vo.ScheduleVO;

import java.util.List;

public interface BookedService {
    List<ScheduleVO> querySchedules(ScheduleQueryDTO scheduleQueryDTO);

    // 添加新方法
    BookingDetailVO queryBookingDetail(BookingDetailQueryDTO queryDTO);

}
