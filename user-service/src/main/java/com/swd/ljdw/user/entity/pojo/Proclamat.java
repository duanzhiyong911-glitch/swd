package com.swd.ljdw.user.entity.pojo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 公告
 * @author: saiuna
 * @Date: 2020/12/18  15:33
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("公告")
public class Proclamat implements Serializable {

    @ApiModelProperty(value = "公告id")
    private Long proclamatId;

    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "用户名")
    private String userName;

    @ApiModelProperty(value = "富文本")
    private String content;

    @ApiModelProperty(value = "标题")
    private String title;

    @ApiModelProperty(value = "副标题")
    private String subTitle;

    @ApiModelProperty(value = "平台：1:PC 2:APP 3:PC&APP")
    private Integer platform;

    @ApiModelProperty(value = "有效开始时间")
    private String effectiveStartTime;

    @ApiModelProperty(value = "有效结束时间")
    private String effectiveEndTime;

    @ApiModelProperty(value = "创建时间")
    private String createTime;

    @ApiModelProperty(value = "更新时间")
    private String updateTime;

    @ApiModelProperty(value = "是否展示：0不展示，1展示")
    private Boolean showStatu;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "公告类型：1平台公告，2活动公告")
    private Integer proclamaType;

    @ApiModelProperty(value = "是否已读标记")
    private Boolean readFlag;

    @ApiModelProperty(value = "是否发布：0未发布 1已发布")
    private Boolean publishFlag;

    @ApiModelProperty(value = "发布时间")
    private String publishTime;

    @ApiModelProperty(value = "逻辑删除：1.是 0.否")
    private Boolean deleted;

    @ApiModelProperty(value = "跳转链接")
    private String jumpLink;

    @ApiModelProperty(value = "通知规则类型:1.仅通知一次;2.重复通知，不支持选择不再提示;3.重复通知，支持选择不再提示;4.重复通知，强制查看后不再提示")
    private Integer notificationRules;

    @ApiModelProperty(value = "通知范围:1.所有用户;2.指定用户")
    private Integer notificationScope;

    @ApiModelProperty(value = "受通知对象")
    @JsonSerialize(using = ToStringSerializer.class)
    private List<Long> notificationRecipient;

    private static final long serialVersionUID = 1L;

}