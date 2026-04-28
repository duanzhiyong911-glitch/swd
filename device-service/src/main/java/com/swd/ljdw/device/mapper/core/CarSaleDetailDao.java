package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.device.entity.dto.CarImportDetailResDto;
import com.swd.ljdw.device.entity.dto.CarSaleDetailDto;
import com.swd.ljdw.device.entity.dto.CarSaleDetailReq;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 *
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
@Mapper
public interface CarSaleDetailDao {

    Integer getListCount(Map<String, Object> params);

    void update(CarSaleDetailDto carSaleDetailDto);

    CarSaleDetailDto selectById(@Param("saleId") Long saleId);

    void insert(CarSaleDetailDto carSaleDetailDto);

    void removeByIds(@Param("array") List<Long> saleIds);

    void insertBatch(List<CarSaleDetailDto> collect);

    IPage<CarSaleDetailDto> getList(@Param("page") IPage<CarImportDetailResDto> page, @Param("param") CarSaleDetailReq req);
}
