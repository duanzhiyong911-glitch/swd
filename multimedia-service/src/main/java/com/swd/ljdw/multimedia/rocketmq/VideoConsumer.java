package com.swd.ljdw.multimedia.rocketmq;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.MqConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.translate.VideoUploadResultTranslation;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.multimedia.entity.dto.gateway.MqMsg;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorage;
import com.swd.ljdw.multimedia.service.VideoStorageService;
import com.swd.ljdw.multimedia.util.FtpUtil;
import com.swd.ljdw.multimedia.util.LogUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * @Description VideoConsumer
 * @Author wangyi
 * @Date 2024-11-04
 */
@Component
@Slf4j
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_VIDEO_UPLOAD,
        consumerGroup = RocketMQConstant.GROUP_VIDEO_UPLOAD
)
public class VideoConsumer implements RocketMQListener<MessageExt> {
    
    @Autowired
    private VideoStorageService videoStorageService;
    
    
    @Override
    public void onMessage(MessageExt messageExt) {
        try {
            String respMsg = new String(messageExt.getBody(), StandardCharsets.UTF_8);
            LogUtil.info("收到延迟消息：{}", respMsg);
            MqMsg mqMsg = JSONUtil.toBean(respMsg, MqMsg.class);
            Integer msgId = mqMsg.getMsgId();
            if (msgId.equals(MqConstant.VIDEO_UPLOAD)) {
                String videoStorageId = (String) mqMsg.getData();
                
                VideoStorage videoStorageDB = videoStorageService.getById(videoStorageId);
                if (videoStorageDB.getDownloadStatus() == 0) {
                    videoStorageDB.setDownloadStatus(2);
                    videoStorageDB.setMessage(VideoUploadResultTranslation.TERMINAL_REPLY_TIMEOUT.getMsg());
                    videoStorageDB.setUpdateTime(DateTimeUtil.getUTCNowTime());
                    videoStorageService.updateById(videoStorageDB);
                }
            } else if (msgId.equals(MqConstant.VIDEO_CANCEL_UPLOAD)) {
                try {
                    String data = mqMsg.getData().toString();
                    JSONObject jsonObject = JSONObject.parseObject(data);
                    TokenUser user = jsonObject.getObject("user", TokenUser.class);
                    String id = jsonObject.getString("id");
                    String imei = jsonObject.getString("imei");
                    
                    VideoStorage vsNew = new VideoStorage();
                    // 尝试次数
                    int count = 2;
                    for (int i = 0; i < count; i++) {
                        vsNew = videoStorageService.getById(id);
                        if (vsNew == null) {
                            LogUtil.info("imei = {}, 取消指令下发失败, 任务不存在", imei);
                            return;
                        }
                        // 如果状态已经修改，则直接成功
                        if (vsNew.getDownloadStatus() == 1) {
                            LogUtil.info("imei = {}, 取消指令下发成功", imei);
                            return;
                        }
                        if (vsNew.getDownloadStatus() != 0) {
                            LogUtil.info("imei = {}, 取消指令下发失败, 任务状态错误, 状态为:{}", imei, vsNew.getDownloadStatus());
                            return;
                        }
                        if (i != count - 1) {
                            // 下发取消指令
                            FtpUtil.cancelVideo(user, vsNew);
                            Thread.sleep(1000L);
                        }
                    }
                    vsNew.setMessage(VideoUploadResultTranslation.FILE_UPLOAD_CANCEL_INSTRUCTION_DELIVERY_FAILED.getMsg());
                    vsNew.setUpdateTime(DateTimeUtil.getUTCNowTime());
                    videoStorageService.updateById(vsNew);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        } catch (Exception e) {
            LogUtil.error("收到延迟消息异常：{}", e);
        }
    }
}
