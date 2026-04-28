package com.swd.ljdw.general.feign.impl;

import com.swd.ljdw.api.feign.user.RemoteBarCodeService;
import com.swd.ljdw.api.pojo.user.barcode.RemoteBarCode;
import com.swd.ljdw.api.pojo.user.barcode.RemoteBarCodeQueryDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.pojo.BarCode;
import com.swd.ljdw.general.feign.BarCodeService;
import com.swd.ljdw.general.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class BarCodeServiceImpl implements BarCodeService {

    @Autowired
    private RemoteBarCodeService remoteBarCodeService;

    @Override
    public List<BarCode> query(String imei, String startTime, String endTime, String barCode, Integer pageSize, Integer pageNO) {
        RemoteBarCodeQueryDto dto = new RemoteBarCodeQueryDto(imei, startTime, endTime, barCode, pageSize, pageNO);
        JsonResult<List<RemoteBarCode>> jsonResult = remoteBarCodeService.query(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, BarCode.class))
                .orElse(null);
    }

    @Override
    public  Integer queryCount(String imei,String startTime,String endTime,String barCode) {
        RemoteBarCodeQueryDto dto = new RemoteBarCodeQueryDto(imei, startTime, endTime, barCode, null, null);
        JsonResult<Integer> jsonResult = remoteBarCodeService.queryCount(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

}
