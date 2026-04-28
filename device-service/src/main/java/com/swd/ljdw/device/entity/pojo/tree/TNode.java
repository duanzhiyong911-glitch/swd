package com.swd.ljdw.device.entity.pojo.tree;

import lombok.Data;

/**
 * @Description 树组件用户-设备分组
 * @Author ZCone
 * @Since 2022/11/2 1:01
 */
@Data
public class TNode {

    /**
     * 节点id（对应carId）
     */
    private Long nodeId;

    /**
     * 组id（对应userId）
     */
    private Long groupId;

    /**
     * 状态（对应设备状态）
     */
    private Integer attr;
}
