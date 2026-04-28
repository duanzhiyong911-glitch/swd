package com.swd.ljdw.alarm.feign.impl;

import com.swd.ljdw.alarm.feign.LabelService;
import com.swd.ljdw.api.feign.device.RemoteLabelService;
import com.swd.ljdw.api.pojo.device.RemoteLabelIdsDto;
import com.swd.ljdw.api.pojo.device.RemoteLabelResDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class LabelServiceImpl implements LabelService {

    @Autowired
    private RemoteLabelService labelService;

    @Override
    public List<RemoteLabelResDto> checkLabels(List<Long> labelIds) {
        RemoteLabelIdsDto remoteLabelDto = new RemoteLabelIdsDto();
        remoteLabelDto.setLabelIds(labelIds);
        JsonResult<List<RemoteLabelResDto>> jsonResult = labelService.checkLabelsFeign(remoteLabelDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }

    @Override
    public RemoteLabelResDto getLabelByTagId(String tagId) {
        JsonResult<RemoteLabelResDto> jsonResult = labelService.getLabelByTagId(tagId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }
    
    @Override
    public RemoteLabelResDto getLabelById(Long labelId) {
        JsonResult<RemoteLabelResDto> jsonResult = labelService.getLabelById(labelId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }
    
    
}
