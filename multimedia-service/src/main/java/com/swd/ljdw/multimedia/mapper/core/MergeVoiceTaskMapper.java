package com.swd.ljdw.multimedia.mapper.core;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.swd.ljdw.multimedia.entity.po.MergeVoiceTaskEntity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author ch
 * @since 2024-09-02
 */
@Mapper
public interface MergeVoiceTaskMapper extends BaseMapper<MergeVoiceTaskEntity> {

    @Delete("DELETE FROM t_merge_voice_task WHERE  create_time <= #{params.createTime}")
    int hardDeleteById(@Param("params") Map<String, Object> params);
}
