package com.swd.ljdw.multimedia.service.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.constant.MachineChannelType;
import com.swd.ljdw.api.feign.device.RemoteFunctionChannelService;
import com.swd.ljdw.api.pojo.multimedia.MachineChannelDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteMachineChannelReqDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteMachineChannelReqV2Dto;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.multimedia.entity.dto.req.MachineChannelReqDto;
import com.swd.ljdw.multimedia.entity.po.MachineChannelPo;
import com.swd.ljdw.multimedia.mapper.core.MachineChannelMapper;
import com.swd.ljdw.multimedia.service.IFunctionChannelService;
import com.swd.ljdw.multimedia.service.MachineChannelService;
import com.swd.ljdw.multimedia.service.RedisService;
import com.swd.ljdw.multimedia.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
public class MachineChannelServiceImpl implements MachineChannelService {

    private static final String CAMERA = "camera ";


    @Autowired
    private RedisService redisService;

    @Autowired
    private MachineChannelMapper machineChannelMapper;

    @Autowired
    private IFunctionChannelService functionChannelService;

    @Autowired
    private RemoteFunctionChannelService remoteFunctionChannelService;


    @Override
    public List<MachineChannelPo> getChannelInfoByMachine(String languageType, MachineChannelReqDto machineChannelReqDto) {

        String machineChannelInfo = redisService.get(RedisConstant.machineChannelInfo, machineChannelReqDto.getMachineType().toString());
        List<MachineChannelPo> machineChannelPoList;
        if (StringUtil.isBlank(machineChannelInfo)) {
            machineChannelPoList = machineChannelMapper.getMachineChannelInfo(machineChannelReqDto);
            redisService.set(RedisConstant.machineChannelInfo, machineChannelReqDto.getMachineType().toString(), JSON.toJSONString(machineChannelPoList));
        } else {
            machineChannelPoList = JSON.parseArray(machineChannelInfo, MachineChannelPo.class);
        }
        if (StringUtil.isNotEmpty(languageType)) {
            for (MachineChannelPo machineChannelRespVO : machineChannelPoList) {
                machineChannelRespVO.setChannelName(CAMERA + machineChannelRespVO.getChannelNumber());
            }
        }
        return machineChannelPoList;
    }

    @Override
    public List<MachineChannelPo> getMachineChannelInfo(RemoteMachineChannelReqDto reqDto) {
        return machineChannelMapper.getMachineChannelByTypes(reqDto.getMachineTypes());
    }

    @Override
    public List<MachineChannelDto> getMachineChannelInfoV2(RemoteMachineChannelReqV2Dto reqDto) {

        return functionChannelService.getChannelInfoByFunctionId(reqDto.getFunctionIds());
    }


    @Override
    public List<MachineChannelDto> getChannelInfoByMachineV2(TokenUser tokenUser, MachineChannelReqDto machineChannelReqDto) {
        String lang = tokenUser.getLang();
        //String hashKey = machineChannelReqDto.getMachineType().toString()+"_"+ machineChannelReqDto.getChannelType();
        String hashKey = RedisConstant.getMachineChannelInfoKey(machineChannelReqDto.getMachineType().toString(),machineChannelReqDto.getChannelType());

        String machineChannelInfo = redisService.get(RedisConstant.machineChannelInfoV2, hashKey);
        List<MachineChannelDto> machineChannelPoList;
        if (StringUtil.isBlank(machineChannelInfo)) {
            Integer functionId = null;
            if (machineChannelReqDto.getChannelType().equals(MachineChannelType.LIVE_VIDEO)){
                JsonResult<Integer> liveVideoChannelConfigByMachineTypeId = remoteFunctionChannelService.getLiveVideoChannelConfigByMachineTypeId(machineChannelReqDto.getMachineType());
                functionId = liveVideoChannelConfigByMachineTypeId.getData();
            }else  if (machineChannelReqDto.getChannelType().equals(MachineChannelType.VIDEO_PLAYBACK)){
                JsonResult<Integer> videoPlaybackChannelConfigByMachineTypeId = remoteFunctionChannelService.getVideoPlaybackChannelConfigByMachineTypeId(machineChannelReqDto.getMachineType());
                functionId = videoPlaybackChannelConfigByMachineTypeId.getData();
            }
            machineChannelPoList = functionChannelService.getChannelInfoByFunctionId(Arrays.asList(functionId));
            redisService.set(RedisConstant.machineChannelInfoV2, hashKey, JSON.toJSONString(machineChannelPoList));
        } else {
            machineChannelPoList = JSON.parseArray(machineChannelInfo, MachineChannelDto.class);
        }

        if (StringUtil.isNotEmpty(lang)) {
            for (MachineChannelDto machineChannelRespVO : machineChannelPoList) {
                machineChannelRespVO.setChannelName(CAMERA + machineChannelRespVO.getChannelNumber());
            }
        }
        return machineChannelPoList;
    }

}
