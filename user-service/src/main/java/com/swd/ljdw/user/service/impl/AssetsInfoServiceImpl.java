package com.swd.ljdw.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.pojo.kingmed.AssetsInfoDto;
import com.swd.ljdw.user.entity.pojo.kingmed.AssetsInfoVo;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.AssetsInfoMapper;
import com.swd.ljdw.user.service.AssetsInfoService;
import com.swd.ljdw.user.service.CarService;
import com.swd.ljdw.user.service.RedisService;
import com.swd.ljdw.user.util.BeanUtil;
import com.swd.ljdw.user.util.ImeiUtil;
import com.swd.ljdw.user.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;


/**
 * @Description 金域医学-资产信息
 * @Author ZCone
 * @Since 2022/8/5 14:50
 */
@Service
public class AssetsInfoServiceImpl implements AssetsInfoService {

    @Autowired
    private AssetsInfoMapper assetsInfoMapper;

    @Autowired
    private CarService carService;

    @Autowired
    private RedisService redisService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(AssetsInfoDto dto) {
        String imei = dto.getImei();
        // 校验imei号合法性
        CarDto carDto = validator(imei);
        AssetsInfoVo assetsInfoVo = assetsInfoMapper.getByImei(imei);
        if (assetsInfoVo != null) {
            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
        }
        dto.setAssetsName(carDto.getMachineName());
        dto.setCreateTime(DateUtil.now());
        dto.setUpdateTime(DateUtil.now());
        assetsInfoMapper.save(dto);
        redisService.set(RedisUtil.getApiHashId(imei, RedisConstant.KingMed), RedisConstant.IMEI, imei);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(AssetsInfoDto dto) {
        String imei = dto.getImei();
        // 校验imei号合法性
        validator(imei);

        AssetsInfoVo assetsInfoVo = assetsInfoMapper.getByImei(imei);
        if (assetsInfoVo == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        AssetsInfoDto assetsInfoDto = BeanUtil.copyToEntity(assetsInfoVo, AssetsInfoDto.class);
        assetsInfoDto.setProprietary(dto.getProprietary());
        assetsInfoDto.setAssetsType(dto.getAssetsType());
        assetsInfoDto.setDepartment(dto.getDepartment());
        assetsInfoDto.setProducer(dto.getProducer());
        assetsInfoDto.setModels(dto.getModels());
        assetsInfoDto.setUpdateTime(DateUtil.now());
        assetsInfoMapper.update(assetsInfoDto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(String imei) {
        AssetsInfoVo assetsInfoVo = assetsInfoMapper.getByImei(imei);
        if (assetsInfoVo == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        assetsInfoMapper.delete(imei);
        redisService.del(RedisUtil.getApiHashId(imei, RedisConstant.KingMed), RedisConstant.IMEI);
    }

    @Override
    public Integer countByCondition(AssetsInfoDto dto) {
        return assetsInfoMapper.countByCondition(dto);
    }

    @Override
    public List<AssetsInfoVo> getByCondition(AssetsInfoDto dto) {
        if (dto.getImei() != null) {
            // 校验imei号合法性
            validator(dto.getImei());
        }

        List<AssetsInfoVo> list = assetsInfoMapper.getByCondition(dto);
        if (CollUtil.isEmpty(list)) {
            return new ArrayList<>();
        }

        return list;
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

    @Override
    public AssetsInfoVo getAssetsInfo(String imei) {
        return assetsInfoMapper.getAssetsInfo(imei);
    }
}
