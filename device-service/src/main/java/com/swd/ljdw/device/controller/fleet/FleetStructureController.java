package com.swd.ljdw.device.controller.fleet;

import com.swd.ljdw.api.pojo.device.RemoteGetCarGroupReqDto;
import com.swd.ljdw.api.pojo.device.RemoteGetCarGroupResDto;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.device.controller.AbstractController;
import com.swd.ljdw.device.entity.dto.CarGroupDto;
import com.swd.ljdw.device.entity.pojo.structure.CarGroupStructBo;
import com.swd.ljdw.device.service.StructureService;
import com.swd.ljdw.device.util.BeanUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2024/7/8
 */
@Api(tags = "车队1.0 获取结构")
@RestController
@RequestMapping("/fleet/structure")
public class FleetStructureController extends AbstractController {

    @Autowired
    private StructureService structureService;

    /**
     * 根据用户id查询直属车辆 和状态 (多分组模式+展示下级模式)
     *
     * @author saiuna
     * @Date: 2021/3/8  10:46
     * @see CarGroupStructBo
     */
    @ApiOperation("根据用户id查询直属车辆和状态（多分组模式+展示下级模式）")
    @PostMapping("/getCarGroupAndStatus")
    public JsonResult<List<RemoteGetCarGroupResDto>> getCarGroupAndStatus(@RequestBody RemoteGetCarGroupReqDto reqDto) {
        TokenUser userToken = getTokenUser();
        Long targetEntId = reqDto.getTargetEntId();
        Integer mapType = reqDto.getMapType();
        Boolean statusFlag = reqDto.getStatusFlag();
        if (targetEntId == null) {
            reqDto.setTargetEntId(userToken.getEntId());
        }
        if (mapType == null) {
            reqDto.setMapType(MapConstant.MAP_BAIDU);
        }
        if (statusFlag == null) {
            reqDto.setStatusFlag(true);
        }
        if (Objects.isNull(reqDto.getSubFlag())){
            reqDto.setSubFlag(false);
        }
        if (Objects.isNull(reqDto.getStatusFlag())){
            reqDto.setStatusFlag(true);
        }
        if (Objects.isNull(reqDto.getObjectId())||Objects.isNull(reqDto.getObjectType())){
            ObjectDto objectDto = UserUtils.getObjectDto(userToken);
            reqDto.setObjectId(objectDto.getObjectId());
            reqDto.setObjectType(objectDto.getObjectType());
        }
        List<CarGroupDto> carGroupAndStatus = structureService.getCarGroupAndStatusV2(userToken.getUserType(), userToken.getUserId(), reqDto, userToken.getLang());
        return JsonResponseUtil.succ(BeanUtil.copyToList(carGroupAndStatus, RemoteGetCarGroupResDto.class));
    }

}
