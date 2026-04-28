package com.swd.ljdw.multimedia.service;


import com.swd.ljdw.multimedia.entity.dto.Voice;
import com.swd.ljdw.multimedia.entity.dto.VoiceCountDto;
import com.swd.ljdw.multimedia.entity.dto.VoiceDeletedDto;
import com.swd.ljdw.multimedia.entity.dto.VoiceDto;
import com.swd.ljdw.multimedia.entity.dto.VoiceExistDto;
import com.swd.ljdw.multimedia.entity.dto.VoiceMessageOverviewDto;
import com.swd.ljdw.multimedia.entity.dto.req.VoiceReqDto;
import com.swd.ljdw.multimedia.entity.po.VoicePo;
import com.swd.ljdw.multimedia.entity.pojo.VoiceShareVo;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 语音service
 * @author Leon
 * 2018年5月23日 上午10:51:52
 */
public interface VoiceService {  
	/**
	 * 根据时间和状态查询
	 * @param imei
	 * @param startTime
	 * @param endTime
	 * @param state
	 * @return
	 */
	List<VoicePo> getByRecTimeAndState(String imei, String startTime, String endTime, Integer state);
	
	/**
	 * 加载语音数据
	 * @param voiceId
	 * @return
	 */
	VoicePo getVoice(String voiceId);


    /**
	 * 更新状态
	 * @param voiceId
	 * @param state
	 */
	void updateState(String voiceId,Integer state);
	
	/**
	 * 删除语音
	 * @param voiceId
	 */
	void del(String voiceId);
	
	/**
	 * 查询分页总数
	 * @param imei
	 * @param startTime
	 * @param endTime
	 * @param state
	 * @return
	 */
	Integer queryPageCount(String imei,String startTime,String endTime,Integer state);

	/**
	 * 查询分页总数
	 *
	 * @param imei
	 * @param startTime
	 * @param endTime
	 * @param state
	 * @param deletedState
	 * @return
	 */
	Integer queryPageCount(String imei, String startTime, String endTime, Integer state, Integer deletedState);

	/**
	 * 查询分页数据
	 * @param imei
	 * @param startTime
	 * @param endTime
	 * @param state
	 * @param rowCount
	 * @param pageNO
	 * @return
	 */
	List<VoicePo> queryPage(String imei, String startTime, String endTime, Integer state, Integer rowCount, Integer pageNO);
	/**
	 * 查询分页数据
	 *
	 * @param imei
	 * @param startTime
	 * @param endTime
	 * @param state
	 * @param rowCount
	 * @param pageNO
	 * @param deletedState
	 * @return
	 */
	List<VoicePo> queryPage(String imei, String startTime, String endTime, Integer state, Integer rowCount, Integer pageNO, Integer deletedState);

	/**
	 * 根据 imei删除 录音
	 * @param imei
	 */
    void delByImei(String imei);

    /**
     * 根据 voiceId 删除录音
     * @author: saiuna
     * @Date: 2020/11/23  15:40
     * @param voiceIds
     */
    void deleteBatch(List<String> voiceIds);

    /**
     * 获取未读数量
     * @author: saiuna
     * @Date: 2020/11/24  10:43
     */
	int getUnReadCountByImei(String imei);

	Integer updateReadAll(List<String> imeiArray);

	List<VoiceCountDto> getUnReadGroupByImeiCount(VoiceMessageOverviewDto overview);

	VoicePo getBaseVoiceById(String voiceId);

	@Deprecated
    List<VoicePo> getBaseVoiceByMap(VoiceReqDto voiceReqDto);

    Integer getBaseVoiceByMapCount(VoiceReqDto voiceReqDto);

	String getBaseVoiceByUpdateTime(VoiceReqDto voiceReqDto);


	/***
	 * 获取前n条
	 */
	List<VoicePo> getTopByByMap(VoiceReqDto voiceReqDto);

	/**
	 * 获取存在录音的日期
	 * @param voiceDto	录音入参
	 * @param millisecond 用户所在时区相对UTC时间秒数
	 * @date 2022/02/10
	 * @author LiuYadai
	 * @return voiceId
	 */
	List<VoiceExistDto> getVoiceExistVoDays(VoiceDto voiceDto, Integer millisecond);

	/**
	 * 按时间分页查询历史录音
	 * @param voiceDto 查询入参
	 * @date 2022/02/10
	 * @author LiuYadai
	 * @return List<Voice>
	 */
	List<VoicePo> queryVoiceListByVoiceDto(VoiceDto voiceDto);

	/**
	 * 获取计算后的录音时长
	 * @param voicePo 录音
	 * @return Integer
	 */
	void getCalcDuration(VoicePo voicePo);

	/**
	 * 删除录音
	 * @param imei         imei
	 * @param voiceQuality 录音品质
	 */
	void delByImeiAndQuality(String imei, Integer voiceQuality);


	/**
	 * 根据imei获取录音
	 * @param imei         imei
	 * @param voiceQuality 录音品质
	 * @return Voice
	 */
	List<Voice> getByImeiAndQuality(String imei, Integer voiceQuality);

	/**
	 * 逻辑删除录音
	 * @param voiceId 录音id
	 */
	void logicalDelete(String voiceId);

	/**
	 * 获取逻辑删除录音
	 * @param voiceDeletedDto 录音删除dto
	 * @return Voice
	 */
	List<Voice> getDeletedVoiceList(VoiceDeletedDto voiceDeletedDto);

	/**
	 * 更新录音逻辑删除
	 * @param carId 设备id
	 * @param deleted 逻辑删除：1.是 0.否
	 */
	void updateDeleted(Long carId, Integer deleted);

	List<VoiceShareVo> voiceShare(List<String> voices);

	/**
	 * 获取指定时间内 最新的录音文件
	 * @author: saiuna
	 * @Date: 2020/11/24  18:38
	 * @return
	 */
	VoicePo getVoiceOneByMap(Map<String, Object> temp);

	void gatewayVoiceInsert(Voice voice);

	void saveVoiceChunk(Voice voice);

	void gatewayVoiceChunkInsert(Voice voice);

	List<Voice> getGeneralVoiceUrl(String imei, LocalDateTime startTime, LocalDateTime endTime);

	void handleAmrVideo(Voice voice);

	boolean handleWavVideo(Voice voice);

	int updateUrl(String url, String voiceId);

	/**
	 * 逻辑删除录音文件
	 * @param imeis
	 * @param startTime
	 */
	void deleteVoiceByImeis(List<String> imeis, Date startTime);

	void insert(Voice voice);

	/**
	 * 获取录音列表
	 * @param voiceIds
	 * @return
	 */
	List<VoicePo> getVoiceListByVoiceIds(List<String> voiceIds,String imei);

	void updateDelBatch(List<String> voiceIds);

	void delByImeis(List<String> imeis);
}