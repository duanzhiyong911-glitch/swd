package com.swd.ljdw.device.feign.impl;

import cn.hutool.core.bean.BeanUtil;
import com.swd.ljdw.api.feign.location.RemoteCarStatisticsService;
import com.swd.ljdw.api.pojo.location.statistics.RemoteCarStatisticsVo;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.device.entity.po.Car;
import com.swd.ljdw.device.feign.CarStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author Jaffer
 */
@Service
public class CarStatisticsServiceImpl implements CarStatisticsService {

    @Autowired
    private RemoteCarStatisticsService remoteCarStatisticsService;

    @Override
    public void updateFleetCarStatusById(String imei, String dataDt){
        remoteCarStatisticsService.updateFleetCarStatusById(imei, dataDt);
    }

    @Override
    public void saveFleetCarStatusById(Car car, String location, String dataDt){
        RemoteCarStatisticsVo remoteCarStatisticsVo = new RemoteCarStatisticsVo();
        remoteCarStatisticsVo.setCarDto(BeanUtil.copyProperties(car, CarDto.class));
        remoteCarStatisticsVo.setLocation(location);
        remoteCarStatisticsVo.setDataDt(dataDt);
        remoteCarStatisticsService.saveFleetCarStatusById(remoteCarStatisticsVo);
    }


}
