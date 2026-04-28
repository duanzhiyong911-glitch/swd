package com.swd.ljdw.device.service;

import com.swd.ljdw.api.pojo.device.AccHistoryDto;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.pojo.AccStaRequestDto;
import com.swd.ljdw.api.pojo.device.AccGroupByCarSta;
import com.swd.ljdw.device.entity.pojo.AccTotalTimeRequestDto;
import com.swd.ljdw.device.entity.pojo.statussta.AccGroupByCarState;
import com.swd.ljdw.device.entity.po.AccHistory;

import java.util.List;

/**
 * Acc历史service
 *
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface AccHistoryService {

    /**
     * 查询Acc历史详情
     *
     * @param carId     设备Id
     * @param state     Acc状态(1:打开；0:关闭;无：全部
     * @param startTime 开始时间(UTC时间)
     * @param endTime   结束时间(UTC时间)
     * @param rowCount  每页显示数量（默认20)
     * @param pageNO    请求页数（默认第一页）
     * @return List<AccHistoryDto>
     */
    List<AccHistoryDto> query(Long carId, Integer state, String startTime, String endTime, Integer rowCount, Integer pageNO, Long entId);


    /**
     * 查询Acc历史详情
     *
     * @param carId     设备Id
     * @param state     Acc状态(1:打开；0:关闭;无：全部
     * @param startTime 开始时间(UTC时间)
     * @param endTime   结束时间(UTC时间)
     * @param rowCount  每页显示数量（默认20)
     * @param pageNO    请求页数（默认第一页）
     * @return List<AccHistoryDto>
     */
    List<AccHistoryDto> queryFeign(Long carId, Integer state, String startTime, String endTime, Integer rowCount, Integer pageNO);

    /**
     * 查询Acc历史详情
     *
     * @param carId     设备Id
     * @param state     Acc状态(1:打开；0:关闭;无：全部
     * @param startTime 开始时间(UTC时间)
     * @param endTime   结束时间(UTC时间)
     * @param rowCount  每页显示数量（默认20)
     * @param pageNO    请求页数（默认第一页）
     * @return List<AccHistoryDto>
     */
    List<AccHistoryDto> query(AccStaRequestDto accStaRequestDto);

    /**
     * 查询数量
     *
     * @param carId     设备状态
     * @param state     Acc状态(1:打开；0:关闭;无：全部
     * @param startTime 开始时间(UTC时间)
     * @param endTime   结束时间(UTC时间)
     * @return Integer
     */
    Integer queryCount(Long carId, Integer state, String startTime, String endTime);

    /**
     * 按车辆分组统计
     *
     * @param carDtoList      设备id
     * @param startTime 开始时间(UTC时间)
     * @param endTime   结束时间(UTC时间)
     * @return
     */
    List<AccGroupByCarSta> staByCars(List<CarDto> carDtoList, String startTime, String endTime);

    /**
     * 安车辆分组统计
     *
     * @param imeis     imei列表
     * @param startTime 开始时间(UTC时间)
     * @param endTime   结束时间(UTC时间)
     * @return
     */
    List<AccGroupByCarState> staByCar(List<String> imeis, String startTime, String endTime);

    /**
     * 批量插入
     *
     * @param accHisList List<AccHistory>
     */
    void insertBatch(List<AccHistory> accHisList);

    /**
     * accHis处理器
     */
    void accHisProcess();

    /**
     * 根据imei批量查询详情总数
     */
    Integer queryCountByImeiList(AccStaRequestDto accStaRequestDto);

    Long queryAccTotalTime(AccTotalTimeRequestDto accTotalTimeRequestDto);

//    List<AccHistory> queryByUserOrCarId(AccStaRequestDto accStaRequestDto,boolean pageSub);
}