package com.swd.ljdw.device.feign.impl;

import com.swd.ljdw.api.feign.location.RemotePositionTotalArchiveService;
import com.swd.ljdw.api.pojo.location.position.PositionTotalArchiveDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.convertor.PositionTotalArchiveConvertor;
import com.swd.ljdw.device.entity.pojo.PositionTotalArchive;
import com.swd.ljdw.device.feign.PositionTotalArchiveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;


/**
 * @author zcone
 */
@Service("positionTotalArchiveService")
public class PositionTotalArchiveServiceImpl implements PositionTotalArchiveService {

    @Autowired
    private RemotePositionTotalArchiveService remotePositionTotalArchiveService;

    @Override
    public void insert(PositionTotalArchive positionTotalArchive) {
        remotePositionTotalArchiveService.insert(PositionTotalArchiveConvertor.INSTANCE.dtoToRemoteDto(positionTotalArchive));
    }

    @Override
    public PositionTotalArchive selectById(Long carId) {
        JsonResult<PositionTotalArchiveDto> jsonResult = remotePositionTotalArchiveService.selectById(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(PositionTotalArchiveConvertor.INSTANCE::remoteDtoToDto)
                .orElse(null);
    }

    @Override
    public void deleteByImei(String imei) {
        remotePositionTotalArchiveService.deleteByImei(imei);
    }

    @Override
    public List<PositionTotalArchive> selectByIds(List<Long> carIds) {
        JsonResult<List<PositionTotalArchiveDto>> jsonResult = remotePositionTotalArchiveService.selectByIds(carIds);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(PositionTotalArchiveConvertor.INSTANCE::remoteDtoListToDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public void delByImeiList(List<String> imeiList) {
        remotePositionTotalArchiveService.delByImeiList(imeiList);
    }

    @Override
    public void delByImeiStr(String imeiStr) {
        remotePositionTotalArchiveService.delByImeiStr(imeiStr);
    }


}