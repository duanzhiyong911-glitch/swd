package com.swd.ljdw.user.mapper.sharding;

import com.swd.ljdw.user.entity.pojo.UserMsgDigest;
import com.swd.ljdw.user.entity.dto.mid.ActivityUserMsgDigestDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.List;
import java.util.Map;

@Mapper
@Qualifier(value = "shardingDataSource")
public interface UserMsgDigestDao {
	
	List<UserMsgDigest> listByUser(Map<String,Object> params);
	
	List<UserMsgDigest> listByIds(Map<String,Object> params);
	
	List<UserMsgDigest> listByDetailIds(Map<String,Object> params);
	
	Integer pageCount(Map<String,Object> params);

	Integer getAllUnReadCount(Map<String,Object> params);

	List<ActivityUserMsgDigestDto> getUnRead(Map<String,Object> params);
	
	List<UserMsgDigest> listByPage(Map<String,Object> params);
	
	Integer insert(UserMsgDigest userMsgDigest);

	Integer insertBatch(@Param("list") List<UserMsgDigest> userMsgDigests);
	
	Integer updateReadByIdsBatch(Map<String,Object> params);
	
	Integer updateAllReadByUser(Map<String,Object> params);
	
	Integer updateAllReadByUserAndKind(Map<String,Object> params);

	Integer updateReadByDetailId(Map<String,Object> params);
	
	Integer deleteByIdsBatch(Map<String,Object> params);
	
	Integer deleteAllByUser(Map<String,Object> params);
	
	Integer deleteAllByUserAndKind(@Param("primaryKind") Integer primaryKind, @Param("fkId") Long fkId, @Param("fkIdType") Integer fkIdType, @Param("readFlag") Boolean readFlag, @Param("minorKind") Integer minorKind);
	
	Integer deleteByDetailId(@Param("detailId") String detailId, @Param("fkId") Long fkId);

    void deleteByDetailIds(@Param("detailIds") List<String> detailIds, @Param("fkId") Long fkId, @Param("fkIdType") Integer fkIdType);

	void delete(@Param("digestIds") String digestIds);
	
	/**
	 * 删除指定表的历史数据
	 *
	 * @param tableName 表名
	 * @param days      保留天数
	 * @return 删除的行数
	 */
	int deleteOldData(@Param("tableName") String tableName, @Param("days") int days);
	
	List<String> getTableNames(@Param("logicTableName") String logicTableName);
}