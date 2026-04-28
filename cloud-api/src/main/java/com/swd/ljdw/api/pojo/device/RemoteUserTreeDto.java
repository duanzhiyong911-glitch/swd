package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description: 用户树数据
 * @author: yanliang
 * @create: 2025-06-18 11:18
 **/

@Data
@Accessors(chain = true)
@ApiModel (description = "用户树数据")
public class RemoteUserTreeDto{

	@Schema (description = "用户 id", example = "1", type = "Long")
	private Long userId;

	@Schema (description = "父 id", example = "0", type = "Long")
	private Long parentId;

	@Schema (description = "用户类型", example = "1", type = "Integer")
	private Integer userType;

	@Schema (description = "用户名称", example = "张三", type = "String")
	private String name;

	@Schema (description = "是否有子节点", example = "true", type = "Boolean")
	private Boolean hasChild;

	@Schema (description = "客户直属车辆数（不包含下级设备）", example = "1", type = "Integer")
	private Integer underNum;

	@Schema (description = "客户车辆总数(包含下级设备)", example = "1", type = "Integer")
	private Integer totalNum;
}
