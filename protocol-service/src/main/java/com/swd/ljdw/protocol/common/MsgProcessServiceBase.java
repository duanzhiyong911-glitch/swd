package com.swd.ljdw.protocol.common;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.config.rabbitmq.RabbitBindingConfig;
import com.swd.ljdw.protocol.constant.MQConstant;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.constant.TerControlCmd;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.MqMsg;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.service.TerminalService;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.socket.DatagramPacket;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

@Slf4j
public abstract class MsgProcessServiceBase {
	
	@Autowired
	private TerminalService terminalService;
	@Autowired
	private MQProducer mQProducerService;
	
	@Autowired
	private SessionManageService sessionManageService;
	@Autowired
	private RedisService redisService;
	
	protected boolean isTerminalExist(String imei) {
		return terminalService.isTerminalExist(imei);
	}

	/**
	 * 更新设备状态<br/>
	 * <p/>
	 *
	 * TODO 并发问题导致设备不会离线
	 * <table border="10">
	 * <tr><td>|   <b>protocol</b></td>  <td>|   </td>  <td>|   <b>maintain</b></td></tr>
	 * <tr><td>|   正常上线</td>  <td>|   </td>  <td>|   </td></tr>
	 * <tr><td>|   </td>  <td>|   一段时间....</td><td>|   </td>  </tr>
	 * <tr><td>|   </td>  <td>|   </td>  <td>|   检查pkg(满足离线条件)</td></tr>
	 * <tr><td>|   </td>  <td>|   设备网关转移</td>  <td>|   </td></tr>
	 * <tr><td>|   更新pkg</td>  <td>|   </td></tr>
	 * <tr><td>|   检查在线(Yes)不会发送延迟离线队列</td>  <td>|   </td>  <td>|   </td></tr>
	 * <tr><td>|   </td>  <td>|   </td>  <td>|   离线消息处理</td></tr>
	 * <tr><td>|   </td>  <td>|   </td>  <td>|   在线消息处理</td></tr>
	 * </table>
	 *
	 * @param imei imei号
	 */
	protected void updateTerminalStatus(String imei) {
		terminalService.updateCmdSendQueue(imei);//绑定终端下发指令的队列
		terminalService.updatePacketTimeAndActiveTime(imei);//更新最新通讯时间及首次激活
//		terminalService.updateDelayOfflineTime(imei);//更新延迟离线的截止时间
		terminalService.updateOnline(imei);//更新在线状态及统计
		terminalService.sendOfflineCmd(imei);//处理离线指令
	}

	protected void updateTerminalStatusOnly(String imei) {
		terminalService.updateCmdSendQueue(imei);//绑定终端下发指令的队列
		terminalService.updatePacketTimeAndActiveTime(imei);//更新最新通讯时间及首次激活
		terminalService.updateOnline(imei);//更新在线状态及统计
	}
	
	protected void updateTerminalProtoName(String imei, String protoName) {
		terminalService.updateProtocalName(imei, protoName);
	}

	/**
	 * 发送通用响应消息给客户端
	 * @param session session
	 * @param data 数据
	 */
	protected void sendResponseToClient(Session session, byte[] data) {
		// 快速失败检查
		if (session == null || session.getCtx() == null) {
			// 使用.isDebugEnabled()减少不必要的字符串构建
			if (log.isDebugEnabled()) {
				log.debug("imei:{}, 无法发送中断，channelId=[{}]", session != null ? session.getImei() : "null", session != null ? session.getChannelId() : "null");
			}
		}
		try {
			ChannelFuture future;
			if (Boolean.TRUE.equals(session.getUdpFlag())) {
				// 使用直接内存缓冲区提高性能
				DatagramPacket packet = new DatagramPacket(Unpooled.copiedBuffer(data), session.getSender());
				future = session.getCtx().writeAndFlush(packet);
			} else {
				future = session.getCtx().channel().writeAndFlush(Unpooled.copiedBuffer(data));
			}
			// 异步处理结果，避免阻塞
			future.addListener((ChannelFutureListener) f -> {
				if (!f.isSuccess()) {
					// 错误日志降级处理，避免大量错误日志影响性能
					if (log.isDebugEnabled()) {
						log.debug("imei:{}, 发送数据出错:{}", session.getImei(), f.cause().getMessage());
					}
				}
			});
		} catch (Exception e) {
			// 异常日志降级处理
			if (log.isDebugEnabled()) {
				log.debug("发送消息异常, imei:{}", session.getImei(), e);
			}
		}
	}
	
