package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientServiceProviderOrder;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.*;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.CalculatedAmountVO;
import com.swd.ljdw.function.pack.entity.pojo.car.MachineDetail;
import com.swd.ljdw.function.pack.entity.pojo.pay.vo.GiftInfoVO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.ServiceProviderOrderListDTO;
import com.swd.ljdw.function.pack.entity.pojo.pay.vo.ServiceOrdeStatusVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * IServiceProviderOrderService :  服务接口
 *
 * @author : icxx
 * @since 2023-08-30
 * @version 1.0
 */
public interface IClientServiceProviderOrderService extends IService<ClientServiceProviderOrder>{


	/**
	 * 分页查询，这里传输的实体时po，根据需要自行修改
	 *
	 * @param queryDTO
	 * @return page
	 */
	List<ServiceProviderOrderListDTO> listOrderPage(ServiceProviderOrderQueryDTO queryDTO);

	/**
	 * 查询总数
	 * @param queryDTO
	 * @return
	 */
	Integer countOrder(ServiceProviderOrderQueryDTO queryDTO);

	/**
	 * 计算合计金额
	 * @param queryDTO
	 * @return
	 */
	BigDecimal calcOrderTotalAccount(ServiceProviderOrderQueryDTO queryDTO);

	/**
	 * 根据服务商id查询详情
	 * @param id
	 * @return
	 */
	ServiceProviderOrderDetailDTO getDetailById(String id);

	/**
	 * 查询设备详情
	 * @return
	 */
	List<MachineDetail> getMachineDetail(ServiceProviderOrderMachineDetailReq req);

	/**
	 * 查询设备详情数量
	 * @param req
	 * @return
	 */
	Integer countMachineDetail(ServiceProviderOrderMachineDetailReq req);

	/**
	 * 列表查询，Excel导出
	 *
	 * @param queryDTO
	 * @return page
	 */
	List<ServiceProviderOrderListDTO> listOrder(ServiceProviderOrderQueryDTO queryDTO);




	/**
	 * 根据条件查询
	 *
	 * @param clientServiceProviderOrder 对象
	 * @return ServiceProviderOrder
	 */
	ClientServiceProviderOrder selectOne(ClientServiceProviderOrder clientServiceProviderOrder);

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
	 * @param clientServiceProviderOrder 对象
	 * @return int
	 */
	int insert(ClientServiceProviderOrder clientServiceProviderOrder);

	/**
	 * 修改记录
	 *
	 * @param clientServiceProviderOrder 对象
	 * @return int
	 */
	int update(ClientServiceProviderOrder clientServiceProviderOrder);

	/**
	 * 批量插入
	 *
	 * @param clientServiceProviderOrderList 对象列表
	 *
	 */
	void insertBatch(List<ClientServiceProviderOrder> clientServiceProviderOrderList);

	/**
	 * 批量更新
	 *
	 * @param clientServiceProviderOrderList 对象列表
	 *
	 */
	void updateBatch(List<ClientServiceProviderOrder> clientServiceProviderOrderList);

	void updateOrderStatus(String busTradeNo);

	/**
	 * 服务商赠送套餐订单发货
	 * @param busTradeNo
	 */
	void serviceProviderOrderShip(String busTradeNo);

	/**
	 * 服务商订单发货
	 * @param busTradeNo
	 */
	void ship(String busTradeNo);

	/**
	 * 更新订单发货状态
	 * @param busTradeNo
	 * @param status
	 */
	void updateOrderShipStatus(String busTradeNo, Integer status);

	/**
	 * 获取企业赠送套餐信息
	 * @param entId
	 * @return
	 */
	GiftInfoVO getGiftInfo(Long entId);


	/**
	 * 扣除赠送次数
	 * @param entId
	 * @return
	 */
	Long subGiftInfo(Long entId,Long stepNumber);

	/**
	 * 新增赠送次数
	 * @param serviceProviderId
	 * @return
	 */
	Long addGiftInfo(Long serviceProviderId,Long stepNumber);

	/**
	 * 获取需要补发货的服务商订单
	 * @return
	 */
	List<String> queryCompensateOrder();

	/**
	 * 获取服务商正在发货中的订单
	 * @return
	 */
	List<Long> queryShippingOrder();

	void batchUpdateOrderShipStatus(List<Long> finishShipOrderIds, Integer status);


	/**
	 * 查询订单状态
	 *
	 * @param outTradeNo
	 */
	ServiceOrdeStatusVO getProviderOrderStatus(String outTradeNo);

	/**
	 * 计算支付金额
	 *
	 * @param amountDTO
	 * @return
	 */
	JsonResult<CalculatedAmountVO> calculatePayment(CalculatedAmountDTO amountDTO);
}
