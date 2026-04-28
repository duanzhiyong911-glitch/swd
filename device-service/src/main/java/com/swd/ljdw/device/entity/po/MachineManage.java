package com.swd.ljdw.device.entity.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 设备管理
 * @Author ZCone
 * @Since 2022/5/13 13:49
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class MachineManage {

    /**
     * 主键id
     */
    private Long id;

    /**
     * 设备名称
     */
    private String machineName;

    /**
     * 图片地址
     */
    private String imageUrl;

    /**
     * 协议
     */
    private String agreement;

    /**
     * 服务器
     */
    private String server;

    /**
     * 备注
     */
    private String remark;

    /**
     * 序列号
     */
    private Integer sort;

    /**
     * 创建时间
     */
    private String createTime;

    /**
     * 更新时间
     */
    private String updateTime;
}
