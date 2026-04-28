package com.swd.ljdw.location.entity.vo;

import com.swd.ljdw.location.entity.po.OilVolumeAnalysis;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class OilVolumeAnalysisRes {
    // 主油箱
    private List<OilVolumeAnalysisVO> oil;
    // 副油箱
    private List<OilVolumeAnalysisVO> oil1;
    // 主副油箱合并集合
    private List<OilVolumeAnalysis> curCollect;
}
