package com.swd.ljdw.multimedia.mapper.core;

import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceMessageDto;
import com.swd.ljdw.multimedia.entity.dto.VoiceCountDto;
import com.swd.ljdw.multimedia.entity.po.VoiceMessagePo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Mapper
@Component
public interface VoiceMessageDao {

    int insert(RemoteVoiceMessageDto record);

    VoiceMessagePo selectById(Long id);

    int updateById(RemoteVoiceMessageDto record);

    /**
     * 分页获取消息记录
     * @author: saiuna
     * @Date: 2020/11/23  10:51
     */
    List<VoiceMessagePo> getListByMap(Map<String, Object> params);

    /**
     * 获取消息记录总数
     * @author: saiuna
     * @Date: 2020/11/23  10:52
     */
    Integer getListByMapCount(Map<String, Object> params);

    /**
     * 批量删除
     * @author: saiuna
     * @Date: 2020/11/20  18:03
     * @param params
     */
    void deleteBatch(Map<String, Object> params);

    /**
     * 批量更新车辆所属的消息为已读
     * @author: saiuna
     * @Date: 2020/11/23  14:51
     * @param params
     */
    void updateReadByCarId(Map<String, Object> params);

    /**
     * 批量更新车辆所属的消息为已读
     * @author: saiuna
     * @Date: 2020/11/23  14:51
     * @param params
     */
    int updateReadByCarIdAll(Map<String, Object> params);


    /**
     * 根据车辆编号删除消息记录
     * @author: saiuna
     * @Date: 2020/11/23  15:04
     */
    void deleteByCarId(Map<String, Object> map);


    /**
     * 根据车辆编号删除消息记录 -保留设备消息记录删除其他用户记录
     * @author: saiuna
     * @Date: 2020/11/23  15:04
     */
    void deleteByCarIdIsNotUserId(@Param("carIds") List<Long> carIds);

    /**
     * 获取未读消息数量
     * @author: saiuna
     * @Date: 2020/11/24  9:28
     */
    int getUnReadCount(Map<String, Object> map);

    List<VoiceCountDto> getUnReadGroupByCarIdCount(Map<String, Object> map);

    /**
     * 获取每个车辆的最新一条信息
     * @author: saiuna
     * @Date: 2020/11/24  9:30
     */
    List<VoiceMessagePo> getGroupLastMessageWith(Map<String, Object> map);


    List<String> getGroupLastMessageWithByCarId(Map<String, Object> map);

    RemoteVoiceMessageDto getLastTimeAutoRecordByCarId(@Param("carId") Long carId);


    /**
     * 获取消息记录的最初一条信息
     * @author: saiuna
     * @Date: 2020/12/8  12:21
     */
    String getFirstTime(@Param("carId") Long carId);

    VoiceMessagePo getVoiceReordResultByMap(Map<String, Object> map);

    /**
     * 获取上一条手动录音类型
     * @author: saiuna
     * @Date: 2020/12/29  18:01
     */
    RemoteVoiceMessageDto getLastTimeManualRecordByCarId(Long carId);

    void deleteByImei(@Param("imei") String imei);

    /**
     * 获取设备（carId）处于startTime~endTime之间的消息类型为msgType的所有录音指令
     * 风险点：未做分页（当前业务量不需要）
     * @param carId     设备id
     * @param msgType   消息类型
     * @param startTime 起始时间
     * @param endTime   截止时间
     * @author LiuYadai
     * @date 2022/02/08
     */
    List<VoiceMessagePo> getListByCarIdMsgType(@Param("carId") Long carId, @Param("msgType") int msgType, @Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 获取startTime时间点的上一条消息类型为msgType的录音指令
     * @param carId      设备id
     * @param msgType    消息类型
     * @param targetTime 目标时间点
     * @author LiuYadai
     * @date 2022/02/08
     * @return VoiceMessage
     */
    VoiceMessagePo getPreviousVoiceMessage(@Param("carId") Long carId, @Param("msgType") int msgType, @Param("startTime") String targetTime);

    /**
     * 获取下发的录音指令id
     * @param serNo 指令流水号
     * @date 2022/02/09
     * @author LiuYadai
     * @return Long
     */
    Long getOrderVoiceMessageId(@Param("serNo") String serNo);

    /**
     * 获取设备（carId）最新的pageSize条数据
     * @param carId     设备id
     * @param pageSize  查询数量
     * @date 2022/02/10
     * @author LiuYadai
     * @return List<VoiceMessage>
     */
    List<VoiceMessagePo> getNewestVoiceMessageList(@Param("carId") Long carId, @Param("pageSize") int pageSize);

    /**
     * 获取voiceMessageId以前的pageSize条数据（不包含当前voiceMessageId）
     * @param carId             设备id
     * @param voiceMessageId    录音指令id
     * @param pageSize          查询数量
     * @date 2022/02/10
     * @author LiuYadai
     * @return List<VoiceMessage>
     */
    List<VoiceMessagePo> getListBeforeVoiceMessageId(@Param("carId") Long carId, @Param("voiceMessageId") Long voiceMessageId, @Param("pageSize") int pageSize);

    /**
     * 获取voiceMessageId以后的pageSize条数据（不包含当前voiceMessageId）
     * @param carId             设备id
     * @param voiceMessageId    录音指令id
     * @param pageSize          查询数量
     * @date 2022/02/10
     * @author LiuYaDai
     * @return List<VoiceMessage>
     */
    List<VoiceMessagePo> getListAfterVoiceMessageId(@Param("carId") Long carId, @Param("voiceMessageId") Long voiceMessageId, @Param("pageSize") int pageSize);

    /**
     * 获取voiceMessageId以后的pageSize条数据（包含当前的voiceMessageId）
     * @param carId             设备id
     * @param voiceMessageId    录音指令id
     * @param pageSize          查询数量
     * @date 2022/02/10
     * @author LiuYadai
     * @return List<VoiceMessage>
     */
    List<VoiceMessagePo> getListAfterVoiceMessageIdContainSelf(@Param("carId") Long carId, @Param("voiceMessageId") Long voiceMessageId, @Param("pageSize") int pageSize);


    List<VoiceMessagePo> getSuccessManualRecord(Map<String, Object> map);

    List<String> getLastRecord(List<Map<String, Object>> list);


    /**
     * 获取待5分钟检查的数据
     * @author: saiuna
     * @Date: 2020/11/24  14:06
     */
    List<VoiceMessagePo> getVoiceReordResult();

    VoiceMessagePo getLastMessage(Map<String, Object> paramsMap);

    Integer updateVoiceMessageByMap(Map<String, Object> params);

    void deleteByImeis(@Param("imeis") List<String> imeis);
}