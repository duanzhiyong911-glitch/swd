package com.swd.ljdw.user.entity.dto.req.enterprise;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author LSY
 * @since 2023/11/21
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("获取直属下级列表请求实体")
public class GetDirectlySubPageReqDto extends TimeRangePageDto {
    @ApiModelProperty(value = "企业id", required = true)
    private Long entId;
    @ApiModelProperty("直属下级企业名称前缀")
    private String subEntNamePrefix;
    @ApiModelProperty("组织类型")
    private Integer entType;
    @ApiModelProperty("状态")
    private Integer status;
}
