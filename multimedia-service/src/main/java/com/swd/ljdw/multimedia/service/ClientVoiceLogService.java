package com.swd.ljdw.multimedia.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.multimedia.entity.pojo.ClientVoiceLog;
import com.swd.ljdw.multimedia.entity.pojo.ClientVoiceLogDto;
import com.swd.ljdw.multimedia.entity.pojo.ClientVoiceLogVo;

import java.util.List;

/**
 * @Description 录音日志service
 * @Author ZCone
 * @Since 2023/6/13 10:08
 */
public interface ClientVoiceLogService extends IService<ClientVoiceLog> {

    /**
     * 获取录音日志列表
     *
     * @param tokenUser
     * @param voiceLogDto 录音日志dto
     * @return ClientVoiceLogVo
     */
    JsonResult<List<ClientVoiceLogVo>> getList(TokenUser tokenUser, ClientVoiceLogDto voiceLogDto);

}
