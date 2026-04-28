package com.swd.ljdw.location.entity.pojo.openApi;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiSimParamDto {

    /** 对接的用户凭证 */
    private String appid;
    /** imei号 */
    private String imei;
    /** 车牌号 */
    private String car_plate;
    /** 定位时间 */
    private String point_time;
    /** 定位方式 */
    private String point_type;
    /** 经度 */
    private String lon;
    /** 纬度 */
    private String lat;
    /** 校准后经度 */
    private String lonc;
    /** 校准后纬度 */
    private String latc;
    /** 速度 */
    private String speed;
    /** 方向 */
    private String dir;
    /** 状态 */
    private Integer status;
    /** 静止时间（秒） */
    private Integer stop_time;
    /** 累计里程 */
    private String mileage;
    /** 两次定位距离 */
    private String signal_mile;
    /** 是否是停车点：1.是，0.否 */
    private Integer is_stop;
    /** 备注 */
    private String remark;
    /** 随机字符串（32位） */
    private String nonce_str;
    /** 签名 */
    private String sign;

}
