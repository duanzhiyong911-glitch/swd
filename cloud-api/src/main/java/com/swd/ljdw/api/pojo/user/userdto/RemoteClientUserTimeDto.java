package com.swd.ljdw.api.pojo.user.userdto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteClientUserTimeDto {

    @ApiModelProperty("时间")
    private Date time;

}
