package com.swd.ljdw.location.mapper.loc;

import com.swd.ljdw.location.entity.dto.business.DrivingAnalysisVo;
import com.swd.ljdw.location.entity.po.DrivingAnalysisArchive;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Mapper 接口
 *
 * @author : icxx
 * @version 1.0
 * @since 2023 -08-14
 */
@Mapper
public interface DrivingAnalysisArchiveDao {
    /**
     * Insert batch.
     *
     * @param analysisArchiveList the analysis archive list
     */
    void insertBatch(List<DrivingAnalysisArchive> analysisArchiveList);


    int count(@Param("list") List<String> imei, @Param("startTime")  String startTime, @Param("endTime")  String endTime);

    List<DrivingAnalysisVo>  select(@Param("list") List<String> imei, @Param("startTime")  String startTime, @Param("endTime")  String endTime, @Param("offset")Integer offset, @Param("count")Integer count, @Param("pageNo") Integer pageNo);

}
