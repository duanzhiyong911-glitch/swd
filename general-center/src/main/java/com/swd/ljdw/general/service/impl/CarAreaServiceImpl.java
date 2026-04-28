package com.swd.ljdw.general.service.impl;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.pojo.location.mileage.MileageDaySta;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.entity.api.hagao.HaGaoCarArea;
import com.swd.ljdw.general.entity.api.hagao.HaGaoCarAreaDto;
import com.swd.ljdw.general.entity.api.hagao.HaGaoCarAreaReqVo;
import com.swd.ljdw.general.entity.api.hagao.HaGaoCarAreaVo;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.feign.PositionService;
import com.swd.ljdw.general.mapper.core.CarAreaMapper;
import com.swd.ljdw.general.service.CarAreaService;
import com.swd.ljdw.general.service.RedisService;
import com.swd.ljdw.general.util.ImeiUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @Description 设备清洁面积实现类
 * @Author ZCone
 * @Since 2022/5/20 20:11
 */
@Slf4j
@Service
public class CarAreaServiceImpl implements CarAreaService {

    @Resource
    private CarAreaMapper carAreaDao;

    @Autowired
    private CarService carService;

    @Autowired
    private PositionService positionService;

    @Autowired
    private RedisService redisService;

    @Override
    public HaGaoCarArea getByImei(String imei) {
        return carAreaDao.getByImei(imei);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addOrUpdate(HaGaoCarAreaDto dto) {
        String imei = dto.getImei();
        // 校验
        Assert.hasLength(imei, ErrorTranslateCode.IMEI_IS_NULL);
        Assert.notNull(dto.getWidth(), ErrorTranslateCode.WIDTH_ISNULL);
        Assert.notNull(dto.getScale(), ErrorTranslateCode.SCALE_ISNULL);
        // 校验imei
        validator(imei);

        HaGaoCarArea carArea = getByImei(imei);
        dto.setUpdateTime(DateUtil.now());
        if (carArea != null) {
            // 更新增设备信息
            carAreaDao.update(dto);
        } else {
            // 新增设备信息
            dto.setCreateTime(DateUtil.now());
            carAreaDao.add(dto);
        }
    }

    @Override
    public HaGaoCarAreaVo getMachineArea(HaGaoCarAreaDto dto) {
        log.info("哈高调用api获取设备清洁面积，入参={}", JSONObject.toJSONString(dto));
        String imei = dto.getImei();
        // 校验
        Assert.hasLength(dto.getImei(), ErrorTranslateCode.IMEI_IS_NULL);
        Assert.hasLength(dto.getStartTime(), ErrorTranslateCode.STARTTIME_IS_NULL);
        Assert.hasLength(dto.getEndTime(), ErrorTranslateCode.ENDTIME_IS_NULL);
        // 时间跨度不正确
        long diffDays = DateTimeUtil.diffDays(dto.getEndTime(), dto.getStartTime());
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(ErrorTranslateCode.TIME_SPAN_ERROR);
        }
        // 校验imei
        CarDto car = validator(imei);

        // 里程统计
        List<MileageDaySta> list = positionService.mileageDaySta(imei, dto.getStartTime(), dto.getEndTime(), 8*3600);
        HaGaoCarArea carArea = carAreaDao.getByImei(imei);
        if (Objects.isNull(carArea)) {
            throw new BaseException(ErrorTranslateCode.CAR_AREA_ISNULL);
        }

        List<HaGaoCarAreaReqVo> reqVoList = new ArrayList<>();
        for (MileageDaySta mileageDaySta : list) {
            Integer mileage = mileageDaySta.getMileage();
            // 计算清洁面积（里程*车型宽度*换算系数）
            double mileageArea = (mileage * (Double.parseDouble(String.valueOf(carArea.getWidth())) / 1000)) * carArea.getScale();
            // 保留两位小数
            BigDecimal bigDecimal = new BigDecimal(mileageArea);
            Double area = bigDecimal.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
            HaGaoCarAreaReqVo reqVo = new HaGaoCarAreaReqVo(mileage, mileageDaySta.getDay(), area);
            reqVoList.add(reqVo);
        }
        HaGaoCarAreaVo haGaoCarAreaVo = new HaGaoCarAreaVo(imei, car.getMachineName(), reqVoList);
        log.info("哈高调用api获取设备清洁面积，返参={}", JSONObject.toJSONString(haGaoCarAreaVo));
        return haGaoCarAreaVo;
    }

    /**
     * 校验imei
     * @param imei imei
     * @return car
     */
    private CarDto validator(String imei) {
        // 非法imei
        if (!ImeiUtil.isImei(imei)) {
            throw new BaseException(ErrorTranslateCode.IMEI_ILLEGAL);
        }
        // 车辆不存在
        CarDto car = carService.getByImei(imei);
        if (car == null || car.getCarId() == null) {
            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
        }
        return car;
    }
}
