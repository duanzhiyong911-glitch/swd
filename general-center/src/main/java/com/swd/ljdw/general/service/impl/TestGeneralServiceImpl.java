package com.swd.ljdw.general.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.commons.pojo.sync.CarJoin;
import com.swd.ljdw.commons.pojo.sync.EnterpriseJoin;
import com.swd.ljdw.commons.pojo.sync.SyncCarJoinMsg;
import com.swd.ljdw.commons.pojo.sync.SyncEnterpriseJoinMsg;
import com.swd.ljdw.general.config.SnowFlakeComponent;
import com.swd.ljdw.general.convertor.TestGeneralConvertor;
import com.swd.ljdw.general.entity.dto.TestGeneralPageMultiTableResDto;
import com.swd.ljdw.general.entity.dto.TestGeneralSaveReqDto;
import com.swd.ljdw.general.entity.dto.TestGeneralSaveResDto;
import com.swd.ljdw.general.entity.po.TestGeneral;
import com.swd.ljdw.general.mapper.core.TestGeneralMapper;
import com.swd.ljdw.general.service.TestGeneralService;
import com.swd.ljdw.general.service.mq.MQProducer;
import com.swd.ljdw.general.util.JacksonUtils;
import com.swd.ljdw.general.util.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 测试设备service实现类
 * @author ivanhuang
 */
@Slf4j
@Service("testGeneralService")
@Component
public class TestGeneralServiceImpl extends ServiceImpl<TestGeneralMapper, TestGeneral> implements TestGeneralService {

    @Autowired
    private TestGeneralMapper testGeneralMapper;

    @Autowired
    RedisUtils redisUtils;

    @Value("${pageQuery.pageSizeKey}")
    private String pageSizeKey;

    @Value("${pageQuery.pageNoKey}")
    private String pageNoKey;
    
    @Autowired
    private RemoteCarService carService;
    
    @Autowired
    private RemoteEnterpriseService enterpriseService;
    
    @Autowired
    private MQProducer mqProducer;

    @Override
    public TestGeneralSaveResDto save(TestGeneralSaveReqDto testUserSaveReqDto) {
        TestGeneral po = TestGeneralConvertor.INSTANCE.poFromSaveReqDto(testUserSaveReqDto);
        po.setGeneralTestId(SnowFlakeComponent.getInstance().nextId());
        testGeneralMapper.insert(po);
        return TestGeneralConvertor.INSTANCE.saveResDtoFromPo(po);
    }

    @Override
    public IPage<TestGeneral> pageCurrentTable(Map<String, Object> params) {
        Page<TestGeneral> page = new Page<>();
        if(ObjectUtil.isNotNull(params.get(pageNoKey))) {
            page.setCurrent(Long.valueOf(params.get(pageNoKey).toString()));
        }
        if(ObjectUtil.isNotNull(params.get(pageSizeKey))){
            page.setSize(Long.valueOf(params.get(pageSizeKey).toString()));
        }
        QueryWrapper<TestGeneral> testGeneralQueryWrapper = new QueryWrapper<>();
        if(ObjectUtil.isNotNull(params.get("generalTestName"))){
            testGeneralQueryWrapper.like("general_test_name", params.get("generalTestName"));
        }
        testGeneralQueryWrapper.orderByDesc("update_time");
        return testGeneralMapper.selectPage(page, testGeneralQueryWrapper);
    }

    @Override
    public IPage<TestGeneralPageMultiTableResDto> findUserByPage(Map<String, Object> params) {
        Page<TestGeneralPageMultiTableResDto> page = new Page<>();
        if(ObjectUtil.isNotNull(params.get(pageNoKey))) {
            page.setCurrent(Long.valueOf(params.get(pageNoKey).toString()));
        }
        if(ObjectUtil.isNotNull(params.get(pageSizeKey))){
            page.setSize(Long.valueOf(params.get(pageSizeKey).toString()));
        }
        IPage<TestGeneralPageMultiTableResDto> dtoIPage = testGeneralMapper.findUserByPage(page, params);
        for(TestGeneralPageMultiTableResDto dto : dtoIPage.getRecords()){
//            ehcacheUtils.put("user", dto.getUserTestId().toString(), JSONUtil.toJsonStr(dto));
            redisUtils.set(dto.getGeneralTestId().toString(), JSONUtil.toJsonStr(dto));
        }
        return dtoIPage;
    }

    @Override
    public TestGeneral selectById(Long id) {
//        Object userInfoValue = ehcacheUtils.get("user", String.valueOf(id));
        Object generalInfoValue = redisUtils.get(id.toString());
        if(ObjectUtil.isNotNull(generalInfoValue)){
            log.info("key:" + id + ", value : " + generalInfoValue.toString());
            return JacksonUtils.getJsonToBean((String)generalInfoValue, TestGeneral.class);
        }else {
            return testGeneralMapper.selectById(id);
        }
    }
    
    @Override
    public String SyncCarAndEnterprise() {
        long startTime = System.currentTimeMillis();
        List<CarJoin> carJoins = carService.getAllSyncCarJoinMsgFeign().getData();
        List<EnterpriseJoin> enterpriseJoins = enterpriseService.getAllSyncEnterpriseJoinMsgFeign().getData();
        mqProducer.sendSyncCarJoinMsg(new SyncCarJoinMsg(carJoins, null, null, true));
        mqProducer.sendSyncEnterpriseJoinMsg(new SyncEnterpriseJoinMsg(enterpriseJoins, null, null, true));
        log.info("全量同步car和enterprise发送请求成功");
        return "成功发送请求,总耗时 " + (System.currentTimeMillis() - startTime) + " ms";
    }
}
