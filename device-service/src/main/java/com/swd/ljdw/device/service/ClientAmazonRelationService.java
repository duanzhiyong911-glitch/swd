package com.swd.ljdw.device.service;

import com.swd.ljdw.device.entity.dto.ClientAmazonRelationDto;
import com.swd.ljdw.device.entity.pojo.vo.ClientAmazonRelationVo;

import java.util.List;

public interface ClientAmazonRelationService {

    int insert(ClientAmazonRelationDto clientAmazonRelationDto);

    ClientAmazonRelationVo selectByAmazonImei(String imei);

    void unboundCarRelation(Long carId);

    List<ClientAmazonRelationVo> selectByAmazonIdList(List<Long> list);
}
