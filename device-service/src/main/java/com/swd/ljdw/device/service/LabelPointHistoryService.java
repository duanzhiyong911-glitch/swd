package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.api.pojo.device.RemoteLabelPointHistoryDto;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.req.TempHumidStatisticsDto;
import com.swd.ljdw.device.entity.pojo.label.Label;
import com.swd.ljdw.device.entity.pojo.label.LabelPointHistory;
import com.swd.ljdw.device.entity.pojo.vo.label.LabelVo;
import com.swd.ljdw.device.entity.pojo.vo.label.TempHumidStatisticsVo;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
* @author 74023
* @description 针对表【label_point_history(标签温湿度历史记录)】的数据库操作Service
* @createDate 2024-07-29 18:40:58
*/
public interface LabelPointHistoryService extends IService<LabelPointHistory> {

    /**
     * 获取最新信息
     *
     * @param tagIds
     * @param labels 子标签集合
     */
    List<LabelVo> getNewestMsg(List<String> tagIds, List<Label> labels);

    
    /**
     * 批量插入点位信息
     *
     * @param tagId
     * @param pointList
     */
    void saveOrUpdatePoints(String tagId, List<LabelPointHistory> pointList);

    void saveOrUpdatePointsBatch(List<RemoteLabelPointHistoryDto> labelPointHistoryList);
    /**
     * 插入或更新
     * @param labelPointHistory
     */
    void insertOrUpdate(LabelPointHistory labelPointHistory);
    
    /**
     * 将主设备position转化为新输出方式
     *
     * @param positions
     * @param mapType
     * @param deviceId
     * @return
     */
    TempHumidStatisticsVo position2TempHumid(List<PositionDto> positions, Integer mapType, Long deviceId);
    
    /**
     * 获取子标签温湿度历史记录
     *
     * @param tempHumidStatisticsDto
     * @param label
     * @param mapType
     * @return
     */
    TempHumidStatisticsVo getTempHumidHis(TempHumidStatisticsDto tempHumidStatisticsDto, Label label, Integer mapType);
    
    /**
     * 温湿度历史记录导出
     *
     * @param tempHumidList
     * @param user
     * @param response
     * @param tempHumidStatisticsDto
     */
    void getTempHumidHisExport(TempHumidStatisticsVo tempHumidList, TokenUser user, HttpServletResponse response, TempHumidStatisticsDto tempHumidStatisticsDto);
}
