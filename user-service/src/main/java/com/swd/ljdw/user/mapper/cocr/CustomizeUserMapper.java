package com.swd.ljdw.user.mapper.cocr;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.user.entity.pojo.cocr.CustomizeUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 定制用户表 Mapper 接口
 *
 * @author : icxx
 * @since 2023-08-22
 * @version 1.0
 */
@Mapper
public interface CustomizeUserMapper extends BaseMapper<CustomizeUser> {

    CustomizeUser select(@Param("userId") Long userId);

    List<CustomizeUser> getByEmailList(@Param("list") List<String> emailList);
}