	protected boolean sendClient(Session session, byte[] data) throws InterruptedException{
		ChannelFuture future = null;
		String imei = session.getImei();
		if(session.getCtx() ==null) {
			log.warn("imei:{},无法发送中断，channelId=[{}]",imei,session.getChannelId());
			return false;
		}
		if(Boolean.TRUE.equals(session.getUdpFlag())) {
		    DatagramPacket packet = new DatagramPacket(Unpooled.copiedBuffer(data), session.getSender());
			future = session.getCtx().writeAndFlush(packet);//向客户端发送消息;
		}else {
			future = session.getCtx().channel().writeAndFlush(Unpooled.copiedBuffer(data));
		}
		// todo 待优化成异步操作future.addListener()
		future.await(500);
		if (!future.isSuccess()) {
			log.warn("imei:{},发送数据出错:{}",imei, future.cause());
			return false;
		}
		return true;
	}

	/**
	 * 下发指令
	 * @param terControl 指令
	 * @param mqMsg 指令消息
	 * @throws Exception 发送异常
	 */
	protected abstract void doProcessCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception;

	public void processCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception {
		int reissueCnt = Optional.of(terControl)
				.map(TerControl::getReissueCnt)
				.orElse(0);
		int reTryCnt = Optional.of(terControl)
				.map(TerControl::getReTryCnt)
				.orElse(3);
		boolean reissue = Optional.of(terControl)
				.map(TerControl::getReissueInstructions)
				.orElse(false);
		if (reissueCnt == 0) {
			// 来自指令下发
			doProcessCmdDown(terControl, mqMsg);
		} else {
			// 来自补发延时队列
			// 检查指令结果,如果指令已回复则reissue置false，否则下发指令
			if (isDone(mqMsg)) {
				reissue = false;
			} else {
				doProcessCmdDown(terControl, mqMsg);
			}
		}
		log.info("processCmdDown---reissueCnt-{}--reTryCnt{}", reissueCnt, reTryCnt);
		if (reissue && reissueCnt < reTryCnt) {
			// 发送延迟队列
			terControl.setReissueCnt(++reissueCnt);
			mqMsg.setData(terControl);
			mQProducerService.sendDelayCmd(mqMsg, RabbitBindingConfig.DELAY_3S_QUEUE_PATTERN);
		}
	}

	private boolean isDone(MqMsg mqMsg) {
		String mqMsgStr = redisService.get(RedisConstant.REMOTE_CONTROL_MQ_MSG, mqMsg.getSerNo());
		MqMsg mqMsgCache = JSONObject.parseObject(mqMsgStr, MqMsg.class);
		Integer state = mqMsgCache.getState();

		return MqMsg.State.isMatch(state, MqMsg.State.RESP_SUCC)
				|| MqMsg.State.isMatch(state, MqMsg.State.RESP_FAIL);
	}

	protected void sendCmdDown(TerControl terControl, MqMsg mqMsg, Long downFlowId, byte[] msg) throws Exception {
    	sendCmdDown(terControl, mqMsg, downFlowId, msg, true);
    }

	protected boolean sendCmdDown(TerControl terControl, MqMsg mqMsg, Long downFlowId, byte[] msg, Boolean webCmd) throws Exception {
		return sendCmdDown(terControl, mqMsg.getSerNo(), downFlowId, msg, webCmd);
	}
    
    protected boolean sendCmdDown(TerControl terControl, String serNo, Long downFlowId, byte[] msg, Boolean webCmd) throws Exception {
    	//封装指令发送
    	String imei = terControl.getImei();
    	Session session = sessionManageService.getSessionByIMEI(imei);
    	if(session==null) {
    		log.info("设备断线指令无法下发,imei=[{}]",imei);
    		return false;
    	}
    	if (webCmd) {
    		redisService.add(RedisConstant.Order+imei+"."+downFlowId, serNo, RedisConstant.DownFlowIdSec);
    	}
    	boolean sendSuccess = sendClient(session, msg);
    	if (webCmd) {
    		//回复
    		int controlRet = TerControlConstant.CONTROL_RET_OFFLINE;
			int messageId = MQConstant.MQ_MSG_ID_CONTROL_TER;
    		if(sendSuccess) {
    			controlRet = TerControlConstant.CONTROL_RET_OK;
				//v6-s重启指令设备不回复，下发成功即认为执行成功
				if (TerControlCmd.COMMAND_RESTART.equals(terControl.getControlName())) {
					messageId = MQConstant.MQ_MSG_ID_CONTROL_DOWN_RSP;
					controlRet = TerControlConstant.CONTROL_RET_RSP_SUCC;
				}
    		}
    		JSONObject data = new JSONObject();
    		data.put("imei", imei);
    		data.put("controlRet", controlRet);
    		data.put("controlRspData", "");
    		data.put("downFlowId", downFlowId);
    		mQProducerService.sendCmdDownResult(data, serNo, messageId);
		}else {
			log.debug("网关直接下发指令imei={},结果={}",imei,sendSuccess);
		}
		return sendSuccess;
    }
    
}
