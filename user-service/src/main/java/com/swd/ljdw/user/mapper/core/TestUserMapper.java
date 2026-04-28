package com.swd.ljdw.user.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.user.entity.dto.TestUserPageMultiTableResDto;
import com.swd.ljdw.user.entity.po.TestUser;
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
public interface TestUserMapper extends BaseMapper<TestUser> {

    IPage<TestUserPageMultiTableResDto> findUserByPage(Page<TestUserPageMultiTableResDto> page, @Param("params") Map<String, Object> params);
}
