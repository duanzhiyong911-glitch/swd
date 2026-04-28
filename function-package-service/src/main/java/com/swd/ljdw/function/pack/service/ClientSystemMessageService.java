package com.swd.ljdw.function.pack.service;

import com.swd.ljdw.function.pack.entity.pojo.SystemMessage.SystemMessage;
import com.swd.ljdw.function.pack.entity.pojo.SystemMessage.SystemMessageDTO;
import com.swd.ljdw.function.pack.entity.pojo.SystemMessage.SystemMessageVo;

import java.util.List;

public interface ClientSystemMessageService {

    int insertOne(SystemMessage systemMessage) throws Exception;

    List<SystemMessageVo> getList(SystemMessageDTO systemMessageDTO);

    int allRead(Long userId) throws Exception;

    int batchRead(List<String> ids) throws Exception;

    int batchDelete(List<String> ids) throws Exception;

    int batchInsert(List<SystemMessage> systemMessagesList);

    SystemMessage getSystemMessage(Long userId, Long carId, String imei, String machineName, Integer msgType, String busTradeNo);
}
