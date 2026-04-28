package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.google.common.collect.Lists;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.constant.SystemMessageConstant;
import com.swd.ljdw.function.pack.entity.pojo.SystemMessage.SystemMessage;
import com.swd.ljdw.function.pack.entity.pojo.SystemMessage.SystemMessageDTO;
import com.swd.ljdw.function.pack.entity.pojo.SystemMessage.SystemMessageVo;
import com.swd.ljdw.function.pack.mapper.core.SystemMessageDao;
import com.swd.ljdw.function.pack.service.ClientSystemMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClientSystemMessageServiceImpl implements ClientSystemMessageService {

    @Autowired
    private SystemMessageDao systemMessageDao;

    @Override
    @Transactional
    public int insertOne(SystemMessage systemMessage) throws Exception {
        int i = systemMessageDao.insertOne(systemMessage);
        if (i <= 0){
            throw new Exception();
        }
        return i;
    }

    @Override
    public List<SystemMessageVo> getList(SystemMessageDTO systemMessageDTO) {
        if (ObjectUtils.isNull(systemMessageDTO.getToClientUser().getUserId())){
            throw new BaseException(SourceErrorType.SERVICE);
        }
        List<SystemMessageVo> list = systemMessageDao.getList(systemMessageDTO);
        //国际化
        for (SystemMessageVo systemMessageVo : list){
            // todo translation
//            String tran = LanguageTransUtil.transByCodeOnCache(systemMessageVo.getMsgContent(), systemMessageDTO.getToClientUser().getLang());
//            systemMessageVo.setMsgContent(systemMessageVo.getMachineName() + " " + tran);
            systemMessageVo.setUpdateTime(systemMessageVo.getUpdateTime().substring(0,19));
            systemMessageVo.setCreateTime(systemMessageVo.getCreateTime().substring(0,19));
            systemMessageVo.setMsgTime(systemMessageVo.getMsgTime().substring(0,19));
        }
        return list;
    }

    @Override
    @Transactional
    public int allRead(Long userId) throws Exception {
        if (ObjectUtils.isNull(userId)){
            throw new BaseException(SourceErrorType.SERVICE);
        }
        int i = systemMessageDao.allReadByUserId(userId);
        return i;
    }

    @Override
    @Transactional
    public int batchRead(List<String> ids) throws Exception {
        if (ObjectUtils.isNull(ids)){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        List<List<String>> partition = Lists.partition(ids, 2000);
        Integer i = 0;
        for (List<String> list : partition){
            i = systemMessageDao.batchRead(list);
        }
        return i;
    }

    @Override
    @Transactional
    public int batchDelete(List<String> ids) throws Exception {
        if (ObjectUtils.isNull(ids)){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        List<List<String>> partition = Lists.partition(ids, 2000);
        Integer i = 0;
        for (List<String> list : partition){
            i = systemMessageDao.batchDelete(list);
            if (i <= 0){
                throw new Exception();
            }
        }
        return i;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public int batchInsert(List<SystemMessage> systemMessagesList) {
        return systemMessageDao.batchInsert(systemMessagesList);
    }

    @Override
    public SystemMessage getSystemMessage(Long userId,Long carId,String imei,String machineName,Integer msgType, String busTradeNo){
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        String msgContent = null;
        if (msgType == 1){
            msgContent = SystemMessageConstant.SUBSCRIPTION_SUCCESSFUL;
        }
        if (msgType == 2){
            msgContent = SystemMessageConstant.SUBSCRIPTION_EXPIRE;
        }
        SystemMessage build = SystemMessage.builder()
                .id(IdUtil.getSnowflakeNextId())
                .userId(userId)
                .carId(carId)
                .imei(imei)
                .machine_name(machineName)
                .msg_type(msgType)
                .msg_time(utcNowTime)
                .msg_content(msgContent)
                .isRead(SystemMessageConstant.UNREAD)
                .deleted(SystemMessageConstant.UNDELETE)
                .busTradeNo(busTradeNo)
                .create_time(utcNowTime)
                .update_time(utcNowTime)
                .build();
        return build;
    }
}
