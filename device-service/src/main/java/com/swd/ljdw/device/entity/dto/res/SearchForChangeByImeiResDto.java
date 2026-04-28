package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author LSY
 * @since 2024/3/7
 */
@Data
@ApiModel("销售-转移设备查询响应实体")
public class SearchForChangeByImeiResDto {
    @ApiModelProperty("允许销售-转移设备列表")
    private List<SearchCarDto> carList;
    @ApiModelProperty("失败的设备列表")
    private List<FailInfo> failList;

    @Data
    @ApiModel("允许销售-转移设备")
    public static class SearchCarDto {
        @ApiModelProperty("imei")
        private String imei;
        @ApiModelProperty("设备名称")
        private String machineName;
        @ApiModelProperty("所属组织名称")
        private String entName;
    }

    @Data
    @ApiModel("销售-转移失败设备")
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FailInfo {
        @ApiModelProperty("imei")
        private String imei;
        @ApiModelProperty("错误原因")
        private String msg;
    }
}
