package com.swd.ljdw.api.feign.alarm;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.api.pojo.location.business.RemoteTrancePathDto;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.ALARM_SERVICE, path = RemotePathPlanService.PATH)
public interface RemotePathPlanService {

    String PATH = "/pathPlan";

    @PostMapping("/queryApi")
    JsonResult<List<RemotePathPlanVo>> queryApi(@RequestBody RemotePathPlanQueryReqDto queryReqDto);

    @PostMapping("/deleteByIdApi")
    JsonResult<Void> deleteByIdApi(@RequestBody RemotePathPlanDeleteReqDto deleteReqDto);

    @PostMapping("/addApi")
    JsonResult<Void> addApi(@RequestBody RemotePathPlanAddReqDto addReqDto);

    @PostMapping("/updateApi")
    JsonResult<Void> updateApi(@RequestBody RemotePathPlanUpdateReqDto updateReqDto);

}
