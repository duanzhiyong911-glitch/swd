package com.swd.ljdw.user.entity.pojo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 公告
 * @author: saiuna
 * @Date: 2020/12/18  15:33
 */
@Data
@ToString
@NoArgsConstructor
@ApiModel("活动公告")
public class Activity implements Serializable {

    @ApiModelProperty(value = "公告id")
    private Long activityId;

    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "用户名")
    private String userName;

    @ApiModelProperty(value = "富文本")
    private String content;

    @ApiModelProperty(value = "标题")
    private String title;

    @ApiModelProperty(value = "创建时间")
    private String createTime;

    @ApiModelProperty(value = "更新时间")
    private String updateTime;

    @ApiModelProperty(value = "是否展示 ： 0 不展示， 1展示")
    private Boolean showStatu;

    @ApiModelProperty(value = "语言")
    private String lang;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "业务字段，用展示是否已读")
    private Boolean readFlag;

    @ApiModelProperty(value = "是否发布：0未发布 1已发布")
    private Boolean publishFlag;

    @ApiModelProperty(value = "逻辑删除：1.是 0.否")
    private Boolean deleted;

    private static final long serialVersionUID = 1L;

}