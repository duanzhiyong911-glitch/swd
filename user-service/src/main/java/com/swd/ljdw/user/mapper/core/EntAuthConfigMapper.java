package com.swd.ljdw.user.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.user.entity.dto.req.EntAuthConfigSearchReqDto;
import com.swd.ljdw.user.entity.dto.res.EntAuthConfigResDto;
import com.swd.ljdw.user.entity.pojo.EntAuthConfig;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description 客户权限配置
 * @Author ZCone
 * @Since 2023/2/17 9:58
 */
public interface EntAuthConfigMapper {

    /**
     * 插入
     * @param entAuthConfig 客户权限配置
     */
    void insert(EntAuthConfig entAuthConfig);

    /**
     * 更新
     * @param entAuthConfig 客户权限配置
     */
    void update(EntAuthConfig entAuthConfig);

    /**
     * 删除
     * @param id 主键id
     */
    void deleteById(Long id);

    /**
     * 根据客户名称查询
     *
     * @param entAuthConfig 客户名称
     * @return EntAuthConfigResDto
     */
    IPage<EntAuthConfigResDto> getListByCondition(@Param("page") Page<EntAuthConfigSearchReqDto> page, @Param("entAuthConfig") EntAuthConfig entAuthConfig);

    /**
     * 根据客户id获取
     * @param entId 客户id
     * @return EntAuthConfig
     */
    EntAuthConfig getByEntId(@Param("entId") Long entId);

    List<EntAuthConfigResDto> getByEntIdList(@Param("entIdList") List<Long> entIdList);
}
