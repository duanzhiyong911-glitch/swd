package com.swd.ljdw.alarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.alarm.entity.dto.req.CarFenceDto;
import com.swd.ljdw.alarm.entity.dto.req.CarFenceEditDto;
import com.swd.ljdw.alarm.entity.dto.res.CarFenceEditVo;
import com.swd.ljdw.alarm.entity.dto.res.CarFenceVo;
import com.swd.ljdw.alarm.entity.po.CarFence;
import com.swd.ljdw.alarm.entity.po.CarFenceBound;
import com.swd.ljdw.commons.pojo.TokenUser;

import java.util.List;
import java.util.Map;

/**
 * 多车电子围栏service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface CarFenceService {


	List<CarFence> getByUserIdAndUserType(Long userId, Integer userType);

	List<CarFence> getSimpleInfoByUserIdAndUserType(Long userId, Integer userType);

	IPage<CarFence> queryByUserIdPageBoundFirst(CarFenceDto fenceVo);

    IPage<CarFenceVo> getCarFenceList(CarFenceDto fenceVo);

	IPage<CarFence> queryByDeptIdPage(CarFenceDto fenceVo);

	/**
	 * 批量查询
	 * @param carFenceIds
	 * @return
	 */
	List<CarFence> getByIds(List<Long> carFenceIds);

    CarFence getByIdAndMapType(Long carFenceId, Integer mapType);

	Long insert(TokenUser user, CarFence carFence, Integer mapType, String lang);

	Long insertAndSyn(CarFence carFence);

	/**
	 * 更新记录
	 *
	 * @param user
	 * @param carFence 围栏实体
	 * @param mapType  地图类型
	 * @param lang     地区
	 */
	void update(TokenUser user, CarFence carFence, Integer mapType, String lang);

	CarFence getById(Long carFenceId);

	void updateAndSyn(CarFence carFence);

	/**
	 * 删除并同步
	 *
	 * @param carFenceId
	 */
	void delAndSyn(Long carFenceId);

	void del(Long carFenceId);

	void batchTransfer(CarFence carFence);

	Integer getCarFenceListCountFeign(CarFenceDto fenceVo);

	Integer queryByUserIdPageCount(CarFenceDto fenceVo);

	void batchTransfer(Long targetObjectId, Integer objectType, String carfenceIds);

	CarFenceEditVo add(CarFenceEditDto carFenceEditDto, TokenUser userToken);

    List<CarFence> getByObjectIdAndObjectType(Long objectId, Integer objectType);

	/**
	 * 根据围栏id查询绑定的设备
	 * @param fenceIds 围栏id列表
	 * @return 围栏id-设备列表 映射
	 */
	List<CarFenceBound> getFenceBoundCarsByFenceIds (List<Long> fenceIds);
}