package com.swd.ljdw.general.controller.openapi;

import com.swd.ljdw.api.feign.device.RemoteCarManagerService;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.pojo.device.RemoteCarIdReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.api.TransferBatchReqDto;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.controller.AbstractController;
import com.swd.ljdw.general.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2025/6/16
 */
@RestController
@Slf4j
@Api(value = "开放api车辆管理接口")
@RequestMapping("openapi/carManager")
public class OpenApiCarManagerController extends AbstractController {
    @Autowired
    private RemoteCarService remoteCarService;
    @Autowired
    private RemoteCarManagerService remoteCarManagerService;

    @ApiOperation("批量转移")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "targetUserId", value = "目标用户id"),
            @ApiImplicitParam(name = "carIds", value = "车辆列表，多台设备以英文逗号分隔")
    })
    @RequestMapping("/transferBatch")
    public JsonResult<Void> transferBatch(String token, Long targetUserId, String carIds) {
        /* 校验 */
        TokenUser userToken = getTokenUser();
        Assert.notNull(targetUserId, DetailedErrorType.PARAM_IS_NULL, userToken.getLang());
        Assert.hasLength(carIds, DetailedErrorType.PARAM_IS_NULL, userToken.getLang());
        RemoteCarIdReqDto remoteCarIdReqDto = new RemoteCarIdReqDto(StringUtil.getLongList(carIds));
        JsonResult<List<RemoteCarResDto>> result = remoteCarService.getBaseByCarIds(remoteCarIdReqDto);
        if (Objects.isNull(result) || JsonResponseUtil.isFail(result.getRet()) || Objects.isNull(result.getData())) {
            return JsonResponseUtil.succ();
        }
        List<RemoteCarResDto> carResDtoList = result.getData();
        Set<String> imeiSet = carResDtoList.stream()
                .map(RemoteCarResDto::getImei)
                .collect(Collectors.toSet());
        return remoteCarManagerService.transferBatch(new TransferBatchReqDto(targetUserId, imeiSet));
    }
}
