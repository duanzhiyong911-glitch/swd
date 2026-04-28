package com.swd.ljdw.api.feign.general;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.general.SysLogReqDto;
import com.swd.ljdw.api.pojo.general.SysLogResDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/29
 */
@FeignClient(name = ServiceName.GENERAL_SERVICE, path = RemoteSysLogService.PATH)
public interface RemoteSysLogService {
    String PATH = "/sys/log";

    /**
     * 列表
     */
    @GetMapping("/list")
    JsonResult<List<SysLogResDto>> list(SysLogReqDto params);
}
