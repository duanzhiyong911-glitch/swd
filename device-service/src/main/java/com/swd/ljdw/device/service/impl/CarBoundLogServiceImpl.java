package com.swd.ljdw.device.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.po.ToClientUser;
import com.swd.ljdw.device.entity.pojo.userCarBound.CarBoundLog;
import com.swd.ljdw.device.entity.pojo.userCarBound.CarBoundLogDTO;
import com.swd.ljdw.device.entity.pojo.userCarBound.CarBoundLogInsertDTO;
import com.swd.ljdw.device.entity.pojo.userCarBound.CarBoundLogReqDTO;
import com.swd.ljdw.device.mapper.core.CarBoundLogMapper;
import com.swd.ljdw.device.service.AuthService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.ICarBoundLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * CarBoundLogServiceImpl : 设备绑定日志 服务接口实现
 * <p>
 * ps：代码生成器默认使用实例类，根据实际需要修改成dto或者其他：CarBoundLogDTO carBoundLogDTO
 *
 * @author : icxx
 * @since 2023-09-14
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CarBoundLogServiceImpl extends ServiceImpl<CarBoundLogMapper, CarBoundLog> implements ICarBoundLogService {
	/**
	 * mapper接口
	 */
	private final CarBoundLogMapper carBoundLogMapper;
	@Autowired
	private CarService carService;
	@Autowired
	private AuthService authService;

	/**
	* 雪花算法
	*
	* @return the string
	*/
	private  Long snowflakeId(){
		return IdUtil.getSnowflake(0L, 0L).nextId();
	}



	@Override
	public PageVO<CarBoundLogDTO> selectPage(TokenUser tokenUser, CarBoundLogReqDTO dto) {
		CarDto carDto = carService.getByImei(dto.getImei());
		authService.checkDeviceAuth(tokenUser, carDto.getCarId());
		// 获取总数
		Long total = carBoundLogMapper.selectPageCount(dto);
		if (total == 0) {
			return new PageVO<>(Collections.emptyList(), total);
		}
		List<CarBoundLogDTO> list = carBoundLogMapper.selectPage(dto);
		// 封装对象
		PageVO<CarBoundLogDTO> pageVO = new PageVO<>();
		pageVO.setData(list);
		pageVO.setTotal(total);
		return pageVO;
	}
	
	@Override
	public CarBoundLog selectById(String id) {
		CarBoundLog carBoundLog = carBoundLogMapper.selectById(id);
		if (ObjectUtil.isNotEmpty(carBoundLog)) {
			return carBoundLog;
		}
		return null;
	}
	
	@Override
	public CarBoundLog selectOne(CarBoundLog carBoundLog) {
		QueryWrapper<CarBoundLog> queryWrapper = new QueryWrapper<>();
		queryWrapper.setEntity(carBoundLog);
		CarBoundLog carBoundLogDo = carBoundLogMapper.selectOne(queryWrapper);
		if (ObjectUtil.isNotEmpty(carBoundLogDo)) {
			return carBoundLogDo;
		}
		return null;
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int deleteBatchByImei(String imei) {
		if (CharSequenceUtil.isBlank(imei)){
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		LambdaQueryWrapper<CarBoundLog> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.in(CarBoundLog::getImei, imei);
		return carBoundLogMapper.delete(queryWrapper);
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int insert(CarBoundLogInsertDTO insertDTO, ToClientUser userToken) {
		if (CharSequenceUtil.isBlank(insertDTO.getImei())
				|| CharSequenceUtil.isBlank(insertDTO.getMachineName())
				|| CharSequenceUtil.isBlank(insertDTO.getMachineType())
				|| ObjectUtil.isEmpty(insertDTO.getOperateType())){
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		// 进行绑定/解绑的操作者时C端用户时，显示手机号；操作者为后台管理者，显示对应的账号；
		if (UserConstant.ACCOUNT_CLIENT_USER.equals(userToken.getUserType())){
			insertDTO.setOperateUserName(userToken.getLinkPhone());
		}else {
			// 拼接名称：用户名称(登录账号)
			String operateUserName = userToken.getName() + "(" + userToken.getUserName() +")";
			insertDTO.setOperateUserName(operateUserName);
		}
		insertDTO.setOperateUserId(userToken.getUserId());
		// 转换类型
		CarBoundLog carBoundLog = convert2Po(insertDTO);
		if (null == carBoundLog){
			throw new BaseException(SourceErrorType.SERVICE);
		}
		// 生成数据
		Date nowDate = DateTimeUtil.getUTCDate();
		carBoundLog.setId(snowflakeId());
		carBoundLog.setUpdateTime(nowDate);
		carBoundLog.setCreateTime(nowDate);
		return carBoundLogMapper.insert(carBoundLog);
	}



	@Override
	@Transactional(rollbackFor = Exception.class)
	public int update(CarBoundLog carBoundLog) {
		if (ObjectUtil.isEmpty(carBoundLog)) {
			return -1;
		}
		LambdaUpdateWrapper<CarBoundLog> updateWrapper = new LambdaUpdateWrapper<>();
		updateWrapper.eq(CarBoundLog::getId,carBoundLog.getId());
	    carBoundLog.setUpdateTime(DateTimeUtil.getUTCDate());
		return carBoundLogMapper.update(carBoundLog, updateWrapper);
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void insertBatch(List<CarBoundLog> carBoundLogList) {
		if (CollUtil.isNotEmpty(carBoundLogList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (CarBoundLog carBoundLog : carBoundLogList) {
				carBoundLog.setId(snowflakeId());
				carBoundLog.setCreateTime(nowDate);
				carBoundLog.setUpdateTime(nowDate);
			}
			saveBatch(carBoundLogList);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateBatch(List<CarBoundLog> carBoundLogList) {
		if (CollUtil.isNotEmpty(carBoundLogList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (CarBoundLog carBoundLog : carBoundLogList) {
				carBoundLog.setUpdateTime(nowDate);
			}
			updateBatchById(carBoundLogList);
		}
	}

	/**
	 * 将DTO转换成PO
	 *
	 * @param insertDTO DTO实体
	 * @return DTO
	 */
	private CarBoundLog convert2Po(CarBoundLogInsertDTO insertDTO){
		if(ObjectUtil.isEmpty(insertDTO)){
			return null;
		}
		//拷贝属性
		CarBoundLog po = BeanUtil.copyProperties(insertDTO,CarBoundLog.class);
		//todo 展示字段需要自行转换
		return po;
	}

	/**
	 * 将DTO列表转换成PO列表
	 *
	 * @param carBoundLogDTOList DTO实体列表
	 * @return List
	 */
	private List<CarBoundLog> convert2PoList(List<CarBoundLogInsertDTO> carBoundLogDTOList){
		if(CollUtil.isEmpty(carBoundLogDTOList)){
			return Collections.emptyList();
		}
		List<CarBoundLog> results = new ArrayList<>();
		carBoundLogDTOList.forEach(e-> {
			CarBoundLog po = convert2Po(e);
			if(ObjectUtil.isNotNull(po)){
				results.add(po);
			}
		});

		return results;
	}
}
