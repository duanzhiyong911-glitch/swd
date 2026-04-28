package com.swd.ljdw.device.entity.pojo.S711LApi;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description S711L拓展字段
 * @Author ZCone
 * @Since 2022/9/20 10:04
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PositionExDataView {

    /** GPS总里程(累计) **/
    private String gpsMileage;
    /** OBD仪表里程 **/
    private String meterMileage;
    /** OBD速度里程 **/
    private String speedMileage;
    /** 其他1[J1939里程算法1] **/
    private String mileage1;
    /** 其他2[J1939里程算法2] **/
    private String mileage2;
    /** 其他3[J1939里程算法3] **/
    private String mileage3;
    /** 其他4[J1939里程算法4] **/
    private String mileage4;
    /** 其他5[J1939里程算法5] **/
    private String mileage5;
    /** 其他6[J1939里程算法6] **/
    private String mileage6;
    /** 其他7[J1939里程算法7] **/
    private String mileage7;
    /** 其他8[J1939里程算法8] **/
    private String mileage8;
    /** 其他9[J1939里程算法9] **/
    private String mileage9;
    /** GPS速度累计里程 **/
    public String gpsAccumulatedMileage;
    /** OBD速度累计里程 **/
    public String speedAccumulatedMileage;
    /** OBD仪表累计里程 **/
    public String meterAccumulatedMileage;

}
