package com.swd.ljdw.user.controller;

import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.pojo.UserPermissionType;
import com.swd.ljdw.user.service.UserPermissionTypeService;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户权限类型
 * @author Leon 
 * 2017年2月24日 下午5:51:05
 */

@Api(tags = "用户权限类型")
@RestController
@RequestMapping("/userPermissionType")
public class UserPermissionTypeController {
	@Autowired
	private UserPermissionTypeService userPermissionTypeService;

	/* 查询所有 */
	@ApiOperation(value = "查询所有用户权限类型", notes = "查询所有用户权限类型")
	@RequestMapping(value = "/getAll",method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult getAll() {
		List<UserPermissionType> userPermissionTypes = userPermissionTypeService.getAll();

		return JsonResponseUtil.succ(userPermissionTypes);
	}

}