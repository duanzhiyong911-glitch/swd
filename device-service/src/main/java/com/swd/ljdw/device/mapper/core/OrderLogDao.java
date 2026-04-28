package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.device.entity.dto.OrderLogReq;
import com.swd.ljdw.device.entity.dto.OrderLogDto;
import com.swd.ljdw.device.entity.dto.req.OilCutLogRequestDto;
import com.swd.ljdw.device.entity.po.OrderLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 指令日志dao
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
@Mapper
public interface OrderLogDao {
	
	/**
	 * 添加
	 * @param orderLogDto
	 */
	void insert(@Param("orderLog") OrderLog orderLog);
	
	/**
	 * 更新
	 * @param params
	 */
	void update(Map<String,Object> params);

	/**
	 * 更新为离线指令
	 * @param params
	 */
	void updateToOffline(Map<String,Object> params);

	/**
	 * 更新状态
	 * @param params
	 */
	void updateState(Map<String,Object> params);

	/**
	 * 根据流水号查询
	 * @param serNO
	 * @return
	 */
	OrderLogDto getBySerNO(String serNO);

	/**
	 * 根据流水号批量查询
	 * @param params
	 * @return
	 */
	List<OrderLogDto> getBySerNOBatch(Map<String,Object> params);

	/**
	 * 查询分页总数
	 * @param carId
	 * @return
	 */
	Integer queryByCarIdPageCount(Long carId);

	/**
	 * 查询分页数据
	 * @param params
	 * @return
	 */
	List<OrderLogDto> queryByCarIdPage(Map<String,Object> params);

	/**
	 * 根据用户查询总数
	 * @param params
	 * @return
	 */
	Integer queryByUserPageCount(Map<String,Object> params);

	/**
	 * 根据用户查询分页
	 * @param params
	 * @return
	 */
	List<OrderLogDto> queryByUserPage(Map<String,Object> params);

	/**
	 * 模糊查询总数
	 * @param params
	 * @return
	 */
	Integer queryPageCount(Map<String,Object> params);

	/**
	 *根据类型获取用户最新一条
	 * @param params
	 * @return
	 */
	OrderLogDto getTop1ByType(Map<String,Object> params);

	/**
	 * 根据车辆id和指令名称查询最新一条
	 * @param params
	 * @return
	 */
	OrderLog getLastLog(Map<String, Object> params);

	/**
	 * 根据车辆id和指令名称查询最新一条
	 * @param params
	 * @return
	 */
	OrderLogDto findClientVoiceLastLog(Map<String, Object> params);

	/**
	 * 新获取指令记录 数量
	 * @author: saiuna
	 * @Date: 2020/10/16  9:13
	 */
    Integer getListCount(@Param("params") OrderLogReq params, @Param("fkIdType") Integer fkIdType, @Param("fkId") Long fkId);

	/**
	 * 新获取指令记录
	 *
	 * @param params
	 * @param fkIdType
	 * @param fkId
	 * @return List<OrderLogDto>
	 * @author: saiuna
	 * @Date: 2020/10/16  9:13
	 */
	List<OrderLogDto> getList(@Param("params") OrderLogReq params, @Param("fkIdType") Integer fkIdType, @Param("fkId") Long fkId);

	/**
	 * 新获取指令记录
	 *
	 * @param params
	 * @param fkIdType
	 * @param fkId
	 * @return List<OrderLogDto>
	 * @author: saiuna
	 * @Date: 2020/10/16  9:13
	 */
	Integer countList(@Param("params") OrderLogReq params, @Param("fkIdType") Integer fkIdType, @Param("fkId") Long fkId);

	void updateDeleteFlag(@Param("serNO") String serNO);

	/**
	 * 插入到tOrderBehaviorLog表
	 * @param orderLogDto
	 */
	void insertIntoBehavior(OrderLogDto orderLog);

	/**
	 * 根据流水号查询tOrderBehaviorLog表
	 * @param serNO
	 * @return
	 */
	OrderLogDto getBySerNOFromBehavior(String serNO);

	/**
	 * 更新tOrderBehaviorLog表
	 * @param params
	 */
	void updateBehavior(Map<String, Object> params);

	/**
	 * 获取最新一条录音指令
	 * @param carId 设备id
	 * @param state 指令状态
	 * @return OrderLogDto
	 */
	OrderLog getVoiceLastLog(@Param("carId") Long carId, @Param("state") Integer state);

	/**
	 * 更新附件批次id
	 * @param params 入参
	 */
	void updateAttachmentBatchId(Map<String, Object> params);

	Integer clearCopy(@Param("startTime") LocalDateTime startTime,@Param("batchSize") Integer batchSize);

	LocalDateTime getMinSendTimeByLimit(@Param("startTime") LocalDateTime startTime,@Param("batchSize") Integer batchSize);

	void backup(@Param("startTime")LocalDateTime startTime,@Param("endTime") LocalDateTime endTime);

	void delete(@Param("startTime")LocalDateTime startTime,@Param("endTime") LocalDateTime endTime);

    IPage<OrderLogDto> queryPage(@Param("page") Page<OrderLogDto> page, @Param("queryStr") String queryStr, @Param("fkIdType") Integer fkIdType, @Param("fkId") Long fkId);

    OrderLog getOilCutLastLog(@Param("orderType") Integer orderType,@Param("carId") Long carId, @Param("state") Integer state);

	Page<OrderLog> getOilCutLogPage(@Param("page") Page<OrderLog> page, @Param("param") OilCutLogRequestDto oilCutLogRequestDto);
}