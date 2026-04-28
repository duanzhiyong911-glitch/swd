package com.swd.ljdw.user.service.cocr;
  

import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.api.pojo.alarm.CarFenceRemoteDto;
import com.swd.ljdw.api.pojo.alarm.CarFenceRemoteVo;

/**
 * 多车电子围栏service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface CarFenceService {  

	/**
	 * 根据id和地图类型获取围栏信息
	 * @param carFenceId 围栏id
	 * @param mapType 地图类型
	 * @return 围栏信息
	 */
    CarFenceRemoteDto getByIdAndMapType(Long carFenceId, Integer mapType);

    PageVO<CarFenceRemoteDto> getCarFenceList(CarFenceRemoteVo fenceVo);

	Long insert(CarFenceRemoteDto carFence, Integer mapType, String lang);

}