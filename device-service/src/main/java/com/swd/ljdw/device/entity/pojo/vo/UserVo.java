package com.swd.ljdw.device.entity.pojo.vo;

import com.alibaba.fastjson.annotation.JSONField;
import com.swd.ljdw.commons.pojo.UserFic;
import com.swd.ljdw.device.entity.pojo.CarStat;
import lombok.Data;
import lombok.ToString;

/**
 * 用户Vo
 *
 * @author: saiuna
 * @Date: 2020/11/11  11:12
 */
@Data
@ToString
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

}
