package com.swd.ljdw.device.entity.pojo.vo;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class ExDataVO {
    /** 电压v：毫伏 */
    private	Integer v;

    /** 电量百分比power */
    private Integer power;

    /** 温度 t：摄氏度*/
    private Integer t;
    /** 温度 t：摄氏度1*/
    private Integer t1;
    /** 温度 t：摄氏度2*/
    private Integer t2;
    /** 温度 t：摄氏度3*/
    private Integer t3;

    /**主油箱油量百分比 */
    private Integer ob;
    /**主油箱油量 升 */
    private Integer ov;
    /**副油箱油量百分比 */
    private Integer ob1;
    /**副油箱油量 升 */
    private Integer ov1;

    /**ACC状态*/
    private Integer s;
    /** 状态时间st(GMT)*/
    private String st;

    /** 电阻值*/
    private Integer res;
}
