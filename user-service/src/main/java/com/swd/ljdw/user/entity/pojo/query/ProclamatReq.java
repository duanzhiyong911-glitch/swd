package com.swd.ljdw.user.entity.pojo.query;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 公告
 * @author: saiuna
 * @Date: 2020/12/18  15:33
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value="活动公告请求实体", description="活动公告请求实体")
public class ProclamatReq extends CommonBaseReq {
    /**
     标题
     */
    @ApiModelProperty(value = "标题")
    private String title;
    /**
     是否展示 ： 0 不展示， 1展示
     */
    @ApiModelProperty(value = "是否展示：0不展示，1展示")
    private Boolean showStatu;
    /**
     * 1 平台公告，
     * 2 ： 活动公告
     */
    @ApiModelProperty(value = "公告类型：1-平台公告，2-活动公告")
    private Integer proclamaType;

    @ApiModelProperty(value = "公告id")
    private List<Long> proclamatIds;

    @ApiModelProperty(value = "用户名")
    private String userName;

    @ApiModelProperty(value = "平台：1:PC 2:APP 3:PC&APP")
    private Integer platform;

    @ApiModelProperty(value = "有效时间")
    private String effectiveTime;

    @ApiModelProperty(value = "是否已读标记")
    private Boolean readFlag;

    @ApiModelProperty(value = "是否发布：0未发布 1已发布")
    private Boolean publishFlag;

    @ApiModelProperty(value = "是否删除：0未删除 1已删除")
    private Boolean deleted;

}