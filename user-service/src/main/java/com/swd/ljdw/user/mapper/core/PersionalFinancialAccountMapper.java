package com.swd.ljdw.user.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.user.entity.pojo.profit.PersionalFinancialAccount;
import org.apache.ibatis.annotations.Mapper;

/**
 * 个人金融账号表（银行卡、支付宝） Mapper 接口
 *
 * @author : icxx
 * @since 2023-07-20
 * @version 1.0
 */
@Mapper
public interface PersionalFinancialAccountMapper extends BaseMapper<PersionalFinancialAccount> {
}
