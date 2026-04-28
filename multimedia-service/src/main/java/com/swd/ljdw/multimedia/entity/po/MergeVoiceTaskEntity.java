package com.swd.ljdw.multimedia.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 *
 * </p>
 *
 * @author ch
 * @since 2024-09-02
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("t_merge_voice_task")
@ApiModel(value = "MergeVoiceTaskEntity对象", description = "")
public class MergeVoiceTaskEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("任务id")
    @TableId(value = "task_id", type = IdType.AUTO)
    private Long taskId;

    @ApiModelProperty("任务名称")
    @TableField("task_name")
    private String taskName;

    @ApiModelProperty("用户id")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty("imei")
    @TableField("imei")
    private String imei;


    @ApiModelProperty("录音包数量")
    @TableField("voice_count")
    private Integer voiceCount;

    @ApiModelProperty("录音包id")
    @TableField("voice_ids")
    private String voiceIds;

    @ApiModelProperty("任务状态， 0： 待执行， 1： 执行中， 2： 执行失败， 3：执行成功，4：已取消")
    @TableField("state")
    private Integer state;

    @ApiModelProperty("文件地址")
    @TableField("url")
    private String url;

    @ApiModelProperty("更新时间")
    @TableField("update_time")
    private Date updateTime;

    @ApiModelProperty("创建时间")
    @TableField("create_time")
    private Date createTime;

    @ApiModelProperty("是否删除 0 未删除  1 删除")
    @TableField("del_flag")
    @TableLogic
    private Integer delFlag;

    @ApiModelProperty("备注")
    @TableField("remark")
    private String remark;

}
