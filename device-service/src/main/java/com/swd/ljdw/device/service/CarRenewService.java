package com.swd.ljdw.device.service;
  
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.device.entity.dto.CarRenewOriginDto;
import com.swd.ljdw.device.entity.dto.res.RenewReadOverViewResDto;
import com.swd.ljdw.device.entity.po.CarRenew;
import com.swd.ljdw.device.entity.dto.CarRenewReqDto;
import com.swd.ljdw.device.entity.pojo.business.CarRenewDto;
import com.swd.ljdw.device.entity.pojo.query.CarRenewReq;

import java.util.List;
import java.util.Map;

/**
 * 设备续费记录
 * @author: saiuna
 * @Date: 2020/11/12  15:37
 */
public interface CarRenewService {

	/**
	 * 单个续费记录添加
	 * @param carRenew
	 */
	void insert(CarRenew carRenew);

	Integer insertBatch(List<CarRenewOriginDto> carRenews);

	List<CarRenew> getRenewMsgByUuid(CarRenewReq params);

	Integer getRenewMsgCount(CarRenewReq params);

    Integer getRenewListCount(CarRenewReqDto params);

	/**
	 * 获取车辆续费列表
	 * @param params 请求参数
	 * @return List<CarRenew>
	 */
	List<CarRenew> getRenewList(CarRenewReqDto params);

	Integer getRenewUnReadCount(CarRenewReq params);

	Integer getRenewCount(CarRenewReq params);

	void updateRenewRead(TokenUser user);

	/**
	 * 获取续费记录概览信息
	 * @author: saiuna
	 * @Date: 2020/11/18  14:15
	 */
	RenewReadOverViewResDto getRenewReadOverView(TokenUser user);

	void syncSave(List<CarRenew> carRenews);

	void handleBatch(List<CarRenewOriginDto> renews);

	/***
	 * 统一处理续费相关逻辑
	 * @param carRenewDto
	 */
	void handleBatch(CarRenewDto carRenewDto);

	void asyncSaveBatch(CarRenewDto carRenewDto);
}