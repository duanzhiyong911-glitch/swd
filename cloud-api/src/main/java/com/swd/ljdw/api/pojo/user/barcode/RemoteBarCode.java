package com.swd.ljdw.api.pojo.user.barcode;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteBarCode {
    //用户ID
    private Long userId;
    //车辆名称
    private String carNO;
    //imei
    private String imei;
    //用户名称
    private String userName;
    //时间
    private String joinTime;
    //位置
    private String position;
    //条码
    private String barCode;
    //状态
    private Integer state;
    //经度
    private Double lat;
    //纬度
    private Double lon;
    //经度
    private Double latc;
    //纬度
    private Double lonc;
    //barCodeId
    private Integer barCodeId;
}
