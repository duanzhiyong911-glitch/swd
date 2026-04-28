package com.swd.ljdw.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.user.entity.pojo.customapp.CustomAppSsl;
import com.swd.ljdw.user.mapper.core.CustomAppSslMapper;
import com.swd.ljdw.user.service.CustomAppSslService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author 20438
* @description 针对表【t_custom_app_ssl(SSL证书配置表)】的数据库操作Service实现
* @createDate 2025-10-31 10:46:20
*/
@Service
public class CustomAppSslServiceImpl extends ServiceImpl<CustomAppSslMapper, CustomAppSsl>
    implements CustomAppSslService{

    @Autowired
    private CustomAppSslMapper customAppSslMapper;

    @Override
    public List<CustomAppSsl> selectByAppId(Long appId) {
        return customAppSslMapper.selectByAppId(appId);
    }

    @Override
    public void removeByAppId(Long appId) {
        customAppSslMapper.removeByAppId(appId);
    }
}




