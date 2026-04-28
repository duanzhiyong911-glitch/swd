package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.api.pojo.device.TestDevicePageMultiTableResDto;
import com.swd.ljdw.api.pojo.device.TestDeviceSaveReqDto;
import com.swd.ljdw.api.pojo.device.TestDeviceSaveResDto;
import com.swd.ljdw.device.entity.po.TestDevice;
import java.util.Map;

/**
 * 测试设备Service
 * @author ivanhuang
 */
public interface TestDeviceService extends IService<TestDevice> {


    TestDeviceSaveResDto save(TestDeviceSaveReqDto testDeviceSaveReqDto);

    IPage<TestDevice> pageCurrentTable(Map<String, Object> params);

    IPage<TestDevicePageMultiTableResDto> findUserByPage(Map<String, Object> params);

    TestDevice selectById(Long id);
}
