package com.swd.ljdw.function.pack.entity.pojo.function;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @ClassName ToClientFunctionDetail
 * @Author wuyz
 * @Date 2022/11/24 13:57
 **/
@Deprecated
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ToClientFunctionDetail {
    /**
     *功能详情id
     */
    private Long detailId;
    /**
     *功能id
     */
    private Long funcId;
    /**
     *录音总时长
     */
    private Long voiceTotalTime;
    /**
     *录音已用时长
     */
    private Long voiceUsedTime;
    /**
     *轨迹可查天数
     */
    private Integer trackUsedDay;
    /**
     *定位间隔
     */
    private Integer pointInterval;
    /**
     *指令列表
     */
    private String instructionList;
    /**
     *创建时间
     */
    private Date createTime;
    /**
     *更新时间
     */
    private Date updateTime;
    /**
     * 高清录音总时长
     */
    private Long hdVoiceTotalTime;
    /**
     * 高清录音已用时长
     */
    private Long hdVoiceUsedTime;

    /**
     * 是否无限录音（0.否 1.是）
     */
    private Integer unlimited;
}
