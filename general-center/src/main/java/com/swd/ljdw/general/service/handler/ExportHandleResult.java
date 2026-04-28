package com.swd.ljdw.general.service.handler;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/7/8 15:13
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExportHandleResult {

    @ApiModelProperty("表头")
    private String tableHeaders;

    @ApiModelProperty("数据")
    private List<List<String>> dataList;

}
