package com.swd.ljdw.user.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.user.entity.dto.req.PointCardStatisticsByMonthReqDto;
import com.swd.ljdw.user.entity.dto.req.PointCardStatisticsReqDto;
import com.swd.ljdw.user.entity.dto.req.QueryPointCardLogReqDto;
import com.swd.ljdw.user.entity.dto.res.PointCardStatisticsResDto;
import com.swd.ljdw.user.entity.pojo.PointCardLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author LSY
 * @since 2024/11/26
 */
@Mapper
public interface PointCardLogMapper {
    IPage<PointCardLog> queryLog(@Param("page") Page<PointCardLog> page, @Param("reqDto") QueryPointCardLogReqDto reqDto);

    List<PointCardStatisticsResDto> pointCardStatisticsByMonth(PointCardStatisticsByMonthReqDto reqDto);

    PointCardStatisticsResDto pointCardStatistics(PointCardStatisticsReqDto reqDto);

    void insert(@Param("pointCardLog") PointCardLog pointCardLog);

    void insertBatch(@Param("pointCardLogList") List<PointCardLog> pointCardLogList);
}
