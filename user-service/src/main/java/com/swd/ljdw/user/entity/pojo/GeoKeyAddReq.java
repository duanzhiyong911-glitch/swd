package com.swd.ljdw.user.entity.pojo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


/**
 * @author 20438
 */
@Data
public class GeoKeyAddReq {
	@ApiModelProperty(value = "目标组织id",required = true)
	private Long targetEntId;
	@ApiModelProperty(value = "是否包含下级：1.是 0.否",required = true)
	private Integer subFlag;
	@ApiModelProperty(value="地址解析平台：1：腾讯；2：谷歌；3：百度；4：其他；5：PickPoint；8：谷歌街景",required = true)
	private Integer addressParsePlatform;
	@ApiModelProperty(value = "key",required = true)
	private String geoKey;
	@ApiModelProperty(value = "周期类型：1按天，2按月")
	private Integer periodType;
	@ApiModelProperty(value = "额度",required = true)
	private Integer resetAmount;
	@ApiModelProperty(value = "备注")
	private String remark;
	@ApiModelProperty(value = "功能项配置")
	private List<Integer> functions;
}
