package com.swd.ljdw.multimedia.controller;

import com.swd.ljdw.api.feign.multimedia.RemoteMachineChannelService;
import com.swd.ljdw.api.pojo.multimedia.*;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.multimedia.entity.dto.req.MachineChannelReqDto;
import com.swd.ljdw.multimedia.entity.po.MachineChannelPo;
import com.swd.ljdw.multimedia.service.MachineChannelService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/machineChannel")
@Api(tags = "通道信息")
public class MachineChannelController extends AbstractController implements RemoteMachineChannelService {

    @Autowired
    private MachineChannelService machineChannelService;

    /**
     * 获取设备通道信息
     */
    @ApiOperation("根据设备型号ID获取设备通道信息")
    @PostMapping("/getInfo")
    public JsonResult<List<MachineChannelPo>> getInfo(@RequestBody MachineChannelReqDto machineChannelReqDto) {
        TokenUser user = getTokenUser();
        List<MachineChannelPo> channelInfoByMachine = machineChannelService.getChannelInfoByMachine(user.getLang(), machineChannelReqDto);
        return JsonResponseUtil.succ(channelInfoByMachine);
    }

    @Override
    @PostMapping("/getMachineChannelInfo")
    public JsonResult<List<RemoteMachineChannelResDto>> getMachineChannelInfo(@RequestBody RemoteMachineChannelReqDto reqDto) {
        List<RemoteMachineChannelResDto> resDtos = machineChannelService.getMachineChannelInfo(reqDto).stream()
                .map(v -> {
                    RemoteMachineChannelResDto resDto = new RemoteMachineChannelResDto();
                    BeanUtils.copyProperties(v, resDto);
                    resDto.setMachineType(v.getMachineType().intValue());
                    return resDto;
                }).collect(Collectors.toList());
        return JsonResponseUtil.succ(resDtos);
    }

    @Override
    @PostMapping("/getMachineChannelInfoV2")
    public JsonResult<List<RemoteMachineChannelResV2Dto>> getMachineChannelInfoV2(@RequestBody RemoteMachineChannelReqV2Dto reqDto) {
        List<MachineChannelDto> machineChannelInfoV2 = machineChannelService.getMachineChannelInfoV2(reqDto);
        List<RemoteMachineChannelResV2Dto> resDtos = machineChannelInfoV2.stream().map(v -> {
            RemoteMachineChannelResV2Dto resDto = new RemoteMachineChannelResV2Dto();
            BeanUtils.copyProperties(v, resDto);
            v.setFunctionId(v.getFunctionId());
            return resDto;
        }).collect(Collectors.toList());
        return JsonResponseUtil.succ(resDtos);
    }


    @ApiOperation("根据设备型号ID获取设备通道信息")
    @PostMapping("/getInfoV2")
    public JsonResult<List<MachineChannelDto>> getInfoV2(@RequestBody MachineChannelReqDto machineChannelReqDto) {
        Assert.notNull(machineChannelReqDto.getMachineType(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(machineChannelReqDto.getChannelType(), DetailedErrorType.PARAM_IS_NULL);
        TokenUser user = getTokenUser();
        List<MachineChannelDto> channelInfoByMachine = machineChannelService.getChannelInfoByMachineV2(user, machineChannelReqDto);
        return JsonResponseUtil.succ(channelInfoByMachine);
    }
}
