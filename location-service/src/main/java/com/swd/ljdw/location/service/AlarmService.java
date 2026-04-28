package com.swd.ljdw.location.service;

import com.swd.ljdw.api.pojo.alarm.RemoteAisimApiResDto;

import java.util.List;

/**
 * @author LSY
 * @since 2024/11/12
 */
public interface AlarmService {
    List<RemoteAisimApiResDto> getByEntId(Long entId);
}
