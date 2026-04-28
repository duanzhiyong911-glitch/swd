package com.swd.ljdw.multimedia.service;


import com.swd.ljdw.api.pojo.multimedia.MachineChannelDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteMachineChannelReqDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteMachineChannelReqV2Dto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.multimedia.entity.dto.req.MachineChannelReqDto;
import com.swd.ljdw.multimedia.entity.po.MachineChannelPo;

import java.util.List;

public interface MachineChannelService {


    /**
     * 根据设备型号获取通道信息
     * @param languageType 语言类型
     * @param machineChannelReqDto 请求参数
     * @return List<MachineChannelRespVO>
     */
    List<MachineChannelPo> getChannelInfoByMachine(String languageType, MachineChannelReqDto machineChannelReqDto);

    List<MachineChannelPo> getMachineChannelInfo(RemoteMachineChannelReqDto reqDto);


    List<MachineChannelDto> getMachineChannelInfoV2(RemoteMachineChannelReqV2Dto reqDto);


    /**
     * 根据设备型号获取通道信息
     * @param tokenUser 语言类型
     * @param machineChannelReqDto 请求参数
     * @return List<MachineChannelRespVO>
     */
    List<MachineChannelDto> getChannelInfoByMachineV2(TokenUser tokenUser, MachineChannelReqDto machineChannelReqDto);

}
