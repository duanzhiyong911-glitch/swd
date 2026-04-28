package com.swd.ljdw.api.feign.location;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.location.position.PositionTotalArchiveLogDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = ServiceName.LOCATION_SERVICE, path = RemotePositionTotalArchiveLogService.PATH)
public interface RemotePositionTotalArchiveLogService {
    /**
     * The constant PATH.
     */
    String PATH = "/positionTotalArchiveLog";

    @GetMapping("/getList")
    public JsonResult<List<PositionTotalArchiveLogDto>> getList(@RequestParam(value = "imei") String imei,
                                                                @RequestParam(value = "pageIndex",defaultValue = "1") Integer pageIndex,
                                                                @RequestParam(value = "pageSize",defaultValue = "20") Integer pageSize);

    @GetMapping("/getCount")
    public JsonResult<Integer> getCount(@RequestParam(value = "imei") String imei);

    @PostMapping("/insert")
    public JsonResult<Integer> insert(@RequestBody PositionTotalArchiveLogDto logDto);
}
