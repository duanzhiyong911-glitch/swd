package com.swd.ljdw.user.entity.pojo;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @ClassName ClientFunctionServerTime
 * @Description TODO
 * @Author wuyz
 * @Date 2023/6/15 14:27
 **/
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "功能服务时长",description = "功能服务时长")
@TableName("client_function_server_time")
public class ClientFunctionServerTime {

    @ApiModelProperty(name = "id",notes = "")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id ;
    /** 设备功能关联id */
    @ApiModelProperty(name = "设备功能关联id",notes = "")
    @TableField("carFuncId")
    private Long carFuncId ;
    /** 生效时间 */
    @ApiModelProperty(name = "生效时间",notes = "")
    @TableField("validTime")
    private Date validTime ;
    /** 过期时间 */
    @ApiModelProperty(name = "过期时间",notes = "")
    @TableField("expireTime")
    private Date expireTime ;
    /** 创建时间 */
    @ApiModelProperty(name = "创建时间",notes = "")
    @TableField(value = "createTime",fill = FieldFill.INSERT)
    private Date createTime ;
    /** 更新时间 */
    @ApiModelProperty(name = "更新时间",notes = "")
    @TableField(value = "updateTime",fill = FieldFill.INSERT_UPDATE)
    private Date updateTime ;
}
