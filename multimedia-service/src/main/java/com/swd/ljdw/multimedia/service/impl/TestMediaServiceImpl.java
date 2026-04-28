package com.swd.ljdw.multimedia.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.multimedia.config.SnowFlakeComponent;
import com.swd.ljdw.multimedia.convertor.TestMediaConvertor;
import com.swd.ljdw.multimedia.entity.dto.TestMediaPageMultiTableResDto;
import com.swd.ljdw.multimedia.entity.dto.TestMediaSaveReqDto;
import com.swd.ljdw.multimedia.entity.dto.TestMediaSaveResDto;
import com.swd.ljdw.multimedia.entity.po.TestMedia;
import com.swd.ljdw.multimedia.mapper.core.TestMediaMapper;
import com.swd.ljdw.multimedia.service.EhcacheService;
import com.swd.ljdw.multimedia.service.TestMediaService;
import com.swd.ljdw.multimedia.util.JacksonUtils;
import com.swd.ljdw.multimedia.util.RedisUtils;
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
@Service("testMediaService")
@Component
public class TestMediaServiceImpl extends ServiceImpl<TestMediaMapper, TestMedia> implements TestMediaService {

    @Autowired
    private TestMediaMapper testMediaMapper;

    @Autowired
    EhcacheService ehcacheService;

    @Autowired
    RedisUtils redisUtils;

    @Value("${pageQuery.pageSizeKey}")
    private String pageSizeKey;

    @Value("${pageQuery.pageNoKey}")
    private String pageNoKey;

    @Override
    public TestMediaSaveResDto save(TestMediaSaveReqDto testUserSaveReqDto) {
        TestMedia po = TestMediaConvertor.INSTANCE.poFromSaveReqDto(testUserSaveReqDto);
        po.setMediaTestId(SnowFlakeComponent.getInstance().nextId());
//        po.setUserTestId(Long.valueOf(0));
        testMediaMapper.insert(po);
        return TestMediaConvertor.INSTANCE.saveResDtoFromPo(po);
    }

    @Override
    public IPage<TestMedia> pageCurrentTable(Map<String, Object> params) {
        Page<TestMedia> page = new Page<>();
        if(ObjectUtil.isNotNull(params.get(pageNoKey))) {
            page.setCurrent(Long.valueOf(params.get(pageNoKey).toString()));
        }
        if(ObjectUtil.isNotNull(params.get(pageSizeKey))){
            page.setSize(Long.valueOf(params.get(pageSizeKey).toString()));
        }
        QueryWrapper<TestMedia> testMediaQueryWrapper = new QueryWrapper<>();
        if(ObjectUtil.isNotNull(params.get("mediaTestName"))){
            testMediaQueryWrapper.like("media_test_name", params.get("mediaTestName"));
        }
        testMediaQueryWrapper.orderByDesc("update_time");
        return testMediaMapper.selectPage(page, testMediaQueryWrapper);
    }

    @Override
    public IPage<TestMediaPageMultiTableResDto> findMediaByPage(Map<String, Object> params) {
        Page<TestMediaPageMultiTableResDto> page = new Page<>();
        if(ObjectUtil.isNotNull(params.get(pageNoKey))) {
            page.setCurrent(Long.valueOf(params.get(pageNoKey).toString()));
        }
        if(ObjectUtil.isNotNull(params.get(pageSizeKey))){
            page.setSize(Long.valueOf(params.get(pageSizeKey).toString()));
        }
        IPage<TestMediaPageMultiTableResDto> dtoIPage = testMediaMapper.findMediaByPage(page, params);
        for(TestMediaPageMultiTableResDto dto : dtoIPage.getRecords()){
//            ehcacheUtils.put("user", dto.getUserTestId().toString(), JSONUtil.toJsonStr(dto));
            redisUtils.set(dto.getMediaTestId().toString(), JSONUtil.toJsonStr(dto));
        }
        return dtoIPage;
    }

    @Override
    public TestMedia selectById(Long id) {
//        Object userInfoValue = ehcacheUtils.get("user", String.valueOf(id));
        Object mediaInfoValue = redisUtils.get(id.toString());
        if(ObjectUtil.isNotNull(mediaInfoValue)){
            log.info("key:" + id + ", value : " + mediaInfoValue.toString());
            return JacksonUtils.getJsonToBean((String)mediaInfoValue, TestMedia.class);
        }else {
            return testMediaMapper.selectById(id);
        }
    }
}
