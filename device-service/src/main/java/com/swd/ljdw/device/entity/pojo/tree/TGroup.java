package com.swd.ljdw.device.entity.pojo.tree;

import lombok.Data;

/**
 * @Description 树组件用户组
 * @Author ZCone
 * @Since 2022/11/2 0:59
 */
@Data
public class TGroup {

    /**
     * 组id（对应userId）
     */
    private Long groupId;

    /**
     * 父id
     */
    private Long parentId;

    /**
     * 状态（暂没用）
     */
    private Integer attr;
}
