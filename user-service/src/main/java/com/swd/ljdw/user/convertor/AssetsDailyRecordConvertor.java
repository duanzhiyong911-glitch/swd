package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.user.assets.AssetsDailyRecordReqDto;
import com.swd.ljdw.api.pojo.user.assets.AssetsDailyRecordResDto;
import com.swd.ljdw.user.entity.pojo.AssetsDailyRecord;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface AssetsDailyRecordConvertor {

    AssetsDailyRecordConvertor INSTANCE = Mappers.getMapper(AssetsDailyRecordConvertor.class);

    AssetsDailyRecord reqDtoToPo(AssetsDailyRecordReqDto assetsDailyRecordReqDto);

    List<AssetsDailyRecord> reqDtoListToPoList(List<AssetsDailyRecordReqDto> assetsDailyRecordReqDtoList);

    AssetsDailyRecordResDto poToResDto(AssetsDailyRecord assetsDailyRecord);

}