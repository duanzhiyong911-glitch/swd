package com.swd.ljdw.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.user.entity.pojo.YzhCallBack;
import com.swd.ljdw.user.entity.pojo.profit.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * IWithdrawalsDetailService : 提现明细表 服务接口
 *
 * @author : icxx
 * @since 2023-07-20
 * @version 1.0
 */
public interface IWithdrawalsDetailService extends IService<WithdrawalsDetail>{

	/**
	 * 将DTO转换成PO
	 *
	 * @param withdrawalsDetailDTO DTO实体
	 * @return PO
	 */
	WithdrawalsDetail convert2Po(WithdrawalsDetailDTO withdrawalsDetailDTO);

	/**
	 * 将DTO列表转换成PO列表
	 *
	 * @param withdrawalsDetailDTOList DTO实体列表
	 * @return PO列表
	 */
	List<WithdrawalsDetail> convert2PoList(List<WithdrawalsDetailDTO> withdrawalsDetailDTOList);

	/**
	 * 将PO转换成DTO
	 *
	 * @param withdrawalsDetail PO实体
	 * @return DTO
	 */
	WithdrawalsDetailDTO convert2DTO(WithdrawalsDetail withdrawalsDetail);

	/**
	 * 将PO列表转换成DTO列表
	 *
	 * @param withdrawalsDetailList PO实体列表
	 * @return DTO列表
	 */
	List<WithdrawalsDetailDTO> convert2DTOList(List<WithdrawalsDetail> withdrawalsDetailList);


	/**
	 * 分页查询，这里传输的实体时po，根据需要自行修改
	 *
	 * @param withdrawalsDetailQueryDTO 提现明细查询参数DTO
	 * @return page
	 */
	PageVO<WithdrawalsDetailListDTO> selectPage(WithdrawalsDetailQueryDTO withdrawalsDetailQueryDTO);

	/**
	 * 分页查询，这里传输的实体时po，根据需要自行修改
	 *
	 * @param withdrawalsDetailQueryDTO 提现明细查询参数DTO
	 * @return page
	 */
	PageVO<WithdrawalsDetailListDTO> selectReviewPage(WithdrawalsDetailQueryDTO withdrawalsDetailQueryDTO);

	/**
	 * 查询，这里传输的实体时po，根据需要自行修改
	 *
	 * @param withdrawalsDetailQueryDTO 提现明细查询参数DTO
	 * @return page
	 */
	List<WithdrawalsDetailListDTO> selectList(WithdrawalsDetailQueryDTO withdrawalsDetailQueryDTO);

	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return WithdrawalsDetail 对象
	 */
	WithdrawalsDetail selectById(String id);

	/**
	 * 根据条件查询
	 *
	 * @param withdrawalsDetail 对象
	 * @return WithdrawalsDetail
	 */
	WithdrawalsDetail selectOne(WithdrawalsDetail withdrawalsDetail);

	/**
	 * 获取合计提现金额
	 * @param accountId 可用账户id
	 * @param startTime 开始日期
	 * @param endTime 结束日期
	 * @param type 类型（1企业账号，2个人账号）
	 * @param busTradeNo 业务订单号
	 * @return
	 */
	BigDecimal getWithdrawalsTotalAmount(Long accountId, String startTime, String endTime, Integer type, String busTradeNo);


	/**
	 * 插入记录
	 *
	 * @param withdrawalsDetailDTO 对象
	 * @return int
	 */
	int insert(WithdrawalsDetailDTO withdrawalsDetailDTO);

	/**
	 * 修改记录
	 *
	 * @param withdrawalsDetailUpdateDTO 对象
	 * @return int
	 */
	int update(WithdrawalsDetailUpdateDTO withdrawalsDetailUpdateDTO);

//	/**
//	 * 企业提现修改记录
//	 *
//	 * @param withdrawalsDetailUpdateDTO 对象
//	 * @return int
//	 */
//	int enterpriseUpdate(WithdrawalsDetailUpdateDTO withdrawalsDetailUpdateDTO);

	/**
	 * 批量插入
	 *
	 * @param withdrawalsDetailList 对象列表
	 *
	 */
	void insertBatch(List<WithdrawalsDetail> withdrawalsDetailList);


	/**
	 * 云账户状态回退解码
	 * @param param
	 * @return
	 */
	YzhCallBack decode(String param);

	/**
	 * 云账户通过订单id查询提现详情
	 * @param orderId
	 * @return
	 */
	WithdrawalsDetail selectByOrderId(String orderId);
	/**
	 * 通过业务订单号查询提现详情
	 * @param busTradeNo
	 * @return
	 */
	WithdrawalsDetail selectBybusTradeNo(String busTradeNo);

	WithdrawalsDetail selectByOrderIdAndStatus(String orderId,Integer status);

	/**
	 * 按时间范围列出提款详情
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	List<WithdrawalsDetail> listWithdrawalsDetailByTimeRange(String startTime, String endTime, Integer status);
}
