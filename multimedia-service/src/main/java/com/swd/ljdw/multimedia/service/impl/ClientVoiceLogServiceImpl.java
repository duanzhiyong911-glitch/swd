package com.swd.ljdw.multimedia.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.multimedia.entity.dto.CarDto;
import com.swd.ljdw.multimedia.entity.pojo.ClientVoiceLog;
import com.swd.ljdw.multimedia.entity.pojo.ClientVoiceLogDto;
import com.swd.ljdw.multimedia.entity.pojo.ClientVoiceLogVo;
import com.swd.ljdw.multimedia.mapper.core.ClientVoiceLogDao;
import com.swd.ljdw.multimedia.service.AuthService;
import com.swd.ljdw.multimedia.service.ClientVoiceLogService;
import com.swd.ljdw.multimedia.service.feign.CarService;
import com.swd.ljdw.multimedia.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @Description 录音日志serviceImpl
 * @Author ZCone
 * @Since 2023/6/13 10:09
 */
@Service
public class ClientVoiceLogServiceImpl extends ServiceImpl<ClientVoiceLogDao, ClientVoiceLog> implements ClientVoiceLogService {
    @Autowired
    private AuthService authService;
    @Autowired
    private CarService carService;

    @Override
    public JsonResult<List<ClientVoiceLogVo>> getList(TokenUser tokenUser, ClientVoiceLogDto voiceLogDto) {
        Integer pageIndex = voiceLogDto.getPageIndex();
        Integer pageSize = voiceLogDto.getPageSize();
        String imei = voiceLogDto.getImei();
        CarDto carDto = carService.getByImei(imei);
        authService.checkDeviceAuth(tokenUser, carDto.getCarId());
        Page<ClientVoiceLog> page = new Page<>(pageIndex, pageSize);
        LambdaQueryWrapper<ClientVoiceLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClientVoiceLog::getImei, imei);
        if (Objects.nonNull(voiceLogDto.getPhone())) {
            wrapper.eq(ClientVoiceLog::getPhone, voiceLogDto.getPhone());
        }
        if (Objects.nonNull(voiceLogDto.getStartTime()) && Objects.nonNull(voiceLogDto.getEndTime())) {
            wrapper.ge(ClientVoiceLog::getRecTime, voiceLogDto.getStartTime());
            wrapper.le(ClientVoiceLog::getRecTime, voiceLogDto.getEndTime());
        }
        wrapper.orderByDesc(ClientVoiceLog::getOperaTime)
                .orderByDesc(ClientVoiceLog::getRecTime);
        Page<ClientVoiceLog> clientVoiceLogPage = baseMapper.selectPage(page, wrapper);
        List<ClientVoiceLogVo> clientVoiceLogVos = BeanUtil.copyToList(clientVoiceLogPage.getRecords(), ClientVoiceLogVo.class);
        return JsonResponseUtil.succ(clientVoiceLogVos, (int) clientVoiceLogPage.getTotal(), pageIndex, pageSize);
    }

}
