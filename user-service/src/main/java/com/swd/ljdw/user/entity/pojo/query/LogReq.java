package com.swd.ljdw.user.entity.pojo.query;

import io.swagger.annotations.ApiModelProperty;

/**
 *
 * @author: saiuna
 * @Date: 2020/9/9  9:23
 */
public class LogReq extends BaseReq {

    @ApiModelProperty(value = "名称")
    private String name;

    /** 模块名称 */
    @ApiModelProperty(value = "模块名称")
    private String moduleTitle;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    /** 用户名 */
    @ApiModelProperty(value = "用户名")
    private String userName;

    @ApiModelProperty(value = "用户编号")
    private Long targetUserId;

    /** 结果*/
    @ApiModelProperty(value = "结果")
    private Boolean success;

    /**库日期*/
    @ApiModelProperty(value = "库日期")
    private String date;

    @ApiModelProperty(value = "第一个月")
    private String firstMonth;

    @ApiModelProperty(value = "第二个月")
    private String secondMonth;

    @ApiModelProperty(value = "触发时间")
    private String actionName;

    public String getModuleTitle() {
        return moduleTitle;
    }

    public void setModuleTitle(String moduleTitle) {
        this.moduleTitle = moduleTitle;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getFirstMonth() {
        return firstMonth;
    }

    public void setFirstMonth(String firstMonth) {
        this.firstMonth = firstMonth;
    }

    public String getSecondMonth() {
        return secondMonth;
    }

    public void setSecondMonth(String secondMonth) {
        this.secondMonth = secondMonth;
    }

    public Long getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(Long targetUserId) {
        this.targetUserId = targetUserId;
    }

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public String getActionName() {
        return actionName;
    }

    public void setActionName(String actionName) {
        this.actionName = actionName;
    }

    @Override
    public String toString() {
        return "LogReq{" +
                "moduleTitle='" + moduleTitle + '\'' +
                ", userName=" + userName +
                '}';
    }
}
