package com.swd.ljdw.api.pojo.user.assets;

import lombok.Data;

import java.util.List;

/**
 * @author zcone
 */
@Data
public class AssetsDailyRecordInsertReqDto {

    private List<AssetsDailyRecordReqDto> assetsDailyRecordReqDtoList;

}