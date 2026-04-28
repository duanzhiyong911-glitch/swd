package com.swd.ljdw.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.user.entity.pojo.ProclamatRecipients;

import java.util.List;

/**
* @author 20438
* @description 针对表【tproclamat_recipients(tproclamat受通知用户表)】的数据库操作Service
* @createDate 2025-10-21 14:58:20
*/
public interface ProclamatRecipientsService extends IService<ProclamatRecipients> {

    List<ProclamatRecipients> selectByProclamationId(Long proclamatId);

    void deleteByProclamationId(Long proclamatId);

    List<Long> selectByProclamationIdsAndEntId(List<Long> proclamatIds, Long entId);
}
