package com.yhd.order_taking_system.controller.client;

import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.mq.producter.PreOrderMessageProducer;
import com.yhd.order_taking_system.pojo.dto.BookingDetailQueryDTO;
import com.yhd.order_taking_system.pojo.dto.BookingDetailVO;
import com.yhd.order_taking_system.pojo.dto.BookingRequestDTO;
import com.yhd.order_taking_system.pojo.vo.BookSuccessMessageVo;
import com.yhd.order_taking_system.service.BookedService;
import com.yhd.order_taking_system.utils.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/client/booked")
@Tag(name = "预约")
public class BookedController {

    private static final Logger log = LoggerFactory.getLogger(BookedController.class);

    @Autowired
    private BookedService bookedService;
    @Autowired
    private PreOrderMessageProducer preOrderMessageProducer;
    @Autowired
    private RedissonClient redissonClient;

    @PostMapping("/detail")
    @Operation(summary = "查询预约详情", description = "根据套餐ID查询预约相关信息")
    @ApiResponse(responseCode = "200", description = "预约详情查询成功")
    public Result<BookingDetailVO> queryBookingDetail(@RequestBody BookingDetailQueryDTO queryDTO) {
        BookingDetailVO detail = bookedService.queryBookingDetail(queryDTO);
        detail.setServiceDate(LocalDate.now().format(DateTimeFormatter.ofPattern("MM-dd")));
        log.info("查询预约详情成功，返回结果：{}", detail);
        return Result.success(detail);
    }

    @PostMapping("/book")
    @Operation(summary = "预约接口", description = "提交预约并生成预约单据摘要")
    @ApiResponse(responseCode = "200", description = "预约成功")
    public Result<BookSuccessMessageVo> book(@RequestBody @Validated BookingRequestDTO bookingDto) {
        log.info("开始预约 BookingRequestDTO:{}", bookingDto);

        try {
            LocalDateTime bookingTime = LocalDateTime.parse(
                    bookingDto.getBookingTime(),
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
            );
            if (bookingTime.isBefore(LocalDateTime.now())) {
                return Result.error(400, "预约时间不能早于当前时间");
            }
        } catch (Exception e) {
            return Result.error(400, "预约时间格式不正确，正确格式应为 yyyy-MM-dd HH:mm");
        }

        String lockKey = "booking_lock:" + bookingDto.getPhotographerId() + ":" + bookingDto.getBookingTime();
        RLock lock = redissonClient.getLock(lockKey);
        try {
            boolean isLocked = lock.tryLock(3, 10, TimeUnit.SECONDS);
            if (!isLocked) {
                return Result.error(403, "当前时间段已被预约，请选择其他时间");
            }

            bookingDto.setUserId(UserContext.getUserId());
            bookingDto.setMsgId("BOOK_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8));
            preOrderMessageProducer.prepareOrderNo(bookingDto);

            BookSuccessMessageVo bookSuccessMessageVo = bookedService.buildBookSuccessMessage(bookingDto);
            preOrderMessageProducer.sendPreOrderMsg(bookingDto);
            return Result.success(bookSuccessMessageVo);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Result.error(403, "预约失败，请重试");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
