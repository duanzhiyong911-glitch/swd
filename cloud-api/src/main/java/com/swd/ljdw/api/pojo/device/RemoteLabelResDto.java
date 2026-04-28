package com.swd.ljdw.api.pojo.device;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 车辆
 *
 * @author Leon
 * 2017年8月18日 下午5:48:32
 */
@Data
public class RemoteLabelResDto {
    /**
     * 主键id
     */
    @ApiModelProperty("标签表主键id")
    private Long labelId;

    /**
     * 标签机载id
     */
    @ApiModelProperty("标签机载id")
    private String tagId;

    /**
     * 子标签昵称
     */
    @ApiModelProperty("子标签昵称")
    private String tagName;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private String createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    private String updateTime;
}
