package com.swd.ljdw.multimedia.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 通道模板表
 * </p>
 *
 * @author ch
 * @since 2025-11-24
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("t_channel_template")
public class ChannelTemplateEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Integer id;

    @TableField("channelName")
    private Integer channelName;

    @TableField("channelNumber")
    private Integer channelNumber;

    @TableField("isChecked")
    private String isChecked;

    @TableField("playBackChecked")
    private String playBackChecked;

    @TableField("createTime")
    private LocalDateTime createTime;
}
