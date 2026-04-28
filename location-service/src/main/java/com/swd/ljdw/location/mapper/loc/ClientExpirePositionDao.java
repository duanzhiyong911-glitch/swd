package com.swd.ljdw.location.mapper.loc;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.location.entity.po.ClientExpirePosition;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author Jaffer
 */
@Mapper
public interface ClientExpirePositionDao extends BaseMapper<ClientExpirePosition> {
    /**
     * 通过关联关系Id查询
     * @param relateId 关联关系Id
     * @return ClientExpirePosition
     */
    ClientExpirePosition selectByRelateId(@Param("relateId") Long relateId);

    /**
     * 根据关系Id逻辑删除
     * @param relateIds
     * @return
     */
    int logicDeleteByRelateIds(@Param("relateIds") List<Long> relateIds);
}
