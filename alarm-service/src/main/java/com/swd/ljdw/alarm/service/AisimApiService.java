package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.entity.po.AisimApi;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface AisimApiService {
    String addOrUpdate(MultipartFile file, String lang) throws IOException;

    List<Long> getAisimApiEntIdList();

    List<AisimApi> getByEntId(Long entId);
}
