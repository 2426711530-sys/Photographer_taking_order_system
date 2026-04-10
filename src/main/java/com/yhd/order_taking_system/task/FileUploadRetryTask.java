package com.yhd.order_taking_system.task;

import com.yhd.order_taking_system.mapper.FileUploadTaskMapper;
import com.yhd.order_taking_system.utils.OssUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FileUploadRetryTask {

    @Autowired
    private FileUploadTaskMapper fileUploadTaskMapper;

    @Autowired
    private OssUtil ossUtil;

    @Scheduled(fixedDelay = 60 * 1000L)
    public void uploadPendingTasks() {
        List<Long> taskIds = fileUploadTaskMapper.selectPendingCandidateIds(100);
        for (Long taskId : taskIds) {
            ossUtil.triggerUploadTask(taskId);
        }
    }

    @Scheduled(fixedDelay = 5 * 60 * 1000L)
    public void retryFailedUploads() {
        List<Long> taskIds = fileUploadTaskMapper.selectFailedCandidateIds(100);
        for (Long taskId : taskIds) {
            ossUtil.triggerUploadTask(taskId);
        }
    }
}
