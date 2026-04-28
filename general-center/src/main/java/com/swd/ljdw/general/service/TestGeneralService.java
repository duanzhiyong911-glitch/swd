package com.swd.ljdw.general.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.general.entity.dto.TestGeneralPageMultiTableResDto;
import com.swd.ljdw.general.entity.dto.TestGeneralSaveReqDto;
import com.swd.ljdw.general.entity.dto.TestGeneralSaveResDto;
import com.swd.ljdw.general.entity.po.TestGeneral;
import java.util.Map;

/**
 * 测试设备Service
 * @author ivanhuang
 */
public interface TestGeneralService extends IService<TestGeneral> {


    TestGeneralSaveResDto save(TestGeneralSaveReqDto testGeneralSaveReqDto);

    IPage<TestGeneral> pageCurrentTable(Map<String, Object> params);

    IPage<TestGeneralPageMultiTableResDto> findUserByPage(Map<String, Object> params);

    TestGeneral selectById(Long id);
    
    String SyncCarAndEnterprise();
}
