package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.pojo.customapp.CustomAppSsl;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author 20438
* @description 针对表【t_custom_app_ssl(SSL证书配置表)】的数据库操作Service
* @createDate 2025-10-31 10:46:20
*/
public interface CustomAppSslService extends IService<CustomAppSsl> {

    List<CustomAppSsl> selectByAppId(Long appId);

    void removeByAppId(Long appId);

}
