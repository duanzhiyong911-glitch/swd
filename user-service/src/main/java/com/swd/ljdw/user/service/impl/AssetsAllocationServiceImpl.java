package com.swd.ljdw.user.service.impl;

import cn.hutool.core.date.DateUtil;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.pojo.kingmed.AssetsAllocationCountVo;
import com.swd.ljdw.user.entity.pojo.kingmed.AssetsAllocationDto;
import com.swd.ljdw.user.entity.pojo.kingmed.AssetsAllocationResultVo;
import com.swd.ljdw.user.entity.pojo.kingmed.AssetsAllocationVo;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.AssetsAllocationMapper;
import com.swd.ljdw.user.service.AssetsAllocationService;
import com.swd.ljdw.user.service.CarService;
import com.swd.ljdw.user.util.ImeiUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

;

/**
 * @Description 金域医学-调拨记录
 * @Author ZCone
 * @Since 2022/8/5 14:50
 */
@Service
public class AssetsAllocationServiceImpl implements AssetsAllocationService {

    @Autowired
    private CarService carService;

    @Autowired
    private AssetsAllocationMapper assetsAllocationMapper;

    @Override
    public List<AssetsAllocationVo> queryAllocation(AssetsAllocationDto dto) {
        String imei = dto.getImei();
        String fromDate = dto.getFromDate();
        String toDate = dto.getToDate();
        // 校验时间格式是否是yyyy-MM-dd
        if (!DateTimeUtil.validIsDate(fromDate, DateTimeUtil.YMD_FORMAT) || !DateTimeUtil.validIsDate(toDate, DateTimeUtil.YMD_FORMAT)) {
            throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
        }
        // 校验时间跨度
        boolean isBefore = DateTimeUtil.compare_date(new SimpleDateFormat(DateTimeUtil.YMD_FORMAT), fromDate, toDate);
        if (!isBefore) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        if (imei != null) {
            // 校验imei号合法性
            validator(imei);
        }

        return assetsAllocationMapper.queryAllocation(dto);
    }

    @Override
    public AssetsAllocationResultVo countAllocation(AssetsAllocationDto dto) {
        String toDate = dto.getToDate();
        // 校验时间格式是否是yyyy-MM-dd
        if (!DateTimeUtil.validIsDate(toDate, DateTimeUtil.YMD_FORMAT)) {
            throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
        }
        Date date = DateTimeUtil.parseDate(toDate, "yyyy-MM-dd");
        String firstDayOfMonth = DateUtil.beginOfMonth(date).toString("yyyy-MM-dd");

        List<AssetsAllocationCountVo> assetsAllocationCountVos = assetsAllocationMapper.countAllocation(firstDayOfMonth, toDate);
        AssetsAllocationResultVo resultVo = new AssetsAllocationResultVo();
        resultVo.setMonth(toDate.substring(0, 7));
        resultVo.setProvinceCounts(assetsAllocationCountVos);
        return resultVo;
    }

    /**
     * 校验imei
     * @param imei imei
     * @return car
     */
    private CarDto validator(String imei) {
        // 非法imei
        if (!ImeiUtil.isImei(imei)) {
            throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
        }
        // 车辆不存在
        CarDto carDto = carService.getByImei(imei);
        if (carDto == null || carDto.getCarId() == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        return carDto;
    }
}
