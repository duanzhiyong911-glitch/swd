package com.swd.ljdw.api.pojo.general;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author LSY
 * @since 2022/12/29
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RemoteLanguageTransRespDto {

    @ApiModelProperty(value = "code集合")
    private List<Integer> codes;
}
