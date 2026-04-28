package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackage;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientServiceProviderOrder;
import com.swd.ljdw.function.pack.entity.pojo.car.*;
import com.swd.ljdw.function.pack.enums.CustomPackageTypeEnum;
import com.swd.ljdw.function.pack.enums.MachineTypeEnum;
import com.swd.ljdw.function.pack.mapper.core.ClientPackageMapper;
import com.swd.ljdw.function.pack.mapper.core.ClientImeiPackageUpdateRecordDao;
import com.swd.ljdw.function.pack.service.feign.CarService;
import com.swd.ljdw.function.pack.service.ClientImeiPackageUpdateRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @ClassName ClientImeiPackageUpdateRecordServiceImpl
 * @Author wuyz
 * @Date 2023/2/21 9:44
 **/
@Service
public class ClientImeiPackageUpdateRecordServiceImpl extends ServiceImpl<ClientImeiPackageUpdateRecordDao,ClientImeiPackageUpdateRecord> implements ClientImeiPackageUpdateRecordService {

    @Autowired
    private CarService carService;

//    @Autowired
//    private RemoteMachineTypeService machineTypeService;

    @Autowired
    private ClientImeiPackageUpdateRecordDao imeiPackageUpdateRecordDao;

    @Autowired
    private ClientPackageMapper clientPackageMapper;

    @Override
    public Long getMaxBatchNum() {
        return imeiPackageUpdateRecordDao.getMaxBatchNum();
    }

    @Override
    public void batchInsert(ClientImeiPackageUpdateRecord record, Map<String, Long> imeiAndOrderId) {
        imeiPackageUpdateRecordDao.batchInsert(record,imeiAndOrderId);
    }

    @Override
    public List<ClientImeiPackageUpdateRecordVo> getList(ImeiPackageUpdateRecordDTO dto) {
        // 如果入参imei不为空，则查询相关的批次号（套餐赠送优化需求，兼容旧数据，2023年9月6日）
        List<Long> batchNumList = null;
        if (CharSequenceUtil.isNotBlank(dto.getImei())){
            batchNumList = imeiPackageUpdateRecordDao.listBatchNum(dto);
            // 根据分页截取数据
            List<Long> sub = ListUtil.sub(batchNumList, dto.getOffset(), dto.getOffset()+dto.getPageSize());
            dto.setBatchNumList(sub);
        }
        // 查询数据
        List<ClientImeiPackageUpdateRecordVo> list = imeiPackageUpdateRecordDao.getList(dto);
        // 设置回所有批次号，否则getListCount查询总数为截取后的批次号总数
        dto.setBatchNumList(batchNumList);
        return list;
    }

    @Override
    public Integer getListCount(ImeiPackageUpdateRecordDTO dto) {
        return imeiPackageUpdateRecordDao.getListCount(dto);
    }

    @Override
    public List<ClientImeiPackageUpdateRecord> getExportList(ImeiPackageUpdateRecordDTO dto) {
        // 如果入参imei不为空，则查询相关的批次号
        List<Long> batchNumList;
        if (CharSequenceUtil.isNotBlank(dto.getImei())){
            batchNumList = imeiPackageUpdateRecordDao.listBatchNum(dto);
            dto.setBatchNumList(batchNumList);
        }
        return imeiPackageUpdateRecordDao.getExportList(dto);
    }

    @Override
    public List<ImeiPackageUpdateRecordVo> dtoToVO(List<ClientImeiPackageUpdateRecord> list) {
        ArrayList<ImeiPackageUpdateRecordVo> vos = new ArrayList<>(list.size());
        for (ClientImeiPackageUpdateRecord record : list) {
            ImeiPackageUpdateRecordVo recordVo = ImeiPackageUpdateRecordVo.builder()
                    .imei(record.getImei())
                    .batchNum(record.getBatchNum())
                    .equipmentCount(record.getEquipmentCount())
                    .packName(record.getPackName())
                    .operateUser(record.getOperateUser())
                    .operateAccount(record.getOperateAccount())
                    .giveOrderId(record.getGiveOrderId())
                    .busTradeNo(record.getBusTradeNo())
                    .createTime(DateTimeUtil.dateTimeToString(record.getCreateTime()))
                    .build();
            recordVo.setPackType(CustomPackageTypeEnum.map.get(record.getPackType()));
            vos.add(recordVo);
        }
        return vos;
    }

    @Override
    public Long recordImeiPackageUpdateInfo(TokenUser userToken, List<String> belongImeis, Long packId, Map<String, Long> imeiAndOrderId, ClientServiceProviderOrder order) {
        if (Objects.isNull(userToken)){
            userToken = new TokenUser();
            userToken.setNickName(order.getPayUserName());
            userToken.setUserName(order.getPayUserAccount());
            userToken.setUserId(order.getPayUserId());
        }
        //获取当前库里最大的批次号
        Long maxBatchNum = getMaxBatchNum();
        if (Objects.isNull(maxBatchNum)){
            maxBatchNum = 0L;
        }else {
            maxBatchNum += 1;
        }
        //记录当前utc时间
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        Date utcNowDate = DateTimeUtil.stringToDateTime(utcNowTime);
        //获取套餐内容
        ClientPackage aClientPackage = clientPackageMapper.selectById(packId);
        List<CarDto> cars = carService.getByImeis(belongImeis);

        List<ClientImeiPackageUpdateRecord> records = new ArrayList<>();
        for (CarDto car : cars) {
            String imei = car.getImei();
            Integer machineTypeId = car.getMachineType();
            String machineName = car.getMachineName();
            String machineType = MachineTypeEnum.getNameByType(machineTypeId);
            Long orderId = imeiAndOrderId.get(imei);
            ClientImeiPackageUpdateRecord record = ClientImeiPackageUpdateRecord.builder()
                    .imei(imei)
                    .batchNum(maxBatchNum)
                    .packType(aClientPackage.getPackType())
                    .packName(aClientPackage.getPackName())
                    .orderId(orderId)
                    .giveOrderId(Objects.isNull(order) ? null:order.getId())
                    .machineName(machineName)
                    .machineType(machineType)
                    .operateUser(userToken.getNickName())
                    .operateAccount(userToken.getUserName())
                    .operateUserId(userToken.getUserId())
                    .createTime(utcNowDate)
                    .build();
            records.add(record);
        }
        //批量入库
        this.saveBatch(records);
        return maxBatchNum;
    }

    @Override
    public List<MachineDetail> getDetailByGiveOrderId(ImeiPackageUpdateRecordDetailDTO imeiPackageUpdateRecordDetailDTO) {
        return imeiPackageUpdateRecordDao.getDetailByGiveOrderId(imeiPackageUpdateRecordDetailDTO);
    }

    @Override
    public Integer countDetailByGiveOrderId(ImeiPackageUpdateRecordDetailDTO imeiPackageUpdateRecordDetailDTO) {
        return imeiPackageUpdateRecordDao.countDetailByGiveOrderId(imeiPackageUpdateRecordDetailDTO);
    }

    @Override
    public List<MachineDetail> getDetailByBatchNum(ImeiPackageUpdateRecordDetailDTO imeiPackageUpdateRecordDetailDTO) {
        return imeiPackageUpdateRecordDao.getDetailByBatchNum(imeiPackageUpdateRecordDetailDTO);
    }

    @Override
    public Integer countDetailByBatchNum(ImeiPackageUpdateRecordDetailDTO imeiPackageUpdateRecordDetailDTO) {
        return imeiPackageUpdateRecordDao.countDetailByBatchNum(imeiPackageUpdateRecordDetailDTO);
    }
}
