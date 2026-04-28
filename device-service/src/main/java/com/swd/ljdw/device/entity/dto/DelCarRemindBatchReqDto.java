package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

@Data
@ApiModel("自定义提醒tab删除实体请求参数")
public class DelCarRemindBatchReqDto {

    private Long carId;

    private String carRemindIds;
}
