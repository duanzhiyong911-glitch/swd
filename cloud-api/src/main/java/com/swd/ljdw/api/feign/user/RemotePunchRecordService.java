package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordDto;
import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordListDto;
import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordVo;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.USER_SERVICE, path = RemotePunchRecordService.PATH)
public interface RemotePunchRecordService {

    String PATH = "/punchrecord";

    @PostMapping("/save")
    JsonResult<Void> save(@RequestBody RemotePunchRecordDto remotePunchRecordDto);

    @GetMapping("/getLatestRecord")
    JsonResult<RemotePunchRecordVo> getLatestRecord(@RequestParam("imei") String imei);

    @PutMapping("/update")
    JsonResult<Void> update(@RequestBody RemotePunchRecordDto remotePunchRecordDto);

    @GetMapping("/getListByImei")
    JsonResult<List<RemotePunchRecordVo>> getListByImei(@RequestParam("imei") String imei,
                                                        @RequestParam("startTime") String startTime,
                                                        @RequestParam("endTime") String endTime,
                                                        @RequestParam("timeZoneSecond") Integer timeZoneSecond);

    @PostMapping("/getListByImeiList")
    JsonResult<List<RemotePunchRecordVo>> getListByImeiList(@RequestBody RemotePunchRecordListDto remotePunchRecordListDto);

}
