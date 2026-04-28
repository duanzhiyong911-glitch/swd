import com.swd.ljdw.device.DeviceApplication;
import com.swd.ljdw.device.service.PositionService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.http.HttpMessageConvertersAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.FeignAutoConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;


/**
 * @author xJh
 * @date 2025/4/16
 **/
@SpringBootTest(classes = DeviceApplication.class,
        properties = {
                "spring.cloud.nacos.discovery.enabled=true",
                "spring.cloud.nacos.config.enabled=true"
        })
@Import({ FeignAutoConfiguration.class, HttpMessageConvertersAutoConfiguration.class })
@EnableFeignClients(basePackages = "com.swd.ljdw.api")
@ActiveProfiles("test")
public class DeviceMileageTest {

    @Autowired
    private PositionService positionService;



    //测试今日里程计算耗时
    @Test
    public void testTime(){
        // 准备测试数据
        Long deviceId = 1440L;
        Integer startTime = 28800; // 假设为今日开始时间戳
        // 正式测试
        int testCount = 100; // 修改为100次测试
        long totalTime = 0;
        long maxTime = 0;
        long minTime = Long.MAX_VALUE;
        int batchSize = 10; // 每10次输出一次中间结果
        long batchTotalTime = 0;
        for(int i = 0; i < testCount; i++) {
            long start = System.currentTimeMillis();
            Integer mileageDaySta = positionService.getTodayMileage(deviceId, startTime);
            long duration = System.currentTimeMillis() - start;
            totalTime += duration;
            batchTotalTime += duration;
            if(duration > maxTime) maxTime = duration;
            if(duration < minTime) minTime = duration;
            if((i + 1) % batchSize == 0) {
                System.out.printf("已完成 %d 次测试，最近 %d 次平均耗时: %.2fms%n",
                        i + 1, batchSize, (float)batchTotalTime / batchSize);
                batchTotalTime = 0; // 重置批次计时
            }
        }
        // 输出统计结果
        System.out.println("\n测试结果统计:");
        System.out.println("测试次数: " + testCount);
        System.out.println("总耗时: " + totalTime + "ms");
        System.out.println("平均耗时: " + (totalTime / testCount) + "ms");
        System.out.println("最大耗时: " + maxTime + "ms");
        System.out.println("最小耗时: " + minTime + "ms");
        // 预估全量接口性能影响
        int estimatedDataCount = 1000; // 假设全量接口返回1000条数据
        long estimatedTotalTime = (totalTime / testCount) * estimatedDataCount;
        System.out.println("\n预估影响:");
        System.out.println("对于返回" + estimatedDataCount + "条数据的全量接口，总耗时约: " + estimatedTotalTime + "ms");
    }
}
