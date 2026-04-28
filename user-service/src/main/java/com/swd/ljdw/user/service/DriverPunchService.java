package com.swd.ljdw.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.api.pojo.user.driverpunch.DriverPunchDTO;
import com.swd.ljdw.api.pojo.user.driverpunch.DriverPunchVO;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.pojo.*;

import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * @Description 司机打卡service
 * @Author ZCone
 * @Since 2023/6/21 15:51
 */
public interface DriverPunchService extends IService<DriverPunch> {

    /**
     * 打卡明细
     * @param driverPunchDTO 司机打卡DTO
     * @return JsonResult<List<DriverPunchVO>>
     */
    JsonResult<List<DriverPunchVO>> punchDetail(DriverPunchDTO driverPunchDTO, TokenUser user);

    /**
     * 根据设备id查询打卡明细
     * @param carIdList 设备id
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param mapType 地图类型
     * @return DriverPunchVO
     */
    List<DriverPunchVO> punchDetailByCarId(List<Long> carIdList, Date startTime, Date endTime, Integer mapType);

    /**
     * 打卡明细导出
     * @param driverPunchDTO 司机打卡DTO
     * @param user 用户
     * @param response 返回
     */
    void punchDetailExport(DriverPunchDTO driverPunchDTO, TokenUser user, HttpServletResponse response);
    
    void punchDetailExportCursor(DriverPunchDTO driverPunchDTO, TokenUser user, HttpServletResponse response);
    
    /**
     * 打卡汇总
     * @param driverPunchStaDTO 司机打卡统计DTO
     * @return JsonResult<List<DriverPunchStaVO>>
     */
    JsonResult<List<DriverPunchStaVO>> punchSta(DriverPunchStaDTO driverPunchStaDTO, TokenUser user);

    /**
     * 根据设备id查询打卡汇总
     * @param carIdList 设备id
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param mapType 地图类型
     * @param user 用户
     * @return DriverPunchStaVO
     */
    List<DriverPunchStaVO> punchStaByCarId(List<Long> carIdList, Date startTime, Date endTime, Integer mapType, TokenUser user);

    /**
     * 打卡汇总导出
     * @param driverPunchStaDTO 司机打卡统计DTO
     * @param user 用户
     * @param response 返回
     */
    void punchStaExport(DriverPunchStaDTO driverPunchStaDTO, TokenUser user, HttpServletResponse response);

    void processRfidPunch(PunchMsg punchMsg);

    void tryPunch(String imei, CarInfoChangeMsg.ChangeMsg changeMsg, LocalDateTime localDateTime);
}
