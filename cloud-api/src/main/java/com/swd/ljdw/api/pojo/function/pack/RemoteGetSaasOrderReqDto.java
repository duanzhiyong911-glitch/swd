package com.swd.ljdw.api.pojo.function.pack;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author LSY
 * @since 2024/4/9
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteGetSaasOrderReqDto {
    private Long batchId;
    private List<Integer> operateTypeList;

    @ApiModelProperty("订单id列表")
    private List<Long> orderIdList;
}
