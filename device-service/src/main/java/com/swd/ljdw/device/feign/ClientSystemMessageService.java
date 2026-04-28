package com.swd.ljdw.device.feign;

import com.swd.ljdw.api.pojo.function.pack.RemoteSystemMessageDto;

import java.util.List;

/**
 * @author zcone
 */
public interface ClientSystemMessageService {

    int batchInsert(List<RemoteSystemMessageDto> dtoList);

}
