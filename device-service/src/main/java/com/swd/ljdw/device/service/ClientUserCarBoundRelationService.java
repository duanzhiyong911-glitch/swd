package com.swd.ljdw.device.service;

import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.entity.dto.ClientUserCarBoundRelationDto;
import com.swd.ljdw.device.entity.pojo.vo.ClientUserCarBoundRelationVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ClientUserCarBoundRelationService {

    ClientUserCarBoundRelationVo selectByAmazonOrder(String amazonOrder);

    int update(ClientUserCarBoundRelationDto clientUserCarBoundRelationDto);

    int updateAmazonOrder(ClientUserCarBoundRelationDto clientUserCarBoundRelationDto);

    boolean insert(List<ClientUserCarBoundRelationDto> clientUserCarBoundRelationDto);

    boolean insertByExcel(MultipartFile multipartFile);

    boolean insertOne(String amazonOrder);

    boolean delete(List<String> amazonOrder);

    JsonResult selectList(ClientUserCarBoundRelationDto clientUserCarBoundRelationDto);
}
