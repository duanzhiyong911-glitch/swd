package com.swd.ljdw.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.api.pojo.user.assets.AssetsDailyRecordCountResDto;
import com.swd.ljdw.api.pojo.user.assets.AssetsDailyRecordInsertReqDto;
import com.swd.ljdw.api.pojo.user.assets.AssetsDailyRecordReqDto;
import com.swd.ljdw.api.pojo.user.assets.AssetsDailyRecordResDto;
import com.swd.ljdw.user.convertor.AssetsDailyRecordConvertor;
import com.swd.ljdw.user.entity.pojo.AssetsDailyRecord;
import com.swd.ljdw.user.mapper.core.AssetsDailyRecordMapper;
import com.swd.ljdw.user.service.AssetsDailyRecordService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Description 金域医学-资产每日调拨记录
 * @Author ZCone
 * @Since 2022/8/5 14:50
 */
@Service
public class AssetsDailyRecordServiceImpl implements AssetsDailyRecordService {

    @Resource
    private AssetsDailyRecordMapper assetsDailyRecordMapper;

    @Override
    public AssetsDailyRecordResDto getRecord(String imei, String today) {
        AssetsDailyRecord assetsDailyRecord = assetsDailyRecordMapper.getRecord(imei, today);
        return AssetsDailyRecordConvertor.INSTANCE.poToResDto(assetsDailyRecord);
    }

    @Override
    public void update(AssetsDailyRecordReqDto assetsDailyRecordReqDto) {
        assetsDailyRecordMapper.update(AssetsDailyRecordConvertor.INSTANCE.reqDtoToPo(assetsDailyRecordReqDto));
    }

    @Override
    public AssetsDailyRecordCountResDto getNotAllocatedCount(String imei, String startDate, String endDate) {
        Integer notAllocatedCount = assetsDailyRecordMapper.getNotAllocatedCount(imei, startDate, endDate);
        AssetsDailyRecordCountResDto resDto = new AssetsDailyRecordCountResDto();
        resDto.setNotAllocatedCount(notAllocatedCount);
        return resDto;
    }

    @Override
    public void insertBatch(AssetsDailyRecordInsertReqDto assetsDailyRecordInsertReqDto) {
        List<AssetsDailyRecordReqDto> assetsDailyRecordReqDtoList = assetsDailyRecordInsertReqDto.getAssetsDailyRecordReqDtoList();
        if (CollUtil.isEmpty(assetsDailyRecordReqDtoList)) {
            return;
        }
        assetsDailyRecordMapper.insertBatch(AssetsDailyRecordConvertor.INSTANCE.reqDtoListToPoList(assetsDailyRecordReqDtoList));
    }

}
