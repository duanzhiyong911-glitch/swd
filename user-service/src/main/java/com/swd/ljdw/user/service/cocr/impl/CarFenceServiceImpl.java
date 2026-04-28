package com.swd.ljdw.user.service.cocr.impl;


import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.api.feign.alarm.RemoteCarFenceService;
import com.swd.ljdw.api.pojo.alarm.CarFenceInsertDto;
import com.swd.ljdw.api.pojo.alarm.CarFenceRemoteDto;
import com.swd.ljdw.api.pojo.alarm.CarFenceRemoteVo;
import com.swd.ljdw.api.pojo.device.RemoteCarRemindMsgResDto;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.service.cocr.CarFenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 多车电子围栏service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
@Service
public class CarFenceServiceImpl implements CarFenceService {

	@Autowired
	private RemoteCarFenceService remoteCarFenceService;

	/**
	 * 根据id和地图类型获取围栏信息
	 * @param carFenceId 围栏id
	 * @param mapType 地图类型
	 * @return 围栏信息
	 */
    public CarFenceRemoteDto getByIdAndMapType(Long carFenceId, Integer mapType) {
		JsonResult<CarFenceRemoteDto> jsonResult = remoteCarFenceService.getByIdAndMapType(carFenceId, mapType);
		return Optional.ofNullable(jsonResult)
				.map(JsonResult::getData)
				.orElse(null);
	}

	public PageVO<CarFenceRemoteDto> getCarFenceList(CarFenceRemoteVo fenceVo) {
		JsonResult<IPage<CarFenceRemoteDto>> jsonResult = remoteCarFenceService.getCarFenceList(fenceVo);
		Optional<IPage<CarFenceRemoteDto>> carFenceRemotePage = Optional.ofNullable(jsonResult)
				.map(JsonResult::getData);
		PageVO<CarFenceRemoteDto> result = new PageVO<>();
		if(carFenceRemotePage.isPresent()){
			IPage<CarFenceRemoteDto> carFenceRemotePageObj = carFenceRemotePage.get();
			result.setTotal(carFenceRemotePageObj.getTotal());
			result.setData(carFenceRemotePageObj.getRecords());
		}
		return result;
	}

	public Long insert(CarFenceRemoteDto carFence, Integer mapType, String lang) {
		CarFenceInsertDto insertDto = new CarFenceInsertDto();
		BeanUtil.copyProperties(carFence,insertDto);
		insertDto.setMapType(mapType);
		insertDto.setLang(lang);
		JsonResult<Long> insert = remoteCarFenceService.insert(insertDto);
		return  Optional.ofNullable(insert)
				.map(JsonResult::getData).orElse(0L);
	}

}