package com.swd.ljdw.device.controller;

import com.swd.ljdw.api.feign.device.RemoteFunctionChannelService;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.res.MachineFunctionResDto;
import com.swd.ljdw.device.entity.dto.res.MachineTypeFunctionResDto;
import com.swd.ljdw.device.service.LanguageTransService;
import com.swd.ljdw.device.service.MachineFunctionService;
import com.swd.ljdw.device.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 型号配置相关接口
 *
 * @author Leon
 * 2017年2月24日 下午5:51:05
 */
@Api(tags = "型号功能信息")
@RestController
@RequestMapping("/machineFunction")
public class MachineFunctionController extends AbstractController implements RemoteFunctionChannelService {

    @Autowired
    private MachineFunctionService machineFunctionService;

    @Autowired
    private LanguageTransService languageTransService;

    @ApiOperation("查询型号功能信息")
    @GetMapping(value = "/getList")
    public JsonResult<List<MachineFunctionResDto>> getList(@RequestParam(value = "machineTypeId", required = false) Integer machineTypeId) {

        TokenUser tokenUser = getTokenUser();
        List<MachineFunctionResDto> machineFunction = machineFunctionService.getMachineFunction(machineTypeId);

        List<Integer> transcodes = machineFunction.stream()
                .map(MachineFunctionResDto::getFunctionNameTranscode)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(transcodes)) {
            return JsonResponseUtil.succ(machineFunction);
        }
        // 翻译
        Map<Integer, String> translateMap = languageTransService.translate(TranslationTypeEnum.OTHER.getType(), transcodes, tokenUser.getLang());
        machineFunction.forEach(item -> {
            Optional.ofNullable(item.getFunctionNameTranscode())
                    .map(translateMap::get)
                    .filter(StringUtil::isNotBlank)
                    .ifPresent(item::setFunctionName);
        });
        return JsonResponseUtil.succ(machineFunction);
    }

    @ApiOperation("查询全型号功能信息")
    @GetMapping(value = "/getList/allMachine")
    public JsonResult<List<MachineTypeFunctionResDto>> getListAllMachine() {
        return JsonResponseUtil.succ(machineFunctionService.getMachineTypeFunction());
    }

    @ApiOperation("查询实时视频通道配置功能id")
    @GetMapping(value = "/getLiveVideoChannelConfigByMachineTypeId")
    public JsonResult<Integer> getLiveVideoChannelConfigByMachineTypeId(@RequestParam(value = "machineTypeId", required = true) Long machineTypeId) {
        return JsonResponseUtil.succ(machineFunctionService.getLiveVideoChannelConfigByMachineTypeId(machineTypeId));
    }

    @ApiOperation("查询视频回放通道配置功能id")
    @GetMapping(value = "/getVideoPlaybackChannelConfigByMachineTypeId")
    public JsonResult<Integer> getVideoPlaybackChannelConfigByMachineTypeId(@RequestParam(value = "machineTypeId", required = true) Long machineTypeId) {
        return JsonResponseUtil.succ(machineFunctionService.getVideoPlaybackChannelConfigByMachineTypeId(machineTypeId));
    }

}