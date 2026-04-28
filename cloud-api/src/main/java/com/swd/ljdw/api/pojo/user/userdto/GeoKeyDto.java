package com.swd.ljdw.api.pojo.user.userdto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GEO key配置
 * @author Leon 
 * 2018年12月3日 下午4:47:19
 */
@Data
public class GeoKeyDto {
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
	@ApiModelProperty(value = "地址解析平台：1：腾讯；2：谷歌；3：百度；4：其他；5：PickPoint；6、MAPBOX; 7: 高德地图; 8：谷歌街景")
	private Integer addressParsePlatform;
	@ApiModelProperty(value = "是否定制Key")
	private Boolean custom;
	@ApiModelProperty(value = "业务字段，用户名称")
	private String userName;
	@ApiModelProperty(value = "业务字段，用户id")
	private Long userId;


	public GeoKeyDto() {
	}

	public GeoKeyDto(Integer platformCode) {
		this.platformCode = platformCode;
	}

	public static GeoKeyDto disableGeoKey(Integer clientType){
		GeoKeyDto geoKey = new GeoKeyDto();
		geoKey.setGeoKeyId(1000);
		geoKey.setName("不可用的key");
		geoKey.setClientType(clientType);
		geoKey.setPlatformCode(2);
		geoKey.setAddTime("2099-12-09 00:00:00");
		geoKey.setStop(true);
		geoKey.setRemark("不可用的key");
		geoKey.setAmount(0);
		geoKey.setPeriodType(1);
		geoKey.setAddressParsePlatform(3);
		geoKey.setCustom(false);
		return geoKey;
	}

	@Override
	public String toString() {
		final StringBuilder sb = new StringBuilder("GeoKey{");
		sb.append("geoKeyId=").append(geoKeyId);
		sb.append(", name='").append(name).append('\'');
		sb.append(", geoKey='").append(geoKey).append('\'');
		sb.append(", clientType=").append(clientType);
		sb.append(", platformCode=").append(platformCode);
		sb.append(", addTime='").append(addTime).append('\'');
		sb.append(", stop=").append(stop);
		sb.append(", remark='").append(remark).append('\'');
		sb.append(", amount=").append(amount);
		sb.append(", periodType=").append(periodType);
		sb.append(", addressParsePlatform=").append(addressParsePlatform);
		sb.append(", custom=").append(custom);
		sb.append(", userName='").append(userName).append('\'');
		sb.append('}');
		return sb.toString();
	}
}
