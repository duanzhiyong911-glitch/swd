package com.swd.ljdw.pay.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.pay.entity.dto.TestPayPageMultiTableResDto;
import com.swd.ljdw.pay.entity.dto.TestPaySaveReqDto;
import com.swd.ljdw.pay.entity.dto.TestPaySaveResDto;
import com.swd.ljdw.pay.entity.po.TestPay;
import java.util.Map;

/**
 * 测试支付Service
 * @author ivanhuang
 */
public interface TestPayService extends IService<TestPay> {


    TestPaySaveResDto save(TestPaySaveReqDto testPaySaveReqDto);

    IPage<TestPay> pageCurrentTable(Map<String, Object> params);

    IPage<TestPayPageMultiTableResDto> findUserByPage(Map<String, Object> params);

    TestPay selectById(Long id);
}
