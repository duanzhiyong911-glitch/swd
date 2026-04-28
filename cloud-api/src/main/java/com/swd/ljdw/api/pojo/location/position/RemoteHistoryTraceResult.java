package com.swd.ljdw.api.pojo.location.position;

import lombok.Data;

import java.util.List;

/**
 * @Description RemoteHistoryTraceResult
 * @Author wangyi
 * @Date 2025-02-17
 */
@Data
public class RemoteHistoryTraceResult {
    String tableHeads;
    List<String[]> result;
}
