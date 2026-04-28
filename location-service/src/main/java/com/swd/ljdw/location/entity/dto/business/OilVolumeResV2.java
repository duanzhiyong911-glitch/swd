package com.swd.ljdw.location.entity.dto.business;

import com.swd.ljdw.location.entity.vo.OilVolumeAnalysisVO;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class OilVolumeResV2 {
    // 加油区间
    private List<List<OilVolumeAnalysisVO>> refuelSection = new ArrayList<>();
    // 偷油区间
    private List<List<OilVolumeAnalysisVO>> stealOilSection = new ArrayList<>();;
    // 油量统计数据
    private List<OilVolumeAnalysisVO> oilEfficientPointSta = new ArrayList<>();;
}
