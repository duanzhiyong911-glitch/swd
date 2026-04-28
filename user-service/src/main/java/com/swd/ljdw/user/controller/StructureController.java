package com.swd.ljdw.user.controller;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.EntType;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.user.convertor.StructureConvertor;
import com.swd.ljdw.user.entity.dto.res.GetChildStrucResDto;
import com.swd.ljdw.user.entity.dto.res.GetDeviceCountResDto;
import com.swd.ljdw.user.entity.dto.res.enterprise.EnterpriseTreeResDto;
import com.swd.ljdw.user.service.StructureService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2024/4/19
 */
@Slf4j
@Api("结构控制器")
@RestController
@RequestMapping("/structure")
public class StructureController extends AbstractController {

    @Autowired
    private EnterpriseController enterpriseController;
    @Autowired
    private StructureService structureService;

    /**
     * @see com.swd.ljdw.user.controller.fleet.FleetStructureController#getChildStruc(Long targetEntId)
     * @return 组织树层级
     */
    @ApiOperation("组织树层级")
    @GetMapping("/getChildStruc")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "targetEntId", value = "组织id", dataType = "Long"),
            @ApiImplicitParam(name = "expirType", value = "到期类型:全部(1)、用户到期(2)、平台到期(3)。默认显示：全部", dataType = "int"),
            @ApiImplicitParam(name = "expirTimeType", value = "到期时间:已过期（1）、7天内到期（2）、30天内到期（3）、全部（4）。默认显示：已过期；", dataType = "int")
    })
    public JsonResult<List<GetChildStrucResDto>> getChildStruc(Long targetEntId,
                                                               @RequestParam(required = false, defaultValue = "4") Integer expirTimeType,
                                                               @RequestParam(required = false, defaultValue = "1") Integer expirType
                                                               ) {
        Integer entType = getTokenUser().getEntType();
        if (UserUtils.isOrganization(entType)) {
            return JsonResponseUtil.succ(structureService.getChildStruc(targetEntId, expirTimeType, expirType));
        } else {
            return JsonResponseUtil.succ();
        }
    }

    /**
     * @see com.swd.ljdw.user.controller.fleet.FleetStructureController#getDeviceCount(Long)
     * @param id 节点id(不传时默认当前用户能看到的最顶级节点)
     * @return 指定节点设备数
     */
    @ApiOperation("获取指定节点设备数")
    @ApiImplicitParam(value = "节点id(不传时默认当前用户能看到的最顶级节点)", name = "id")
    @GetMapping("/getDeviceCount")
    public JsonResult<GetDeviceCountResDto> getDeviceCount(@RequestParam(value = "id", required = false) Long id) {
        Integer entType = getTokenUser().getEntType();
        Integer userType = getTokenUser().getUserType();
        if (
                EntType.GOVERNMENT_ENTERPRISE.isMatch(entType)
                        || EntType.DISTRIBUTOR.isMatch(entType)
                        || EntType.SERVICE_PROVIDER.isMatch(entType)
                        || EntType.COMMON_USER.isMatch(entType)
                        || Objects.equals(userType, UserConstant.USER_TYPE_EMAIL)
        ) {
            JsonResult<EnterpriseTreeResDto> jsonResult = enterpriseController.getDeviceCount(id);
            return JsonResponseUtil.of(jsonResult, StructureConvertor.INSTANCE::enterpriseTreeResDtoToGetDeviceCountResDto);
        } else {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }
}
