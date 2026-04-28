package com.swd.ljdw.device.entity.pojo;


import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class CarAnalysis {
    /**
     * 用户
     */
    private Long userId;
    /**
     * 时间
     */
    private String createTime;
    /**
     * 激活数量
     */
    private int  activeCount;

    /**
     * 导入数量
     */
    private int  importCount;
    /**
     * 续费数量
     */
    private int  renewCount;

}
