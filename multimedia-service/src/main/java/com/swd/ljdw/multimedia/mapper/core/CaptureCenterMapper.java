package com.swd.ljdw.multimedia.mapper.core;

import com.swd.ljdw.multimedia.entity.dto.CaptureCenterRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author ljy
 */
@Mapper
@Component
public interface CaptureCenterMapper {
    /**
     * 获取抓拍列表
     * @param rowIndex 起始坐标
     * @param rowCount 条数
     * @param carIds
     * @param startTime
     * @param endTime
     * @return
     */
    List<CaptureCenterRespVo> getCaptureList(@Param("rowIndex") Integer rowIndex,
                                             @Param("rowCount") Integer rowCount,
                                             @Param("carIds") String carIds,
                                             @Param("startTime") String startTime,
                                             @Param("endTime") String endTime,
                                             @Param("entId") Long  entId,
                                             @Param("parentLink") String  parentLink,
                                             @Param("subFlag") Integer  subFlag);

    /**
     * 获取抓拍列表总数
     * @param carIds 设备id
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 总条数
     */
    int getCaptureListTotal(@Param("carIds") String carIds,
                            @Param("startTime") String startTime,
                            @Param("endTime") String endTime,
                            @Param("entId") Long  entId,
                            @Param("parentLink") String  parentLink,
                            @Param("subFlag") Integer  subFlag);

    /**
     * 删除附件
     * @param attachmentIds 附件Id
     * @return 执行成功数量
     */
    int deleteCapturePicture(@Param("attachmentIds") List<String> attachmentIds);
}
