import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.device.DeviceApplication;
import com.swd.ljdw.device.feign.PositionTotalArchiveService;
import com.swd.ljdw.device.service.*;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * @author LSY
 * @since 2024/12/23
 */
@Slf4j
@SpringBootTest(classes = DeviceApplication.class)
public class ClearClientDeviceTest {
    @Autowired
    private CarService carService;
    @Autowired
    private SaasCarVersionService saasCarVersionService;
    @Autowired
    private LastPositionService lastPositionService;
    @Autowired
    private PositionTotalArchiveService positionTotalArchiveService;
    @Autowired
    private ExpirePoolService expirePoolService;
    @Autowired
    private RedisService redisService;

    @Test
    public void clearClientDevice() {
        log.info("开始删除");
        List<String> imeiList;
        while (!CollectionUtils.isEmpty(imeiList = carService.getClientDeviceLimit(500))) {
            String[] keyArr = imeiList.stream()
                    .map(RedisConstant::getTerHashId)
                    .toArray(String[]::new);
            redisService.delPipeline(keyArr);
            saasCarVersionService.delByImeiList(imeiList);
            lastPositionService.delByImeiList(imeiList);
            positionTotalArchiveService.delByImeiList(imeiList);
            expirePoolService.delByImeiList(imeiList);
            carService.delByImeiList(imeiList);
            log.info("删除以下设备, {}", JSON.toJSONString(imeiList));
        }
    }
}
