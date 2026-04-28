package com.swd.ljdw.alarm.entity.dto.mq;

import java.io.Serializable;

public class EmailUserDto implements Serializable {
    private static final long serialVersionUID = -5782942716438633254L;
    private Long userId;
    /** 用户姓名 */
    private String userName;

    /** 用户显示名称 */
    private String name;

    /** 用户类型 */
    private Integer userType;

    /**校验码*/
    private String code;
    private String email;
    /**
     * 语言类型
     */
    private String lang = "cn";

    public String getLang() {
        return lang;
    }

    public void setLang(String lang) {
        this.lang = lang;
    }

    public EmailUserDto() {
    }

    public EmailUserDto(Long userId, String userName, String name, Integer userType, String email) {
        this.userId = userId;
        this.userName = userName;
        this.name = name;
        this.userType = userType;
        this.email = email;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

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

    public Integer getUserType() {
        return userType;
    }

    public void setUserType(Integer userType) {
        this.userType = userType;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("EmailUser{");
        sb.append("userId=").append(userId);
        sb.append(", userName='").append(userName).append('\'');
        sb.append(", name='").append(name).append('\'');
        sb.append(", userType=").append(userType);
        sb.append(", code='").append(code).append('\'');
        sb.append(", email='").append(email).append('\'');
        sb.append('}');
        return sb.toString();
    }
}
