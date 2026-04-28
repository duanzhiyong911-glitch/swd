package com.swd.ljdw.api.pojo.general;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("系统日志响应实体")
public class SysLogResDto {
    @ApiModelProperty(value = "id", dataType = "java.lang.String")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    /** 客户名称 */
    @ApiModelProperty("客户名称")
    private String entName;
    /** 客户类型 */
    @ApiModelProperty("客户类型")
    private Integer entType;
    /** 客户id */
    @ApiModelProperty(value = "客户id", dataType = "java.lang.String")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;
    /** fkId类型 */
    @ApiModelProperty("fkId类型")
    private Integer fkIdType;

    @ApiModelProperty(value = "fkId", dataType = "java.lang.String")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long fkId;
    /**用户账号*/
    @ApiModelProperty("用户账号")
    private String userName;
    /** 模块*/
    @ApiModelProperty("模块")
    private String moduleTitle;
    /**功能*/
    @ApiModelProperty("功能")
    private String actionName;
    /** 请求方法 */
    @ApiModelProperty("请求方法")
    private String method;
    /**请求参数 */
    @ApiModelProperty("请求参数")
    private String params;
    /** 结果*/
    @ApiModelProperty("结果")
    private Boolean success;
    /** 错误信息 */
    @ApiModelProperty("错误信息")
    private String errorMsg;
    /** IP */
    @ApiModelProperty("IP")
    private String ip;
    /** 创建时间 */
    @ApiModelProperty("创建时间")
    private String createDate;
}
