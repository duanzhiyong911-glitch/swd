package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.pojo.multimedia.RemoteVideoDataUsageQueryReq;
import com.swd.ljdw.api.pojo.multimedia.RemoteVideoDataUsageVo;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.req.VideoDataMsgReq;
import com.swd.ljdw.device.entity.dto.res.VideoDataUsageVo;

import java.util.List;

/**
 * @author lrk
 * @date 2025/5/12
 */
public interface VideoDataService {

    /**
     * 消息中心 - 分页查询设备流量情况
     */
    Page<VideoDataUsageVo> videoDataMsgPageList(TokenUser user, VideoDataMsgReq req);

    List<RemoteVideoDataUsageVo> queryMachineDataUsage(RemoteVideoDataUsageQueryReq req);

    /**
     * 执行日统计、月统计
     * <p>
     * 日统计从流量明细表归档；月统计从日统计表归档
     *
     * @param detailTime 流量明细时间
     */
    void statDayAndMonth(List<Long> carIds, String detailTime);

}
