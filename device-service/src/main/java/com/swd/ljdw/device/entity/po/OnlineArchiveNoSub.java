package com.swd.ljdw.device.entity.po;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 不包含下级
 * @author saiuna
 * @date 2021-01-20 18:41:26
 */
@Data
@TableName(value ="tonlinearchivenosub")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OnlineArchiveNoSub implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long onlineId;
    /**
     * 组织id
     */
    private Long objectId;
    /**
     * 在线数量
     */
    private Integer onlineCount;
    /**
     * 创建时间
     */
    private String createTime;
    /**
     * 对象类型
     */
    private Integer objectType;

}
