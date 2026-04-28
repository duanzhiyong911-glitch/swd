package com.swd.ljdw.function.pack.entity.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author liduchang
 */
@ApiModel(description = "功能精简redis缓存实体")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UrlsFunctionRedisCacheVo {

    @ApiModelProperty("功能id")
    private Long funcId;

    @ApiModelProperty("地址")
    private String url;

    @ApiModelProperty("控制规则：0-不控制 1-按设备 2-按用户")
    private Integer rule;

}
