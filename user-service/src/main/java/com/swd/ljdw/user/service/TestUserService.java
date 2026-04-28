package com.swd.ljdw.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.user.entity.dto.TestUserPageMultiTableResDto;
import com.swd.ljdw.user.entity.dto.TestUserSaveReqDto;
import com.swd.ljdw.user.entity.dto.TestUserSaveResDto;
import com.swd.ljdw.user.entity.po.TestUser;

import java.util.Map;


/**
 * 测试用户Service
 * @author ivanhuang
 */
public interface TestUserService extends IService<TestUser> {


    TestUserSaveResDto save(TestUserSaveReqDto testUserSaveReqDto);

    IPage<TestUser> pageCurrentTable(Map<String, Object> params);

    IPage<TestUserPageMultiTableResDto> findUserByPage(Map<String, Object> params);

    TestUser selectById(Long id);
}
