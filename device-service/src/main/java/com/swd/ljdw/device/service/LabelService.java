package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.RemoteControl;
import com.swd.ljdw.device.entity.pojo.label.Label;
import com.swd.ljdw.device.entity.pojo.label.LabelDto;
import com.swd.ljdw.device.entity.pojo.vo.label.LabelMsgVo;

import java.util.List;

/**
* @author 74023
* @description 针对表【label(温度设备子标签)】的数据库操作Service
* @createDate 2024-07-29 17:12:08
*/
public interface LabelService extends IService<Label> {
    
    /**
     * 获取最新主设备和子标签数据
     * @param car 主设备信息
     * @param labels 子标签id信息
     * @return 子标签信息集合
     */
    LabelMsgVo getNewestLabelMsg(CarDto car, List<Label> labels);
    
    /**
     * 检查label是否存在
     *
     * @param labelIds
     * @return
     */
    List<Label> checkLabels(List<Long> labelIds);
    
    /**
     * 模糊搜索子标签
     * @param condition
     * @return
     */
    List<LabelDto> getByCondition(Long targetUserId, String condition);
    
    /**
     * 根据车辆id获取子标签
     * @param carIds
     * @return
     */
    List<Label> getByCarIds(List<Long> carIds);

    List<Label> saveNewLabel(List<String> needSaveTagIdList);

    Label getLabelByTagId(String tagId);

}
