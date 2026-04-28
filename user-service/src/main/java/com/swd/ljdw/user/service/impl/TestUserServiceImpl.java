package com.swd.ljdw.user.service.impl;


import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.user.config.SnowFlakeComponent;
import com.swd.ljdw.user.convertor.TestUserConvertor;
import com.swd.ljdw.user.entity.dto.TestUserPageMultiTableResDto;
import com.swd.ljdw.user.entity.dto.TestUserSaveReqDto;
import com.swd.ljdw.user.entity.dto.TestUserSaveResDto;
import com.swd.ljdw.user.entity.po.TestUser;
import com.swd.ljdw.user.mapper.core.TestUserMapper;
import com.swd.ljdw.user.service.TestUserService;
import com.swd.ljdw.user.util.JacksonUtils;
import com.swd.ljdw.user.util.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 测试用户service实现类
 * @author ivanhuang
 */
@Slf4j
@Service("testUserService")
@Component
public class TestUserServiceImpl extends ServiceImpl<TestUserMapper, TestUser> implements TestUserService {

    @Autowired
    private TestUserMapper testUserMapper;

    @Autowired
    RedisUtils redisUtils;

    @Value("${pageQuery.pageSizeKey}")
    private String pageSizeKey;

    @Value("${pageQuery.pageNoKey}")
    private String pageNoKey;

    @Override
    public TestUserSaveResDto save(TestUserSaveReqDto testUserSaveReqDto) {
        TestUser po = TestUserConvertor.INSTANCE.poFromSaveReqDto(testUserSaveReqDto);
        po.setUserTestId(SnowFlakeComponent.getInstance().nextId());
        testUserMapper.insert(po);
        return TestUserConvertor.INSTANCE.saveResDtoFromPo(po);
    }

    @Override
    public IPage<TestUser> pageCurrentTable(Map<String, Object> params) {
        Page<TestUser> page = new Page<>();
        if(ObjectUtil.isNotNull(params.get(pageNoKey))) {
            page.setCurrent(Long.valueOf(params.get(pageNoKey).toString()));
        }
        if(ObjectUtil.isNotNull(params.get(pageSizeKey))){
            page.setSize(Long.valueOf(params.get(pageSizeKey).toString()));
        }
        QueryWrapper<TestUser> testUserQueryWrapper = new QueryWrapper<>();
        if(ObjectUtil.isNotNull(params.get("userTestName"))){
            testUserQueryWrapper.like("user_test_name", params.get("userTestName"));
        }
        if(ObjectUtil.isNotNull(params.get("userTestAge"))){
            testUserQueryWrapper.eq("user_test_age", params.get("userTestAge"));
        }
        testUserQueryWrapper.orderByDesc("update_time");
        return testUserMapper.selectPage(page, testUserQueryWrapper);

    }

    @Override
    public IPage<TestUserPageMultiTableResDto> findUserByPage(Map<String, Object> params) {
        Page<TestUserPageMultiTableResDto> page = new Page<>();
        if(ObjectUtil.isNotNull(params.get(pageNoKey))) {
            page.setCurrent(Long.valueOf(params.get(pageNoKey).toString()));
        }
        if(ObjectUtil.isNotNull(params.get(pageSizeKey))){
            page.setSize(Long.valueOf(params.get(pageSizeKey).toString()));
        }
        IPage<TestUserPageMultiTableResDto> dtoIPage = testUserMapper.findUserByPage(page, params);
        for(TestUserPageMultiTableResDto dto : dtoIPage.getRecords()){
//            ehcacheUtils.put("user", dto.getUserTestId().toString(), JSONUtil.toJsonStr(dto));
            redisUtils.set(dto.getUserTestId().toString(), JSONUtil.toJsonStr(dto));
        }
        return dtoIPage;
    }

    @Override
    public TestUser selectById(Long id) {
//        Object userInfoValue = ehcacheUtils.get("user", String.valueOf(id));
        Object userInfoValue = redisUtils.get(id.toString());
        if(ObjectUtil.isNotNull(userInfoValue)){
            log.info("key:" + id + ", value : " + userInfoValue.toString());
            return JacksonUtils.getJsonToBean((String)userInfoValue, TestUser.class);
        }else {
            return testUserMapper.selectById(id);
        }
    }
}
