package com.swd.ljdw.location.mapper.loc;

import com.swd.ljdw.location.entity.dto.comsumer.CellId;

import java.util.Map;

public interface CellIdDao {

    CellId queryByParam(Map<String, Integer> params);

    int insert(CellId cellId);

    int update(CellId cellId);
}
