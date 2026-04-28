package com.swd.ljdw.function.pack.entity.pojo.function;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "版本功能标记")
public class VersionOverviewFunctionMarkVo {

    @ApiModelProperty("版本id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long versionId;

    @ApiModelProperty("是否包含该功能：1.是 0.否，如果类似围栏和轨迹的，则取结果并集，前端直接展示文本")
    private String includeFlag;

}
