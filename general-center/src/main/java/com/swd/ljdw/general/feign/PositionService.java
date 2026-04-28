package com.swd.ljdw.general.feign;

import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.general.PositionDistance;
import com.swd.ljdw.api.pojo.location.business.StopDetail;
import com.swd.ljdw.api.pojo.location.mileage.MileageDaySta;
import com.swd.ljdw.api.pojo.location.mileage.StatusStaOverview;
import com.swd.ljdw.api.pojo.location.position.RemoteHistoryTraceReq;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.general.entity.api.qimen.ImeiTrail;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.entity.pojo.CarPowerStatisticsVo;
import com.swd.ljdw.general.entity.pojo.Position;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Set;

/**
 * @author zcone
 */
public interface PositionService {

    List<Position> getByImeiAndTime(String imei, String startTime, String endTime, Integer mapType);

    List<MileageDaySta> mileageStaByDay(Long carId, String startTime, String endTime, Integer timeZoneSecond);

    List<StopDetail> getStopDetail(Long carId, String startTime, String endTime, Boolean acc, Integer rowCount, Integer pageNO, Integer stopInterval, Integer mapType);

    /**
     * 运行概览-5秒超时
     * @param cars      车辆
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param diffDays  时间范围
     * @return StatusStaOverview
     */
    List<StatusStaOverview> getStaOverviewData(TokenUser user,List<CarDto> cars, String startTime, String endTime, Long diffDays);

    /**
     * @Deprecated 充电统计接口迁移至alarm-service
     * 单个设备充电统计
     * @param carId 设备id
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param mapType 地图类型
     * @return CarPowerStatisticsVo
     */
    @Deprecated
    List<CarPowerStatisticsVo> getCarPowerStatisticsByImei(Long carId, String startTime, String endTime, Integer mapType);
    
    List<MileageDaySta> mileageDaySta(String imei, String startTime, String endTime, int i);
    
    List<ImeiTrail> batchGetImeiTrail(Set<String> validImeiSet, String s, String s1, Integer mapGoogle, Boolean aFalse);
    
    List<Position> getTaoBaoPosition(RemoteCarResDto car, String startTime, String endTime);
    
    void queryHistoryExport(RemoteHistoryTraceReq historyTraceReq, TokenUser userDtoToken, HttpServletResponse response);

    List<Position> getLoadListByImeiAndTime(String imei, String startTime, String endTime,Integer mapType);

    String getAddressByOSM(Double lat, Double lon);

    /**
     * 行程统计点位获取数据接口
     * @param imei
     * @param startTime
     * @param endTime
     * @param mapType
     * @return
     */
    List<PositionDistance> getByImeiAndTimeForDistanceSta(String imei, String startTime, String endTime, Integer mapType, Integer columnType);


}
