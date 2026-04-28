package com.swd.ljdw.function.pack.entity.dto.mid;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "企业")
public class EnterpriseDTO {

    @ApiModelProperty(value = "企业id")
    private Long entId;
    @ApiModelProperty(value = "企业名称")
    private String entName;
    @ApiModelProperty(value = "企业类型")
    private Integer entType;
    @ApiModelProperty(value = "父级企业id")
    private Long parentId;
    @ApiModelProperty(value = "企业层级")
    private Integer entLevel;
    @ApiModelProperty(value = "父级链路")
    private String parentLink;
    @ApiModelProperty(value = "企业状态")
    private Integer status;
    @ApiModelProperty(value = "客户经理id")
    private Long accountManagerId;
    @ApiModelProperty(value = "图片地址")
    private String imageUrl;
    @ApiModelProperty(value = "是否包含下级报警：1.是 0.否")
    private Boolean subAlarm;
    @ApiModelProperty(value = "逻辑删除：1.是 0.否")
    private Boolean deleted;
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;
    @ApiModelProperty(value = "更新时间")
    private LocalDateTime updateTime;

}