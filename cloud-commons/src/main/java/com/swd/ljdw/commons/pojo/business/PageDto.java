package com.swd.ljdw.commons.pojo.business;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("分页请求参数")
public class PageDto {

    @ApiModelProperty(value = "数量", example = "20")
    private Integer pageSize = 20;

    @ApiModelProperty(value = "页码", example = "1")
    private Integer pageIndex = 1;

    @ApiModelProperty(hidden = true)
    @JsonIgnore
    public Integer getOffset() {
        return (pageIndex - 1) * pageSize;
    }
}
