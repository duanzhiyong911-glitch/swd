package com.swd.ljdw.device.entity.dto.mid;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/30 20:53
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("反馈回复实体")
public class FeedbackReplyDto implements Serializable {
    @ApiModelProperty("回复id")
    private Integer replyId;

    @ApiModelProperty("反馈id")
    private Integer feedbackId;

    /**
     * 接收人
     */
    @ApiModelProperty("接收人")
    private Long receiverUserId;

    @ApiModelProperty("接收人类型")
    private Integer receiverUserType;

    /**
     * 回复内容 富文本
     */
    @ApiModelProperty("回复内容")
    private String content;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private String createTime;

    @ApiModelProperty("已读标识")
    private Boolean readFlag;

    @ApiModelProperty("标题")
    private String title;

    /**
     * 2 已处理-感谢反馈， 3： 已处理 -自定义回复
     */
    @ApiModelProperty("2 已处理-感谢反馈， 3： 已处理 -自定义回复")
    private Integer type;

    /**提交时间（反馈时间）*/
    @ApiModelProperty("提交时间（反馈时间）")
    private String commitTime;

}
