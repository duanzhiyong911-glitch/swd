package com.swd.ljdw.device.entity.dto.req;

import com.swd.ljdw.device.entity.pojo.label.LabelPointHistory;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Description SubTagDataDto
 * @Author wangyi
 * @Date 2024-08-08
 */
@Data
public class SubTagDataDto {
    // 标签表主键id
    @ApiModelProperty(value = "标签表主键id")
    private Long labelId;
    // 子标签数据
    @ApiModelProperty(value = "子标签数据")
    private List<LabelPointHistory> pointList;
}
