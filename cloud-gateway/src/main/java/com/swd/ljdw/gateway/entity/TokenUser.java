package com.swd.ljdw.gateway.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TokenUser {

    /** 登录用户类型：1.saas 2.单设备 3.c端 */
    private Integer userType;
    /** 用户id */
    private Long userId;
    /** 登录名 */
    private String userName;
    /** 登录密码 */
    private String password;
    /** 企业id */
    private Long entId;
    /** 昵称 */
    private String nickName;
    /** 手机号码 */
    private String phone;
    /** 联系人 */
    private String linkMan;
    /** 邮箱 */
    private String email;
    /** 地址 */
    private String address;
    /** 邮政编码 */
    private String postcode;
    /** 头像链接 */
    private String imageUrl;
    /** 备注 */
    private String remark;
    /** 状态：0.可用 1.停用 */
    private Integer status;
    /** 时区 */
    private Integer timeZone;
    /** 语言 */
    private String lang;
    /** 角色id，目前是一对一 */
    private Long roleId;
    private Long deptId;

}
