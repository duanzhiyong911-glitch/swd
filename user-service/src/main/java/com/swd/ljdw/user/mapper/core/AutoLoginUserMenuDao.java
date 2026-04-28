package com.swd.ljdw.user.mapper.core;

import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 免登录用户定制菜单
 * @author LiuYadai
 */
public interface AutoLoginUserMenuDao {

    /**
     * 根据用户id查询菜单id
     * @param userId    用户id
     * @return  菜单id
     */
    List<Long> queryMenuIdByUserId(@Param("userId") Long userId);

}
