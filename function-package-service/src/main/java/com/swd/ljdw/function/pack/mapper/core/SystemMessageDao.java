package com.swd.ljdw.function.pack.mapper.core;

import com.swd.ljdw.function.pack.entity.pojo.SystemMessage.SystemMessage;
import com.swd.ljdw.function.pack.entity.pojo.SystemMessage.SystemMessageDTO;
import com.swd.ljdw.function.pack.entity.pojo.SystemMessage.SystemMessageVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统消息
 *
 */
@Mapper
public interface SystemMessageDao {

    int insertOne(SystemMessage systemMessage);

    List<SystemMessageVo> getList(SystemMessageDTO systemMessageDTO);

    int allReadByUserId(@Param("userId") Long userId);

    int batchRead(@Param("ids")List<String> ids);

    int batchDelete(@Param("ids")List<String> list);

    int batchInsert(@Param("systemMessagesList") List<SystemMessage> systemMessagesList);

}
