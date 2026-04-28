package com.swd.ljdw.device.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.device.entity.NoRenewalCarEntity;
import com.swd.ljdw.device.mapper.core.NoRenewalCarDao;
import com.swd.ljdw.device.service.NoRenewalCarService;
import org.springframework.stereotype.Service;

/**
 * @author lrk
 * @date 2025/10/24
 */
@Service
public class NoRenewalCarServiceImpl  extends ServiceImpl<NoRenewalCarDao, NoRenewalCarEntity>
        implements NoRenewalCarService {
}
