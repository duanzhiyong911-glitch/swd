package com.swd.ljdw.device.entity.dto.res;

import com.swd.ljdw.api.pojo.device.RemoteInvalidInfoResDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @description: 设备销售详情展示
 * @author: yanliang
 * @create: 2025-09-17 11:02
 **/

@Data
@Accessors(chain = true)
@ApiModel (value = "设备销售详情展示")
public class SalePreCheckRespDto {

	@ApiModelProperty ("成功设备数量")
	private Integer deviceCount;

	@ApiModelProperty ("无效导入设备信息列表")
	private List<RemoteInvalidInfoResDto> invalidList;

	@ApiModelProperty ("有效的imei号列表")
    private List<String> validList;

}
