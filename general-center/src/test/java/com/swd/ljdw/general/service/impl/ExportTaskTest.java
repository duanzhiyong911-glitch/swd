package com.swd.ljdw.general.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskMq;
import com.swd.ljdw.general.entity.pojo.ExportTaskVO;
import com.swd.ljdw.general.service.ExportTaskCarService;
import com.swd.ljdw.general.util.BeanUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Profile;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author xJh
 * @date 2025/11/5
 **/
@Slf4j
@SpringBootTest
@ActiveProfiles("test")
public class ExportTaskTest {

    @Autowired
    private ExportTaskServiceImpl exportTaskService;

    @Autowired
    private ExportTaskCarService exportTaskCarService;

    @Test
    public void testLic() throws JsonProcessingException {

       // ExportTask exportTaskById = exportTaskService.getById(1985954413621051394L); //行程统计测试
//        ExportTask exportTaskById = exportTaskService.getById(1986013106257559553L); //里程统计测试
        //离线报表测试1986630171691614210

        //行程统计
        ExportTask exportTaskById = exportTaskService.getById(1999303302914801665L);

        //里程统计
//        ExportTask exportTaskById = exportTaskService.getById(1990683294634639362L);
        System.out.println(exportTaskById);
        ExportTask exportTask = BeanUtil.copyToEntity(exportTaskById, ExportTask.class);

        ExportTaskMq mq = new ExportTaskMq();
        mq.setExportTask(exportTask);
        mq.setUser(null);
        exportTaskService.handleManualExportTask(mq);
    }
    @Test
    public void testMil() throws JsonProcessingException {

        // ExportTask exportTaskById = exportTaskService.getById(1985954413621051394L); //行程统计测试
//        ExportTask exportTaskById = exportTaskService.getById(1986013106257559553L); //里程统计测试
        //离线报表测试1986630171691614210

        //行程统计
//        ExportTask exportTaskById = exportTaskService.getById(1990409299133759490L);

        //里程统计
        ExportTask exportTaskById = exportTaskService.getById(1990683294634639362L);
        System.out.println(exportTaskById);
        ExportTask exportTask = BeanUtil.copyToEntity(exportTaskById, ExportTask.class);

        ExportTaskMq mq = new ExportTaskMq();
        mq.setExportTask(exportTask);
        mq.setUser(null);
        exportTaskService.handleManualExportTask(mq);
    }

    @Test
    public void testConcurrent() throws InterruptedException {
        int threadCount = 2; // 同时执行的线程数
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Callable<Void>> tasks = new ArrayList<>();

        for (int i = 0; i < threadCount; i++) {
            if (i % 2 ==0){
                tasks.add(() -> {
                    try {
                        testLic();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    return null;
                });
            }
            if (i % 2 ==1){
                tasks.add(() -> {
                    try {
                        testMil();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    return null;
                });
            }

        }

        // 同时启动所有任务
        executor.invokeAll(tasks);

        // 等待100分钟
        Thread.sleep(100 * 60 * 1000);

        executor.shutdown();
    }


}
