package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.GeoKeyFunctions;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 20438
* @description 针对表【tgeokey_functions(geoKey功能配置表)】的数据库操作Mapper
* @createDate 2025-09-16 14:12:58
* @Entity com.swd.ljdw.user.entity.pojo.TgeokeyFunctions
*/
public interface GeoKeyFunctionsMapper extends BaseMapper<GeoKeyFunctions> {

    /**
     * 按geoKeyId 删除关联配置功能
     *
     * @param geoKeyId:关联id
     */
    void deleteByGeoKeyId(@Param("geoKeyId") Integer geoKeyId);

    /**
     * 按geoKeyId 查找关联配置功能
     *
     * @param geoKeyId:关联id
     */
    List<GeoKeyFunctions> selectByGeoKeyId(@Param("geoKeyId") Integer geoKeyId);

    /**
     * 按geoKeyId 查找关联配置功能
     *
     * @param geoKeyIds:关联id列表
     */
    List<GeoKeyFunctions> selectByGeoKeyIds(@Param("geoKeyIds") List<Integer> geoKeyIds);

    /**
     * 按geoKeyId和功能id 查找关联配置功能
     *
     * @param geoKeyId:关联id
     * @param functionId:功能id
     */
    GeoKeyFunctions selectByGeoKeyIdAndFunctionId(@Param("geoKeyId") Integer geoKeyId, @Param("functionId") Integer functionId);
}




