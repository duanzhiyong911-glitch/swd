package com.swd.ljdw.user.service.cocr.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.config.CustomizedConfig;
import com.swd.ljdw.user.convertor.CarConvertor;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.pojo.cocr.CustomizeUser;
import com.swd.ljdw.user.entity.pojo.cocr.CustomizeUserCarBound;
import com.swd.ljdw.user.entity.pojo.cocr.CustomizeUserCarBoundDTO;
import com.swd.ljdw.user.entity.pojo.cocr.CustomizeUserCarBoundVO;
import com.swd.ljdw.user.mapper.cocr.CustomizeUserCarBoundMapper;
import com.swd.ljdw.user.service.CarService;
import com.swd.ljdw.user.service.EnterpriseService;
import com.swd.ljdw.user.service.cocr.CustomizeUserCarBoundService;
import com.swd.ljdw.user.service.cocr.CustomizeUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * CustomizeUserCarBoundServiceImpl : 定制用户设备绑定表 服务接口实现
 * <p>
 * ps：代码生成器默认使用实例类，根据实际需要修改成dto或者其他：CustomizeUserCarBoundDTO customizeUserCarBoundDTO
 *
 * @author : icxx
 * @since 2023-08-22
 * @version 1.0
 */
@Slf4j
@Service
public class CustomizeUserCarBoundServiceImpl extends ServiceImpl<CustomizeUserCarBoundMapper, CustomizeUserCarBound> implements CustomizeUserCarBoundService {
	@Autowired
	private EnterpriseService enterpriseService;
	@Autowired
	private CarService carService;
	@Autowired
	private CustomizedConfig customizedConfig;
	@Autowired
	private CustomizeUserService customizeUserService;
	@Autowired
	private CustomizeUserCarBoundMapper customizeUserCarBoundMapper;

	/**
	* 雪花算法
	*
	* @return the string
	*/
	private  Long snowflakeId(){
		return IdUtil.getSnowflake(0L, 0L).nextId();
	}
	
	@Override
	public List<CustomizeUserCarBoundVO> selectListById(Long carId) {
        return customizeUserCarBoundMapper.selectListById(carId);
	}

	@Override
	public List<CustomizeUserCarBoundVO> selectListByUserId(Long userId) {
		return customizeUserCarBoundMapper.selectListByUserId(userId);
	}

	@Override
	public CustomizeUserCarBoundVO selectByUserIdAndCarId(Long userId, Long carId) {
		return customizeUserCarBoundMapper.selectByUserIdAndCarId(userId, carId);
	}

