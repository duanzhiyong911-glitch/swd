package com.swd.ljdw.alarm.mapper.core;

import com.swd.ljdw.alarm.entity.po.UserMsgPushRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMsgPushRuleMapper {
	
	List<UserMsgPushRule> getAll();
	 
	void insert(UserMsgPushRule pushRule);
	
	UserMsgPushRule getByUserId(Long fkId);
	
	Integer updateByFkId(UserMsgPushRule pushRule);
	void deleteByUserId(@Param("fkId") Long fkId);

    UserMsgPushRule getByFkId(@Param("fkId") Long fkId, @Param("fkIdType") Integer fkIdType);

    List<Long> pageListGeneratePushOpen(@Param("limit") int limit, @Param("offset") int offset);

	List<UserMsgPushRule> getByEmployeeFkIds(@Param("fkIds") List<Long> fkIds);

	List<UserMsgPushRule> pageByStartRuleId(@Param("startRuleId") Long startRuleId, @Param("pageSize") int pageSize);
}
