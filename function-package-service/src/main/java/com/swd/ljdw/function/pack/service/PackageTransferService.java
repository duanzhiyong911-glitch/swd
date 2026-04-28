package com.swd.ljdw.function.pack.service;

import com.swd.ljdw.commons.constant.ErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PackageTransferDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.OldEquipmentMarginVo;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientOrderPackageFunctionRuleLog;

import java.util.List;

/**
 * @author yanzu
 * @description 套餐转移
 * @create 2023-08-24 15:32
 **/
public interface PackageTransferService {
    /**
     * 获取旧设备功能余量
     * @param imei
     * @return
     */
    List<OldEquipmentMarginVo> getOldEquipmentMargin(String imei);

    void overlayMargin(List<OldEquipmentMarginVo> list, Long carId, Long funcId);

    void levelMargin(List<OldEquipmentMarginVo> list, Long carId, Long funcId, List<ClientOrderPackageFunctionRuleLog> ruleLogs);

    /**
     * 套餐转移
     * @param dto
     * @param user
     */
    void transfer(PackageTransferDTO dto, TokenUser user);


    List<OldEquipmentMarginVo> transferFunction(CarDto oldCar, CarDto newCar);

    void verificationImei(TokenUser user, String imei, ErrorType imeiNotExist);
}
