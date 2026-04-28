package com.swd.ljdw.device.entity.pojo.vo;

import io.swagger.annotations.ApiModelProperty;

/**
 * 意见反馈Vo
 *
 * @author: saiuna
 * @Date: 2020/12/17  15:17
 */
public class FeedbackVo {

    @ApiModelProperty(value = "意见反馈编号")
    private Integer feedbackId;

    @ApiModelProperty(value = "回复内容，富文本")
    private String content;

    @ApiModelProperty(value = "状态，0：未处理；1：处理中；2：已处理；3：感谢反馈；4：不予处理")
    private Integer state;


    public Integer getFeedbackId() {
        return feedbackId;
    }

    public void setFeedbackId(Integer feedbackId) {
        this.feedbackId = feedbackId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getState() {
        return state;
    }

    public void setState(Integer state) {
        this.state = state;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("FeedbackVo{");
        sb.append("feedbackId=").append(feedbackId);
        sb.append(", content='").append(content).append('\'');
        sb.append(", state=").append(state);
        sb.append('}');
        return sb.toString();
    }
}
