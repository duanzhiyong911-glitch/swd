package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasOrderResDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteUpgradeLogRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Description RemoteCarUpgradeService
 * @Author wangyi
 * @Date 2024-12-10
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteCarUpgradeService.PATH)
public interface RemoteCarUpgradeService {
    String PATH = "/upgrade";
    
    @PostMapping("/saveUpgradeLog")
    void saveUpgradeLog(@RequestBody RemoteUpgradeLogRequest upgradeLogRequest);
}
