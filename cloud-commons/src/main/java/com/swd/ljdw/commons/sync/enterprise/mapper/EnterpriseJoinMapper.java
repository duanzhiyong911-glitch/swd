package com.swd.ljdw.commons.sync.enterprise.mapper;

import com.swd.ljdw.commons.pojo.sync.EnterpriseJoin;
import com.swd.ljdw.commons.pojo.sync.SyncEnterpriseJoinMsg;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * @author LSY
 * @since 2024/12/30
 */
@Mapper
public interface EnterpriseJoinMapper {
    void insertBatch(@Param("list") List<EnterpriseJoin> insertList);

    void updateBatch(@Param("list") List<EnterpriseJoin> updateList);

    void deleteBatch(@Param("list") List<EnterpriseJoin> deleteList);
    
    @Delete("truncate table t_enterprise_join")
    void truncateTable();

    List<Long> queryChildren(@Param("parentLink") String parentLink);

    List<EnterpriseJoin> queryByEntIds(@Param("entIds") Collection<Long> entIds);

    String getParentLinkByEntId(Long entId);

    List<EnterpriseJoin> pageByStartEntId(@Param("startEntId") Long startEntId, @Param("pageSize") Integer pageSize);

}
