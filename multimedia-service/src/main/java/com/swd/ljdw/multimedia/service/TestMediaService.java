package com.swd.ljdw.multimedia.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.multimedia.entity.dto.TestMediaPageMultiTableResDto;
import com.swd.ljdw.multimedia.entity.dto.TestMediaSaveReqDto;
import com.swd.ljdw.multimedia.entity.dto.TestMediaSaveResDto;
import com.swd.ljdw.multimedia.entity.po.TestMedia;
import java.util.Map;

/**
 * 测试设备Service
 * @author ivanhuang
 */
public interface TestMediaService extends IService<TestMedia> {


    TestMediaSaveResDto save(TestMediaSaveReqDto testMediaSaveReqDto);

    IPage<TestMedia> pageCurrentTable(Map<String, Object> params);

    IPage<TestMediaPageMultiTableResDto> findMediaByPage(Map<String, Object> params);

    TestMedia selectById(Long id);
}
