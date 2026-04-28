package com.swd.ljdw.device.controller;

import cn.hutool.core.bean.BeanUtil;
import com.google.common.collect.Maps;
import com.swd.ljdw.api.feign.device.RemoteLastPositionService;
import com.swd.ljdw.api.pojo.device.LastPosDto;
import com.swd.ljdw.api.pojo.device.RemoteInsertLastPosBatchReqDto;
import com.swd.ljdw.api.pojo.device.RemoteLastPosReqDto;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.po.LastPos;

import com.swd.ljdw.device.entity.pojo.Position;
import com.swd.ljdw.device.service.LastPositionService;
import io.swagger.annotations.Api;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/**
 * @author zcone
 */
@Api(tags = "最后点位")
@RestController
@RequestMapping(RemoteLastPositionService.PATH)
public class LastPositionController extends AbstractController implements RemoteLastPositionService {

    @Autowired
    private LastPositionService lastPositionService;

    @Override
    @PostMapping("/updateStopDtAndSpeed")
    public JsonResult<Void> updateStopDtAndSpeed(RemoteLastPosReqDto reqDto) {
        lastPositionService.updateStopDt(reqDto);
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping("/insertLastPosBatch")
    public JsonResult<Void> insertLastPosBatch(@RequestBody RemoteInsertLastPosBatchReqDto remoteLastPosReqDto) {
        lastPositionService.insertBatch(remoteLastPosReqDto.getPositionHashMap());
        return JsonResponseUtil.succ();
    }

    @PostMapping("/getHasLastPositionImeiList")
    @Override
    public JsonResult<List<String>> getHasLastPositionImeiList(RemoteLastPosReqDto reqDto) {
        List<String> imeiList =  lastPositionService.getHasLastPositionImeiList(reqDto.getImeiList(), reqDto.getStartTime(), reqDto.getEndTime());
        return JsonResponseUtil.succ(imeiList);
    }

    @Override
    @PostMapping("/getByImeis")
    public JsonResult<List<LastPosDto>> getByImeis(@RequestBody List<String> imeis){
        if (imeis == null || imeis.isEmpty()){
            return JsonResponseUtil.succ(Collections.emptyList());
        }
        List<LastPos> byImeis = lastPositionService.getByImeis(imeis);
        return JsonResponseUtil.succ(BeanUtil.copyToList(byImeis, LastPosDto.class));
    }
    @Override
    @GetMapping("/getByImei")
    public JsonResult<LastPosDto> getByImei(@RequestParam("imei") String imei){
        LastPos pos = lastPositionService.getByImei(imei);
        return JsonResponseUtil.succ(BeanUtil.copyProperties(pos, LastPosDto.class));
    }

}
