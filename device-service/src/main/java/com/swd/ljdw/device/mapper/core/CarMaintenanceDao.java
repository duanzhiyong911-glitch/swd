package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.device.entity.dto.mid.CarMaintenanceListByPageDto;
import com.swd.ljdw.device.entity.pojo.CarMaintenance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 *
 * 
 * @author saiuna
 * @date 2021-04-12 15:33:47
 */
@Mapper
public interface CarMaintenanceDao {


    /**
     * 获取列表
     *
     * @author saiuna
     * @date 2021-04-12 15:33:47
     * @param params 筛选参数
     * @return List<CarMaintenance>
     */
    List<CarMaintenance> getList(Map<String, Object> params);

    Integer getListCount(Map<String, Object> params);

    void update(CarMaintenance carMaintenance);

    /**
     * 通过id查询
     * @param maintenanceId 保养编号
     * @return CarMaintenance
     */
    CarMaintenance selectById(@Param("maintenanceId") Long maintenanceId);

    void insert(CarMaintenance carMaintenance);

    void removeByIds(Long maintenanceIds);

    List<CarMaintenance> getExportList(Map<String, Object> params);

    void banBatch(Map<String, Object> params);

    /**
     * 里程保养记录
     * @param map 筛选参数
     * @return CarMaintenance
     */
    CarMaintenance getByCarId(Map<String, Object> map);

    @Deprecated
    CarMaintenance getCurMillByCarId(Map<String, Object> map);

    /**
     * 里程保养记录
     * @param carId 设备id
     * @return CarMaintenance
     */
    CarMaintenance getTopByCarId(@Param("carId") Long carId);

    CarMaintenance getTopByCarIdAndUserId(Map<String, Object> params);

    List<CarMaintenance> getEffectiveMaintenance(Map<String, Object> map);

    IPage<CarMaintenance> listByPageForEnt(@Param("page") Page<CarMaintenance> page, @Param("param") CarMaintenanceListByPageDto dto, @Param("fkIdList") List<Long> fkIdList);

    IPage<CarMaintenance> listByPageForDevice(@Param("page") Page<CarMaintenance> page, @Param("param") CarMaintenanceListByPageDto dto, @Param("carIds") List<Long> carIds);

    void updateForJob(CarMaintenance maintenance);
}
