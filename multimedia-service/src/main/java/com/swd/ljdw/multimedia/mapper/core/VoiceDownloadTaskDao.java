package com.swd.ljdw.multimedia.mapper.core;

import com.swd.ljdw.multimedia.entity.po.VoiceDownloadTaskPo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author LSY
 * @since 2023/6/30
 */
@Mapper
@Component
public interface VoiceDownloadTaskDao {

    void update(VoiceDownloadTaskPo voiceDownloadTask);

    void deleteBefore(LocalDateTime before);

    List<VoiceDownloadTaskPo> getList(@Param("carId") Long carId, @Param("taskId") Long taskId);

    void insert(VoiceDownloadTaskPo voiceDownloadTask);

    VoiceDownloadTaskPo getById(Long taskId);

    void deleteById(Long taskId);
}
