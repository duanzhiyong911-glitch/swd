package com.swd.ljdw.location.entity.dto.business;

import com.swd.ljdw.location.entity.po.OilVolumeAnalysis;
import lombok.Data;

import java.util.List;

/**
 * @Description OilVolumeRes
 * @Author wangyi
 * @Date 2024-11-02
 */
@Data
public class OilVolumeRes {
    // 加油区间
    private List<List<OilVolumeAnalysis>> refuelSection;
    // 偷油区间
    private List<List<OilVolumeAnalysis>> stealOilSection;
    // 油量统计数据
    private List<OilVolumeAnalysis> oilEfficientPointSta;
}
