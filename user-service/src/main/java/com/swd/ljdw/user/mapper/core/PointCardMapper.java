package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.PointCard;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author LSY
 * @since 2024/11/25
 */
@Mapper
public interface PointCardMapper {
    PointCard getByEntId(@Param("entId") Long entId);

    void insert(PointCard pointCard);

    Integer updateByEntId(@Param("entId")Long entId, @Param("reduceNum")Integer reduceNum,@Param("lifetime") Integer lifetime,@Param("operateType") Integer operateType);

    boolean update(@Param("newPointCard") PointCard newPointCard, @Param("oldPointCard") PointCard oldPointCard);
}
