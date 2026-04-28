package com.swd.ljdw.api.pojo.device.api;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import com.swd.ljdw.commons.pojo.TokenUser;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * 超多条件搜索
 * @author saiuna
 * @Date: 2021/3/24  15:35
 */
@Data
@ToString
public class CarListReq extends CommonBaseReq {

    @ApiModelProperty("车辆id")
    private Long carId;

    @ApiModelProperty("imei卡号")
    private List<String> imeiArray;

    @ApiModelProperty("sim卡号")
    private List<String> simNoArray;

    @ApiModelProperty("设备类型id")
    private Integer machineTypeId;

    @ApiModelProperty("目标用户编号 优先级最高")
    private Long targetUserId;

    @ApiModelProperty("目标用户编号 优先级最高 集合")
    private List<Long> targetUserIds;

    @ApiModelProperty("时间范围类型 1：导入时间 2：平台过期时间 3：用户过期时间 4：激活时间 5：销售时间")
    private Integer timeType;

    @ApiModelProperty("imei")
    private String imei;

    @ApiModelProperty("设备名称")
    private String machineName;

    @ApiModelProperty("设备类型")
    private Integer machineType;

    @ApiModelProperty("车牌号")
    private String carNO;

    @ApiModelProperty("sim卡号")
    private String simNO;

    @ApiModelProperty("是否包含下级")
    private Boolean subFlage;

    @ApiModelProperty("地图类型")
    private Integer mapType;

    @ApiModelProperty("设备状态 1：在线 2：离线 3：未激活")
    private Integer status;

    @ApiModelProperty("未激活")
    private Boolean noActive;

    @ApiModelProperty("过期类型：1：平台即将过期 2：平台过期 3：用户即将过期 4：用户过期")
    private Integer expireType;

    @ApiModelProperty("区间最大值 默认7天")
    private Integer expireMaxDay;

    @ApiModelProperty("区间最小值 默认0")
    private Integer expireMinDay;

    @ApiModelProperty("设备服务状态：0：未过期（即将到期） 1：过期")
    private Integer serviceState;

    @ApiModelProperty("将所需的字段以逗号隔开，作为额外需要获取的")
    private String requestParames;

    @ApiModelProperty("时间范围类型 1：用户过期时间 2：平台过期时间")
    private Integer expireTimeType;

    @ApiModelProperty("过期开始时间")
    private String expireStartTime;

    @ApiModelProperty("过期结束时间")
    private String expireEndTime;

    @ApiModelProperty("导出类型 1：excel 2：pdf")
    private Integer exportType;

    @ApiModelProperty("导出参数")
    private String exportParames;

    @ApiModelProperty("排序字段")
    private String orderBy;

    @ApiModelProperty("是否顺序")
    private Boolean asc;

    @ApiModelProperty("（C端专用字段）服务状态：0.无 1.服务激活 2.服务未激活")
    private Integer clientServiceStatus;

    @ApiModelProperty("导入版本 0.无 1.标准版 2.免费版")
    private Integer packVersion;

    @ApiModelProperty(hidden = true)
    private TokenUser user;
    
    @ApiModelProperty("用户token(仅用于对外api)")
    private String token;

    public Integer getExpireMaxDay() {
        if (expireMaxDay == null || expireMaxDay <= 0) {
            return 7;
        }
        return expireMaxDay;
    }

    /**默认0天*/
    public Integer getExpireMinDay() {
        if (expireMinDay == null || expireMinDay < 0) {
            return 0;
        }
        return expireMinDay;
    }
}
