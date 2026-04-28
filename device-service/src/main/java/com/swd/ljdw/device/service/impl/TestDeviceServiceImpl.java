package com.swd.ljdw.device.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.api.pojo.device.TestDevicePageMultiTableResDto;
import com.swd.ljdw.api.pojo.device.TestDeviceSaveReqDto;
import com.swd.ljdw.api.pojo.device.TestDeviceSaveResDto;
import com.swd.ljdw.device.convertor.TestDeviceConvertor;
import com.swd.ljdw.device.entity.po.TestDevice;
import com.swd.ljdw.device.mapper.core.TestDeviceMapper;
import com.swd.ljdw.device.service.TestDeviceService;
import com.swd.ljdw.device.config.SnowFlakeComponent;
import com.swd.ljdw.device.util.JacksonUtils;
import com.swd.ljdw.device.util.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import java.util.Map;

/**
 * 测试设备service实现类
 * @author ivanhuang
 */
@Slf4j
@Service("testDeviceService")
@Component
public class TestDeviceServiceImpl extends ServiceImpl<TestDeviceMapper, TestDevice> implements TestDeviceService {

    @Autowired
    private TestDeviceMapper testDeviceMapper;

    @Autowired
    RedisUtils redisUtils;

    @Value("${pageQuery.pageSizeKey}")
    private String pageSizeKey;

    @Value("${pageQuery.pageNoKey}")
    private String pageNoKey;

    @Override
    public TestDeviceSaveResDto save(TestDeviceSaveReqDto testUserSaveReqDto) {
        TestDevice po = TestDeviceConvertor.INSTANCE.poFromSaveReqDto(testUserSaveReqDto);
        po.setDeviceTestId(SnowFlakeComponent.getInstance().nextId());
        testDeviceMapper.insert(po);
        return TestDeviceConvertor.INSTANCE.saveResDtoFromPo(po);
    }

    @Override
    public IPage<TestDevice> pageCurrentTable(Map<String, Object> params) {
        Page<TestDevice> page = new Page<>();
        if(ObjectUtil.isNotNull(params.get(pageNoKey))) {
            page.setCurrent(Long.valueOf(params.get(pageNoKey).toString()));
        }
        if(ObjectUtil.isNotNull(params.get(pageSizeKey))){
            page.setSize(Long.valueOf(params.get(pageSizeKey).toString()));
        }
        QueryWrapper<TestDevice> testDeviceQueryWrapper = new QueryWrapper<>();
        if(ObjectUtil.isNotNull(params.get("deviceTestName"))){
            testDeviceQueryWrapper.like("device_test_name", params.get("deviceTestName"));
        }
        testDeviceQueryWrapper.orderByDesc("update_time");
        return testDeviceMapper.selectPage(page, testDeviceQueryWrapper);
    }

    @Override
    public IPage<TestDevicePageMultiTableResDto> findUserByPage(Map<String, Object> params) {
        Page<TestDevicePageMultiTableResDto> page = new Page<>();
        if(ObjectUtil.isNotNull(params.get(pageNoKey))) {
            page.setCurrent(Long.valueOf(params.get(pageNoKey).toString()));
        }
        if(ObjectUtil.isNotNull(params.get(pageSizeKey))){
            page.setSize(Long.valueOf(params.get(pageSizeKey).toString()));
        }
        IPage<TestDevicePageMultiTableResDto> dtoIPage = testDeviceMapper.findUserByPage(page, params);
        for(TestDevicePageMultiTableResDto dto : dtoIPage.getRecords()){
//            ehcacheUtils.put("user", dto.getUserTestId().toString(), JSONUtil.toJsonStr(dto));
            redisUtils.set(dto.getDeviceTestId().toString(), JSONUtil.toJsonStr(dto));
        }
        return dtoIPage;
    }

    @Override
    public TestDevice selectById(Long id) {
//        Object userInfoValue = ehcacheUtils.get("user", String.valueOf(id));
        Object deviceInfoValue = redisUtils.get(id.toString());
        if(ObjectUtil.isNotNull(deviceInfoValue)){
            log.info("key:" + id + ", value : " + deviceInfoValue.toString());
            return JacksonUtils.getJsonToBean((String)deviceInfoValue, TestDevice.class);
        }else {
            return testDeviceMapper.selectById(id);
        }
    }
}
