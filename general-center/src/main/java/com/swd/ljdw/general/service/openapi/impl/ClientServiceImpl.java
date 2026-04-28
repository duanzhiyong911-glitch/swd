package com.swd.ljdw.general.service.openapi.impl;

import com.swd.ljdw.general.entity.openapi.pojo.OAuth2Client;
import com.swd.ljdw.general.mapper.core.OAuth2ClientMapper;
import com.swd.ljdw.general.service.openapi.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClientServiceImpl implements ClientService {

    private OAuth2ClientMapper clientMapper;
    @Autowired
    public void setClientMapper(OAuth2ClientMapper clientMapper) {
        this.clientMapper = clientMapper;
    }

    @Override
    public OAuth2Client createClient(OAuth2Client client) {
        return null;
    }

    @Override
    public OAuth2Client updateClient(OAuth2Client client) {
        return null;
    }

    @Override
    public void deleteClient(Long clientId) {

    }

    @Override
    public OAuth2Client findOne(Long clientId) {
        return null;
    }

    @Override
    public List<OAuth2Client> findAll() {
        return null;
    }

    @Override
    public OAuth2Client findByClientId(String clientId) {
        return null;
    }

    @Override
    public OAuth2Client findByClientSecret(String clientSecret) {
        return null;
    }

    @Override
    public OAuth2Client findActiveClient(String clientId) {
        return clientMapper.queryActiveClient(clientId);
    }

    @Override
    public OAuth2Client findActiveClientV2(String clientId,String clientSecret) {
        return clientMapper.queryActiveClientV2(clientId,clientSecret);
    }

}
