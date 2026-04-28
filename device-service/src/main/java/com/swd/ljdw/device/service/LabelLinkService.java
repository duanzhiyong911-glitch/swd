package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.api.pojo.device.RemoteLabelListDto;
import com.swd.ljdw.api.pojo.device.RemoteProcessLabelLinkStatusDto;
import com.swd.ljdw.api.pojo.device.RemoteSaveNewLabelDto;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.RemoteControl;
import com.swd.ljdw.device.entity.pojo.label.Label;
import com.swd.ljdw.device.entity.pojo.label.LabelLink;

import java.util.List;
import java.util.Map;

/**
* @author 74023
* @description 针对表【label_link(设备与子标签连接表)】的数据库操作Service
* @createDate 2024-07-29 18:31:48
*/
public interface LabelLinkService extends IService<LabelLink> {
    
    /**
     * 查询当前平台子标签关联信息
     * @return
     */
    List<Label> getByCarId(CarDto car);
    
    /**
     * 批量查询车辆子标签关联信息
     * @param carIds
     * @return
     */
    Map<Long, List<LabelLink>> getByCarIds(List<Long> carIds);

    /**
     * 批量查询车辆子标签关联信息
     * @param carIds
     * @return
     */
    Map<Long, List<LabelLink>> getBySubFlag(Long objId, Integer subFlag, String parentLink, Integer objType);
    
    /**
     * 处理子标签指令回复
     * @param imei
     * @param paramName
     * @param controlRespData
     */
    void handleLabelOrderRecord(RemoteControl remoteControl, String controlRespData);

    void processLabelLinkStatus(RemoteProcessLabelLinkStatusDto remoteLabelPointHistoryListDto);

    RemoteLabelListDto saveNewLabel(RemoteSaveNewLabelDto remoteSaveNewLabelDto);
    
    
    List<LabelLink> getByLabelId(Long labelId);
}
