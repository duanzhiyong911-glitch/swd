package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/16 11:13
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteLabelService.PATH)
public interface RemoteLabelService {

    String PATH = "/label";

    /**
     * 根据imei号查询设备信息
     *
     * @param remoteLabelDto remoteLabelDto
     * @return RemoteCarResDto
     */
    @PostMapping(value = "/checkLabelsFeign")
    JsonResult<List<RemoteLabelResDto>> checkLabelsFeign(@RequestBody RemoteLabelIdsDto remoteLabelDto);

    /**
     * 根据imei号查询设备信息
     *
     * @param tagId tagId
     * @return RemoteCarResDto
     */
    @PostMapping(value = "/getLabelByTagId")
    JsonResult<RemoteLabelResDto> getLabelByTagId(@RequestParam("tagId") String tagId);

    /**
     * 根据imei号查询设备信息
     *
     * @param remoteLabelPointHistoryListDto
     * @return RemoteCarResDto
     */
    @PostMapping(value = "/saveOrUpdatePoints")
    JsonResult<Void> saveOrUpdatePoints(@RequestBody RemoteLabelPointHistoryListDto remoteLabelPointHistoryListDto);

    /**
     * 根据imei号查询设备信息
     *
     * @param remoteLabelPointHistoryListDto
     * @return RemoteCarResDto
     */
    @PostMapping(value = "/processLabelLinkStatus")
    JsonResult<Void> processLabelLinkStatus(@RequestBody RemoteProcessLabelLinkStatusDto remoteLabelPointHistoryListDto);

    @PostMapping(value = "/saveNewLabel")
    JsonResult<RemoteLabelListDto> saveNewLabel(@RequestBody RemoteSaveNewLabelDto remoteSaveNewLabelDto);
    
    @PostMapping(value = "/getLabelById")
    JsonResult<RemoteLabelResDto> getLabelById(@RequestParam("labelId") Long labelId);
    
    @PostMapping(value = "/checkTempAvg")
    RemoteTemperatureHumidityAlarmDto checkTempAvg(@RequestBody RemoteTemperatureHumidityAlarmDto alarmDetail);

    @GetMapping(value = "/getById")
    JsonResult<RemoteLabelDto> getById(@RequestParam("labelId")Long labelId);
}
