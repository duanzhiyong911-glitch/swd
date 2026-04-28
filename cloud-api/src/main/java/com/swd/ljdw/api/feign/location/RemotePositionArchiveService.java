package com.swd.ljdw.api.feign.location;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.location.mileage.DataStatisticDto;
import com.swd.ljdw.api.pojo.location.business.OverViewMileageReqDto;
import com.swd.ljdw.api.pojo.location.position.PositionArchiveStatisticalDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * The interface Remote position archive service.
 */
@FeignClient(name = ServiceName.LOCATION_SERVICE, path = RemotePositionArchiveService.PATH)
public interface RemotePositionArchiveService {
    /**
     * The constant PATH.
     */
    String PATH = "/position/archive";

    /**
     * Gets over view mieage by user.
     *
     * @param reqDto the req dto
     * @return the over view mieage by user
     */
    @PostMapping("/getOverViewMieageByUser")
    public JsonResult<DataStatisticDto> getOverViewMieageByUser(@RequestBody OverViewMileageReqDto reqDto);


    /**
     * 查询位置归档统计信息
     * @return 位置归档统计信息列表
     */
    @PostMapping ("/queryStatisticalPositionArchive")
    JsonResult<List<PositionArchiveStatisticalDto>> queryStatisticalPositionArchive (@RequestBody OverViewMileageReqDto reqDto);
}
