package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.dto.mid.GetOrderListDTO;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientOrder;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.GetOrderInfoListDTO;
import com.swd.ljdw.function.pack.entity.pojo.pay.vo.GetOrderInfoListVO;
import com.swd.ljdw.function.pack.entity.vo.GetOrderListVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/11/12 11:37
 */
@Mapper
public interface ClientOrderMapper extends BaseMapper<ClientOrder> {
    List<GetOrderListVo> getOrderList(GetOrderListDTO getOrderListDTO);

    void insertData(ClientOrder clientOrder);

    BigDecimal calcOrderTotalAccount(GetOrderListDTO getOrderListDTO);

    Integer getOrderListCount(GetOrderListDTO getOrderListDTO);

    ClientOrder selectByBusTradeNo(String busTradeNo);

    void updateData(ClientOrder update);

    List<GetOrderInfoListVO> getOrderInfoList(@Param("dto") GetOrderInfoListDTO getOrderInfoListDTO, @Param("userId") Long userId);

    GetOrderInfoListVO getOrderInfo(String busTradeNo);

    void updateByBusTradeNo(ClientOrder update);

    ClientOrder selectById(@Param("orderId") Long orderId);

    void batchInsert(@Param("list") List<ClientOrder> list);

    List<String> queryCompensateOrder(@Param("nowTime") String nowTime,@Param("beforeTime") String beforeTime);

    /**
     * 获取累计收入-累计收入统计系统内所有已完成订单的实收金额之和，不受搜索条件限制，且只有管理员可以查看该字段
     * @return
     */
    BigDecimal calcTotalIncome();

    List<ClientOrder> selectByCarIdExcludeInit(@Param("carId") Long carId);

    /**
     * 统计购买过手机定位套餐的订单信息
     * @param userIds 用户ids
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return Integer
     */
    List<Integer> countBoughtPPPackOrder(@Param("userIds") List<Long> userIds, @Param("startTime") Date startTime, @Param("endTime") Date endTime);

    /**
     * 查询购买过手机定位套餐的订单信息
     * @param userIds 用户ids
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return Integer
     */
    List<ClientOrder> getBoughtPPPackOrder(@Param("userIds") List<Long> userIds, @Param("startTime") Date startTime, @Param("endTime") Date endTime);

    Long selectOrderByPackageName(@Param("deviceId") Long deviceId,@Param("packageName") String packageName);

    ClientOrder selectOneByCarId(@Param("carId") Long carId);

    List<String> selectInitCarId(List<Long> carIds);

}
