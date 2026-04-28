package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientGiftDeviceRecord;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.ProviderOrderCreateDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.ServiceProviderOrderMachineDetailReq;
import com.swd.ljdw.function.pack.entity.pojo.car.MachineDetail;
import com.swd.ljdw.function.pack.enums.MachineTypeEnum;
import com.swd.ljdw.function.pack.mapper.core.ClientGiftDeviceRecordDao;
import com.swd.ljdw.function.pack.service.feign.CarService;
import com.swd.ljdw.function.pack.service.ClientGiftDeviceRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


/**
 * @author yanzu
 * @description 套餐赠送设备信息记录
 * @create 2023-09-19 15:42
 **/
@Service
@Slf4j
public class ClientGiftDeviceRecordServiceImpl extends ServiceImpl<ClientGiftDeviceRecordDao, ClientGiftDeviceRecord> implements ClientGiftDeviceRecordService {
    
    @Autowired
    private ClientGiftDeviceRecordDao clientGiftDeviceRecordDao;

    @Autowired
    private CarService carService;

    @Override
    public List<MachineDetail> getMachineDetail(ServiceProviderOrderMachineDetailReq req) {
        return clientGiftDeviceRecordDao.getMachineDetail(req);
    }

    @Override
    public Integer countMachineDetail(ServiceProviderOrderMachineDetailReq req) {
        return clientGiftDeviceRecordDao.countMachineDetail(req);
    }

    @Override
    public void generateDeviceInfo(ProviderOrderCreateDTO providerOrderCreateDTO, Long orderId) {
        List<String> imeis = providerOrderCreateDTO.getDeviceIdLists();
        List<ClientGiftDeviceRecord> list = new ArrayList<>();
        if (CollUtil.isNotEmpty(imeis)){
            List<CarDto> cars = carService.getByImeis(imeis);
            for (CarDto car : cars) {
                String machineName = car.getMachineName();
                Integer machineType = car.getMachineType();
                String typeName = MachineTypeEnum.getNameByType(machineType);
                ClientGiftDeviceRecord record = ClientGiftDeviceRecord.builder().imei(car.getImei())
                        .machineName(machineName)
                        .machineType(typeName)
                        .serviceProviderOrderId(orderId)
                        .build();
                list.add(record);
            }
            this.saveBatch(list);
            log.info("赠送设备信息记录保存成功");
        }
    }
}
