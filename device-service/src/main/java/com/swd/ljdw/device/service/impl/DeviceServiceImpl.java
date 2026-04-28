package com.swd.ljdw.device.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.commons.constant.CarServiceStatusConstant;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.SceneTypeConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.constant.appToClient.CarServiceTypeConstant;
import com.swd.ljdw.device.entity.pojo.ToClientCarServiceEntity;
import com.swd.ljdw.device.mapper.core.DeviceDao;
import com.swd.ljdw.device.entity.pojo.Device;
import com.swd.ljdw.device.mapper.core.ToClientCarServiceDao;
import com.swd.ljdw.device.service.DeviceService;
import com.swd.ljdw.device.service.ToClientCarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author Jaffer
 */
@Service
public class DeviceServiceImpl extends ServiceImpl<DeviceDao,Device> implements DeviceService {
    @Autowired
    private DeviceDao deviceDao;
    @Autowired
    private ToClientCarServiceDao toClientCarServiceDao;

    @Override
    public List<Device> selectByDeviceIds(List<Long> deviceIds) {
        return deviceDao.selectByDeviceIds(deviceIds);
    }

    @Override
    public String getImeiByDeviceId(Long deviceId) {
        return deviceDao.getImeiByDeviceId(deviceId);
    }

    @Override
    public Device selectById(Long deviceId) {
        return deviceDao.selectByDeviceId(deviceId);
    }

    @Override
    public Device selectPhoneByUserId(Long userId) {
        return deviceDao.selectPhoneByUserId(userId);
    }

    @Override
    public Integer deleteDeviceById(Long id) {
        return deviceDao.deleteById(id);
    }

    @Override
    public Device selectByImei(String imei) {
        LambdaQueryWrapper<Device> queryWrapper = Wrappers.lambdaQuery(Device.class);
        queryWrapper.eq(Device::getImei, imei);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public Long saveDeviceInfo(String phone, Long userId, String imei) {
        Date nowTime = DateTimeUtil.getUTCDate();
        Device device = Device.builder()
                .userId(userId)
                .machineType(MachineTypeID.phone)
                .machineName("phone")
                .imei(imei)
                .createTime(nowTime)
                .updateTime(nowTime)
                .sceneType(Integer.parseInt(SceneTypeConstant.PHONE))
                .build();
        this.save(device);
        Long deviceId = device.getId();
        //添加车辆服务信息
        this.saveClientCarService(deviceId);
        return deviceId;
    }

    private void saveClientCarService(Long deviceId) {
        ToClientCarServiceEntity entity = ToClientCarServiceEntity.builder()
                .carId(deviceId)
                .expTime(DateUtil.parse("2099-01-01 00:00:00"))
                .serviceStatus(CarServiceStatusConstant.CAR_OPENED)
                .serviceType(CarServiceTypeConstant.BASE_TYPE)
                .build();
        toClientCarServiceDao.insert(entity);
    }



}
