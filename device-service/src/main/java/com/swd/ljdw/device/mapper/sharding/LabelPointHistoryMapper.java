package com.swd.ljdw.device.mapper.sharding;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.pojo.label.LabelPointHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
* @author 74023
* @description 针对表【label_point_history(标签温湿度历史记录)】的数据库操作Mapper
* @createDate 2024-07-29 18:40:58
* @Entity com.swd.ljdw.web.pojo.label.LabelPointHistory
*/
@Mapper
public interface LabelPointHistoryMapper extends BaseMapper<LabelPointHistory> {
    
    /**
     * 获取平均温度
     * @param startTime
     * @param endTime
     * @param tagId
     * @return
     */
    Integer getAvgTemp(@Param("startTime") String startTime,@Param("endTime") String endTime,@Param("tagId") String tagId);


    /**
     * 保存或更新
     * @param labelPointHistory
     */
    void saveOrUpdate(@Param("param") LabelPointHistory labelPointHistory);
    
}




