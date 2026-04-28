package com.swd.ljdw.user.entity.pojo;

import com.swd.ljdw.commons.constant.AddrParsePlatformConstant;
import com.swd.ljdw.commons.enums.Env;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * GEO key配置
 * @author Leon 
 * 2018年12月3日 下午4:47:19
 */
@Data
@ToString
public class GeoKey {
	@ApiModelProperty(value = "geoKeyId")
	private Integer geoKeyId;
	@ApiModelProperty(value = "名称")
	private String name;
	@ApiModelProperty(value = "key")
	private String geoKey;
	@ApiModelProperty(value = "客户端类型")
	private Integer clientType;
	@ApiModelProperty(value = "平台代码")
	private Integer platformCode;
	@ApiModelProperty(value = "添加时间")
	private String addTime;
	@ApiModelProperty(value = "是否停用")
	private Boolean stop;
	@ApiModelProperty(value = "备注")
	private String remark;
	@ApiModelProperty(value = "库存量")
	private Integer amount;
	@ApiModelProperty(value = "重置库存数")
	private Integer resetAmount;
	@ApiModelProperty(value = "周期类型：1按天，2按月")
	private Integer periodType;
	@ApiModelProperty(value = "地址解析平台：0：默认值；1：腾讯；2：谷歌；3：百度；4：其他；5：PickPoint；6：MAPBOX；7：高德；8：谷歌街景")
	private Integer addressParsePlatform;
	@ApiModelProperty(value = "是否定制Key")
	private Boolean custom;
	@ApiModelProperty(value = "业务字段, 组织名称")
	private String entName;
	@ApiModelProperty(value = "业务字段，组织ID")
	private Long entId;
	@ApiModelProperty(value = "业务字段，功能项配置")
	private List<Integer> functions;

	public GeoKey() {
	}

	public GeoKey(Integer platformCode) {
		this.platformCode = platformCode;
	}

	public static GeoKey disableGeoKey(Integer clientType){
		GeoKey geoKey = new GeoKey();
		geoKey.setGeoKeyId(1000);
		geoKey.setName("不可用的key");
		geoKey.setClientType(clientType);
		geoKey.setPlatformCode(2);
		geoKey.setAddTime("2099-12-09 00:00:00");
		geoKey.setStop(true);
		geoKey.setRemark("不可用的key");
		geoKey.setAmount(0);
		geoKey.setPeriodType(1);
		geoKey.setCustom(false);
		return geoKey;
	}

}
