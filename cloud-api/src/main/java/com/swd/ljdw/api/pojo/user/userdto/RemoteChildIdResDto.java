package com.swd.ljdw.api.pojo.user.userdto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/16 17:29
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteChildIdResDto {

    @ApiModelProperty(value = "用户id集合")
    private List<Long> userIds;

}
