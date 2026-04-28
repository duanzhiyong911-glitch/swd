package com.swd.ljdw.user.controller.fleet;

import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.controller.AbstractController;
import com.swd.ljdw.user.entity.dto.req.enterprise.UpdateReqDto;
import com.swd.ljdw.user.entity.dto.res.enterprise.ResDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.service.EnterpriseService;
import com.swd.ljdw.user.service.UserService;
import com.swd.ljdw.base.core.util.Assert;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

/**
 * @author LSY
 * @since 2024/7/3
 */
@Api("企业管理")
@RestController
@RequestMapping("/fleet/enterprise")
public class FleetEnterpriseController extends AbstractController {
    @Autowired
    private UserService userService;
    @Autowired
    private EnterpriseService enterpriseService;

    /**
     * 查询单个企业信息
     *
     * @see com.swd.ljdw.user.controller.EnterpriseController#get(Long)
     * @param entId 指定企业id（不传默认当前用户所属企业id）
     * @return 企业信息
     */
    @ApiOperation("查询单个企业信息")
    @ApiImplicitParam(name = "entId", value = "指定企业id（不传默认当前用户所属企业id）", required = false)
    @GetMapping("/get")
    public JsonResult<ResDto> get(@RequestParam(value = "entId", required = false) Long entId) {
        if (Objects.isNull(entId)) {
            entId = getTokenUser().getEntId();
        }
        return JsonResponseUtil.succ(enterpriseService.get(entId));
    }

    /**
     * 获取上级组织信息
     *
     * @see com.swd.ljdw.user.controller.EnterpriseController#getParentEnt(Long)
     * @param entId 指定企业id（不传默认当前用户所属企业id）
     * @return 上级企业信息
     */
    @ApiOperation("获取上级组织信息")
    @ApiImplicitParam(name = "entId", value = "指定企业id（不传默认当前用户所属企业id）", required = false)
    @GetMapping("/getParentEnt")
    public JsonResult<ResDto> getParentEnt(@RequestParam(value = "entId", required = false) Long entId) {
        if (Objects.isNull(entId)) {
            entId = getTokenUser().getEntId();
        }
        return JsonResponseUtil.succ(enterpriseService.getParentEnt(getTokenUser(),entId));
    }

    /**
     * 更新企业信息
     *
     * @see com.swd.ljdw.user.controller.EnterpriseController#update(UpdateReqDto)
     *
     * @param reqDto 更新企业信息请求实体
     * @return 通用响应
     */
    @ApiOperation("更新企业信息")
    @OperationLog(module = BusinessType.CUSTOMER_MANAGEMENT, action = OperationType.UPDATE)
    @PostMapping("/update")
    public JsonResult<Void> update(@RequestBody UpdateReqDto reqDto) {
        TokenUser tokenUser = getTokenUser();
        if (!userService.isAdmin(tokenUser.getUserId())){
            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        Assert.notNull(reqDto.getEntId(), DetailedErrorType.PARAM_IS_NULL);
        enterpriseService.update(getTokenUser(), reqDto);
        return JsonResponseUtil.succ();
    }
}
