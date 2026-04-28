package com.swd.ljdw.general.mapper.core;

import com.swd.ljdw.general.entity.openapi.pojo.OAuth2Client;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OAuth2ClientMapper {

    /**
     * 通过ID查询单条数据 
     *
     * @param id 主键
     * @return 实例对象
     */
    OAuth2Client queryById(Long id);
    /**
     * 统计总行数
     *
     * @param oAuth2Client 查询条件
     * @return 总行数
     */
    long count(OAuth2Client oAuth2Client);
    /**
     * 新增数据
     *
     * @param oAuth2Client 实例对象
     * @return 影响行数
     */
    int insert(OAuth2Client oAuth2Client);
    /**
     * 批量新增数据
     *
     * @param entities List<OAuth2Client> 实例对象列表
     * @return 影响行数
     */
    int insertBatch(@Param("entities") List<OAuth2Client> entities);
    /**
     * 批量新增或按主键更新数据
     *
     * @param entities List<OAuth2Client> 实例对象列表
     * @return 影响行数
     */
    int insertOrUpdateBatch(@Param("entities") List<OAuth2Client> entities);
    /**
     * 更新数据
     *
     * @param oAuth2Client 实例对象
     * @return 影响行数
     */
    int update(OAuth2Client oAuth2Client);
    /**
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 根据客户端id查询有效的客户端
     * @param clientId  客户端id
     * @return  客户端信息
     */
    OAuth2Client queryActiveClient(@Param("clientId") String clientId);

    OAuth2Client queryActiveClientV2(@Param("clientId") String clientId,@Param("clientSecret") String clientSecret);
}
