package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.pojo.device.RemoteAttachmentReqDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.OrderLogReq;
import com.swd.ljdw.device.entity.dto.OrderLogDto;
import com.swd.ljdw.device.entity.dto.req.OilCutLogRequestDto;
import com.swd.ljdw.device.entity.po.OrderLog;
import com.swd.ljdw.device.entity.pojo.business.VoiceControlDto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 指令日志service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface OrderLogService {  
	/**
	 * 添加
	 * @param orderLogDto
	 */
	void insert(OrderLogDto orderLogDto);

	/**
	 * 添加到tOrderBehaviorLog
	 * @param orderLogDto
	 */
	void insertIntoBehavior(OrderLogDto orderLogDto);

	/**
	 * 更新终端回复
	 * @param serNO
	 * @param response
	 */
	void update(String serNO,Integer state,String response);

	/**
	 * 更新tOrderBehaviorLog表终端回复
	 * @param serNO
	 * @param state
	 * @param response
	 */
	void updateBehavior(String serNO,Integer state,String response);

	/**
	 * 更新状态
	 * @param serNO
	 * @param state
	 */
	void updateState(String serNO,Integer state);

	/**
	 * 根据流水号查询
	 * @param serNO
	 * @return
	 */
	OrderLogDto getBySerNO(String serNO);

	/**
	 * 根据流水号查询tOrderBehaviorLog表
	 * @param serNO
	 * @return
	 */
	OrderLogDto getBySerNOFromBehavior(String serNO);

	/**
	 * 查询记录总数
	 * @param carId
	 * @return
	 */
	Integer queryByCarIdPageCount(Long carId);

	/**
	 * 查询分页数据
	 * @param userId
	 * @param rowCount
	 * @param pageNO
	 * @return
	 */
	List<OrderLogDto> queryByCarIdPage(Long carId,Integer rowCount,Integer pageNO);

	/**
	 * 根据用户查询总数
	 * @param fkIdType
	 * @param fkId
	 * @return
	 */
	Integer queryByUserPageCount(Integer fkIdType,Long fkId,List<Integer> orderTypes);

	/**
	 * 根据用户分页查询
	 * @param userType
	 * @param userId
	 * @param rowCount
	 * @param pageNO
	 * @return
	 */
	List<OrderLogDto> queryByUserPage(Integer userType,Long userId,List<Integer> orderTypes,Integer rowCount,Integer pageNO);

	/**
	 * 模糊查询总数
	 * @param userType
	 * @param userId
	 * @param name
	 * @return
	 */
	Integer queryPageCount(Integer userType,Long userId,String name);

	/**
	 * 根据流水号批量查询
	 * @param serNOs
	 * @return
	 */
	List<OrderLogDto> getBySerNOBatch(List<String> serNOs);


	/**
	 * 根据类型获取用户最新一条
	 * @param fkIdType
	 * @param fkId
	 * @param state
	 * @param orderTypes
	 * @return
	 */
	OrderLogDto getTop1ByType(Integer fkIdType,Long fkId,List<Integer> orderTypes);

	/**
	 * 根据车辆id和指令名称查询最新一条
	 * @param carId
	 * @param orderName
	 * @return
	 */
	OrderLogDto getLastLog(Long carId, List<String> orderValueList);

	/**
	 * 获取指令 数量
	 * @author: saiuna
	 * @Date: 2020/10/16  9:09
	 */
	Integer getListCount(TokenUser userToken, OrderLogReq params);

	/**
	 * 获取指令记录
	 * @see OrderLogReq
	 * @author: saiuna
	 * @Date: 2020/10/16  9:08
	 */
	List<OrderLogDto> getList(TokenUser userToken, OrderLogReq params);

	/**
	 * 获取指令记录
	 * @see OrderLogReq
	 * @author: saiuna
	 * @Date: 2020/10/16  9:08
	 */
	Integer countList(TokenUser userToken, OrderLogReq params);

	void insertOnlineByRemote(VoiceControlDto remoteControl);

	void updateDeleteFlag(String serNo);

	/**
	 * 获取最新一条录音指令
	 * @param carId 设备id
	 * @param state 指令状态
	 * @return OrderLogDto
	 */
	OrderLogDto getVoiceLastLog(Long carId, Integer state);

	/**
	 * 更新为离线指令
	 * @param serNO
	 */
	void updateToOffline(String serNO,Integer state);

	/**
	 * 更新附件批次id
	 * @param remoteAttachmentReqDto 附件入参
	 */
	void updateAttachmentBatchId(RemoteAttachmentReqDto remoteAttachmentReqDto);

    Integer clearCopy(LocalDateTime startTime, Integer batchSize);

	LocalDateTime getMinSendTimeByLimit(LocalDateTime startTime, Integer batchSize);

	void orderLogMigrate(LocalDateTime startTime, LocalDateTime endTime);

    IPage<OrderLogDto> queryPage(TokenUser tokenUser, String queryStr, Integer rowCount, Integer pageNO);

    OrderLog getOilCutLastLog(Integer controlTypeOil, Long carId, Integer state);

	Page<OrderLog> getOilCutLogPage(Page<OrderLog> page, OilCutLogRequestDto oilCutLogRequestDto);
}