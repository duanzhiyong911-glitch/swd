package com.swd.ljdw.position.mapper.tdengine;

import org.apache.ibatis.annotations.Mapper;

import java.util.Map;

/**
 * 位置时序DAO
 *
 * @author ch
 */
@Mapper
public interface PositionTdengineDao {

    void insertBatch(Map<String, Object> params);

}