package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PayCenterReqDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.PayCenterRespVO;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.PayCenterResult;
import com.swd.ljdw.function.pack.service.RemotePayCenterService;
import com.swd.ljdw.function.pack.service.feign.PayCenterService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class RemotePayCenterServiceImpl implements RemotePayCenterService {

    @Autowired
    private PayCenterService payCenterService;

    /**
     * {
     * "code": 0,
     * "data": {
     * "qrUrl": "weixin://wxpay/bizpayurl?pr=5BkVl6ozz",
     * "outTradeNo": "wxPay202309061626531593374",
     * "prepayId": "wx061626506594735a7ae96f2cc36a060000"
     * },
     * "message": ""
     * }
     *
     * @param reqDTO
     * @return
     */
    public PayCenterRespVO getWxGetScanCodeUrl(PayCenterReqDTO reqDTO) {
        log.info("C端服务商发起微信native支付");
        PayCenterResult result = payCenterService.getPayCode(reqDTO.getDescribe(), reqDTO.getTotalAmount(),
                reqDTO.getPayType(), reqDTO.getOriginType(), null, reqDTO.getPlatformType());
        log.info("请求结果：{}", result);
        return BeanUtil.copyProperties(result.getData(), PayCenterRespVO.class);
    }


    public PayCenterResult queryPayStatusToPaycenter(String outTradeNo) {
        log.info("C端服务商发起查询订单请求");
        PayCenterResult result = payCenterService.queryOrder(outTradeNo);
        log.info("请求结果：{}", result);
        return result;
    }

    public static <T> Map<String, Object> convertNonNullFieldsToMap(T entity) {
        Map<String, Object> fieldMap = new HashMap<>();
        try {
            Class<?> clazz = entity.getClass();
            Field[] fields = clazz.getDeclaredFields();

            for (Field field : fields) {
                field.setAccessible(true);
                Object value = field.get(entity);
                if (value != null) {
                    fieldMap.put(field.getName(), value);
                }
            }
        } catch (IllegalAccessException e) {
            // 处理反射异常
            e.printStackTrace();
        }
        return fieldMap;
    }
}
