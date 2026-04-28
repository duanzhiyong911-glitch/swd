package com.swd.ljdw.device.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.device.entity.po.CarAllocate;
import com.swd.ljdw.device.entity.po.CarImport;
import com.swd.ljdw.device.entity.po.CarSale;
import com.swd.ljdw.device.entity.po.CarTransfer;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 异步处理续费记录
 * @author: saiuna
 * @Date: 2020/12/2  16:20
 */
@Slf4j
@Component
@RocketMQMessageListener(
		topic = RocketMQConstant.TOPIC_CAR_BUSINESS,
		consumerGroup = RocketMQConstant.GROUP_CAR_BUSINESS
)
public class QueueListenerCarBusiness implements RocketMQListener<MessageExt> {

	@Autowired
	private CarSaleService carSaleService;

	@Autowired
	private CarImportService carImportService;

	@Autowired
	private CarTransferService carTransferService;
	@Autowired
	private CarAllocateService carAllocateService;
	@Autowired
	private RedisService redisService;

	@Override
	public void onMessage(MessageExt messageExt) {
		String respMsg = Optional.ofNullable(messageExt)
				.map(MessageExt::getBody)
				.map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
				.orElse("");
		String errorTypeMsg = "";
		try {
			if (StringUtil.isBlank(respMsg)) {
				return;
			}
			/**判断消息类型*/
			JSONObject object=JSON.parseObject(respMsg);
			int msgId=object.getIntValue("msgId");
			if(msgId == MqMsgIdConstant.MQ_MSG_ID_CAR_TRANSFER){
				errorTypeMsg = "车辆转移";
				log.info("异步handle车辆转移, content={}", respMsg);
				CarTransfer carTransfer = JSONObject.parseObject(object.getString("data"), CarTransfer.class);
				carTransferService.handleAndSave(carTransfer);
				return;
			}

			if(msgId == MqMsgIdConstant.MQ_MSG_ID_CAR_SALE){
				errorTypeMsg = "车辆销售";
				log.info("异步handle车辆销售, content={}", respMsg);
				CarSale carSale = JSONObject.parseObject(object.getString("data"), CarSale.class);
				carSaleService.handleAndSave(carSale);
				return;
			}

			if (msgId == MqMsgIdConstant.MQ_MSG_ID_CAR_IMPORT) {
				errorTypeMsg = "导入车辆";
				log.info("异步handle导入车辆, content={}", respMsg);
				CarImport carImport = JSONObject.parseObject(object.getString("data"), CarImport.class);
				String busTradeNo = carImport.getBusTradeNo();
				String key = String.format(RedisConstant.SHIP_IMPORT_LOG_KEY, busTradeNo);
				try {
					if (redisService.setNx(key, busTradeNo, 1, TimeUnit.DAYS)){
						carImportService.handleAndSave(carImport);
					} else {
						log.warn("导入车辆幂等，抛弃数据 respMsg【{}】", respMsg);
					}
				} catch (Exception e){
					log.error("导入车辆异常 respMsg【{}】", respMsg);
					redisService.del(key);
					throw e;
				}
				return;
			}

			if (msgId == MqMsgIdConstant.MQ_MSG_ID_CAR_ALLOCATE) {
				errorTypeMsg = "分配车辆";
				log.info("异步handle分配车辆, content={}", respMsg);
				CarAllocate carAllocate = JSONObject.parseObject(object.getString("data"), CarAllocate.class);
				carAllocateService.handleAndSave(carAllocate);
			}

		} catch (Exception e) {
			log.error("车辆业务（转移/销售/导入） MQ消费异常  " + errorTypeMsg , e);
		}
	}
	
}
