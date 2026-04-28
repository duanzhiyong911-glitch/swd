package com.swd.ljdw.user.entity.pojo.query;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

public class UserListReq extends CommonBaseReq {
    /** 用户姓名 */
    @ApiModelProperty(value = "用户姓名")
    private String userName;

    /** 用户昵称 */
    @ApiModelProperty(value = "用户昵称")
    private String name;

    /**是否禁用*/
    @ApiModelProperty(value = "是否禁用")
    private Boolean available;

    /**是否包含下级*/
    @ApiModelProperty(value = "是否包含下级")
    private Boolean subFlag;

    @ApiModelProperty(value = "目标用户编号")
    private Long targetUserId;

    @ApiModelProperty(value = "userIds")
    private List<Long> userIds;


    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }

    public Boolean getSubFlag() {
        return subFlag;
    }

    public void setSubFlag(Boolean subFlag) {
        this.subFlag = subFlag;
    }

    public List<Long> getUserIds() {
        return userIds;
    }

    public void setUserIds(List<Long> userIds) {
        this.userIds = userIds;
    }


    public Long getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(Long targetUserId) {
        this.targetUserId = targetUserId;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("UserListReq{");
        sb.append("userName='").append(userName).append('\'');
        sb.append(", name='").append(name).append('\'');
        sb.append(", available=").append(available);
        sb.append(", subFlag=").append(subFlag);
        sb.append('}');
        return sb.toString();
    }
}
