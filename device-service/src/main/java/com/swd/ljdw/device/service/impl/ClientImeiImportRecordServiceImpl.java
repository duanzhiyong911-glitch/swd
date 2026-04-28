package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.device.entity.dto.ClientImeiImportRecordDTO;
import com.swd.ljdw.device.entity.dto.ClientImeiImportRecordQueryDTO;
import com.swd.ljdw.device.entity.dto.ServiceProviderDTO;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.po.ClientImeiImportRecord;
import com.swd.ljdw.device.entity.pojo.vo.ClientImeiImportRecordVo;
import com.swd.ljdw.device.mapper.core.ClientImeiImportRecordDao;
import com.swd.ljdw.device.service.ClientImeiImportRecordService;
import com.swd.ljdw.device.service.ServiceProviderService;
import com.swd.ljdw.device.feign.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName ClientImeiImportRecordServiceImpl
 * @Description
 * @Author wuyz
 * @Date 2023/2/21 16:32
 **/
@Service
public class ClientImeiImportRecordServiceImpl implements ClientImeiImportRecordService {

    @Autowired
    private ClientImeiImportRecordDao clientImeiImportRecordDao;
    @Autowired
    private ServiceProviderService serviceProviderService;
    @Autowired
    private UserService userService;

    @Override
    public Long getMaxBatchNum() {
        return clientImeiImportRecordDao.getMaxBatchNum();
    }

    @Override
    public void batchInsert(List<ClientImeiImportRecord> list) {
        clientImeiImportRecordDao.batchInsert(list);
    }

    @Override
    public List<ClientImeiImportRecordVo> getList(ClientImeiImportRecordDTO dto) {
        // 入参获取服务商id
        Long serviceProviderId = dto.getServiceProviderId();
        if(null != serviceProviderId){
            // 根据服务商id查询服务商信息
            ServiceProviderDTO serviceProviderDTO = serviceProviderService.getByServiceProviderId(serviceProviderId);
            // 根据服务商信息获取目标B端用户id
            Long targetUserId = serviceProviderDTO.getBisUserId();
            // 设置目标用户id
            dto.setTargetUserId(targetUserId.toString());
        }
        List<ClientImeiImportRecordVo> list = clientImeiImportRecordDao.getList(dto);
        // 存储目标用户id与服务商登录名名和名称的缓存
        Map<Long, UserDto> map = new HashMap<>();
        for (ClientImeiImportRecordVo vo : list) {
            // 取目标用户id
            Long targetUserId = vo.getTargetUserId() != null ? Long.valueOf(vo.getTargetUserId()) : null;
            if (targetUserId != null && targetUserId != 0) {
                // 检查缓存中是否有数据,没有就根据目标用户id远程查询获取用户信息
                UserDto targetUser = map.computeIfAbsent(targetUserId, id -> userService.getByUserId(id));
                // 设置服务商登录账号
                vo.setServiceProviderAccount(targetUser.getUserName());
                // 设置服务商名称
                vo.setServiceProviderName(targetUser.getName());
            }
        }
        return list;
    }

    @Override
    public Integer getListCount(ClientImeiImportRecordDTO dto) {
        return clientImeiImportRecordDao.getListCount(dto);
    }

    @Override
    public List<ClientImeiImportRecordVo> getExportList(ClientImeiImportRecordDTO dto) {
        // 入参获取服务商id
        Long serviceProviderId = dto.getServiceProviderId();
        if(null != serviceProviderId){
            // 根据服务商id查询服务商信息
            ServiceProviderDTO serviceProviderDTO = serviceProviderService.getByServiceProviderId(serviceProviderId);
            // 根据服务商信息获取目标B端用户id
            Long targetUserId = serviceProviderDTO.getBisUserId();
            // 设置目标用户id
            dto.setTargetUserId(targetUserId.toString());
        }
        List<ClientImeiImportRecordVo> list = clientImeiImportRecordDao.getExportList(dto);
        // 存储目标用户id与服务商登录名名和名称的缓存
        Map<Long, UserDto> map = new HashMap<>();
        for (ClientImeiImportRecordVo vo : list) {
            // 取目标用户id
            Long targetUserId = vo.getTargetUserId() != null ? Long.valueOf(vo.getTargetUserId()) : null;
            if (targetUserId != null && targetUserId != 0) {
                // 检查缓存中是否有数据,没有就根据目标用户id远程查询获取用户信息
                UserDto targetUser = map.computeIfAbsent(targetUserId, id -> userService.getByUserId(id));
                // 设置服务商登录账号
                vo.setServiceProviderAccount(targetUser.getUserName());
                // 设置服务商名称
                vo.setServiceProviderName(targetUser.getName());
            }
        }
        return list;
    }

    @Override
    public List<ClientImeiImportRecordQueryDTO> getDetailByBatchNum(ClientImeiImportRecordQueryDTO queryDTO) {
        // 批次号查client_imei_import_record获取imei
        return clientImeiImportRecordDao.getDetailByBatchNum(queryDTO);
    }

    @Override
    public Integer getDetailCount(ClientImeiImportRecordQueryDTO queryDTO) {
        return clientImeiImportRecordDao.getDetailCount(queryDTO);
    }
}

