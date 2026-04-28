package com.swd.ljdw.multimedia.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.multimedia.entity.dto.TestMediaPageMultiTableResDto;
import com.swd.ljdw.multimedia.entity.po.TestMedia;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;
import java.util.Map;


/**
 * 测试用户mapper
 * @author ivanhuang
 */
@Mapper
@Component
public interface TestMediaMapper extends BaseMapper<TestMedia> {

    IPage<TestMediaPageMultiTableResDto> findMediaByPage(Page<TestMediaPageMultiTableResDto> page, @Param("params") Map<String, Object> params);
}
