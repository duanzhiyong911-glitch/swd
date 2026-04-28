package com.swd.ljdw.function.pack.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientServiceProviderOrder;
import com.swd.ljdw.function.pack.entity.pojo.car.*;

import java.util.List;
import java.util.Map;

/**
 * @ClassName ClientImeiPackageUpdateRecordService
 * @Author wuyz
 * @Date 2023/2/21 9:44
 **/
public interface ClientImeiPackageUpdateRecordService {

    Long getMaxBatchNum();

    void batchInsert(ClientImeiPackageUpdateRecord record, Map<String, Long> imeiAndOrderId);

    List<ClientImeiPackageUpdateRecordVo> getList(ImeiPackageUpdateRecordDTO dto);

    Integer getListCount(ImeiPackageUpdateRecordDTO dto);

    List<ClientImeiPackageUpdateRecord> getExportList(ImeiPackageUpdateRecordDTO dto);

    List<ImeiPackageUpdateRecordVo> dtoToVO(List<ClientImeiPackageUpdateRecord> list);

    Long recordImeiPackageUpdateInfo(TokenUser userToken, List<String> belongImeis, Long packId, Map<String, Long> imeiAndOrderId, ClientServiceProviderOrder order);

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
