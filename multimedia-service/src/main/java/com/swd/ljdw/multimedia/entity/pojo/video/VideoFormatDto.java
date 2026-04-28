package com.swd.ljdw.multimedia.entity.pojo.video;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VideoFormatDto {
    // 任务id
    private String id;
    // 设备imei号
    private String stream_id;
    // 通道id
    private Integer channel_id;
    // 视频开始时间
    private String start_time;
    // 视频结束时间
    private String end_time;
    // 视频原始格式，V7默认为"ts"
    private String input_format;
    // 视频目标格式，V7默认为"mp4"
    private String output_format;
    // 视频地址
    private String path;
    // 回调地址
    private String webhook_host;
    // 回调端口
    private Integer webhook_port;
    // 回调路径
    private String webhook_url;
}
