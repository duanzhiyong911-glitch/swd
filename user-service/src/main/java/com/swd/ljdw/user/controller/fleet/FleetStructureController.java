package com.swd.ljdw.user.controller.fleet;

import com.swd.ljdw.commons.constant.EntType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.user.controller.AbstractController;
import com.swd.ljdw.user.controller.DepartmentController;
import com.swd.ljdw.user.controller.EnterpriseController;
import com.swd.ljdw.user.convertor.StructureConvertor;
import com.swd.ljdw.user.entity.dto.res.GetChildStrucResDto;
import com.swd.ljdw.user.entity.dto.res.GetDeviceCountResDto;
import com.swd.ljdw.user.entity.dto.res.department.DepartmentTreeResDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.entity.dto.res.enterprise.EnterpriseTreeResDto;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author LSY
 * @since 2024/7/11
 */
@Slf4j
@Api("结构控制器")
@RestController
@RequestMapping("/fleet/structure")
public class FleetStructureController extends AbstractController {
    @Autowired
    private DepartmentController departmentController;
    @Autowired
    private EnterpriseController enterpriseController;

    /**
     * @see com.swd.ljdw.user.controller.StructureController#getChildStruc(Long targetEntId)
     * @return 部门树层级
     */
    @ApiOperation("组织树层级")
    @GetMapping("/getChildStruc")
    @ApiImplicitParam(name = "targetEntId", value = "组织id", dataType = "Long")
    @Deprecated
    public JsonResult<List<GetChildStrucResDto>> getChildStruc(Long targetEntId) {
        Integer entType = getTokenUser().getEntType();
        if (UserUtils.isOrganization(entType)) {
            JsonResult<List<EnterpriseTreeResDto>> jsonResult = enterpriseController.getEnterpriseTree(targetEntId);
            return JsonResponseUtil.of(jsonResult, StructureConvertor.INSTANCE::enterpriseTreeResDtoListToGetChildStrucResDtoList);
        } else {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    /**
     * @see com.swd.ljdw.user.controller.StructureController#getDeviceCount(Long)
     *
     * @param id 节点id(不传时默认当前用户能看到的最顶级节点)
     * @return 指定节点设备数
     */
    @ApiOperation("获取指定节点设备数")
    @ApiImplicitParam(value = "节点id(不传时默认当前用户能看到的最顶级节点)", name = "id")
    @GetMapping("/getDeviceCount")
    public JsonResult<GetDeviceCountResDto> getDeviceCount(@RequestParam(value = "id", required = false) Long id) {
        Integer entType = getTokenUser().getEntType();
        if (EntType.GOVERNMENT_ENTERPRISE.isMatch(entType)) {
            JsonResult<EnterpriseTreeResDto> jsonResult = enterpriseController.getDeviceCount(id);
            return JsonResponseUtil.of(jsonResult, StructureConvertor.INSTANCE::enterpriseTreeResDtoToGetDeviceCountResDto);
        } else {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }
}
