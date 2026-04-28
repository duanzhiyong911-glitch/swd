package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.pojo.label.LabelLink;
import com.swd.ljdw.device.entity.pojo.label.LabelLinkDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 74023
* @description 针对表【label_link(设备与子标签连接表)】的数据库操作Mapper
* @createDate 2024-07-29 18:31:48
* @Entity com.swd.ljdw.web.pojo.label.LabelLink
*/
@Mapper
public interface LabelLinkMapper extends BaseMapper<LabelLink> {

    List<LabelLink> selectByImei(@Param("imei") String imei);

    void saveBatch(@Param("labelLinks") List<LabelLink> labelLinks);

    List<LabelLinkDto> listLabelLinkByCarId(@Param("carId")Long carId);

    List<LabelLinkDto> listLabelLinkByCarIds(@Param("carIds")List<Long> carIds);

    List<LabelLinkDto> listLabelLinkBSubFlag(@Param("objId")Long objId, @Param("subFlag")Integer subFlag,@Param("parentLink")String parentLink, @Param("objType")Integer objType);
}




