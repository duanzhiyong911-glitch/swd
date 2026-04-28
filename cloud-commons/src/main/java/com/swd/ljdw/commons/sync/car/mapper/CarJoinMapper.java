package com.swd.ljdw.commons.sync.car.mapper;

import com.swd.ljdw.commons.pojo.sync.CarJoin;
import com.swd.ljdw.commons.pojo.sync.SyncCarJoinMsg;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author LSY
 * @since 2024/12/30
 */
@Mapper
public interface CarJoinMapper {
    void insertBatch(@Param("list") List<CarJoin> insertList);

    void updateBatch(@Param("list") List<CarJoin> updateList);

    void deleteBatch(@Param("list") List<CarJoin> deleteList);
    
    @Delete("truncate table tcar_join")
    void truncateTable();
}
