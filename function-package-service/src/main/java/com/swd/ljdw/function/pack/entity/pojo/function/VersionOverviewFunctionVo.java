package com.swd.ljdw.function.pack.entity.pojo.function;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VersionOverviewFunctionVo {



    @ApiModelProperty("版本功能标记")
    private List<VersionOverviewFunctionMarkVo> markVoList;

}
