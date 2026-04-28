package com.swd.ljdw.general.entity.api.user;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 用户Vo
 *
 * @author: saiuna
 * @Date: 2020/11/11  11:12
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "UserVo", description = "用户VO")
public class UserVo extends CarStat {

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "父ID")
    private Long parentId;

    @ApiModelProperty(value = "用户类型 (0:管理员, 1:经销商, 2:用户, 3:物流用户, 4:租赁用户," +
            " 5:车辆用户, 6:风控用户, 7:汽车金融用户, 8:C端服务商, 9:C端手机用户, 10:定制用户, 999:虚拟用户)")
    private Integer userType;

    @ApiModelProperty(value = "登录账号名")
    private String userName;

    @ApiModelProperty(value = "密码")
    @JSONField(serialize = false)
    private String password;

    @ApiModelProperty(value = "加入时间")
    private String joinTime;

    @ApiModelProperty(value = "更新时间")
    private String updateTime;

    @ApiModelProperty(value = "用户名称")
    private String name;

    @ApiModelProperty(value = "联系人")
    private String linkMan;

    @ApiModelProperty(value = "联系电话")
    private String linkPhone;

    @ApiModelProperty(value = "邮箱")
    private String email;

    @ApiModelProperty(value = "地址")
    private String address;

    @ApiModelProperty(value = "头像地址")
    private String imageURL;

    @ApiModelProperty(value = "代理商充值链接")
    private String rechargeURL;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "token")
    private String token;

    @ApiModelProperty(value = "相对UTC时间秒数")
    private Integer timeZoneSecond;

    @ApiModelProperty(value = "客户端语言")
    private String lang;

    @ApiModelProperty(value = "接收子代理商车辆告警 true: 接收， false: 不接收")
    private Boolean subAlarm;

    @ApiModelProperty(value = "是否专业用户")
    private Boolean major;

    @ApiModelProperty(value = "虚拟账号")
    private UserFic userFic;

    @ApiModelProperty(value = "虚拟账号id")
    private Integer userFicId;

    @ApiModelProperty(value = "Mobile Numbers")
    private String mobileNumbers;

    @ApiModelProperty(value = "postcode")
    private String postcode;

    /**
     * 是否可用 1： 可用 0 禁用
     * @author: saiuna
     * @Date: 2020/11/11  11:13
     */
    @ApiModelProperty(value = "是否可用 1：可用 0：禁用")
    private Boolean available;

    @ApiModelProperty(value = "校验密码是否123456 1是 0否")
    private Integer verifyPassword;

    @ApiModelProperty(value = "用户里程单位设置 0.公里km（默认） 1.英里mi")
    private String mileageUnit;

    @ApiModelProperty(value = "时间制")
    private String timeScale;
}
