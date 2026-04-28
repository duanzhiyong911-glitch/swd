package com.swd.ljdw.pay.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.pay.entity.dto.TestPayPageMultiTableResDto;
import com.swd.ljdw.pay.entity.po.TestPay;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;
import java.util.Map;


/**
 * 测试支付mapper
 * @author ivanhuang
 */
@Mapper
@Component
public interface TestPayMapper extends BaseMapper<TestPay> {

    IPage<TestPayPageMultiTableResDto> findUserByPage(Page<TestPayPageMultiTableResDto> page, @Param("params") Map<String, Object> params);
}
