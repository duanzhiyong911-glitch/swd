package com.swd.ljdw.user.controller.fleet;

import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.controller.AbstractController;
import com.swd.ljdw.user.entity.pojo.Userperfence;
import com.swd.ljdw.user.service.UserPerfenceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author huangjd
 * @date 2024/7/5 15:59
 */
@Api(tags = "车队版用户偏好")
@RestController
@RequestMapping("/fleet/perfence")
public class FleetUserPerfenceController extends AbstractController {

    @Autowired
    UserPerfenceService userPerfenceService;

    @ApiOperation("用户自定义偏好查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "用户id", required = true, dataTypeClass = Long.class, paramType = "query"),
            @ApiImplicitParam(name = "perfenceId", value = "偏好设置id", required = true, dataTypeClass = Long.class, paramType = "query"),
    })
    @PostMapping("/queryByUserIdAndPId")
    public JsonResult queryByUserIdAndPId(@RequestParam("userId") Long userId,@RequestParam("perfenceId") Long perfenceId) {
        TokenUser user = getTokenUser();
        Assert.notNull(perfenceId,DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(userId, DetailedErrorType.PARAM_IS_NULL);
        Userperfence p = userPerfenceService.queryByUserIdAndPerfenceId(userId, FkIdType.EMPLOYEE, perfenceId);
        return JsonResponseUtil.succ(p);
    }



    @ApiOperation("添加偏好设置")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userperfence", value = "偏好设置对象", required = true, dataTypeClass = Userperfence.class, paramType = "body")
    })
    @PostMapping("/add")
    public JsonResult add(@RequestBody Userperfence userperfence) {
        TokenUser user = getTokenUser();
        Assert.notNull(userperfence.getPerfenceId(),DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(user.getUserId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(userperfence.getPerfenceString(), DetailedErrorType.PARAM_IS_NULL);
        Userperfence p = userPerfenceService.queryByUserIdAndPerfenceId(user.getUserId(), FkIdType.EMPLOYEE, userperfence.getPerfenceId());
        if (p != null) {
            userPerfenceService.update(user.getUserId(), FkIdType.EMPLOYEE, userperfence.getPerfenceId(),userperfence.getPerfenceString());
        }else {
            userperfence.setFkIdType(FkIdType.EMPLOYEE);
            userPerfenceService.add(userperfence);
        }
        return JsonResponseUtil.succ();
    }
}
