package com.swd.ljdw.user.entity.pojo.kingmed;

import lombok.Data;

import java.util.List;

/**
 * @Description 金域医学-统计调入次数返参
 * @Author ZCone
 * @Since 2022/8/10 10:36
 */
@Data
public class AssetsAllocationResultVo {

    /**
     * 月份
     */
    private String month;

    /**
     * 调入次数
     */
    private List<AssetsAllocationCountVo> provinceCounts;
}
