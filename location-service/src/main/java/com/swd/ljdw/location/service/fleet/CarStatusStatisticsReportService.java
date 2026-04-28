package com.swd.ljdw.location.service.fleet;


import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.api.pojo.location.statistics.RemoteCarStatisticsVo;
import com.swd.ljdw.location.entity.po.CarStatusStatisticsReport;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author ch
 * @since 2024-05-07
 */
public interface CarStatusStatisticsReportService extends IService<CarStatusStatisticsReport> {

    void updateFleetCarStatusById(String imei, String dataDt);

    void saveFleetCarStatusById(RemoteCarStatisticsVo vo);
}
