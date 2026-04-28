package com.swd.ljdw.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.user.entity.pojo.GeoKey;
import com.swd.ljdw.user.entity.pojo.GeoKeyFunctions;
import com.swd.ljdw.user.service.GeoKeyFunctionsService;
import com.swd.ljdw.user.mapper.core.GeoKeyFunctionsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
* @author 20438
* @description 针对表【tgeokey_functions(geoKey功能配置表)】的数据库操作Service实现
* @createDate 2025-09-16 14:12:58
*/
@Service
public class GeoKeyFunctionsServiceImpl extends ServiceImpl<GeoKeyFunctionsMapper, GeoKeyFunctions>
    implements GeoKeyFunctionsService {

    @Autowired
    private GeoKeyFunctionsMapper geokeyFunctionsMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertGeoKeyFunctions(GeoKey geoKey) {
        List<Integer> functions = geoKey.getFunctions();
        List<GeoKeyFunctions> geoKeyFunctionsList = new ArrayList<>();
        for (Integer functionId : functions) {
            GeoKeyFunctions geokeyFunctions = new GeoKeyFunctions();
            geokeyFunctions.setGeoKeyId(geoKey.getGeoKeyId());
            geokeyFunctions.setFunctionId(functionId);
            geoKeyFunctionsList.add(geokeyFunctions);
        }
        if (!geoKeyFunctionsList.isEmpty()) {
            saveBatch(geoKeyFunctionsList);
        }
    }

    @Override
    public void deleteByGeoKeyId(Integer geoKeyId) {
        geokeyFunctionsMapper.deleteByGeoKeyId(geoKeyId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateGeoKeyFunctions(GeoKey geoKey) {
        deleteByGeoKeyId(geoKey.getGeoKeyId());
        insertGeoKeyFunctions(geoKey);
    }

}




