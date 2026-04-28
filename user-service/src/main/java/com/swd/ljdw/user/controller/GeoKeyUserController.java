package com.swd.ljdw.user.controller;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.pojo.GeoKeyUser;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.service.EnterpriseService;
import com.swd.ljdw.user.service.GeoKeyUserService;
import com.swd.ljdw.user.service.RedisService;
import com.swd.ljdw.user.service.UserService;
import com.swd.ljdw.user.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Geo key user
 * @author Leon 
 * 2017年2月24日 下午5:51:05
 */
@Api(tags = "Geo key用户")
@RestController
@RequestMapping("/geoKeyUser")
public class GeoKeyUserController extends AbstractController{
	@Autowired
	private GeoKeyUserService geoKeyUserService;
	@Autowired
	private UserService userService;
	@Autowired
	private RedisService redisService;
	@Autowired
	private EnterpriseService enterpriseService;

	/**
	 * GenKey绑定 用户
	 * @author: saiuna
	 * @Date: 2020/11/2  17:11
	 */
	@ApiOperation(value = "GenKey绑定 用户")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "geoKeyUser", value = "GeoKey用户绑定参数", dataType = "GeoKeyUser", dataTypeClass = GeoKeyUser.class)
	})
	@OperationLog(module = BusinessType.GEO, action = OperationType.INSERT)
	@PostMapping(value = "/add")
	public JsonResult<Void> add(@RequestBody GeoKeyUser geoKeyUser) {
		Assert.notNull(geoKeyUser.getFkId(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(geoKeyUser.getGeoKeyId(), DetailedErrorType.PARAM_IS_NULL);
		geoKeyUser.setFkIdType(FkIdType.ENT);
		GeoKeyUser geoKeyUserDb = geoKeyUserService.selectOne(geoKeyUser);
		if (geoKeyUserDb != null) {
			return JsonResponseUtil.fail(DetailedErrorType.DATA_ALREADY_EXISTS);
		}
		geoKeyUser.setBoundTime(DateTimeUtil.getNowTime());
		geoKeyUser.setUpdateTime(DateTimeUtil.getNowTime());
		if (geoKeyUser.getRemark() == null) {
			geoKeyUser.setRemark("");
		}
		if (geoKeyUser.getSubordinate() == null) {
			geoKeyUser.setSubordinate(Boolean.TRUE);
		}
		Enterprise enterpriseByEntId = enterpriseService.getEnterpriseByEntId(geoKeyUser.getFkId());
		if (enterpriseByEntId == null) {
			return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
		}
		geoKeyUser.setEntName(enterpriseByEntId.getEntName());
		geoKeyUserService.insert(geoKeyUser);
		return JsonResponseUtil.succ();
	}

	/**
	 * 解除绑定，删除关联关系, 仅超级管理员可用
	 * @author: saiuna
	 * @Date: 2020/11/2  17:15
	 */
	@OperationLog(module = BusinessType.GEO, action = OperationType.DELETE)
	@ApiOperation(value = "解除绑定，删除关联关系，仅超级管理员可用")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "fkIdType", value = "1.企业id 2.部门id 3.成员id 4.设备id 5.C端用户id", dataType = "Integer", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "fkId", value = "组织ID", dataType = "Long", dataTypeClass = Long.class),
			@ApiImplicitParam(name = "geoKeyId", value = "geoKeyId", dataType = "Integer", dataTypeClass = Integer.class)
	})
	@DeleteMapping(value = "/del")
	public JsonResult<Void> del(Long fkId,Integer geoKeyId) {
		Assert.notNull(fkId, DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(geoKeyId, DetailedErrorType.PARAM_IS_NULL);
		geoKeyUserService.del(FkIdType.ENT, fkId, geoKeyId);
		return JsonResponseUtil.succ();
	}
	
	/* 分页查询 */
	@ApiOperation(value = "分页查询")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "geoKeyId", value = "geoKeyId", dataType = "Integer", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "rowCount", value = "每页数量", dataType = "Integer", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "pageNO", value = "页码", dataType = "Integer", dataTypeClass = Integer.class)
	})
	@GetMapping(value = "/queryPage")
	public JsonResult<List<GeoKeyUser>> getByUserIdPage(Integer geoKeyId,
									  @RequestParam(required = false,defaultValue = "20") Integer rowCount,
									  @RequestParam(required = false,defaultValue = "1") Integer pageNO) {
		List<GeoKeyUser> geoKeyUsers = new ArrayList<>();
		/** 总数 */
		Integer count = geoKeyUserService.queryByPageCount(geoKeyId);
		if (count > 0) {
			geoKeyUsers.addAll(geoKeyUserService.queryByPage(geoKeyId, rowCount, pageNO));
			/**查询用户名称*/
			List<Long> entIds = geoKeyUsers.stream().map(GeoKeyUser::getFkId).distinct().collect(Collectors.toList());
			List<Enterprise> enterpriseList = enterpriseService.getEnterpriseList(entIds);
			if(enterpriseList.size()>0){
				Map<Long,Enterprise> entMap=new HashMap<>();
				for(Enterprise enterprise:enterpriseList){
					entMap.put(enterprise.getEntId(), enterprise);
				}
				for(GeoKeyUser geoKeyUser:geoKeyUsers){
					Enterprise enterprise = entMap.get(geoKeyUser.getFkId());
					if(enterprise!=null){
						geoKeyUser.setEntName(enterprise.getEntName());
					}
				}
			}
		}
		return JsonResponseUtil.succ(geoKeyUsers, count);
	}


	@ApiOperation(value = "更新GeoKey用户")
	@ApiImplicitParam(name = "params", value = "GeoKey用户信息", dataType = "GeoKeyUser", dataTypeClass = GeoKeyUser.class)
	@OperationLog(module = BusinessType.GEO, action = OperationType.UPDATE)
	@PostMapping("/update")
	public JsonResult<Void> update(GeoKeyUser params) {
		Assert.notNull(params.getFkId(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(params.getGeoKeyId(), DetailedErrorType.PARAM_IS_NULL);
		params.setFkIdType(FkIdType.ENT);
		geoKeyUserService.update(params);
		return JsonResponseUtil.succ();
	}
	
}