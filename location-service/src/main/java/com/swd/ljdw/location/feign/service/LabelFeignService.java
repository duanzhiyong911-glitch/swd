package com.swd.ljdw.location.feign.service;

import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemoteLabelListDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.entity.dto.label.LabelPointHistoryDto;
import com.swd.ljdw.location.feign.dto.DeviceDto;

import java.util.List;

/**
 * @author admin
 */
public interface LabelFeignService {

    void saveOrUpdatePoints(List<LabelPointHistoryDto> labelPointHistoryList);

    void processLabelLinkStatus(Long userId, Integer userType, String imei, List<String> tagIdList);

    RemoteLabelListDto saveNewLabel(List<String> needSaveTagIdList);
}
