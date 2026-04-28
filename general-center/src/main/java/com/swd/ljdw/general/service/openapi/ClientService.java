package com.swd.ljdw.general.service.openapi;


import com.swd.ljdw.general.entity.openapi.pojo.OAuth2Client;

import java.util.List;

public interface ClientService {

    OAuth2Client createClient(OAuth2Client client);// 创建客户端
    OAuth2Client updateClient(OAuth2Client client);// 更新客户端
    void deleteClient(Long clientId);// 删除客户端
    OAuth2Client findOne(Long clientId);// 根据id查找客户端
    List<OAuth2Client> findAll();// 查找所有
    OAuth2Client findByClientId(String clientId);// 根据客户端id查找客户端
    OAuth2Client findByClientSecret(String clientSecret);//根据客户端安全KEY查找客户端

    /**
     * 获取有效的客户端
     * @param clientId  客户端id
     * @return OAuth2Client
     */
    OAuth2Client findActiveClient(String clientId);

    OAuth2Client findActiveClientV2(String clientId,String clientSecret);
}
