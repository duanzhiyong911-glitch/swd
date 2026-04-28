package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.device.entity.dto.req.ExpireMsgReqDto;
import com.swd.ljdw.device.entity.dto.res.ExpireMsgResDto;

import java.util.List;

public interface ExpireMsgService {

    /**
     * 获取列表
     *
     * @param req 请求参数
     * @return List<ExpireMsgDto>
     */
    IPage<ExpireMsgResDto> getList(ExpireMsgReqDto req);

    void insertBatch(List<ExpireMsgResDto> expireMsgResDtos);

    byte[] getExpireMsgListOutputStream(String lang, String detailId);
}

