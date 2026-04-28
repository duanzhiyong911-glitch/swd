package com.swd.ljdw.user.entity.dto.res;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Description 客户权限配置
 * @Author ZCone
 * @Since 2023/2/17 10:11
 */
@Data
@ApiModel("客户权限配置响应实体")
public class EntAuthConfigResDto {

    @ApiModelProperty(value = "主键id", dataType = "java.lang.String")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty(value = "客户id", dataType = "java.lang.String")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;

    @ApiModelProperty(value = "客户名称")
    private String entName;

    @ApiModelProperty(value = "配置项列表：1 出围栏断油电 2 入围栏断油电")
    private String configItem;

    @ApiModelProperty(value = "是否包含下级：0.否 1.是")
    private Boolean isChild;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}
