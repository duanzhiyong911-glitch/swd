package com.swd.ljdw.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.constant.RealNameAuthConstant;
import com.swd.ljdw.user.entity.pojo.withdraw.PresionalAuthAudit.PresionalAuthAudit;
import com.swd.ljdw.user.entity.pojo.withdraw.PresionalAuthAudit.PresionalAuthAuditEditReq;
import com.swd.ljdw.user.entity.pojo.profit.RealNameAuthDTO;
import com.swd.ljdw.user.entity.pojo.profit.ServiceProviderDTO;
import com.swd.ljdw.user.mapper.core.PresionalAuthAuditMapper;
import com.swd.ljdw.user.service.IPresionalAuthAuditService;
import com.swd.ljdw.user.service.IRealNameAuthService;
import com.swd.ljdw.user.service.IServiceProviderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description: 个人实名审核
 * @Author: ZhangQin
 * @Date:   2023-10-10
 * @Version: V1.0
 */
@Service
public class PresionalAuthAuditServiceImpl extends ServiceImpl<PresionalAuthAuditMapper, PresionalAuthAudit> implements IPresionalAuthAuditService {

    @Autowired
    @Lazy
    private IServiceProviderService iServiceProviderService;

    @Autowired
    @Lazy
    private IRealNameAuthService iRealNameAuthService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insert(RealNameAuthDTO realNameAuthDTO) {
        PresionalAuthAudit presionalAuthAudit = convert2AuditPO(realNameAuthDTO);
        presionalAuthAudit.setCreateTime(DateTimeUtil.getUTCDate());
        presionalAuthAudit.setUpdateTime(DateTimeUtil.getUTCDate());
        presionalAuthAudit.setDeleted(0);
        return baseMapper.insert(presionalAuthAudit);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(PresionalAuthAuditEditReq req) {
        Integer auditResult = req.getAuditResult();
        // 类型转换
        PresionalAuthAudit presionalAuthAudit = BeanUtil.copyProperties(req, PresionalAuthAudit.class);
        // 更新审核状态
        if (RealNameAuthConstant.AUDIT_AGREE.equals(auditResult)){
            presionalAuthAudit.setStatus(RealNameAuthConstant.AUDIT_SUCCESS);
        }else {
            presionalAuthAudit.setStatus(RealNameAuthConstant.AUDIT_FAIL);
        }
        presionalAuthAudit.setUpdateTime(DateTimeUtil.getUTCDate());
        boolean success = updateById(presionalAuthAudit);
        // 更新完审核表更新实名表
        if (success){
            return iRealNameAuthService.updateAfterAudit(req.getServiceProviderId(), auditResult);
        }
        return 0;
    }

    @Override
    public PresionalAuthAudit convert2AuditPO(RealNameAuthDTO realNameAuthDTO){
        if(ObjectUtil.isEmpty(realNameAuthDTO)){
            return null;
        }
        //拷贝属性
        PresionalAuthAudit po = BeanUtil.copyProperties(realNameAuthDTO,PresionalAuthAudit.class);
        po.setId(snowflakeId());
        po.setAuditNumber(DateUtil.format(DateUtil.date(), "yyyyMMddHHmmss"));
        po.setName(realNameAuthDTO.getLegalRepresentative());
        po.setPhoneNumber(realNameAuthDTO.getPhone());
        // 申请人id
        po.setApplyUserId(realNameAuthDTO.getUserId());
        // 审核人id
        ServiceProviderDTO serviceProviderDTO = iServiceProviderService.selectParentById(realNameAuthDTO.getServiceProviderId());
        po.setAuditUserId(serviceProviderDTO.getBisUserId());
        po.setStatus(RealNameAuthConstant.IN_AUDIT);
        return po;
    }

    /**
     * 雪花算法
     *
     * @return the string
     */
    private  Long snowflakeId(){
        return IdUtil.getSnowflake(0L, 0L).nextId();
    }
}
