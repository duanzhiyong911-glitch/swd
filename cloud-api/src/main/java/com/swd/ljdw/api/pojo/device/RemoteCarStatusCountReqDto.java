package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author Jaffer
 * 获取设备分组状态请求实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarStatusCountReqDto {
    @ApiModelProperty(value = "目标用户编号（默认自身）")
    private RemoteUser user;

    private Boolean includeSubFlag;
    private Long targetUserId;

}
