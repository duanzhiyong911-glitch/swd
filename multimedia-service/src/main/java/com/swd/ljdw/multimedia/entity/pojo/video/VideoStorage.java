package com.swd.ljdw.multimedia.entity.pojo.video;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Description VideoStorage
 * @Author wangyi
 * @Date 2024-11-02
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class VideoStorage implements Serializable {
    
    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private String id;
    /**
     * 设备id
     */
    @ApiModelProperty("设备id")
    private Long deviceId;
    /**
     * 通道号
     */
    @ApiModelProperty("通道号")
    private Integer channelNumber;
    /**
     * 开始时间
     */
    @ApiModelProperty("开始时间")
    private String startTime;
    /**
     * 结束时间
     */
    @ApiModelProperty("结束时间")
    private String endTime;
    /**
     * 时长，单位：s
     */
    @ApiModelProperty("时长，单位：s")
    private Long durationTime;
    /**
     * 文件大小, 单位：byte
     */
    @ApiModelProperty("文件大小, 单位：byte")
    private Long fileSize;
    /**
     * 文件格式
     */
    @ApiModelProperty("文件格式")
    private String fileFormat;
    /**
     * 文件上传状态（上传中/已取消/上传失败/上传成功）
     */
    @ApiModelProperty("文件上传状态（0:上传中/1:已取消/2:上传失败/3:上传成功）")
    private Integer downloadStatus;
    /**
     * 信息，主要记录失败原因
     */
    @ApiModelProperty("信息，主要记录失败原因")
    private String message;
    /**
     * 用户id
     */
    @ApiModelProperty("用户id")
    private Long fkId;
    
    /** 用户类型  1:组织  2:部门  3:成员  4:设备  5:C端 */
    @ApiModelProperty("用户类型  1:组织  2:部门  3:成员  4:设备  5:C端")
    private Integer fkIdType;
    
    /** 组织id */
    @ApiModelProperty("组织id")
    private Long entId;
    
    /**
     * 下载地址
     */
    @ApiModelProperty("下载地址")
    private String downloadUrl;
    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private String createTime;
    /**
     * 修改时间
     */
    @ApiModelProperty("创建时间")
    private String updateTime;
    @ApiModelProperty("平台指令流水号")
    private String serNo;
    @ApiModelProperty("设备指令流水号")
    private Integer downFlowId;
    @ApiModelProperty("是否删除: 0.否 1.是")
    private Integer deleted;
}
