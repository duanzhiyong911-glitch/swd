package com.swd.ljdw.location.feign.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.device.RemoteDeviceService;
import com.swd.ljdw.api.feign.device.RemoteLabelService;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.location.convertor.DeviceConvertor;
import com.swd.ljdw.location.entity.dto.label.LabelPointHistoryDto;
import com.swd.ljdw.location.feign.dto.DeviceDto;
import com.swd.ljdw.location.feign.service.DeviceService;
import com.swd.ljdw.location.feign.service.LabelFeignService;
import com.swd.ljdw.location.service.RedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LabelFeignServiceImpl implements LabelFeignService {


    @Autowired
    private RemoteLabelService remoteLabelService;
    @Autowired
    private RedisService redisService;


    @Override
    public void saveOrUpdatePoints(List<LabelPointHistoryDto> labelPointHistoryList){
        labelPointHistoryList.forEach(labelPointHistoryDto -> {
            String redisKey = RedisConstant.LABEL_HEAD + labelPointHistoryDto.getTagId();
            String prePoint = redisService.get(redisKey, RedisConstant.LABEL_POINT);
            labelPointHistoryDto.setPrePoint(prePoint);
        });
        RemoteLabelPointHistoryListDto remoteLabelPointHistoryListDto = new RemoteLabelPointHistoryListDto();
        remoteLabelPointHistoryListDto.setLabelPointHistoryList(BeanUtil.copyToList(labelPointHistoryList, RemoteLabelPointHistoryDto.class));
        remoteLabelService.saveOrUpdatePoints(remoteLabelPointHistoryListDto);
    }

    @Override
    public void processLabelLinkStatus(Long userId, Integer userType, String imei, List<String> tagIdList){
        RemoteProcessLabelLinkStatusDto remoteProcessLabelLinkStatusDto = new RemoteProcessLabelLinkStatusDto();
        remoteProcessLabelLinkStatusDto.setUserId(userId);
        remoteProcessLabelLinkStatusDto.setUserType(userType);
        remoteProcessLabelLinkStatusDto.setImei(imei);
        remoteProcessLabelLinkStatusDto.setTagIdList(tagIdList);
        remoteLabelService.processLabelLinkStatus(remoteProcessLabelLinkStatusDto);
    }

    @Override
    public RemoteLabelListDto saveNewLabel(List<String> needSaveTagIdList){
        RemoteSaveNewLabelDto remoteSaveNewLabelDto = new RemoteSaveNewLabelDto();
        remoteSaveNewLabelDto.setNeedSaveTagIdList(needSaveTagIdList);
        JsonResult<RemoteLabelListDto> result =  remoteLabelService.saveNewLabel(remoteSaveNewLabelDto);
        return Optional.ofNullable(result)
                .map(JsonResult::getData)
                .orElseThrow(()->new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS));
    }


}
