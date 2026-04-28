package com.swd.ljdw.function.pack.service.impl;

import com.swd.ljdw.function.pack.constant.PackTypeConstant;
import com.swd.ljdw.function.pack.constant.PayTypeConstant;
import com.swd.ljdw.function.pack.entity.dto.mid.GetOrderListDTO;
import com.swd.ljdw.function.pack.entity.dto.mid.UserDto;
import com.swd.ljdw.function.pack.entity.pojo.serviceProvider.ServiceProviderDTO;
import com.swd.ljdw.function.pack.entity.vo.GetOrderListVo;
import com.swd.ljdw.function.pack.mapper.core.ClientOrderMapper;
import com.swd.ljdw.function.pack.service.ClientStripeDetailService;
import com.swd.ljdw.function.pack.service.OrderManageService;
import com.swd.ljdw.function.pack.service.ServiceProviderService;
import com.swd.ljdw.function.pack.service.feign.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * @ClassName OrderManageServiceImpl
 * @Author wuyz
 * @Date 2022/11/17 16:22
 **/
@Service
public class OrderManageServiceImpl implements OrderManageService {

    @Autowired
    private ClientOrderMapper clientOrderMapper;

    @Autowired
    private ClientStripeDetailService clientStripeDetailService;

    @Autowired
    private ServiceProviderService serviceProviderService;

    @Autowired
    private UserService userService;

    @Override
    public List<GetOrderListVo> getOrderList(GetOrderListDTO getOrderListDTO) {
        List<GetOrderListVo> list = clientOrderMapper.getOrderList(getOrderListDTO);
        //历史数据兼容
        for (GetOrderListVo vo : list) {
            if (Objects.isNull(vo.getPackageType())) {
                vo.setPackageType(PackTypeConstant.OTHERS);
            }
            // 默认手续费为0，实收金额=订单金额
            if (vo.getChargeAmount() == null){
                vo.setChargeAmount(new BigDecimal(0));
            }
            vo.setRealAmount(vo.getAmount());
            // stripe支付获取手续费和实收金额
            if (Objects.equals(vo.getPayType(), PayTypeConstant.STRIPE)) {
//                LambdaQueryWrapper<ClientStripeDetail> queryWrapper = new LambdaQueryWrapper<>();
//                queryWrapper.eq(ClientStripeDetail::getOutTradeNo, vo.getTradeNo());
//                ClientStripeDetail clientStripeDetail = clientStripeDetailService.getOne(queryWrapper);
//                if (Objects.nonNull(clientStripeDetail)) {
//                    vo.setChargeAmount(clientStripeDetail.getStripeCharge().divide(BigDecimal.valueOf(100), 2));
//                    vo.setRealAmount(clientStripeDetail.getStripeAmount().divide(BigDecimal.valueOf(100), 2));
//                }
                vo.setRealAmount(vo.getAmount().add(vo.getChargeAmount()));
            }
            ServiceProviderDTO serviceProviderId = serviceProviderService.getByServiceProviderId(vo.getPayParentId());
            if (!Objects.isNull(serviceProviderId)){
                UserDto user = userService.getByUserId(serviceProviderId.getBisUserId());
                vo.setServiceProviderAccount(user.getUserName());
                vo.setName(user.getName());
            }
        }
        return list;
    }

    @Override
    public BigDecimal calcOrderTotalAccount(GetOrderListDTO getOrderListDTO) {

        return  clientOrderMapper.calcOrderTotalAccount(getOrderListDTO);
    }

    @Override
    public Integer getOrderListCount(GetOrderListDTO getOrderListDTO) {
        return clientOrderMapper.getOrderListCount(getOrderListDTO);
    }


    @Override
    public BigDecimal calcTotalIncome() {
        return clientOrderMapper.calcTotalIncome();
    }

}
