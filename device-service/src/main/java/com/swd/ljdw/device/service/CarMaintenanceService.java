package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import com.swd.ljdw.device.entity.dto.req.CarMaintenanceListReqDto;
import com.swd.ljdw.device.entity.pojo.CarMaintenance;
import com.swd.ljdw.device.entity.pojo.CarMaintenanceMsg;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * @author saiuna
 * @date 2021-04-12 15:33:47
 */
public interface CarMaintenanceService {


    /**
     * 获取  列表
     *
     * @author saiuna
     * @date 2021-04-12 15:33:47
     * @param params 筛选参数
     * @return List<CarMaintenance>
     */
    List<CarMaintenance> getList(Map<String, Object> params);

    /**
     * 里程保养记录
     *
     * @param user
     * @param carId 设备Id
     * @return CarMaintenance
     */
    CarMaintenance getTopByCarId(TokenUser user, Long carId);

    Integer getListCount(Map<String, Object> params);


    void update(CarMaintenance carMaintenance);

    /**
     * 通过id查询
     * @param maintenanceId 保养编号
     * @return CarMaintenance
     */
    CarMaintenance selectById(Long maintenanceId);

    void insert(CarMaintenance carMaintenance);

    void removeById(Long maintenanceId);

    void banBatch(List<Long> carIdList, Boolean disable, Long userId, Integer userType);

    /**
     * 里程保养记录
     *
     * @param carId    设备Id
     * @return CarMaintenance
     */
    CarMaintenance getByCarId(Long carId);

    List<CarMaintenance> getEffectiveMiantenanc(TimeRangePageDto pageDto);

    void editTotalMileage(Long carId, Integer mileage, TokenUser user);

    Integer getMileage(TokenUser tokenUser, Long carId);

    IPage<CarMaintenance> listByPage(TokenUser tokenUser, CarMaintenanceListReqDto reqDto);

    void save(TokenUser user, CarMaintenance carMaintenance);

    IPage<CarMaintenance> listByPageWithMileages(TokenUser tokenUser, CarMaintenanceListReqDto reqDto);

    void export(TokenUser tokenUser, CarMaintenanceListReqDto req, HttpServletResponse response);

    void updateForJob(CarMaintenance maintenance);

    void handlePushCarMaintenanceEmail(List<CarMaintenanceMsg> maintenanceMsgs);
}

