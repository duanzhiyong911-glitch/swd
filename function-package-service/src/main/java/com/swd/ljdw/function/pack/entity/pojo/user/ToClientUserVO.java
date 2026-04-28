package com.swd.ljdw.function.pack.entity.pojo.user;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
public class ToClientUserVO {

    @ApiModelProperty(value = "用户id,雪花id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;

    @ApiModelProperty(value = "所属服务商id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long serviceUserId;

    @ApiModelProperty(value = "用户类型")
    private Integer userType;

    @ApiModelProperty(value = "用户姓名")
    private String userName;

    @ApiModelProperty(value = "用户显示名称")
    private String name;

    @ApiModelProperty(value = "联系电话")
    private String linkPhone;

    @ApiModelProperty(value = "是否可用：1.是 0.否")
    private Boolean available;

    @ApiModelProperty(value = "谷歌 是否可用 0可用 1不可用")
    private String mapStatus;

    @ApiModelProperty(value = "添加时间", example = "yyyy-MM-dd HH:mm:ss UTC+8")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String createTime;

    @ApiModelProperty(value = "更新时间", example = "yyyy-MM-dd HH:mm:ss UTC+8")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String updateTime;

    @ApiModelProperty(value = "所属服务商")
    private Set<String> ownedServiceProvider;

    @ApiModelProperty(value = "关联好友")
    private Set<String>  associateFriends;

    @ApiModelProperty(value = "最后上线时间", example = "yyyy-MM-dd HH:mm:ss UTC+8")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String lastOnlineTime;

    @ApiModelProperty(hidden = true)
    @JSONField(serialize=false)
    private List<Long> carIds;

    @ApiModelProperty(value = "邮箱")
    private String email;

}
