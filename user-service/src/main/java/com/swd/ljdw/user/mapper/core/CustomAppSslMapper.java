package com.swd.ljdw.user.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.user.entity.pojo.customapp.CustomAppSsl;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 20438
* @description 针对表【t_custom_app_ssl(SSL证书配置表)】的数据库操作Mapper
* @createDate 2025-10-31 10:46:20
* @Entity com.swd.ljdw.user.entity.pojo.customApp.CustomAppSsl
*/
public interface CustomAppSslMapper extends BaseMapper<CustomAppSsl> {

    List<CustomAppSsl> selectByAppId(Long appId);

    void removeByAppId(@Param("appId") Long appId);

}




