package com.swd.ljdw.device.controller;

import com.swd.ljdw.api.feign.device.RemoteAccHistoryService;
import com.swd.ljdw.api.pojo.device.RemoteAccHistoryDto;
import com.swd.ljdw.api.pojo.device.RemoteAccHistoryVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.api.pojo.device.AccHistoryDto;
import com.swd.ljdw.device.service.AccHistoryService;
import com.swd.ljdw.device.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author zcone
 */
@RestController
@RequestMapping(RemoteAccHistoryService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class AccHistoryController implements RemoteAccHistoryService {

    @Autowired
    private AccHistoryService accHistoryService;

    @Override
    @PostMapping(value = "/query")
    public JsonResult<List<RemoteAccHistoryVo>> query(@RequestBody RemoteAccHistoryDto remoteAccHistoryDto) {
        List<AccHistoryDto> accHistoryDtoList = accHistoryService.queryFeign(remoteAccHistoryDto.getCarId(), remoteAccHistoryDto.getAccState(),
                remoteAccHistoryDto.getStartTime(), remoteAccHistoryDto.getEndTime(), remoteAccHistoryDto.getRowCount(), remoteAccHistoryDto.getPageNO());
        return JsonResponseUtil.succ(BeanUtil.copyToList(accHistoryDtoList, RemoteAccHistoryVo.class));
    }

    @Override
    @PostMapping(value = "/queryCount")
    public JsonResult<Integer> queryCount(@RequestBody RemoteAccHistoryDto remoteAccHistoryDto) {
        Integer count = accHistoryService.queryCount(remoteAccHistoryDto.getCarId(), remoteAccHistoryDto.getAccState(),
                remoteAccHistoryDto.getStartTime(), remoteAccHistoryDto.getEndTime());
        return JsonResponseUtil.succ(count);
    }

}
