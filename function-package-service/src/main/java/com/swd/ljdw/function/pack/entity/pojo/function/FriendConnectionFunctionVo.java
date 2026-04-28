package com.swd.ljdw.function.pack.entity.pojo.function;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author Jaffer
 * 功能+服务时间
 */
@Data
public class FriendConnectionFunctionVo {
    @ApiModelProperty("功能id")
    @TableId(value = "funcId", type = IdType.AUTO)
    private Long funcId;

    @ApiModelProperty("父级功能id")
    @TableField("parentId")
    private Long parentId;

    @ApiModelProperty("功能名称")
    @TableField("funcName")
    private String funcName;

    @ApiModelProperty("是否属于增值功能;1.是 0.否")
    @TableField("valueAdded")
    private Integer valueAdded;

    @ApiModelProperty("增值功能类型;1.叠加型 2.等级型 3.服务型 4.其他（状态变更）")
    @TableField("valueAddedType")
    private Integer valueAddedType;

    @ApiModelProperty(name = "生效时间",notes = "")
    @TableField("validTime")
    private Date validTime ;

    @ApiModelProperty(name = "过期时间",notes = "")
    @TableField("expireTime")
    private Date expireTime ;

}
