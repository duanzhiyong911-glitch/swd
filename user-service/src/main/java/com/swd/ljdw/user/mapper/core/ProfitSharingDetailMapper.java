package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.profit.OrderSumAmountDTO;
import com.swd.ljdw.user.entity.pojo.profit.ProfitSharingDetail;
import com.swd.ljdw.user.entity.pojo.profit.ProfitSharingDetailDTO;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;


/**
 * 利润分享细节映射器
 * Mapper 接口
 *
 * @author icxxo
 * @version 1.0
 * @date 2023/01/28
 * @since 2023-01-26
 */
public interface ProfitSharingDetailMapper {
    /**
     * 分页查询
     *
     * @param offset			每页起始
     * @param pageSize          每页数量
     * @param profitProviderId  获利服务商id
     * @param profitSharingId   分账id
     * @param orderId           充值订单id
     * @param imei              设备号
     * @param beginTime         开始时间
     * @param endTime           结束时间
     * @param payParentId		充值服务商id
     * @param currency          币种
     * @return page
     */
    List<ProfitSharingDetailDTO> selectPage(@Param("offset") int offset,
                                            @Param("pageSize") int pageSize,
                                            @Param("profitProviderId") Long profitProviderId,
                                            @Param("profitSharingId") Long profitSharingId,
                                            @Param("orderId") String orderId,
                                            @Param("imei") String imei,
                                            @Param("beginTime") Date beginTime,
                                            @Param("endTime") Date endTime,
                                            @Param("payParentId") Long payParentId,
                                            @Param("currency") String currency);

    /**
     * 选择页面数
     * 分页查询，这里传输的实体时po，根据需要自行修改
     *
     * @param profitProviderId  获利服务商id
     * @param profitSharingId   分账id
     * @param orderId           充值订单id
     * @param imei              设备号
     * @param beginTime         开始时间
     * @param endTime           结束时间
     * @param payParentId		充值服务商id
     * @param currency          币种
     * @return count
     */
    Long selectPageCount(@Param("profitProviderId") Long profitProviderId,
                         @Param("profitSharingId") Long profitSharingId,
                         @Param("orderId") String orderId,
                         @Param("imei") String imei,
                         @Param("beginTime") Date beginTime,
                         @Param("endTime") Date endTime,
                         @Param("payParentId") Long payParentId,
                         @Param("currency") String currency);

    /**
     * 查询分账总额
     * @param profitProviderId  获利服务商id
     * @param profitSharingId   分账id
     * @param orderId           充值订单id
     * @param imei              设备号
     * @param beginTime         开始时间
     * @param endTime           结束时间
     * @param payParentId		充值服务商id
     * @return sum
     */
    List<OrderSumAmountDTO> sumProfitSharingDetailAmount(@Param("profitProviderId") Long profitProviderId,
                                                         @Param("profitSharingId") Long profitSharingId,
                                                         @Param("orderId") String orderId,
                                                         @Param("imei") String imei,
                                                         @Param("beginTime") Date beginTime,
                                                         @Param("endTime") Date endTime,
                                                         @Param("payParentId") Long payParentId,
                                                         @Param("currency") String currency);


    /**
     * 选择通过id
     * 根据主键查询
     *
     * @param id 主键id
     * @return ProfitSharingDetail 对象
     */
    ProfitSharingDetailDTO selectById(Long id);

    /**
     * 插入
     * 插入记录
     *
     * @param profitSharingDetail 对象
     * @return int
     */
    int insert(ProfitSharingDetail profitSharingDetail);

    /**
     * 插入批
     * 批量插入
     *
     * @param list 对象列表
     */
    void insertBatch(List<ProfitSharingDetail> list);

    /**
     * 按批量删除
     * 批量删除
     *
     * @param ids 删除的id列表
     */
    void deleteByBatch(@Param("ids") List<Long> ids);

    ProfitSharingDetailDTO selectOneByOrderId(@Param("orderId") Long orderId);
}
