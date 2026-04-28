package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.pojo.AssetsDailyRecord;
import com.swd.ljdw.user.entity.pojo.Position;

import java.util.List;

/**
 * @author LSY
 * @since 2022/8/5
 */
public interface KingmedAssetsLocationService {

    void insertDailyRecord(List<AssetsDailyRecord> recordList);

    void processLocation(Position position);
}
