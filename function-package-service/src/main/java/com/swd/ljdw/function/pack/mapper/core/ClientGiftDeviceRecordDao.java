package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientGiftDeviceRecord;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.ServiceProviderOrderMachineDetailReq;
import com.swd.ljdw.function.pack.entity.pojo.car.MachineDetail;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @author yanzu
 * @description 套餐赠送设备信息记录
 * @create 2023-09-19 15:43
 **/
@Mapper
public interface ClientGiftDeviceRecordDao extends BaseMapper<ClientGiftDeviceRecord> {

    /**
     * 查询设备详情
     * @param req
     * @return
     */
    List<MachineDetail> getMachineDetail(ServiceProviderOrderMachineDetailReq req);

    /**
     * 查询设备详情总数
     * @param req
     * @return
     */
    Integer countMachineDetail(ServiceProviderOrderMachineDetailReq req);
}
