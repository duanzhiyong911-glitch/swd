package com.swd.ljdw.api.pojo.user.userdto;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.swd.ljdw.commons.constant.SysConstant;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Objects;

/**
 * @author zcone
 */
@Data
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RemoteClientUserVo {

    @ApiModelProperty(value = "用户id,雪花id")
    private Long userId;

    @ApiModelProperty(value = "所属服务商id")
    private Long serviceUserId;

    @ApiModelProperty(value = "用户类型")
    private Integer userType;

    @ApiModelProperty(value = "用户姓名")
    private String userName;
    @ApiModelProperty(value = "姓名")
    private String nickName;

    @ApiModelProperty(value = "密码")
    private String password;

    @ApiModelProperty(value = "用户显示名称")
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

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "token")
    private String token;

    @ApiModelProperty(value = "相对UTC时间秒数")
    private Integer timeZoneSecond;

    @ApiModelProperty(value = "客户端语言")
    private String lang;

    @ApiModelProperty(value = "是否可用：1.是 0.否")
    private Boolean available;

    @ApiModelProperty(value = "邀请码")
    private String invitationCode;

    @ApiModelProperty(value = "谷歌 是否可用 0可用 1不可用")
    private String mapStatus;

    @ApiModelProperty(value = "添加时间", example = "yyyy-MM-dd HH:mm:ss UTC+8")
    private String createTime;

    @ApiModelProperty(value = "更新时间", example = "yyyy-MM-dd HH:mm:ss UTC+8")
    private String updateTime;

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "逻辑删除(0.未删除，1.已删除)")
    private Integer deleted;

//    @ApiModelProperty(value = "虚拟用户")
//    @TableField(exist = false)
//    private UserFic userFic;

    @ApiModelProperty(value = "手机设备对应的imei")
    private String imei;

    @ApiModelProperty(value = "是否是新用户 0：否 1：是（v1.7）")
    private Integer newUserFlag;
    @ApiModelProperty(value = "已绑定微信昵称 （v1.7）")
    private String weChatNickname;
    @ApiModelProperty(value = "已绑定苹果账号 （v1.7）")
    private String appleAccount;
    @ApiModelProperty(value = "是否设置密码 0：否 1：是（v1.7）")
    private Integer setPasswordFlag;
    @ApiModelProperty(value = "是否进入我 0：否 1：是")
    private Integer isAlwaysSelectSelf;

}
