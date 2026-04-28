package com.swd.ljdw.user.entity.pojo.vo;

import com.alibaba.fastjson.annotation.JSONField;
import com.swd.ljdw.user.entity.pojo.CarStat;
import com.swd.ljdw.user.entity.pojo.UserFic;
import io.swagger.annotations.ApiModelProperty;

/**
 * 用户Vo
 *
 * @author: saiuna
 * @Date: 2020/11/11  11:12
 */
public class UserVo extends CarStat {
    /**
     * 用户id
     */
    private Long userId;
    /**
     * 父id
     */
    private Long parentId;
    /**
     * 用户类型
     */
    private Integer userType;
    /**
     * 用户姓名
     */
    private String userName;
    /**
     * 密码
     */
    @JSONField(serialize = false)
    private String password;
    /**
     * 加入时间
     */
    private String joinTime;
    /**
     * 更新时间
     */
    private String updateTime;
    /**
     * 用户显示名称
     */
    private String name;
    /**
     * 联系人
     */
    private String linkMan;
    /**
     * 联系电话
     */
    private String linkPhone;
    /**
     * 邮箱
     */
    private String email;
    /**
     * 地址
     */
    private String address;
    /**
     * 头像地址
     */
    private String imageURL;
    /**
     * 代理商充值链接
     */
    private String rechargeURL;
    /**
     * 备注
     */
    private String remark;
    /**
     * token
     */
    private String token;
    /**
     * 相对UTC时间毫秒数
     */
    private Integer timeZoneSecond;
    /**
     * 客户端语言
     */
    private String lang;

    /**
     * 接收子代理商车辆告警 true: 接收， false ：不接收
     */
    private Boolean subAlarm;

    /**
     * 是否专业用户
     */
    private Boolean major;

    /**
     * 虚拟账号
     */
    private UserFic userFic;

    private Integer userFicId;

    private String mobileNumbers;

    private String postcode;

    /**
     * 是否可用 1： 可用 0 禁用
     * @author: saiuna
     * @Date: 2020/11/11  11:13
     */
    private Boolean available;

    private Long entId;

    /**
     * 校验 密码是否123456     1 是   0 否
     */
    private Integer verifyPassword;
    @ApiModelProperty(value = "用户里程单位设置 0.公里km（默认） 1.英里mi")
    private String mileageUnit;
    public String getMileageUnit() {
        return mileageUnit;
    }

    public void setMileageUnit(String mileageUnit) {
        this.mileageUnit = mileageUnit;
    }



    public Integer getVerifyPassword() {
        return verifyPassword;
    }

    public void setVerifyPassword(Integer verifyPassword) {
        this.verifyPassword = verifyPassword;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public Integer getUserType() {
        return userType;
    }

    public void setUserType(Integer userType) {
        this.userType = userType;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getJoinTime() {
        return joinTime;
    }

    public void setJoinTime(String joinTime) {
        this.joinTime = joinTime;
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLinkMan() {
        return linkMan;
    }

    public void setLinkMan(String linkMan) {
        this.linkMan = linkMan;
    }

    public String getLinkPhone() {
        return linkPhone;
    }

    public void setLinkPhone(String linkPhone) {
        this.linkPhone = linkPhone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getImageURL() {
        return imageURL;
    }

    public void setImageURL(String imageURL) {
        this.imageURL = imageURL;
    }

    public String getRechargeURL() {
        return rechargeURL;
    }

    public void setRechargeURL(String rechargeURL) {
        this.rechargeURL = rechargeURL;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Integer getTimeZoneSecond() {
        return timeZoneSecond;
    }

    public void setTimeZoneSecond(Integer timeZoneSecond) {
        this.timeZoneSecond = timeZoneSecond;
    }

    public String getLang() {
        return lang;
    }

    public void setLang(String lang) {
        this.lang = lang;
    }

    public Boolean getSubAlarm() {
        return subAlarm;
    }

    public void setSubAlarm(Boolean subAlarm) {
        this.subAlarm = subAlarm;
    }

    public Boolean getMajor() {
        return major;
    }

    public void setMajor(Boolean major) {
        this.major = major;
    }

    public UserFic getUserFic() {
        return userFic;
    }

    public void setUserFic(UserFic userFic) {
        this.userFic = userFic;
    }

    public Integer getUserFicId() {
        return userFicId;
    }

    public void setUserFicId(Integer userFicId) {
        this.userFicId = userFicId;
    }

    public String getMobileNumbers() {
        return mobileNumbers;
    }

    public void setMobileNumbers(String mobileNumbers) {
        this.mobileNumbers = mobileNumbers;
    }

    public String getPostcode() {
        return postcode;
    }

    public void setPostcode(String postcode) {
        this.postcode = postcode;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return "UserVo{" +
                "userId=" + userId +
                ", parentId=" + parentId +
                ", userType=" + userType +
                ", userName='" + userName + '\'' +
                ", password='" + password + '\'' +
                ", joinTime='" + joinTime + '\'' +
                ", updateTime='" + updateTime + '\'' +
                ", name='" + name + '\'' +
                ", linkMan='" + linkMan + '\'' +
                ", linkPhone='" + linkPhone + '\'' +
                ", email='" + email + '\'' +
                ", address='" + address + '\'' +
                ", imageURL='" + imageURL + '\'' +
                ", rechargeURL='" + rechargeURL + '\'' +
                ", remark='" + remark + '\'' +
                ", token='" + token + '\'' +
                ", timeZoneSecond=" + timeZoneSecond +
                ", lang='" + lang + '\'' +
                ", subAlarm=" + subAlarm +
                ", major=" + major +
                ", userFic=" + userFic +
                ", userFicId=" + userFicId +
                ", mobileNumbers='" + mobileNumbers + '\'' +
                ", postcode='" + postcode + '\'' +
                ", available=" + available +
                '}';
    }
}
