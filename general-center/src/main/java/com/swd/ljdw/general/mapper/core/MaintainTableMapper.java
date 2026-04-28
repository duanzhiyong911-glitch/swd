package com.swd.ljdw.general.mapper.core;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author LSY
 * @since 2024/11/6
 */
@Mapper
public interface MaintainTableMapper {
    void createTableLike(@Param("newTable") String newTable, @Param("oldTable") String oldTable);

    void dropTable(@Param("table") String table);
}
