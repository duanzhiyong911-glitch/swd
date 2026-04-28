package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.function.pack.entity.pojo.Package.OrderRelate;

import java.util.List;

/**
 * IOrderRelateService :  服务接口
 *
 * @author : icxx
 * @since 2023-08-30
 * @version 1.0
 */
public interface IOrderRelateService extends IService<OrderRelate>{


	/**
	 * 分页查询，这里传输的实体时po，根据需要自行修改
	 *
	 * @param pageNo        页码
	 * @param pageSize      行数
	 * @param orderRelate 实例类
	 * @return page
	 */
	PageVO<OrderRelate> selectPage(int pageNo, int pageSize, OrderRelate orderRelate);

	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return OrderRelate 对象
	 */
	OrderRelate selectById(String id);

	/**
	 * 根据条件查询
	 *
	 * @param orderRelate 对象
	 * @return OrderRelate
	 */
	OrderRelate selectOne(OrderRelate orderRelate);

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
	 * @param orderRelate 对象
	 * @return int
	 */
	int insert(OrderRelate orderRelate);

	/**
	 * 修改记录
	 *
	 * @param orderRelate 对象
	 * @return int
	 */
	int update(OrderRelate orderRelate);

	/**
	 * 批量插入
	 *
	 * @param orderRelateList 对象列表
	 *
	 */
	void insertBatch(List<OrderRelate> orderRelateList);

	/**
	 * 批量更新
	 *
	 * @param orderRelateList 对象列表
	 *
	 */
	void updateBatch(List<OrderRelate> orderRelateList);

	/**
	 * 获取没有发货的订单数
	 * @param orderId
	 * @return
	 */
	Long selectNoShipOrder(Long orderId);
}
