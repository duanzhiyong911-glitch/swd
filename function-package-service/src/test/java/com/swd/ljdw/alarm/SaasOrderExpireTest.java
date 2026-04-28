package com.swd.ljdw.alarm;

import com.google.common.collect.Lists;
import com.swd.ljdw.api.pojo.function.pack.RemoteSummaryOrderDeviceReqDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteWaitRenewalDeviceReqDto;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.function.pack.FunctionPackageServiceApplication;
import com.swd.ljdw.function.pack.entity.dto.feign.CardFeeVO;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.rocketmq.QueueListenerSaasOrderExpire;
import com.swd.ljdw.function.pack.service.SaasOrderService;
import com.swd.ljdw.function.pack.service.feign.CarService;
import com.swd.ljdw.function.pack.service.feign.SimCardsService;
import com.swd.ljdw.function.pack.util.RedisUtil;
import com.swd.ljdw.function.pack.util.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author huangjd
 * @date 2024/7/25 15:27
 */
@Slf4j
@SpringBootTest(classes = FunctionPackageServiceApplication.class)
public class SaasOrderExpireTest {
    @Autowired
    private QueueListenerSaasOrderExpire queueListenerSaasOrderExpire;
    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private ThreadPoolTaskExecutor saasOrderShipThreadPool;
    @Autowired
    private CarService carService;
    @Autowired
    private SimCardsService simCardsService;

    @Test
    public void test() {

        List<CarDto> carDtoList = carService.getByImeis(Lists.newArrayList("520111111111804"));
        List<String> iccIdList = carDtoList.stream().map(CarDto::getIccid).filter(Objects::nonNull).collect(Collectors.toList());
        List<CardFeeVO> cardFeeVOS = simCardsService.calcCardFee(iccIdList);
        // sim卡续费金额
        BigDecimal renewSimCardAmount = cardFeeVOS.stream().map(CardFeeVO::getCardFee).reduce(BigDecimal.ZERO, BigDecimal::add);

        log.info("11111");
        log.error("2222");
        saasOrderShipThreadPool.execute(() -> {
            log.error("33333");
            log.error("44444");
        });

        String deviceKey = RedisUtil.getDeviceVersionKey(1816029118513283072L);
        Object o = redisUtils.get(deviceKey);
        System.err.println(o);

        MessageExt messageExt = new MessageExt();
        messageExt.setTopic(RocketMQConstant.TOPIC_SAAS_ORDER_EXPIRE);
        messageExt.setBody("IS202407251356394928".getBytes());
        queueListenerSaasOrderExpire.onMessage(messageExt);
    }

    @Resource
    private SaasOrderService saasOrderService;
    @Test
    public void test2 () {

        RemoteSummaryOrderDeviceReqDto reqDto = new RemoteSummaryOrderDeviceReqDto();
        reqDto.setEntIds(Arrays.asList(1L,87L));
        reqDto.setCurrentMonthBeginTime("2025-12-01 00:00:00");
        reqDto.setCurrentMonthEndTime("2025-12-31 23:59:59");

        List<RemoteWaitRenewalDeviceReqDto> reqDtos=new ArrayList<>();
        RemoteWaitRenewalDeviceReqDto reqDto1=new RemoteWaitRenewalDeviceReqDto();
        reqDto1.setEntId(1991762643915898880L);
        reqDto1.setImei("863000000121504");
        reqDtos.add(reqDto1);

        RemoteWaitRenewalDeviceReqDto reqDto2=new RemoteWaitRenewalDeviceReqDto();
        reqDto2.setEntId(1991762643915898881L);
        reqDto2.setImei("863000000121505");
        reqDtos.add(reqDto2);
        reqDto.setWaitRenewalDeviceReqDtoList(reqDtos);
        saasOrderService.summaryOrderRenewedDeviceCount(reqDto);

    }
}
