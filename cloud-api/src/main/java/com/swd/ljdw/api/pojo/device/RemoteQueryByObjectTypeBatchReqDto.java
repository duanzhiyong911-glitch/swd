package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteQueryByObjectTypeBatchReqDto {
    // List<Long> objectIds, Integer objectType, String searchContent, Integer pageSize, Integer pageIndex
    @ApiModelProperty("对象id")
    private List<Long> objectIds;

    @ApiModelProperty("对象类型")
    private Integer objectType;

    @ApiModelProperty("页数")
    private Integer pageIndex;

    @ApiModelProperty("页数大小")
    private Integer pageSize;

    @ApiModelProperty("搜索内容")
    private String searchContent;
}
