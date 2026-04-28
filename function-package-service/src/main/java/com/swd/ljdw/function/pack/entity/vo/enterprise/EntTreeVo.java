package com.swd.ljdw.function.pack.entity.vo.enterprise;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel("企业树结构实体")
public class EntTreeVo extends EntBriefVo {

    @ApiModelProperty("父级企业id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;

    @ApiModelProperty("父级链路")
    private String parentLink;

}
