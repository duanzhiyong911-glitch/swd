package com.swd.ljdw.general.service.openapi.impl;


import com.swd.ljdw.general.entity.openapi.pojo.OAuth2User;
import com.swd.ljdw.general.mapper.core.OAuth2UserMapper;
import com.swd.ljdw.general.service.openapi.OAuth2UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Objects;

@Service
@Deprecated
public class OAuth2UserServiceImpl implements OAuth2UserService {

    private OAuth2UserMapper userMapper;
    @Autowired
    public void setUserMapper(OAuth2UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public boolean checkUsername(String username, String clientId) {
        if (!StringUtils.hasLength(username) || !StringUtils.hasLength(clientId)) {
            return false;
        }
        OAuth2User user = userMapper.queryUserByClientId(clientId, username);
        return Objects.nonNull(user);
    }

    @Override
    public OAuth2User findUserByClientId(String clientId, String username) {
        if (!StringUtils.hasLength(username) || !StringUtils.hasLength(clientId)) {
            return new OAuth2User();
        }
        return userMapper.queryUserByClientId(clientId, username);
    }
}
