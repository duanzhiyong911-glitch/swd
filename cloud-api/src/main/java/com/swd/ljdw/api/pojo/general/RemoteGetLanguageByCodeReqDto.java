package com.swd.ljdw.api.pojo.general;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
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
@Builder
public class RemoteGetLanguageByCodeReqDto {

    //类型，0：默认，6：智能网关
    @ApiModelProperty(value = "语言")
    private String lang;
    // 英语
    @ApiModelProperty(value = "code")
    private List<Integer> codes;

}
