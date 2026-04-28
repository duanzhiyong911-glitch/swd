package com.swd.ljdw.user.entity.pojo.kingmed;

import lombok.Data;

/**
 * @Description 金域医学-统计调入次数返参
 * @Author ZCone
 * @Since 2022/8/9 19:44
 */
@Data
public class AssetsAllocationCountVo {

    /**
     * 调入省份
     */
    private String toProvince;

    /**
     * 调入次数
     */
    private String allocationCount;

}
