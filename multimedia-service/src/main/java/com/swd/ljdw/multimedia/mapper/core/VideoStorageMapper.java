package com.swd.ljdw.multimedia.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorage;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorageListReq;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * @Description VideoStorageMapper
 * @Author wangyi
 * @Date 2024-11-02
 */
public interface VideoStorageMapper extends BaseMapper<VideoStorage> {
    // 查找准确记录
    List<VideoStorage> getByParam(@Param("deviceId")Long deviceId,
                                  @Param("channelNumber")Integer channelNumber,
                                  @Param("startTime")String startTime,
                                  @Param("endTime")String endTime);
    
    List<String> selectSuccessPath();
    
    List<Long> getExitCarIds(VideoStorageListReq req);
    
    IPage<VideoStorage> getByParamJoin(@Param("page") Page<VideoStorage> queryPage, @Param("req") VideoStorageListReq req);
}
