package com.swd.ljdw.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.user.entity.pojo.ProclamatRecipients;
import com.swd.ljdw.user.mapper.core.ProclamatRecipientsMapper;
import com.swd.ljdw.user.service.ProclamatRecipientsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author 20438
* @description 针对表【tproclamat_recipients(tproclamat受通知用户表)】的数据库操作Service实现
* @createDate 2025-10-21 14:58:20
*/
@Service
public class ProclamatRecipientsServiceImpl extends ServiceImpl<ProclamatRecipientsMapper, ProclamatRecipients>
    implements ProclamatRecipientsService{

    @Autowired
    private ProclamatRecipientsMapper proclamatRecipientsMapper;

    @Override
    public List<ProclamatRecipients> selectByProclamationId(Long proclamatId) {
        return proclamatRecipientsMapper.selectByProclamationId(proclamatId);
    }

    @Override
    public List<Long> selectByProclamationIdsAndEntId(List<Long> proclamatIds, Long entId) {
        return proclamatRecipientsMapper.selectByProclamationIdsAndEntId(proclamatIds, entId);
    }

    @Override
    public void deleteByProclamationId(Long proclamatId) {
        proclamatRecipientsMapper.deleteByProclamationId(proclamatId);
    }

}




