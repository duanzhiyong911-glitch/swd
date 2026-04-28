package com.swd.ljdw.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.api.pojo.user.pointcar.RemotePointCarDto;
import com.swd.ljdw.api.pojo.user.pointcar.RemotePointCardRespDto;
import com.swd.ljdw.api.pojo.user.pointcar.RemoteReduceNumAndRecordLogDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.dto.req.*;
import com.swd.ljdw.user.entity.dto.res.PointCardStatisticsResDto;
import com.swd.ljdw.user.entity.pojo.PointCard;
import com.swd.ljdw.user.entity.pojo.PointCardLog;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author LSY
 * @since 2024/11/25
 */
public interface PointCardService {
    PointCard getOrInitByEntId(Long entId);

    /**
     * 支付消耗导入点
     * @param reduceNum
     * @param period
     * @param operateType
     * @return
     */
//    JsonResult<Void> pay(RemotePointCarDto remotePointCarDto);

    IPage<PointCardLog> queryLog(QueryPointCardLogReqDto reqDto);

    List<PointCardStatisticsResDto> pointCardStatisticsByMonth(TokenUser tokenUser, PointCardStatisticsByMonthReqDto reqDto);

    PointCardStatisticsResDto pointCardStatistics(PointCardStatisticsReqDto reqDto);

    void exportLog(TokenUser tokenUser, ExportPointCardLogReqDto reqDto, HttpServletResponse response);

    void generate(TokenUser tokenUser, ChangePointCardReqDto reqDto);

    void recycle(TokenUser tokenUser, ChangePointCardReqDto reqDto);

    void transfer(TokenUser tokenUser, ChangePointCardReqDto reqDto);

    PointCard getByEntId(Long entId);

    void reduceNumAndRecordLog(RemoteReduceNumAndRecordLogDto logDto);
}
