package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.device.entity.dto.CarImportDetailResDto;
import com.swd.ljdw.device.entity.dto.CarTransferDetailReqDto;
import com.swd.ljdw.device.entity.po.CarTransferDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 *
 * 
 * @author saiuna
 * @date 2021-01-22 20:33:20
 */
@Mapper
public interface CarTransferDetailDao {

    Integer getListCount(Map<String, Object> params);

    void update(CarTransferDetail carTransferDetail);

    CarTransferDetail selectById(@Param("tranferId") Long tranferId);

    void insert(CarTransferDetail carTransferDetail);

    void removeByIds(@Param("array") List<Long> tranferIds);

    void insertBatch(@Param("list") List<CarTransferDetail> collect);

    IPage<CarTransferDetail> getList(@Param("page") IPage<CarImportDetailResDto> page, @Param("param") CarTransferDetailReqDto req);
}
