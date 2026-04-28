package com.swd.ljdw.api.pojo.user.feedbackreplydto;

import java.io.Serializable;

/**
 *  tFeedbackReply 反馈回复
 * @author: saiuna
 * @Date: 2020/12/14  11:56
 */
public class FeedbackReplyResDto implements Serializable {
    private Integer replyId;

    private Integer feedbackId;

    /**
     * 接收人
     */
    private Long receiverUserId;

    private Integer receiverUserType;

    /**
     * 回复内容 富文本
     */
    private String content;

    /**
     * 创建时间
     */
    private String createTime;

    private Boolean readFlag;

    private String title;

    /**
     * 2 已处理-感谢反馈， 3： 已处理 -自定义回复
     */
    private Integer type;

    /**提交时间（反馈时间）*/
    private String commitTime;


    private static final long serialVersionUID = 1L;

    public Integer getReplyId() {
        return replyId;
    }

    public void setReplyId(Integer replyId) {
        this.replyId = replyId;
    }

    public Integer getFeedbackId() {
        return feedbackId;
    }

    public void setFeedbackId(Integer feedbackId) {
        this.feedbackId = feedbackId;
    }


    public Long getReceiverUserId() {
        return receiverUserId;
    }

    public void setReceiverUserId(Long receiverUserId) {
        this.receiverUserId = receiverUserId;
    }

    public Integer getReceiverUserType() {
        return receiverUserType;
    }

    public void setReceiverUserType(Integer receiverUserType) {
        this.receiverUserType = receiverUserType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public Boolean getReadFlag() {
        return readFlag;
    }

    public void setReadFlag(Boolean readFlag) {
        this.readFlag = readFlag;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }


    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getCommitTime() {
        return commitTime;
    }

    public void setCommitTime(String commitTime) {
        this.commitTime = commitTime;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("FeedbackReply{");
        sb.append("replyId=").append(replyId);
        sb.append(", feedbackId=").append(feedbackId);
        sb.append(", receiverUserId=").append(receiverUserId);
        sb.append(", receiverUserType='").append(receiverUserType).append('\'');
        sb.append(", content='").append(content).append('\'');
        sb.append(", createTime='").append(createTime).append('\'');
        sb.append(", readFlag=").append(readFlag);
        sb.append(", title=").append(title);
        sb.append(", commitTime=").append(commitTime);
        sb.append('}');
        return sb.toString();
    }
}