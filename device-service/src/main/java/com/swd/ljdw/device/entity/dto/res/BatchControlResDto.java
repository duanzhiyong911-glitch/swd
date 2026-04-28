package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2024/3/11
 */
@Data
@ApiModel("批量指令响应实体")
public class BatchControlResDto {
    @ApiModelProperty("成功数量")
    private Integer successCount;
    @ApiModelProperty("失败数量")
    private Integer failCount;
    @ApiModelProperty("失败列表")
    private List<FailInfo> failInfoList;

    @Data
    @ApiModel("批量指令响应实体失败信息")
    public static class FailInfo {
        @ApiModelProperty("失败imei")
        private String imei;
        @ApiModelProperty("失败提示")
        private String msg;
    }
}
