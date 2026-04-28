package com.swd.ljdw.multimedia.mapper.sharding;

import com.swd.ljdw.multimedia.entity.dto.Voice;
import com.swd.ljdw.multimedia.entity.dto.VoiceCountDto;
import com.swd.ljdw.multimedia.entity.dto.VoiceDeletedDto;
import com.swd.ljdw.multimedia.entity.dto.VoiceDto;
import com.swd.ljdw.multimedia.entity.po.VoicePo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Mapper
@Component
@Qualifier(value = "shardingDataSource")
public interface VoiceDao {

    /**
     * 根据时间和状态查询
     *
     * @param params
     * @return
     */
    List<VoicePo> getByRecTimeAndState(Map<String, Object> params);

    /**
     * 根据时间查询
     *
     * @author: saiuna
     * @Date: 2020/11/27  10:39
     */
    List<VoicePo> getBaseVoiceByMap(Map<String, Object> params);

    /***
     * 获取前n条
     * @param params
     * @return
     */
    List<VoicePo> getTopByByMap(Map<String, Object> params);


    Integer getBaseVoiceByMapCount(Map<String, Object> params);


    String getBaseVoiceByUpdateTime(Map<String, Object> params);


    /**
     * 加载语音数据
     *
     * @param voiceId
     * @return
     */
    VoicePo getVoice(Map<String, Object> params);

    /**
     * 更新状态
     *
     * @param params
     */
    void updateState(Map<String, Object> params);

    /**
     * 删除语音
     *
     * @param voiceId
     */
    void del(Map<String, Object> params);

    /**
     * 查询分页总数
     *
     * @param params
     * @return
     */
    Integer queryPageCount(Map<String, Object> params);

    /**
     * 查询分页数据
     *
     * @param params
     * @return
     */
    List<VoicePo> queryPage(Map<String, Object> params);

    /**
     * 根据Imei删除录音
     *
     * @param imei
     */
    void delByImei(String imei);

    /**
     * 根据voiceIds 批量删除
     *
     * @param voiceIds
     * @author: saiuna
     * @Date: 2020/11/23  15:41
     */
    void deleteBatch(@Param("array") List<String> voiceIds);

    int getUnReadCountByImei(@Param("imei") String imei);

    Integer updateReadAll(@Param("imeiArray") List<String> imeiArray);

    int getVoiceCountImei(@Param("imeiArray") List<String> imeiArray);

    List<VoiceCountDto> getUnReadGroupByImeiCount(@Param("imeis") String imeis);

    VoicePo getBaseVoiceById(Map<String, Object> params);

    /**
     * 获取时间区间(左闭右闭)中的第一条录音id
     *
     * @param imei      设备imei号
     * @param startTime 起始时间
     * @param endTime   截止时间
     * @param voiceQuality 录音品质：0.普通录音 1.高清录音
     * @return VoiceId
     * @date 2022/02/10
     * @author LiuYadai
     */
    String getFirstVoiceId(@Param("imei") String imei, @Param("startTime") String startTime, @Param("endTime") String endTime, @Param("voiceQuality") Integer voiceQuality);

	/**
	 * 查询startTime-endTime区间内最新的pageSize条数据
	 *
	 * @param voiceDto  录音入参
	 * @return List<Voice>
	 * @date 2022/02/10
	 * @author LiuYadai
	 */
	List<VoicePo> getTopListByImeiTime(VoiceDto voiceDto);

    /**
     * 查询startTime-recTime（voiceId对应的）区间内最新的pageSize条数据
     *
     * @param voiceDto  录音入参
     * @return List<Voice>
     * @date 2022/02/10
     * @author LiuYadai
     */
    List<VoicePo> getListBeforeVoiceId(VoiceDto voiceDto);

    /**
     * 查询recTime（voiceId对应的）-endTime区间内最早的pageSize条数据
     *
     * @param voiceDto 录音入参
     * @return List<Voice>
     * @date 2022/02/10
     * @author LiuYadai
     */
    List<VoicePo> getListAfterVoiceId(VoiceDto voiceDto);

    /**
     * 查询recTime（voiceId对应的）-endTime区间内最早的pageSize条数据，包含当前VoiceId对应的数据
     *
     * @param voiceDto 录音入参
     * @return List<Voice>
     * @date 2022/02/10
     * @author LiuYadai
     */
    List<VoicePo> getListAfterVoiceIdContainSelf(VoiceDto voiceDto);

    /**
     * 删除录音
     * @param imei         imei
     * @param voiceQuality 录音品质
     */
    void delByImeiAndQuality(@Param("imei") String imei, @Param("voiceQuality") Integer voiceQuality);


    /**
     * 根据imei获取录音
     * @param imei         imei
     * @param voiceQuality 录音品质
     * @return Voice
     */
    List<Voice> getByImeiAndQuality(@Param("imei") String imei, @Param("voiceQuality") Integer voiceQuality);

    /**
     * 获取逻辑删除录音
     * @param voiceDeletedDto 录音删除dto
     * @return Voice
     */
    List<Voice> getDeletedVoiceList(VoiceDeletedDto voiceDeletedDto);

    /**
     * 更新录音逻辑删除
     * @param imei imei
     * @param deleted 逻辑删除：1.是 0.否
     */
    void updateDeleted(@Param("imei") String imei, @Param("deleted") Integer deleted);

    VoicePo getVoiceOneByMap(Map<String, Object> temp);

    /**
     * 插入
     * @param voice
     */
    void insert(Voice voice);


    List<Voice> getGeneralVoiceUrl(@Param("imei") String imei, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);


    int updateUrl(Map<String, Object> params);

    /**
     * 逻辑删除录音
     * @param voiceId 录音id
     */
    void logicalDelete(Map<String, Object> params);

    void deleteVoiceByImeis(@Param("imeis") List<String> imeis, @Param("startTime") Date startTime);

    /**
     * 获取录音列表
     * @param params
     * @return
     */
    List<VoicePo> getVoiceListByVoiceIds(Map<String, Object> params);

    void updateDel(Map<String, Object> stringObjectMap);

    /**
     * 通过requestId查询录音
     * @param voiceDto
     * @return
     */
    List<VoicePo> getVoiceListByImeiAndRequestId(VoiceDto voiceDto);

    String recTimeByVoiceIdAndImei(@Param("voiceId") String voiceId,@Param("imei") String imei);

    void delByImeis(@Param("imeis") List<String> imeis);
}
