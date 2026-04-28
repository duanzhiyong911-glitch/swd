package com.swd.ljdw.general.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author 20438
 */
@Data
public class SysDictTreeResDto {

    @ApiModelProperty("主键ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty("父级ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;

    @ApiModelProperty("字典编码")
    private String code;

    @ApiModelProperty("字典分组编码")
    private String groupCode;

    @ApiModelProperty("字典名称")
    private String name;

    @ApiModelProperty("字典值")
    private String value;

    @ApiModelProperty("指定语言的字典名称")
    private String transName;

    @ApiModelProperty("扩展信息")
    private String extra;

    @ApiModelProperty("排序序号")
    private Integer sort;

    @ApiModelProperty("状态：0-禁用,1-启用")
    private Integer status;

    @ApiModelProperty("子节点")
    private List<SysDictTreeResDto> children = new ArrayList<>();
}

