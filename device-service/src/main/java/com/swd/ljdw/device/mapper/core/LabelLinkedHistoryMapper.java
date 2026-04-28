package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.pojo.label.LabelLinkedHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 74023
* @description 针对表【label_linked_history(标签关联历史)】的数据库操作Mapper
* @createDate 2024-07-29 18:35:01
* @Entity com.swd.ljdw.web.pojo.label.LabelLinkedHistory
*/
@Mapper
public interface LabelLinkedHistoryMapper extends BaseMapper<LabelLinkedHistory> {

    void cancelStatusByLinkIds(@Param("linkIds") List<Long> linkIds,@Param("userId")  Long userId,@Param("userType")  Integer userType,@Param("updateTime")  String updateTime);

    void saveBatch(@Param("labelLinkedHistories") List<LabelLinkedHistory> labelLinkedHistories);

}




