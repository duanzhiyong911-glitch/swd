package com.swd.ljdw.user.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.user.entity.dto.customapp.CustomAppListQueryDTO;
import com.swd.ljdw.user.entity.pojo.customapp.CustomApp;
import com.swd.ljdw.user.entity.vo.CustomAppListVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 20438
* @description 针对表【t_custom_app(定制应用配置表)】的数据库操作Mapper
* @createDate 2025-10-31 10:33:01
* @Entity com.swd.ljdw.user.entity.pojo.customApp.CustomApp
*/
public interface CustomAppMapper extends BaseMapper<CustomApp> {

    Boolean countByDomainName(@Param("domainName") String domainName);

    Boolean countByEntId(Long entId);

    IPage<CustomAppListVO> listCustomApps(Page<CustomAppListVO> page, @Param("query") CustomAppListQueryDTO query, @Param("parentLink") String parentLink);

    CustomApp getAppInfoByEntId(Long entId);

    List<CustomApp> getAppInfoByEntIds(@Param("entIds") List<Long> entIds);

    CustomApp getAppInfoByDomainName(String domainName);
}




