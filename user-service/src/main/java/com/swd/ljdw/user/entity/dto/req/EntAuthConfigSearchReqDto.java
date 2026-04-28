package com.swd.ljdw.user.entity.dto.req;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @Description 客户权限配置
 * @Author ZCone
 * @Since 2023/2/17 10:11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "客户权限配置查询请求实体")
public class EntAuthConfigSearchReqDto extends TimeRangePageDto {

    @ApiModelProperty(value = "客户id")
    private Long entId;

    @ApiModelProperty(value = "配置项列表：1 出围栏断油电 2 入围栏断油电")
    private List<Integer> configItem;

}
