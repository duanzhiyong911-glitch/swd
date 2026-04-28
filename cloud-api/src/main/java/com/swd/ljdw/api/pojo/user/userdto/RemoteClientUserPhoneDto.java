package com.swd.ljdw.api.pojo.user.userdto;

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
public class RemoteClientUserPhoneDto {

    @ApiModelProperty("电话号码")
    private List<String> phones;

}
