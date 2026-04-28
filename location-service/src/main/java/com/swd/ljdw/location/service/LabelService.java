package com.swd.ljdw.location.service;

import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
import com.swd.ljdw.location.entity.dto.label.LabelDto;
import com.swd.ljdw.location.entity.vo.CarInfoVo;

import java.util.List;

/**
* @author 74023
* @description 针对表【label(温度设备子标签)】的数据库操作Service
* @createDate 2024-07-29 17:12:08
*/
public interface LabelService {
    
    /**
     * 处理标签exDataMap
     * @param position
     */
    void processLabelStatus(GwPosition position, CarInfoVo carInfoVo);
    
    List<LabelDto> saveNewLabel(List<String> needSaveTagIdList);
}
