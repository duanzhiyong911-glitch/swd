package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.pojo.user.pointcar.RemotePointCarDto;
import com.swd.ljdw.api.pojo.user.pointcar.RemotePointCardRespDto;
import com.swd.ljdw.api.pojo.user.pointcar.RemoteReduceNumAndRecordLogDto;
import com.swd.ljdw.api.pojo.user.userdto.*;
import com.swd.ljdw.base.core.config.FeignConfig;
import com.swd.ljdw.commons.pojo.DataPermissions;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/16 11:30
 */
@FeignClient(name = "user-service", path = RemotePointCarService.PATH,configuration = FeignConfig.class)
public interface RemotePointCarService {

    String PATH = "/pointCard";

    /**
     * 支付消耗导入点
     * @param remotePointCarDto
     * @return
     */
//    @PostMapping("/pay")
//    JsonResult<Void> pay(@RequestBody RemotePointCarDto remotePointCarDto);

    /**
     * 支付消耗导入点
     * @param
     * @return
     */
    @GetMapping("/getPointCardByEntId")
    JsonResult<RemotePointCardRespDto> getPointCardByEntId(@RequestParam("entId") Long entId);

    /**
     * 支付消耗导入点
     * @param
     * @return
     */
    @PostMapping("/reduceNumAndRecordLog")
    JsonResult<Void> reduceNumAndRecordLog(@RequestBody RemoteReduceNumAndRecordLogDto logDto);
}
