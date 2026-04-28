package com.swd.ljdw.user.entity.pojo.geoKey;


import com.swd.ljdw.user.entity.pojo.GeoKey;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-获取地址解析key实体
 * @Author ldy
 * @Since 2022/11/16 15:15
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientGeoKey {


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

    @ApiModelProperty(value = "添加时间", example = "yyyy-MM-dd HH:mm:ss UTC+8")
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

    @ApiModelProperty(value = "地址解析平台：1、腾讯；2、谷歌；3、百度；4、其它平台")
    private Integer addressParsePlatform;

    @ApiModelProperty(value = "是否定制Key")
    private Boolean custom;


    @ApiModelProperty(value = "业务字段")
    private String userName;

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
        geoKey.setAddressParsePlatform(3);
        geoKey.setCustom(false);
        return geoKey;
    }

}
