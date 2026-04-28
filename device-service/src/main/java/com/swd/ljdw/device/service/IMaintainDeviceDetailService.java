package com.swd.ljdw.device.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.device.entity.dto.MaintainDeviceDetail;
import com.swd.ljdw.device.entity.dto.MaintainDeviceDetailDTO;
import com.swd.ljdw.device.entity.dto.MaintainDeviceDetailReqDTO;

import java.util.List;

/**
 * IMaintainDeviceDetailService : 运维-设备详情 服务接口
 *
 * @author : icxx
 * @since 2023-10-13
 * @version 1.0
 */
public interface IMaintainDeviceDetailService extends IService<MaintainDeviceDetail> {


	/**
	 * 分页查询，这里传输的实体时po，根据需要自行修改
	 *
	 * @param dto 实例类
	 * @return page
	 */
	PageVO<MaintainDeviceDetailDTO> selectPage(MaintainDeviceDetailReqDTO dto);

	/**
	 * 导出列表查询
	 * @param dto
	 * @return
	 */
	List<MaintainDeviceDetailDTO> selectList(MaintainDeviceDetailReqDTO dto);

	/**
	 * 联表查询待更新手机号、绑定时间
	 * @param updateTime
	 * @return
	 */
	List<MaintainDeviceDetailDTO> listPhoneAndBoundTimeToUpdate(String updateTime);

	/**
	 * 联表查询待更新服务激活时间
	 * @param updateTime
	 * @return
	 */
	List<MaintainDeviceDetailDTO> listServiceTimeToUpdate(String updateTime);

	/**
	 * 联表查询待更新取消订单时间
	 * @param updateTime
	 * @return
	 */
	List<MaintainDeviceDetailDTO> listCancelStatusToUpdate(String updateTime);

	/**
	 * 查询数据库所有carId和userId
	 * @return
	 */
	List<MaintainDeviceDetailDTO> listCarIdAndUserId(List<Long> carIds);

	/**
	 * 查询手机号、绑定时间
	 * @param updateTime
	 * @return
	 */
	List<MaintainDeviceDetailDTO> listPhoneAndBoundTime(String updateTime);

	/**
	 * 查询服务激活时间
	 * @param updateTime
	 * @return
	 */
	List<MaintainDeviceDetailDTO> listServiceTime(String updateTime);


	/**
	 * 查询取消订单时间
	 * @param updateTime
	 * @return
	 */
	List<MaintainDeviceDetailDTO> listCancelStatus(String updateTime);

    /**
	 * 处理设备详情新增\修改Core库相关字段
	 *
	 * @param list
	 */
	void handleAndSave(List<MaintainDeviceDetailDTO> list);

	/**
	 * 处理设备详情修改Client库相关字段
	 */
	void handleAndUpdate(String time);

	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return MaintainDeviceDetail 对象
	 */
	MaintainDeviceDetail selectById(String id);

	/**
	 * 根据条件查询
	 *
	 * @param maintainDeviceDetail 对象
	 * @return MaintainDeviceDetail
	 */
	MaintainDeviceDetail selectOne(MaintainDeviceDetail maintainDeviceDetail);

	/**
	 * 批量删除
	 *
	 * @param ids 主键id列表
	 * @return int
	 */
	int deleteBatchIds(List<String> ids);

	/**
	 * 插入记录
	 *
	 * @param maintainDeviceDetail 对象
	 * @return int
	 */
	int insert(MaintainDeviceDetail maintainDeviceDetail);

	/**
	 * 修改记录
	 *
	 * @param maintainDeviceDetail 对象
	 * @return int
	 */
	int update(MaintainDeviceDetail maintainDeviceDetail);

	/**
	 * 批量插入
	 *
	 * @param maintainDeviceDetailList 对象列表
	 *
	 */
	void insertBatch(List<MaintainDeviceDetail> maintainDeviceDetailList);

	/**
	 * 批量更新
	 *
	 * @param maintainDeviceDetailList 对象列表
	 *
	 */
	void updateBatch(List<MaintainDeviceDetail> maintainDeviceDetailList);

	/**
	 * 根据carId更新Core库相关字段
	 * @param maintainDeviceDetailList
	 */
	void updateBatchCoreByCarId(List<MaintainDeviceDetail> maintainDeviceDetailList);

	/**
	 * 根据carId更新Client库相关字段
	 * @param maintainDeviceDetailList
	 */
	int updateBatchClientByCarId(List<MaintainDeviceDetail> maintainDeviceDetailList);
}
