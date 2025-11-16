package com.yhd.order_taking_system;

import com.yhd.order_taking_system.pojo.dto.LoginRequest;
import com.yhd.order_taking_system.pojo.dto.ScheduleQueryDTO;
import com.yhd.order_taking_system.pojo.vo.ScheduleVO;
import com.yhd.order_taking_system.service.BookedService;
import com.yhd.order_taking_system.service.LoginService;
import com.yhd.order_taking_system.service.PostService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.List;

import static com.aliyun.oss.common.utils.CodingUtils.assertTrue;
import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class OrderTakingSystemApplicationTests {
    @Autowired
    LoginService  loginService;
    @Autowired
    BookedService bookedService;
    @Autowired
    PostService postService;
    @Test
    void testValidLogin(){
        LoginRequest loginRequest = new LoginRequest(null,null);
        Object result = loginService.Login(loginRequest,null);
//        assertNotNull(result);
        assertThrows(Exception.class,()->{
            loginService.Login(loginRequest,null);
        });
        System.out.println(result);
    }
    @Test
    public void testQuerySchedulesForPhotographer12() {
        // 准备测试数据
        ScheduleQueryDTO queryDTO = new ScheduleQueryDTO();
        queryDTO.setPhotographerId(12L);
        queryDTO.setDate(LocalDate.of(2024, 1, 16));

        // 调用服务方法
        List<ScheduleVO> result = bookedService.querySchedules(queryDTO);

        // 验证结果
        assertNotNull(result, "查询结果不应为null");
        assertFalse(result.isEmpty(), "查询结果不应为空");

        // 验证日期范围
        LocalDate startDate = queryDTO.getDate();
        LocalDate endDate = startDate.plusDays(6);

        for (ScheduleVO schedule : result) {
            LocalDate scheduleDate = schedule.getDate();
            assertTrue(!scheduleDate.isBefore(startDate) && !scheduleDate.isAfter(endDate),
                    "档期日期应在查询范围内: " + scheduleDate);
        }

        // 打印结果用于验证
        System.out.println("查询到 " + result.size() + " 条档期记录:");
        result.forEach(schedule ->
                System.out.println("日期: " + schedule.getDate() +
                        ", 时间: " + schedule.getStartTime() + "-" + schedule.getEndTime() +
                        ", 状态: " + schedule.getStatus() +
                        ", 备注: " + schedule.getRemark()));
    }

    @Test
    public void testQuerySchedulesWithNoResults() {
        // 测试没有数据的情况
        ScheduleQueryDTO queryDTO = new ScheduleQueryDTO();
        queryDTO.setPhotographerId(999L); // 不存在的摄影师ID
        queryDTO.setDate(LocalDate.of(2024, 1, 16));

        List<ScheduleVO> result = bookedService.querySchedules(queryDTO);

        // 验证结果为空
        assertNotNull(result, "查询结果不应为null");
        assertTrue(result.isEmpty(), "对于不存在的摄影师，结果应为空");
    }
    @Test
    public void getPostList(){
        System.out.println(postService.getPostList(1,10));
    }
}
