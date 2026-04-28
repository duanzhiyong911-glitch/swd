package com.swd.ljdw.general.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.general.entity.dto.TestGeneralPageMultiTableResDto;
import com.swd.ljdw.general.entity.po.TestGeneral;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;
import java.util.Map;

/**
 * 测试通用mapper
 * @author ivanhuang
 */
@Mapper
@Component
public interface TestGeneralMapper extends BaseMapper<TestGeneral> {

    IPage<TestGeneralPageMultiTableResDto> findUserByPage(Page<TestGeneralPageMultiTableResDto> page, @Param("params") Map<String, Object> params);
}
