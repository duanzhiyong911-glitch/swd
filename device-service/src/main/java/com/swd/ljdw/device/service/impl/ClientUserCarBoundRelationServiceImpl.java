package com.swd.ljdw.device.service.impl;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import com.google.common.collect.Lists;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.ClientUserCarBoundRelationDto;
import com.swd.ljdw.device.entity.pojo.vo.ClientAmazonRelationVo;
import com.swd.ljdw.device.entity.pojo.vo.ClientUserCarBoundRelationVo;
import com.swd.ljdw.device.mapper.core.ClientUserCarBoundRelationDao;
import com.swd.ljdw.device.service.ClientAmazonRelationService;
import com.swd.ljdw.device.service.ClientUserCarBoundRelationService;
import com.swd.ljdw.device.util.CVSUtil;
import com.swd.ljdw.device.util.ExcelUtil;
import com.swd.ljdw.device.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class ClientUserCarBoundRelationServiceImpl implements ClientUserCarBoundRelationService {

    @Autowired
    ClientUserCarBoundRelationDao clientUserCarBoundRelationDao;

    @Autowired
    ClientAmazonRelationService clientAmazonRelationService;

    @Override
    public ClientUserCarBoundRelationVo selectByAmazonOrder(String amazonOrder) {

        return clientUserCarBoundRelationDao.selectByAmazonOrder(amazonOrder);
    }

    @Override
    public JsonResult selectList(ClientUserCarBoundRelationDto clientUserCarBoundRelationDto) {
        int total = clientUserCarBoundRelationDao.total(clientUserCarBoundRelationDto);
        if (total == 0){
            return JsonResponseUtil.succ();
        }
        List<ClientUserCarBoundRelationVo> clientUserCarBoundRelationVos = clientUserCarBoundRelationDao.selectList(clientUserCarBoundRelationDto);
        List<Long> list = new ArrayList();
        for (ClientUserCarBoundRelationVo c : clientUserCarBoundRelationVos){
            list.add(c.getId());
        }
        List<ClientAmazonRelationVo> clientAmazonRelationVos = clientAmazonRelationService.selectByAmazonIdList(list);
        for (ClientUserCarBoundRelationVo c : clientUserCarBoundRelationVos) {
            List<String> imeiList = new ArrayList<>();
            for (ClientAmazonRelationVo cv : clientAmazonRelationVos){
                if (c.getId().equals(cv.getAmazonId())){
                    imeiList.add(cv.getImei());
                }
            }
            c.setImeiList(imeiList);
        }

        return JsonResponseUtil.succ(clientUserCarBoundRelationVos,total,clientUserCarBoundRelationDto.getPageIndex(),clientUserCarBoundRelationDto.getPageSize());
    }

    @Override
    @Transactional
    public int update(ClientUserCarBoundRelationDto clientUserCarBoundRelationDto) {
        if (StringUtil.isEmpty(clientUserCarBoundRelationDto.getAmazonOrder())){
            throw new BaseException(SourceErrorType.SERVICE);
        }
        return clientUserCarBoundRelationDao.update(clientUserCarBoundRelationDto);
    }

    @Override
    @Transactional
    public int updateAmazonOrder(ClientUserCarBoundRelationDto clientUserCarBoundRelationDto) {
        if (StringUtil.isEmpty(clientUserCarBoundRelationDto.getAmazonOrder())){
            throw new BaseException(SourceErrorType.SERVICE);
        }
        ClientUserCarBoundRelationVo clientUserCarBoundRelationVo = clientUserCarBoundRelationDao.selectByAmazonOrder(clientUserCarBoundRelationDto.getAmazonOrderAfter());
        if (clientUserCarBoundRelationVo != null){
            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
        }
        return clientUserCarBoundRelationDao.update(clientUserCarBoundRelationDto);
    }

    @Override
    public boolean insert(List<ClientUserCarBoundRelationDto> clientUserCarBoundRelationDto) {
        if (clientUserCarBoundRelationDto.size() < 2000 ){
            int insert = clientUserCarBoundRelationDao.insert(clientUserCarBoundRelationDto);
            if (insert <= 0 ){
                throw new BaseException(SourceErrorType.SERVICE);
            }
        }else {
            List<List<ClientUserCarBoundRelationDto>> partition = Lists.partition(clientUserCarBoundRelationDto, 2000);
            for (List<ClientUserCarBoundRelationDto> list : partition){
                int insert = clientUserCarBoundRelationDao.insert(list);
                if (insert <= 0 ){
                    throw new BaseException(SourceErrorType.SERVICE);
                }
            }
        }
        return true;
    }

    @Override
    @Transactional
    public boolean delete(List<String> amazonOrderList) {
        List<List<String>> partition = Lists.partition(amazonOrderList, 2000);
        for (List<String> list : partition){
            int delete = clientUserCarBoundRelationDao.delete(list);
            if (delete <= 0 ){
                throw new BaseException(SourceErrorType.SERVICE);
            }
        }
        return true;
    }

    @Override
    @Transactional
    public boolean insertByExcel(MultipartFile file) {
        if (!ExcelUtil.isExcelFile(file.getOriginalFilename())) {
            throw new BaseException(DetailedErrorType.FILE_TYPE_NOT_SUPPORT);
        }

        List<String> amazonOrders;
        if(file.getOriginalFilename().endsWith(".csv")){
            amazonOrders = CVSUtil.readCVS(file);
        }else {
            amazonOrders = ExcelUtil.readExcel(file);
        }

        if(amazonOrders == null || amazonOrders.size()==0){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }

        Set<String> set = new LinkedHashSet<>(amazonOrders);

        List<ClientUserCarBoundRelationDto> clientUserCarBoundRelationDtos = new ArrayList<>(amazonOrders.size());
        String currencyTime = DateTimeUtil.getUTCNowTime();
        int deleted = 0;

        for (String amazonOrder : set){
            ClientUserCarBoundRelationDto clientUserCarBoundRelationDto = new ClientUserCarBoundRelationDto(IdUtil.getSnowflake().nextId(),amazonOrder,currencyTime,currencyTime,deleted);
            clientUserCarBoundRelationDtos.add(clientUserCarBoundRelationDto);
        }

        return insert(clientUserCarBoundRelationDtos);
    }

    @Override
    @Transactional
    public boolean insertOne(String amazonOrder) {
        if (StringUtil.isEmpty(amazonOrder)){
            throw new BaseException(SourceErrorType.SERVICE);
        }
        ClientUserCarBoundRelationVo clientUserCarBoundRelationVo = clientUserCarBoundRelationDao.selectByAmazonOrder(amazonOrder);
        if (clientUserCarBoundRelationVo != null){
            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
        }

        String currentTime = DateTimeUtil.getUTCNowTime();
        int deleted = 0;
        List clientUserCarBoundRelationDtos = new ArrayList();
        ClientUserCarBoundRelationDto clientUserCarBoundRelationDto = new ClientUserCarBoundRelationDto(new Snowflake().nextId(),amazonOrder, currentTime, currentTime, deleted);
        clientUserCarBoundRelationDtos.add(clientUserCarBoundRelationDto);

        return insert(clientUserCarBoundRelationDtos);
    }
}
