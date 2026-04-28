package com.swd.ljdw.pay.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.pay.config.SnowFlakeComponent;
import com.swd.ljdw.pay.convertor.TestPayConvertor;
import com.swd.ljdw.pay.entity.dto.TestPayPageMultiTableResDto;
import com.swd.ljdw.pay.entity.dto.TestPaySaveReqDto;
import com.swd.ljdw.pay.entity.dto.TestPaySaveResDto;
import com.swd.ljdw.pay.entity.po.TestPay;
import com.swd.ljdw.pay.mapper.core.TestPayMapper;
import com.swd.ljdw.pay.service.TestPayService;
import com.swd.ljdw.pay.util.JacksonUtils;
import com.swd.ljdw.pay.util.RedisUtils;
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
@Service("testPayService")
@Component
public class TestPayServiceImpl extends ServiceImpl<TestPayMapper, TestPay> implements TestPayService {

    @Autowired
    private TestPayMapper testPayMapper;

    @Autowired
    RedisUtils redisUtils;

    @Value("${pageQuery.pageSizeKey}")
    private String pageSizeKey;

    @Value("${pageQuery.pageNoKey}")
    private String pageNoKey;

    @Override
    public TestPaySaveResDto save(TestPaySaveReqDto testUserSaveReqDto) {
        TestPay po = TestPayConvertor.INSTANCE.poFromSaveReqDto(testUserSaveReqDto);
        po.setPayTestId(SnowFlakeComponent.getInstance().nextId());
        testPayMapper.insert(po);
        return TestPayConvertor.INSTANCE.saveResDtoFromPo(po);
    }

    @Override
    public IPage<TestPay> pageCurrentTable(Map<String, Object> params) {
        Page<TestPay> page = new Page<>();
        if(ObjectUtil.isNotNull(params.get(pageNoKey))) {
            page.setCurrent(Long.valueOf(params.get(pageNoKey).toString()));
        }
        if(ObjectUtil.isNotNull(params.get(pageSizeKey))){
            page.setSize(Long.valueOf(params.get(pageSizeKey).toString()));
        }
        QueryWrapper<TestPay> testPayQueryWrapper = new QueryWrapper<>();
        if(ObjectUtil.isNotNull(params.get("payTestName"))){
            testPayQueryWrapper.like("pay_test_name", params.get("payTestName"));
        }
        testPayQueryWrapper.orderByDesc("update_time");
        return testPayMapper.selectPage(page, testPayQueryWrapper);
    }

    @Override
    public IPage<TestPayPageMultiTableResDto> findUserByPage(Map<String, Object> params) {
        Page<TestPayPageMultiTableResDto> page = new Page<>();
        if(ObjectUtil.isNotNull(params.get(pageNoKey))) {
            page.setCurrent(Long.valueOf(params.get(pageNoKey).toString()));
        }
        if(ObjectUtil.isNotNull(params.get(pageSizeKey))){
            page.setSize(Long.valueOf(params.get(pageSizeKey).toString()));
        }
        IPage<TestPayPageMultiTableResDto> dtoIPage = testPayMapper.findUserByPage(page, params);
        for(TestPayPageMultiTableResDto dto : dtoIPage.getRecords()){
//            ehcacheUtils.put("user", dto.getUserTestId().toString(), JSONUtil.toJsonStr(dto));
            redisUtils.set(dto.getPayTestId().toString(), JSONUtil.toJsonStr(dto));
        }
        return dtoIPage;
    }

    @Override
    public TestPay selectById(Long id) {
//        Object userInfoValue = ehcacheUtils.get("user", String.valueOf(id));
        Object payInfoValue = redisUtils.get(id.toString());
        if(ObjectUtil.isNotNull(payInfoValue)){
            log.info("key:" + id + ", value : " + payInfoValue.toString());
            return JacksonUtils.getJsonToBean((String)payInfoValue, TestPay.class);
        }else {
            return testPayMapper.selectById(id);
        }
    }
}
