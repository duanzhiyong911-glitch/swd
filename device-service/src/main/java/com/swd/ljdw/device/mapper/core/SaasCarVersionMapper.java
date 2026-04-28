package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.po.SaasCarVersion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface SaasCarVersionMapper extends BaseMapper<SaasCarVersion> {
    SaasCarVersion getByCarId(Long carId);

    List<SaasCarVersion> getByImeis(List<String> imeiList);

    List<SaasCarVersion> getByCarIds(@Param("carIds") List<Long> carIds);

    void updateDelete(@Param("deletedId")List<Long> deletedId,@Param("deleteStatus") Integer deleteStatus);

    void updateStatus(@Param("expiredId")List<Long> expiredId,@Param("status") Integer status);

    void updateVersionIdAndLifeTime(@Param("ids")List<Long> ids,@Param("newVersionId") Long newVersionId,@Param("lifetime") Integer lifetime);
    
    List<SaasCarVersion> getByEntId(@Param("entId") Long entId);

    @Deprecated
    void delByImeiList(@Param("imeiList") List<String> imeiList);

    @Deprecated
    void delByImeiStr(@Param("imeiStr") String imeiStr);

    void insertBatch(@Param("list")List<SaasCarVersion> orderCarBatches);
}
