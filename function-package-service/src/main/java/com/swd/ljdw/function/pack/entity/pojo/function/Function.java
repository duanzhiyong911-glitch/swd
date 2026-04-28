package com.swd.ljdw.function.pack.entity.pojo.function;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName ClientFunction
 * @Description 功能表
 * @Author wuyz
 * @Date 2023/4/3 10:33
 **/
@Data
@Accessors(chain = true)
@TableName("t_function")
@ApiModel(value = "Function对象", description = "功能表")
public class Function implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("功能id")
    @TableId(value = "func_id", type = IdType.AUTO)
    private Long funcId;

    @ApiModelProperty("父级功能id")
    @TableField("parent_id")
    private Long parentId;

    @ApiModelProperty("功能名称")
    @TableField("func_name")
    private String funcName;

    @ApiModelProperty("功能名称翻译码")
    @TableField("func_name_transcode")
    private Integer funcNameTranscode;

    @ApiModelProperty("功能编码")
    @TableField("func_code")
    private String funcCode;

    @ApiModelProperty("功能类型")
    @TableField("func_type")
    private Integer funcType;

    @ApiModelProperty("排序")
    @TableField("sort")
    private Integer sort;

    @ApiModelProperty("业务类型：1.toB 2.toC")
    @TableField("buz_type")
    private Integer buzType;

    @ApiModelProperty("是否属于增值功能;1.是 0.否")
    @TableField("value_added")
    private Integer valueAdded;

    @ApiModelProperty("增值功能类型;1.叠加型 2.等级型 3.服务型 4.其他（状态变更）")
    @TableField("value_added_type")
    private Integer valueAddedType;

    @ApiModelProperty("创建时间")
    @TableField("create_time")
    private Date createTime;

    @ApiModelProperty("更新时间")
    @TableField("update_time")
    private Date updateTime;

    @ApiModelProperty("地址")
    @TableField("url")
    private String url;

    @ApiModelProperty("控制规则：0-不控制 1-按设备 2-按用户")
    @TableField("rule")
    private Integer rule;

}
