package com.swd.ljdw.multimedia.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 设备功能通道表
 * </p>
 *
 * @author ch
 * @since 2025-11-24
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("t_function_channel")
public class FunctionChannelEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Integer id;

    /**
     * 功能id
     */
    @TableField("function_id")
    private Integer functionId;

    /**
     * 通道id
     */
    @TableField("channel_id")
    private Long channelId;
}
