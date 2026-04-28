package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.user.supervisor.RemoteSupervisorDto;
import com.swd.ljdw.api.pojo.user.supervisor.RemoteSupervisorQueryDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lrk
 * @date 2025/6/20
 */
@FeignClient(name = ServiceName.USER_SERVICE, path = RemoteSupervisorService.PATH)
public interface RemoteSupervisorService {

    String PATH = "/supervisor";

    @PostMapping("/querySupervisorFeign")
    JsonResult<List<RemoteSupervisorDto>> querySupervisorFeign(@RequestBody @NotNull RemoteSupervisorQueryDto supervisorQueryDto);

}
