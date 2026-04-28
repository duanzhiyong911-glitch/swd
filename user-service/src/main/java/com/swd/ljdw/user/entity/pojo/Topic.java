package com.swd.ljdw.user.entity.pojo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * 热点问题
 * @author: saiuna
 * @Date: 2020/12/14  10:16
 */
@ApiModel(description = "热点问题")
public class Topic implements Serializable {
    @ApiModelProperty(value = "热点问题id", example = "123")
    private Long topicId;

    @ApiModelProperty(value = "标题", example = "如何安装Java")
    private String title;

    @ApiModelProperty(value = "富文本内容", example = "这是一篇安装Java的教程")
    private String content;

    @ApiModelProperty(value = "操作人id", example = "456")
    private Long userId;

    @ApiModelProperty(value = "用户类型", example = "1")
    private Integer userType;

    @ApiModelProperty(value = "创建时间", example = "2023-04-19 10:00:00")
    private String createTime;

    @ApiModelProperty(value = "更新时间", example = "2023-04-19 10:30:00")
    private String updateTime;

    @ApiModelProperty(value = "排序", example = "0")
    private Integer orderNum;

    @ApiModelProperty(value = "是否展示", example = "true")
    private Boolean showStatu;

    @ApiModelProperty(value = "语言", example = "en_US")
    private String lang;

    @ApiModelProperty(value = "类型", example = "1")
    private Integer topicType;

    @ApiModelProperty(value = "有用数", example = "10")
    private Integer useful;

    @ApiModelProperty(value = "无用数", example = "5")
    private Integer useless;

    @ApiModelProperty(value = "点击数", example = "20")
    private Integer clickNum;

    @ApiModelProperty(value = "是否为热点", example = "true")
    private Boolean hotFlag;


    private static final long serialVersionUID = 1L;

    public Long getTopicId() {
        return topicId;
    }

    public void setTopicId(Long topicId) {
        this.topicId = topicId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getUserType() {
        return userType;
    }

    public void setUserType(Integer userType) {
        this.userType = userType;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }

    public Integer getOrderNum() {
        return orderNum;
    }

    public void setOrderNum(Integer orderNum) {
        this.orderNum = orderNum;
    }

    public Boolean getShowStatu() {
        return showStatu;
    }

    public void setShowStatu(Boolean showStatu) {
        this.showStatu = showStatu;
    }

    public String getLang() {
        return lang;
    }

    public void setLang(String lang) {
        this.lang = lang;
    }

    public Integer getTopicType() {
        return topicType;
    }

    public void setTopicType(Integer topicType) {
        this.topicType = topicType;
    }

    public Integer getClickNum() {
        return clickNum;
    }

    public void setClickNum(Integer clickNum) {
        this.clickNum = clickNum;
    }

    public Boolean getHotFlag() {
        return hotFlag;
    }

    public void setHotFlag(Boolean hotFlag) {
        this.hotFlag = hotFlag;
    }
    public Integer getUseful() {
        return useful;
    }

    public void setUseful(Integer useful) {
        this.useful = useful;
    }

    public Integer getUseless() {
        return useless;
    }

    public void setUseless(Integer useless) {
        this.useless = useless;
    }
    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("Topic{");
        sb.append("topicId=").append(topicId);
        sb.append(", title='").append(title).append('\'');
        sb.append(", content='").append(content).append('\'');
        sb.append(", userId=").append(userId);
        sb.append(", userType=").append(userType);
        sb.append(", createTime='").append(createTime).append('\'');
        sb.append(", updateTime='").append(updateTime).append('\'');
        sb.append(", orderNum=").append(orderNum);
        sb.append(", showStatu=").append(showStatu);
        sb.append(", lang='").append(lang).append('\'');
        sb.append(", topicType=").append(topicType);
        sb.append(", clickNum=").append(clickNum);
        sb.append(", hotFlag=").append(hotFlag);
        sb.append('}');
        return sb.toString();
    }
}