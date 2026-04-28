package com.swd.ljdw.user.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.convertor.StructureConvertor;
import com.swd.ljdw.user.entity.dto.res.GetChildStrucResDto;
import com.swd.ljdw.user.entity.dto.res.enterprise.EnterpriseTreeResDto;
import com.swd.ljdw.user.entity.pojo.CarGroupStat;
import com.swd.ljdw.user.entity.pojo.CarStat;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.vo.UserVo;
import com.swd.ljdw.user.service.CarService;
import com.swd.ljdw.user.service.EnterpriseService;
import com.swd.ljdw.user.service.RedisService;
import com.swd.ljdw.user.service.StructureService;
import com.swd.ljdw.user.service.tree.TreeRestructionService;
import com.swd.ljdw.user.util.RedisUtil;
import com.swd.ljdw.user.util.StringUtil;
//import com.zzc.treecache.pojo.inner.Group;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service("structureService")
public class StructureServiceImpl implements StructureService {
	@Autowired
	private TreeRestructionService treeService;
	@Autowired
	private CarService carService;
	@Autowired
	private RedisService redisService;
	@Autowired
	private EnterpriseService enterpriseService;

	/** 最大统计数量 */
	private static final Integer MAX_STA_COUNT = 5000;

//	@Override
//	public UserVo getCarStatusCount(User user, Boolean includeSubFlag, Long targetUserId) {
//		UserVo userVo = new UserVo();
//		BeanUtils.copyProperties(user, userVo);
//		Long userId = user.getUserId();
//		//增加默认包含下级
//		includeSubFlag = Optional.ofNullable(includeSubFlag).orElse(true);
//		String subFlagStrVal = includeSubFlag ? RedisConstant.CAR_STAT_SUB_FLAG_YES : RedisConstant.CAR_STAT_SUB_FLAG_NO;
//
//		//有缓存则直接用缓存
//		String carStatCache = redisService.get(RedisUtil.getCarStatKey(userId), subFlagStrVal);
//		if (StringUtil.isNotBlank(carStatCache)) {
//			BeanUtils.copyProperties(JSONObject.parseObject(carStatCache, CarStat.class), userVo);
//			return userVo;
//		}
//
//		int allCount = 0;
//		int underCount = 0;
//		int notActiveCount = 0;
//		int onlineCount = 0;
//		int offlineCount = 0;
//		int expireCount = 0;
//
//		boolean carAccountFlag = Objects.equals(user.getUserType(), UserConstant.ACCOUNT_CAR);
//
//		//非单车用户，包含子用户  //先优化这里吧,代码我也是服了   //+1  //别骂啦我优化了
//		if (!carAccountFlag && includeSubFlag) {
//			Group group = treeService.getGroupInfo(userId);
//			if (group != null) {
//				allCount = group.totalNode;
//				underCount = group.nodes.length;
//				onlineCount = carService.getOnlineStatusCar(targetUserId, true, 1, user);
//				notActiveCount = carService.getOnlineStatusCar(targetUserId, true, 3, user);
//				offlineCount = allCount - notActiveCount - onlineCount;
//			}
//			//过期数量
//			expireCount = carService.queryExpireCarCount(user.getParentId(), userId, true, 1);
//		}
//
//		//非单车用户，不含子用户
//		if (!carAccountFlag && !includeSubFlag) {
//			Map<Integer, CarGroupStat> carGroupStat = Optional.ofNullable(treeService.statGroup(user.getUserId())).orElse(new HashMap<>());
//			for (Map.Entry<Integer, CarGroupStat> groupStat : carGroupStat.entrySet()) {
//				CarGroupStat cgs = groupStat.getValue();
//				onlineCount = onlineCount + cgs.getOnlineCount();
//				offlineCount = offlineCount + cgs.getOfflineCount();
//				notActiveCount = notActiveCount + cgs.getNotActiveCount();
//			}
//			allCount = onlineCount + offlineCount + notActiveCount;
//			expireCount = carService.queryExpireCount(userId, 1);
//		}
//
//		CarStat carStat = new CarStat();
//		carStat.setAllCount(allCount);
//		carStat.setUnderCount(underCount);
//		carStat.setOnlineCount(onlineCount);
//		carStat.setOfflineCount(offlineCount);
//		carStat.setNotActiveCount(notActiveCount);
//		carStat.setExpireCount(expireCount);
//		//数量较大的用缓存存储并定时刷新
//		if (allCount > MAX_STA_COUNT) {
//			redisService.set(RedisUtil.getCarStatKey(userId), subFlagStrVal, JSONObject.toJSONString(carStat));
//		}
//		BeanUtils.copyProperties(carStat, userVo);
//		return userVo;
//	}

	@Override
	public List<GetChildStrucResDto> getChildStruc(Long targetEntId, Integer expirTimeType, Integer expirType){
		TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
		boolean isSelf = targetEntId == null;
		targetEntId = isSelf ? tokenUser.getEntId() : targetEntId;
		if (Objects.isNull(targetEntId)) {
			throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
		}
		List<EnterpriseTreeResDto> enterpriseTree = enterpriseService.getEnterpriseTree(tokenUser, targetEntId, isSelf, expirTimeType, expirType);
		return StructureConvertor.INSTANCE.enterpriseTreeResDtoListToGetChildStrucResDtoList(enterpriseTree);
	}

	
}

