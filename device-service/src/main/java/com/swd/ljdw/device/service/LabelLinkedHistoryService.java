package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.entity.dto.req.LabelLinkedHisDto;
import com.swd.ljdw.device.entity.pojo.label.Label;
import com.swd.ljdw.device.entity.pojo.label.LabelLink;
import com.swd.ljdw.device.entity.pojo.label.LabelLinkedHistory;
import com.swd.ljdw.device.entity.pojo.vo.label.LabelLinkedHisVo;

import java.util.List;

/**
* @author 74023
* @description 针对表【label_linked_history(标签关联历史)】的数据库操作Service
* @createDate 2024-07-29 18:35:01
*/
public interface LabelLinkedHistoryService extends IService<LabelLinkedHistory> {
    
    /**
     * 获取关联历史分页
     *
     * @param labelLinkedHisDto 前端参数
     * @param carIds            设备ids
     * @return 分页查询结果
     */
    JsonResult<List<LabelLinkedHisVo>> getPage(LabelLinkedHisDto labelLinkedHisDto, List<Long> carIds);

    /**
     * 根据linkIds取消关联
     *
     * @param linkIds
     * @param userId
     * @param userType
     */
    void cancelStatusByLinkIds(List<Long> linkIds, Long userId, Integer userType);

    /**
     * 插入关联历史
     *
     * @param labelLinks
     * @param newLabels
     * @param userId
     * @param userType
     */
    void saveHis(List<LabelLink> labelLinks, List<Label> newLabels, Long userId, Integer userType);

}
