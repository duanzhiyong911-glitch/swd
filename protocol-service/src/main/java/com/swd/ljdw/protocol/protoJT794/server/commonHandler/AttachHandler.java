package com.swd.ljdw.protocol.protoJT794.server.commonHandler;

import com.swd.ljdw.protocol.protoJT794.entity.AttachInfo;
import com.swd.ljdw.protocol.protoJT794.entity.request.LocationMsg;

import java.util.Map;

/**
 * @author xJh
 * @date 2025/12/3
 * 扩展ID处理器
 **/
public interface AttachHandler {

    boolean support(Integer machineTypeId);

    void handle(LocationMsg ret, Map<Integer, AttachInfo> attachMap, Integer machineTypeId);
}
