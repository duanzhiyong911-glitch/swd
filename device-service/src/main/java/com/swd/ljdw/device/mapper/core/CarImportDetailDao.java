package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.device.entity.dto.CarImportDetailReqDto;
import com.swd.ljdw.device.entity.dto.CarImportDetailResDto;
import com.swd.ljdw.device.entity.po.CarImportDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 *  车辆导入详情
 * 
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
@Mapper
public interface CarImportDetailDao {

    Integer getListCount(Map<String, Object> params);

    void update(CarImportDetail carImportDetail);

    CarImportDetail selectById(@Param("importId") Long importId);

    void insert(CarImportDetail carImportDetail);

    void removeByIds(@Param("array") List<Long> importIds);

    void insertBatch(@Param("list") List<CarImportDetail> collect);

    IPage<CarImportDetailResDto> getList(@Param("page") IPage<CarImportDetailResDto> page, @Param("param") CarImportDetailReqDto req);
}
