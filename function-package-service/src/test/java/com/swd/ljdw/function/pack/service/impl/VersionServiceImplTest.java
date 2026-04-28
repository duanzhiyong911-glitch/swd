package com.swd.ljdw.function.pack.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.SaasOrderConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.FunctionPackageServiceApplication;
import com.swd.ljdw.function.pack.constant.IsShipConstant;
import com.swd.ljdw.function.pack.constant.YseOrNoConstant;
import com.swd.ljdw.function.pack.controller.order.SaasOrderController;
import com.swd.ljdw.function.pack.entity.dto.version.VersionQueryDTO;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.entity.pojo.function.Function;
import com.swd.ljdw.function.pack.entity.vo.version.VersionOverviewVO;
import com.swd.ljdw.function.pack.entity.vo.version.VersionVO;
import com.swd.ljdw.function.pack.mapper.core.FunctionMapper;
import com.swd.ljdw.function.pack.service.RedisService;
import com.swd.ljdw.function.pack.service.SaasOrderService;
import com.swd.ljdw.function.pack.util.RedissonUtils;
import com.swd.ljdw.function.pack.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import java.util.Date;
import java.util.Objects;

@Slf4j
@SpringBootTest(classes = FunctionPackageServiceApplication.class)
class VersionServiceImplTest {

    @Autowired
    private VersionServiceImpl versionService;
    @Autowired
    private FunctionMapper functionMapper;
    @Autowired
    private SaasOrderService saasOrderService;
    @Autowired
    private RedisService redisService;
    @Autowired
    @Qualifier("coreTransactionManager")
    DataSourceTransactionManager dataSourceTransactionManager;
    @Autowired
    private RedissonUtils redissonUtils;
    @Autowired
    private SaasPaymentServiceImpl saasPaymentService;
    @Autowired
    private SaasOrderController saasOrderController;

}