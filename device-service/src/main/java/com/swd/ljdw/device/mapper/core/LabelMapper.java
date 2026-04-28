package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.pojo.label.Label;
import com.swd.ljdw.device.entity.pojo.label.LabelDto;
import com.swd.ljdw.device.entity.pojo.label.LabelLink;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 74023
* @description 针对表【label(温度设备子标签)】的数据库操作Mapper
* @createDate 2024-07-29 17:12:08
* @Entity com.swd.ljdw.web.pojo.label.Label
*/
@Mapper
public interface LabelMapper extends BaseMapper<Label> {

    void saveBatch(@Param("labelList") List<Label> labelList);

    List<LabelDto> listLabelByTagNameAndIdLike(@Param("condition") String condition, @Param("labelIds")List<Long> labelIds);
    
    List<LabelLink> listByLabelId(@Param("labelId") Long labelId);
}




