package com.swd.ljdw.user.controller;

import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.UserPermission;
import com.swd.ljdw.user.service.UserPermissionService;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户权限
 *
 * @author Leon 2017年2月24日 下午5:51:05
 */

@Api(tags = "用户权限")
@RestController
@RequestMapping("/userPermission")
public class UserPermissionController extends AbstractController{
	@Autowired
	private UserPermissionService userPermissionService;

	/* 根据用户id查询权限 */
	@ApiOperation(value = "根据用户id查询权限", notes = "根据用户id查询权限")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "targetUserId", value = "目标用户ID", required = true, dataType = "Long", dataTypeClass = Long.class, paramType = "query")
	})
	@RequestMapping(value = "/getByUserId",method = {RequestMethod.POST,RequestMethod.GET})
	public JsonResult getAll(Long targetUserId) {
		User userToken = getUser();
		if (targetUserId == null) {
			targetUserId = userToken.getUserId();
		}

		List<UserPermission> userPermissions = userPermissionService.getByUserId(targetUserId);

		return JsonResponseUtil.succ(userPermissions);
	}

	/* 设置用户权限 */
	@ApiOperation(value = "设置用户权限", notes = "设置用户权限")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "targetUserId", value = "目标用户ID", required = true, dataType = "Long", dataTypeClass = Long.class, paramType = "query"),
			@ApiImplicitParam(name = "openUserPermissionTypeIds", value = "开启的用户权限类型ID列表，多个以逗号分隔", dataType = "String", dataTypeClass = String.class, paramType = "query"),
			@ApiImplicitParam(name = "closeUserPermissionTypeIds", value = "关闭的用户权限类型ID列表，多个以逗号分隔", dataType = "String", dataTypeClass = String.class, paramType = "query")
	})
	@RequestMapping(value = "/setPermission",method = {RequestMethod.POST,RequestMethod.GET})
	public JsonResult setPermission(Long targetUserId, String openUserPermissionTypeIds, String closeUserPermissionTypeIds) {
		User userToken = getUser();
		/* 校验 */
		Assert.notNull(targetUserId, DetailedErrorType.PARAM_IS_NULL);

		List<Integer> openUserPermissionTypeIdArray = StringUtil.getIntegerList(openUserPermissionTypeIds);
		List<Integer> closeUserPermissionTypeIdArray = StringUtil.getIntegerList(closeUserPermissionTypeIds);

		if (openUserPermissionTypeIdArray.size() > 0 || closeUserPermissionTypeIdArray.size() > 0) {
			userPermissionService.setPermission(userToken.getUserType(), userToken.getUserId(), targetUserId, openUserPermissionTypeIdArray, closeUserPermissionTypeIdArray);
		}

		return JsonResponseUtil.succ();
	}

}