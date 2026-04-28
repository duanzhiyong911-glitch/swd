package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.device.entity.dto.ClientAmazonRelationDto;
import com.swd.ljdw.device.entity.pojo.vo.ClientAmazonRelationVo;
import com.swd.ljdw.device.mapper.core.ClientAmazonRelationDao;
import com.swd.ljdw.device.service.ClientAmazonRelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClientAmazonRelationServiceImpl implements ClientAmazonRelationService {

    @Autowired
    private ClientAmazonRelationDao clientAmazonRelationDao;

    @Override
    @Transactional
    public int insert(ClientAmazonRelationDto clientAmazonRelationDto) {
        int insert = clientAmazonRelationDao.insert(clientAmazonRelationDto);
        if (insert <= 0){
            throw new BaseException(SourceErrorType.SERVICE);
        }
        return insert;
    }

    @Override
    public ClientAmazonRelationVo selectByAmazonImei(String imei) {
        return clientAmazonRelationDao.selectByAmazonImei(imei);
    }

    @Override
    @Transactional
    public void unboundCarRelation(Long carId){
        ClientAmazonRelationVo clientAmazonRelationVo = clientAmazonRelationDao.selectByCarId(carId);
        if (clientAmazonRelationVo == null){
            return;
        }
        int delete = clientAmazonRelationDao.delete(carId);
        if (delete <= 0){
            throw new BaseException(SourceErrorType.SERVICE);
        }
    }

    @Override
    public List<ClientAmazonRelationVo> selectByAmazonIdList(List<Long> list) {
        return clientAmazonRelationDao.selectByAmazonIdList(list);
    }
}
