package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.pojo.car.*;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * @ClassName ClientImeiPackageUpdateRecordDao
 * @Author wuyz
 * @Date 2023/2/21 9:47
 **/
public interface ClientImeiPackageUpdateRecordDao extends BaseMapper<ClientImeiPackageUpdateRecord> {

    Long getMaxBatchNum();

    void batchInsert(@Param("record") ClientImeiPackageUpdateRecord record,@Param("imeiAndOrderId") Map<String, Long> imeiAndOrderId);

    List<ClientImeiPackageUpdateRecordVo> getList(ImeiPackageUpdateRecordDTO dto);

    Integer getListCount(ImeiPackageUpdateRecordDTO dto);

    /**
     * imei查询批次号，不分页
     * @param dto
     * @return
     */
    List<Long> listBatchNum(ImeiPackageUpdateRecordDTO dto);

    List<ClientImeiPackageUpdateRecord> getExportList(ImeiPackageUpdateRecordDTO dto);

    /**
     * 根据关联订单号获取设备详情
     * @param imeiPackageUpdateRecordDetailDTO
     * @return
     */
    List<MachineDetail> getDetailByGiveOrderId(ImeiPackageUpdateRecordDetailDTO imeiPackageUpdateRecordDetailDTO);

    /**
     * 根据关联订单号获取设备详情页总数
     * @param imeiPackageUpdateRecordDetailDTO
     * @return
     */
    Integer countDetailByGiveOrderId(ImeiPackageUpdateRecordDetailDTO imeiPackageUpdateRecordDetailDTO);

    /**
     * 根据批次号获取设备详情
     * @param imeiPackageUpdateRecordDetailDTO
     * @return
     */
    List<MachineDetail> getDetailByBatchNum(ImeiPackageUpdateRecordDetailDTO imeiPackageUpdateRecordDetailDTO);

    /**
     * 根据批次号获取设备详情页总数
     * @param imeiPackageUpdateRecordDetailDTO
     * @return
     */
    Integer countDetailByBatchNum(ImeiPackageUpdateRecordDetailDTO imeiPackageUpdateRecordDetailDTO);
}
