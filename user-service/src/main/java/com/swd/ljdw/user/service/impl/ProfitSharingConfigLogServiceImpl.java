package com.swd.ljdw.user.service.impl;

import cn.hutool.core.util.IdUtil;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.mapper.core.ProfitSharingConfigLogMapper;
import com.swd.ljdw.user.entity.pojo.profit.ProfitSharingConfigLog;
import com.swd.ljdw.user.entity.pojo.profit.ProfitSharingConfigLogDTO;
import com.swd.ljdw.user.service.IProfitSharingConfigLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class ProfitSharingConfigLogServiceImpl implements IProfitSharingConfigLogService {

    @Autowired
    private ProfitSharingConfigLogMapper profitSharingConfigLogMapper;

    /**
     * 雪花算法
     *
     * @return the string
     */
    private Long snowflakeId() {
        return IdUtil.getSnowflake(0L, 0L).nextId();
    }

    @Override
    public PageVO<ProfitSharingConfigLogDTO> selectPage(int pageNo, int pageSize, ProfitSharingConfigLog profitSharingConfigLog) {
        int offset = (pageNo - 1) * pageSize;
        Long entId = profitSharingConfigLog.getEntId();
        Integer type = profitSharingConfigLog.getType();
        String detail = profitSharingConfigLog.getDetail();
        List<ProfitSharingConfigLogDTO> list = profitSharingConfigLogMapper.selectPage(offset, pageSize, entId,type,detail);
        Long total = profitSharingConfigLogMapper.selectPageCount(entId,type,detail);
        PageVO<ProfitSharingConfigLogDTO> pageVO = new PageVO<>();
        pageVO.setData(list);
        pageVO.setTotal(total);
        return pageVO;
    }

    @Override
    public ProfitSharingConfigLogDTO selectById(Long id) {
        return profitSharingConfigLogMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insert(ProfitSharingConfigLog profitSharingConfigLog) {
        profitSharingConfigLog.setId(snowflakeId());
        Date date= DateTimeUtil.getUTCDate();
        profitSharingConfigLog.setCreateTime(date);
        profitSharingConfigLog.setUpdateTime(date);
        return 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertBatch(List<ProfitSharingConfigLog> profitSharingConfigLogList) {
        Date date= DateTimeUtil.getUTCDate();
        for (ProfitSharingConfigLog log : profitSharingConfigLogList) {
            log.setId(snowflakeId());
            log.setCreateTime(date);
            log.setUpdateTime(date);
        }
        profitSharingConfigLogMapper.insertBatch(profitSharingConfigLogList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatchIds(List<Long> ids) {
        profitSharingConfigLogMapper.deleteByBatch(ids);
    }
}
