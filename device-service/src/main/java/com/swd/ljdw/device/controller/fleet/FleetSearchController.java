package com.swd.ljdw.device.controller.fleet;

import com.alibaba.nacos.common.utils.Objects;
import com.swd.ljdw.api.pojo.device.RemoteSearchCarReqDto;
import com.swd.ljdw.api.pojo.device.RemoteTreeCar;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.controller.AbstractController;
import com.swd.ljdw.device.entity.fleet.FleetSearchCarReqDto;
import com.swd.ljdw.device.entity.pojo.tree.TreeCar;
import com.swd.ljdw.device.service.SearchService;
import com.swd.ljdw.device.util.BeanUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2024/7/3
 */
@Api(tags = "车队1.0 搜索")
@RestController
@RequestMapping("/fleet/search")
public class FleetSearchController extends AbstractController {
    @Autowired
    private SearchService searchService;

    /**
     * 按状态查询
     *
     * @see com.swd.ljdw.device.controller.SearchController#searchCarWithStatus(RemoteSearchCarReqDto)
     * @param reqDto
     * @return
     */
    @ApiOperation(value = "按状态查询")
    @RequestMapping(value = "/searchCarWithStatus", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<RemoteTreeCar>> searchCarWithStatus(@Validated FleetSearchCarReqDto reqDto) {
        Assert.hasLength(reqDto.getName(), DetailedErrorType.PARAM_IS_NULL);
        TokenUser userToken = getTokenUser();
        Boolean recursion = Objects.requireNonNullElse(reqDto.getRecursion(), false);
        Integer mapType = Objects.requireNonNullElse(reqDto.getMapType(), MapConstant.MAP_BAIDU);
        List<TreeCar> treeCars=searchService.searchCarsForFleet(userToken, recursion, reqDto.getName(), mapType, reqDto.getEntId());
        List<RemoteTreeCar> remoteTreeCars = BeanUtil.copyToList(treeCars, RemoteTreeCar.class);
        for (int i = 0; i < remoteTreeCars.size(); i++) {
            RemoteTreeCar remoteTreeCar = remoteTreeCars.get(i);
            TreeCar treeCar = treeCars.get(i);
            com.swd.ljdw.api.pojo.device.CarStatusDto carStatusDto = BeanUtil.copyToEntity(treeCar.getCarStatus(), com.swd.ljdw.api.pojo.device.CarStatusDto.class);
            remoteTreeCar.setCarStatus(carStatusDto);
        }
        return JsonResponseUtil.succ(remoteTreeCars);
    }
    
    /* 获取用户父id列表 */
    @ApiOperation(value = "获取用户父id列表", notes = "根据目标用户id获取该用户的所有父id列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "targetEntId", value = "目标用户id", required = true, dataType = "Long", paramType = "query", dataTypeClass = Long.class)
    })
    @RequestMapping(value = "/getUserParentId",method = {RequestMethod.POST,RequestMethod.GET})
    public JsonResult<List<String>> getUserParentId(Long targetEntId) {
        TokenUser userToken = getTokenUser();
        /* 校验 */
        Assert.notNull(targetEntId, DetailedErrorType.PARAM_IS_NULL);
        List<Long> entParentId = searchService.getEntParentId(userToken.getEntId(), targetEntId);
        return JsonResponseUtil.succ(entParentId.stream().map(String::valueOf).collect(Collectors.toList()));
    }
}
