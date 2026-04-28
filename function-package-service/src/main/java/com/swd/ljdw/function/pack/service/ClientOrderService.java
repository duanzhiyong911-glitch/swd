package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackage;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientOrder;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.VirtualOrderDTO;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @ClassName ToClientOrderService
 * @Author wuyz
 * @Date 2022/11/18 16:39
 **/
public interface ClientOrderService extends IService<ClientOrder> {

    void insert(ClientOrder clientOrder);

    ClientOrder selectByBusTradeNo(String busTradeNo);

    void update(ClientOrder update);

    void updateOrderStatusAndPackExpTime(ClientOrder clientOrder, Long carPackageId);

    ClientOrder selectById(Long orderId);

    void batchInsert(List<ClientOrder> clientOrders);

    List<String> queryCompensateOrder(Date now, Date before);

    void profit(ClientOrder clientOrder);

    VirtualOrderDTO generateVirtualOrder(List<String> belongImeis, Long packId, Map<String, Long> maps, Long packageLogId, ClientPackage pack);

    String generateVirtualBusTradeNo(Long packId);

    void manualBilling(ClientOrder clientOrder);

    /**
     * 国际版，订阅国际卡C套餐
     * @param clientOrder 订单
     */
    void subscribeSimCard(ClientOrder clientOrder);

    /**
     * 处理订阅国际卡C套餐
     * @param clientOrder 订单
     */
    void handleSubscribeSimCard(ClientOrder clientOrder);

    void freeExperience(Long carId);

    ClientOrder getTryOutOrder(Long carId);

    List<ClientOrder> selectByCarIdExcludeInit(Long carId);

    void updateOrderStatus(String busTradeNo);

    /**
     * 获取初始化订单
     * @param carId
     * @return
     */
    ClientOrder selectInitOrder(Long carId);

    /**
     * 统计购买过手机定位套餐的订单信息
     * @param userIds 用户ids
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return Integer
     */
    Integer countBoughtPPPackOrder(List<Long> userIds, Date startTime, Date endTime);

    /**
     * 获取购买过手机定位套餐的订单信息
     * @param userIds 用户ids
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return List<ClientOrder>
     */
    List<ClientOrder> getBoughtPPPackOrder(List<Long> userIds, Date startTime, Date endTime);

    /**
     * 通过
     * @param deviceId
     * @param
     * @return
     */
    Long selectOrderByPackageName(Long deviceId, String packageName);

    ClientOrder selectOneByCarId(Long carId);

    List<String> selectInitCarId(List<Long> carIds, List<CarDto> cars);
}
