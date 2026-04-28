package com.swd.ljdw.multimedia.entity.dto.req;

/**
 *
 * @author: saiuna
 * @Date: 2020/10/21  17:03
 */
public class UserReqDto {

    private Long userId;

    private Integer userType;

    private String lang;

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

    public String getLang() {
        return lang;
    }

    public void setLang(String lang) {
        this.lang = lang;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("UserReq{");
        sb.append("userId=").append(userId);
        sb.append(", userType=").append(userType);
        sb.append(", lang='").append(lang).append('\'');
        sb.append('}');
        return sb.toString();
    }
}
