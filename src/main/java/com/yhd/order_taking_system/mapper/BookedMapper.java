package com.yhd.order_taking_system.mapper;

import com.yhd.order_taking_system.pojo.vo.ScheduleVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Insert;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Mapper
public interface BookedMapper {
    @Select("SELECT date, start_time, end_time, status, order_no, remark " +
            "FROM photographer_schedule " +
            "WHERE photographer_id = #{photographerId} " +
            "AND date >= #{startDate} " +
            "AND date <= #{endDate} " +
            "ORDER BY date, start_time")
    List<ScheduleVO> findSchedulesByPhotographerIdAndDateRange(
            @Param("photographerId") Long photographerId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Select("SELECT COUNT(*) > 0 FROM photographer_schedule " +
            "WHERE photographer_id = #{photographerId} " +
            "AND CONCAT(date, ' ', start_time) = #{bookingTime} " +
            "AND status = 'BOOKED'")
    boolean existsBookingByPhotographerAndTime(
            @Param("photographerId") Long photographerId,
            @Param("bookingTime") String bookingTime);

    @Select("SELECT COUNT(1) > 0 FROM photographer_schedule " +
            "WHERE photographer_id = #{photographerId} " +
            "AND date = #{date} " +
            "AND start_time = #{startTime}")
    boolean existsScheduleSlot(
            @Param("photographerId") Long photographerId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime);

    @Insert("INSERT INTO photographer_schedule " +
            "(photographer_id, date, start_time, end_time, status, order_no, remark, create_time, update_time) " +
            "VALUES (#{photographerId}, #{date}, #{startTime}, #{endTime}, #{status}, #{orderNo}, #{remark}, NOW(), NOW())")
    void insertScheduleEvent(
            @Param("photographerId") Long photographerId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("status") Integer status,
            @Param("orderNo") String orderNo,
            @Param("remark") String remark);
}
