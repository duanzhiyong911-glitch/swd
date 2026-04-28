package com.swd.ljdw.location.service;


import com.swd.ljdw.location.entity.po.BaiDuPosition;

public interface BaiDuPositionService {

    void insert(BaiDuPosition baiDuPosition) throws Exception;

    BaiDuPosition select(String toString);
}
