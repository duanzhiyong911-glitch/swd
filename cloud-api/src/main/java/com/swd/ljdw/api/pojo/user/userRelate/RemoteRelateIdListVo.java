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
public class RemoteRelateIdListVo {

    @ApiModelProperty(name = "主键id集合")
    private List<Long> relateIds;

}
