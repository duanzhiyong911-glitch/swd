package com.swd.ljdw.alarm.mapper.core;

import com.swd.ljdw.alarm.entity.po.AisimApi;

import java.util.List;

public interface AisimApiMapper {

    void replaceInto(AisimApi aisimApi);

    List<Long> getAisimApiEntIdList();

    List<AisimApi> getByEntId(Long entId);
}
