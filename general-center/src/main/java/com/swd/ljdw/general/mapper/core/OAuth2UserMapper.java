package com.swd.ljdw.general.mapper.core;

import com.swd.ljdw.general.entity.openapi.pojo.OAuth2User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
@Deprecated
public interface OAuth2UserMapper {

    /**
     * 通过ID查询单条数据 
     *
     * @param id 主键
     * @return 实例对象
     */
    OAuth2User queryById(Long id);
    /**
     * 统计总行数
     *
     * @param oAuth2User 查询条件
     * @return 总行数
     */
    long count(OAuth2User oAuth2User);
    /**
     * 新增数据
     *
     * @param oAuth2User 实例对象
     * @return 影响行数
     */
    int insert(OAuth2User oAuth2User);
    /**
     * 批量新增数据
     *
     * @param entities List<OAuth2User> 实例对象列表
     * @return 影响行数
     */
    int insertBatch(@Param("entities") List<OAuth2User> entities);
    /**
     * 批量新增或按主键更新数据
     *
     * @param entities List<OAuth2User> 实例对象列表
     * @return 影响行数
     */
    int insertOrUpdateBatch(@Param("entities") List<OAuth2User> entities);
    /**
     * 更新数据
     *
     * @param oAuth2User 实例对象
     * @return 影响行数
     */
    int update(OAuth2User oAuth2User);
    /**
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 通过客户端id查询用户
     *
     * @param clientId  客户端id
     * @param username  用户名
     * @return
     */
    OAuth2User queryUserByClientId(@Param("clientId") String clientId, @Param("username") String username);
}
