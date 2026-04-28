package com.swd.ljdw.general.service.openapi;


import com.swd.ljdw.general.entity.openapi.pojo.OAuth2User;

/**
 * 处理用户业务层
 * @author LiuYadai 2022年12月20日17:42:01
 */
@Deprecated
public interface OAuth2UserService {

    /**
     * 校验用户是否注册在指定商户下
     * @param username  用户名
     * @param clientId  客户端id
     * @return  TRUE or FALSE
     */
    boolean checkUsername(String username, String clientId);

    /**
     * 根据客户端id查询指定用户信息
     * @param clientId  客户端id
     * @param username  用户名
     * @return  OAuth2User
     */
    OAuth2User findUserByClientId(String clientId, String username);
}
