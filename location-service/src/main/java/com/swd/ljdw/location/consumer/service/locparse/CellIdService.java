package com.swd.ljdw.location.consumer.service.locparse;

import com.swd.ljdw.location.entity.dto.comsumer.CellId;

import java.util.Map;

/**
 * @author LSY
 * @since 2023/3/23
 */
public interface CellIdService {
    CellId queryByParam(Map<String, Integer> params);

    void insert(CellId cellId);

    void update(CellId cellId);
}
