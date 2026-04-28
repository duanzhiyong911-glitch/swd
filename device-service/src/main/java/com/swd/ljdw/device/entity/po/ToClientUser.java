package com.swd.ljdw.device.entity.po;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.swd.ljdw.commons.constant.SysConstant;
import com.swd.ljdw.commons.pojo.UserFic;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Objects;

/**
 * @Description C端用户
 * @Author ZCone
 * @Since 2023/1/13 13:59
 */
@Data
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "client_user")
public class ToClientUser {

    @ApiModelProperty(value = "用户id,雪花id")
    @TableField(value = "userId")
    private Long userId;

    @ApiModelProperty(value = "所属服务商id")
    @TableField(value = "serviceUserId")
    private Long serviceUserId;

    @ApiModelProperty(value = "用户类型")
    @TableField(value = "userType")
    private Integer userType;

    @ApiModelProperty(value = "用户姓名")
    @TableField(value = "userName")
    private String userName;

    @ApiModelProperty(value = "密码")
    @TableField(value = "password")
    @JSONField(serialize=false)
    private String password;

    @ApiModelProperty(value = "用户显示名称")
    @TableField(value = "name")
    private String name;

    @ApiModelProperty(value = "联系人")
    @TableField(value = "linkMan")
    private String linkMan;

    @ApiModelProperty(value = "联系电话")
    @TableField(value = "linkPhone")
    private String linkPhone;

    @ApiModelProperty(value = "邮箱")
    @TableField(value = "email")
    private String email;

    @ApiModelProperty(value = "地址")
    @TableField(value = "address")
    private String address;

    @ApiModelProperty(value = "头像地址")
    @TableField(value = "imageURL")
    private String imageURL;

    @ApiModelProperty(value = "备注")
    @TableField(value = "remark")
    private String remark;

    @ApiModelProperty(value = "token")
    @TableField(exist = false)
    private String token;

    @ApiModelProperty(value = "相对UTC时间秒数")
    @TableField(value = "timeZoneSecond")
    private Integer timeZoneSecond;

    @ApiModelProperty(value = "客户端语言")
    @TableField(value = "lang")
    private String lang;

    @ApiModelProperty(value = "是否可用：1.是 0.否")
    @TableField(value = "available")
    private Boolean available;

    @ApiModelProperty(value = "邀请码")
    @TableField(value = "invitationCode")
    private String invitationCode;

    @ApiModelProperty(value = "谷歌 是否可用 0可用 1不可用")
    @TableField(exist = false)
    private String mapStatus;

    @ApiModelProperty(value = "添加时间", example = "yyyy-MM-dd HH:mm:ss UTC+8")
    @TableField(value = "createTime")
    private String createTime;

    @ApiModelProperty(value = "更新时间", example = "yyyy-MM-dd HH:mm:ss UTC+8")
    @TableField(value = "updateTime")
    private String updateTime;

    @ApiModelProperty(value = "车辆id")
    @TableField(exist = false)
    private Long carId;

    @ApiModelProperty(value = "逻辑删除(0.未删除，1.已删除)")
    @TableField(value = "deleted")
    @TableLogic
    private Integer deleted;

//    @ApiModelProperty(value = "虚拟用户")
//    @TableField(exist = false)
//    private UserFic userFic;

    @ApiModelProperty(value = "手机设备对应的imei")
    @TableField(exist = false)
    private String imei;

    @ApiModelProperty(value = "是否是新用户 0：否 1：是（v1.7）")
    @TableField(value = "newUserFlag")
    private Integer newUserFlag;
    @ApiModelProperty(value = "已绑定微信昵称 （v1.7）")
    @TableField(exist = false)
    private String weChatNickname;
    @ApiModelProperty(value = "已绑定苹果账号 （v1.7）")
    @TableField(exist = false)
    private String appleAccount;
    @ApiModelProperty(value = "是否设置密码 0：否 1：是（v1.7）")
    @TableField(exist = false)
    private Integer setPasswordFlag;
    @ApiModelProperty(value = "是否进入我 0：否 1：是")
    @TableField(exist = false)
    private Integer isAlwaysSelectSelf;


    // 20231123 修改  获取语言先从 header 拿 没有 就用user默认 lang 在没有就默认
    public String getLang() {
        ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String lang = this.lang;
        if (Objects.nonNull(servletRequestAttributes)) {
            lang = (StrUtil.isBlank(servletRequestAttributes.getRequest().getHeader("Accept-Language")) || servletRequestAttributes.getRequest().getHeader("Accept-Language").length()>20) ?this.lang: servletRequestAttributes.getRequest().getHeader("Accept-Language") ;
            if (StrUtil.isBlank(lang)) {
                lang = Objects.equals(SysConstant.PROFILE_ABROAD, System.getenv("spring.profiles.active")) ? "en" : "cn";
            }
        }
        return lang;
    }
}