	@Override
	public CustomizeUserCarBound selectOne(CustomizeUserCarBound customizeUserCarBound) {
		QueryWrapper<CustomizeUserCarBound> queryWrapper = new QueryWrapper<>();
		queryWrapper.setEntity(customizeUserCarBound);
		CustomizeUserCarBound customizeUserCarBoundDo = customizeUserCarBoundMapper.selectOne(queryWrapper);
		if (ObjectUtil.isNotEmpty(customizeUserCarBoundDo)) {
			return customizeUserCarBoundDo;
		}
		return null;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int insert(CustomizeUserCarBound customizeUserCarBound) {
		Date nowDate = DateTimeUtil.getUTCDate();
		customizeUserCarBound.setId(snowflakeId());
		customizeUserCarBound.setUpdateTime(nowDate);
		customizeUserCarBound.setCreateTime(nowDate);
		return customizeUserCarBoundMapper.insert(customizeUserCarBound);
	}



	@Override
	@Transactional(rollbackFor = Exception.class)
	public int update(CustomizeUserCarBound customizeUserCarBound) {
		if (ObjectUtil.isEmpty(customizeUserCarBound)) {
			return -1;
		}
		LambdaUpdateWrapper<CustomizeUserCarBound> updateWrapper = new LambdaUpdateWrapper<>();
		updateWrapper.eq(CustomizeUserCarBound::getId,customizeUserCarBound.getId());
	    customizeUserCarBound.setUpdateTime(DateTimeUtil.getUTCDate());
		return customizeUserCarBoundMapper.update(customizeUserCarBound, updateWrapper);
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public CarDto insertBatch(CustomizeUserCarBoundDTO carBoundDTO) {
		CarDto byImei = null;
		String imei = carBoundDTO.getImei();
		Long entId = customizedConfig.getEntId();
		Enterprise enterprise = enterpriseService.getEnterpriseByEntId(entId);
		List<RemoteCarResDto> remoteCarResDtoList = carService.getCarsWithSub(enterprise.getEntId());
		if (CollUtil.isNotEmpty(remoteCarResDtoList)) {
			for (RemoteCarResDto remoteCarResDto : remoteCarResDtoList) {
				if (remoteCarResDto.getImei().equals(imei)) {
					byImei = CarConvertor.INSTANCE.remoteDtoToDto(remoteCarResDto);
				}
			}
		}
		if (byImei == null) {
			throw new BaseException(ErrorTranslateCode.IMEI_NO_EXIST);
		}

		List<String> emailList = carBoundDTO.getEmailList().stream().distinct().collect(Collectors.toList());
		List<CustomizeUser> customizeUserList = customizeUserService.getByEmailList(emailList);

		// IMEI不能绑定超过3个用户
		List<CustomizeUserCarBoundVO> userCarBoundVOList = customizeUserCarBoundMapper.selectListById(byImei.getCarId());
		if (CollUtil.isNotEmpty(userCarBoundVOList) && (userCarBoundVOList.size() + emailList.size()) > 3){
			throw new BaseException(ErrorTranslateCode.DEVICE_ALREADY_BOUND);
		}
		// 存在用户邮箱相同
		for (CustomizeUserCarBoundVO c : userCarBoundVOList){
			for (String email : emailList){
				if (c.getEmail().equals(email)){
					throw new BaseException(ErrorTranslateCode.EMAIL_ALREADY_BOUND);
				}
			}
		}

		// 批量保存绑定关系
		userCarBoundBatchSave(customizeUserList, byImei.getCarId());
		CarDto byCarId = carService.getByCarId(byImei.getCarId());
		byCarId.setPassword("");
		return byCarId;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public JsonResult<List<String>> insertBatchPc(CustomizeUserCarBoundDTO carBoundDTO) {
		CarDto byImei = null;
		String imei = carBoundDTO.getImei();
		Long entId = customizedConfig.getEntId();
		Enterprise enterprise = enterpriseService.getEnterpriseByEntId(entId);
		List<RemoteCarResDto> remoteCarResDtoList = carService.getCarsWithSub(enterprise.getEntId());
		if (CollUtil.isNotEmpty(remoteCarResDtoList)) {
			for (RemoteCarResDto remoteCarResDto : remoteCarResDtoList) {
				if (remoteCarResDto.getImei().equals(imei)) {
					byImei = CarConvertor.INSTANCE.remoteDtoToDto(remoteCarResDto);
				}
			}
		}
		if (byImei == null) {
			throw new BaseException(ErrorTranslateCode.IMEI_NO_EXIST);
		}

		List<String> emailList = carBoundDTO.getEmailList().stream().distinct().collect(Collectors.toList());
		List<CustomizeUser> customizeUserList = customizeUserService.getByEmailList(emailList);

		// 如果传入的邮箱中存在未注册用户，则返回失败（把未注册邮箱列表返回给前端）
		List<String> registeredEmails = customizeUserList.stream()
				.map(CustomizeUser::getEmail)
				.collect(Collectors.toList());
		List<String> unRegisteredEmails = emailList.stream()
				.filter(email -> !registeredEmails.contains(email))
				.collect(Collectors.toList());
		if (CollUtil.isNotEmpty(unRegisteredEmails)) {
			return JsonResponseUtil.fail(ErrorTranslateCode.EMAIL_NOT_REGISTERED, unRegisteredEmails);
		}

		// 清空改设备所有历史绑定关系
		customizeUserCarBoundMapper.updateByCarId(byImei.getCarId());
		// 批量保存绑定关系
		userCarBoundBatchSave(customizeUserList, byImei.getCarId());
		return JsonResponseUtil.succ(registeredEmails);
	}

	@Transactional(rollbackFor = Exception.class)
	public void userCarBoundBatchSave(List<CustomizeUser> customizeUserList, Long carId) {
		List<CustomizeUserCarBound> userCarBoundList = new ArrayList<>();
		Date utcDate = DateTimeUtil.getUTCDate();
		for (CustomizeUser customizeUser : customizeUserList) {
			CustomizeUserCarBound userCarBound = new CustomizeUserCarBound();
			userCarBound.setId(IdUtil.getSnowflakeNextId());
			userCarBound.setCarId(carId);
			userCarBound.setUserId(customizeUser.getUserId());
			userCarBound.setIsBound(YesOrNoConstant.YES);
			userCarBound.setNickName(customizeUser.getName());
			userCarBound.setCreateTime(utcDate);
			userCarBound.setUpdateTime(utcDate);
			userCarBoundList.add(userCarBound);
		}
		saveBatch(userCarBoundList);
	}

	@Override
	public int deleteBatchIds(List<String> list, Long carId) {
		if (list == null || list.isEmpty() || carId == null) {
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		return customizeUserCarBoundMapper.deleteBatchIdList(list, carId);
	}
}
