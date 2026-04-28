package com.swd.ljdw.multimedia.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author ch
 * @since 2024-10-12
 */
@Getter
@Setter
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@TableName("t_voice_merge_log")
public class VoiceMergeLog implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 会话id
     */
    @TableField("session_id")
    private String sessionId;

    /**
     * 录音开始时间
     */
    @TableField("voice_start_time")
    private String voiceStartTime;

    /**
     * 文件名
     */
    @TableField("file_name")
    private String fileName;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private String createTime;

    /**
     * 创建时间
     */
    @TableField("request_id")
    private String requestId;

    /**
     * 录音合并id
     */
    @TableField("voice_id")
    private String voiceId;
}
