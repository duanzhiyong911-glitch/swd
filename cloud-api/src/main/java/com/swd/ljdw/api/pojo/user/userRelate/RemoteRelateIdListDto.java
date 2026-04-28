package com.swd.ljdw.api.pojo.user.userRelate;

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
public class RemoteRelateIdListDto {

    @ApiModelProperty("主键ids")
    private List<Long> relateIds;

    @ApiModelProperty("状态")
    private Integer status;

}
