package com.swd.ljdw.api.pojo.general;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description RemoteVideoFormatCallBackDto
 * @Author wangyi
 * @Date 2025-02-08
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RemoteVideoFormatCallBackDto {
    // 任务id
    private String id;
    // 设备imei号（未驼峰，因ftp服务器回调原因）
    private String deviceid;
    // 通道id
    private Integer channelNumber;
    // 视频开始时间
    private String startTime;
    // 视频结束时间
    private String endTime;
    // 下载地址
    private String downloadUrl;
    // 格式转换结果
    private String formatResult;
    // 文件大小, 单位：byte
    private Long fileSize;
}
