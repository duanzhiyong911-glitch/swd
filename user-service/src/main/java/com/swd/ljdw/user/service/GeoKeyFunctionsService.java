package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.pojo.GeoKey;
import com.swd.ljdw.user.entity.pojo.GeoKeyFunctions;
import com.baomidou.mybatisplus.extension.service.IService;
import org.apache.ibatis.annotations.Param;

/**
* @author 20438
* @description 针对表【tgeokey_functions(geoKey功能配置表)】的数据库操作Service
* @createDate 2025-09-16 14:12:58
*/
public interface GeoKeyFunctionsService extends IService<GeoKeyFunctions> {

    /**
     * 批量插入功能配置
     *
     * @param geoKey:关联对象
     */
    void insertGeoKeyFunctions(GeoKey geoKey);


    /**
     * 按geoKeyId 删除关联关系
     *
     * @param geoKeyId:关联id
     */
    void deleteByGeoKeyId(@Param("geoKeyId") Integer geoKeyId);

    /**
     * 按geoKeyId 更新关联关系
     *
     * @param geoKey:关联对象
     */
    void updateGeoKeyFunctions(GeoKey geoKey);


}
