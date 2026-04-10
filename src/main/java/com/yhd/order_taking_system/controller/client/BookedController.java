package com.yhd.order_taking_system.controller.client;



import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.mq.producter.PreOrderMessageProducer;
import com.yhd.order_taking_system.pojo.dto.BookingDetailQueryDTO;
import com.yhd.order_taking_system.pojo.dto.BookingDetailVO;
import com.yhd.order_taking_system.pojo.dto.BookingRequestDTO;
import com.yhd.order_taking_system.pojo.dto.ScheduleQueryDTO;
import com.yhd.order_taking_system.pojo.vo.BookSuccessMessageVo;
import com.yhd.order_taking_system.pojo.vo.ScheduleVO;
import com.yhd.order_taking_system.service.BookedService;

import com.yhd.order_taking_system.utils.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.redisson.Redisson;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/client/booked")
@Tag(name = "预约")
public class BookedController {

    private static final Logger log = LoggerFactory.getLogger(BookedController.class);
    @Autowired
    private BookedService bookedService;
    //查询套餐详细预约信息
    @Autowired
    PreOrderMessageProducer preOrderMessageProducer;
    @Autowired
    RedissonClient redissonClient;
    // 预约详情查询接口
    @PostMapping("/detail")
    @Operation(summary = "查询预约详情", description = "根据套餐ID查询预约相关信息")
    @ApiResponse(responseCode = "200", description = "预约详情查询成功")
    public Result<BookingDetailVO> queryBookingDetail(@RequestBody BookingDetailQueryDTO queryDTO) {
        BookingDetailVO detail = bookedService.queryBookingDetail(queryDTO);
        // 设置当前日期，格式为 MM-dd
        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        detail.setServiceDate(now.format(formatter));
        log.info("查询预约详情成功，返回结果：{}", detail);
        return Result.success(detail);
    }

    //预约接口，一个时间点只接受一个顾客，使用分布式锁防止超卖
    @PostMapping("/book")
    @Operation(summary = "预约接口", description = "预约接口")
    @ApiResponse(responseCode = "200", description = "预约成功")
    public Result<BookSuccessMessageVo> book(@RequestBody @Validated BookingRequestDTO BookingDto) {

        log.info("开始预约BookingRequestDTO:{}",BookingDto);

        try {
            // 假设前端传入格式为 "yyyy-MM-dd HH:mm"
            LocalDateTime bookingTime = LocalDateTime.parse(BookingDto.getBookingTime(),
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

            if (bookingTime.isBefore(LocalDateTime.now())) {
                return Result.error(400, "预约时间不能早于当前时间");
            }
        } catch (Exception e) {
            return Result.error(400, "预约时间格式不正确，正确格式应为 yyyy-MM-dd HH:mm");
        }

        //？？？如果释放了
        // 构建锁的key，基于摄影师ID和预约时间点确保唯一性
        String lockKey = "booking_lock:" + BookingDto.getPhotographerId() + ":" + BookingDto.getBookingTime();
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待时间为3秒，锁自动释放时间为10秒
            boolean isLocked = lock.tryLock(3, 10, TimeUnit.SECONDS);
            if (!isLocked) {
                return Result.error(403,"当前时间段已被预约，请选择其他时间");
            }

            // 执行预约逻辑
            BookSuccessMessageVo bookSuccessMessageVo = new BookSuccessMessageVo();
            BeanUtils.copyProperties(BookingDto, bookSuccessMessageVo);
            BookingDto.setUserId(UserContext.getUserId());
            String msgId = "BOOK_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);//业务标识+时间戳+uuid
            BookingDto.setMsgId(msgId);
            // 将消息发送给消息队列
            preOrderMessageProducer.sendPreOrderMsg(BookingDto);

            return Result.success(bookSuccessMessageVo);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Result.error(403,"预约失败，请重试");
        } finally {
            // 释放锁
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }



}
