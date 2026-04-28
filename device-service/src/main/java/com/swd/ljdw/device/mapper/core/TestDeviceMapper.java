package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.pojo.device.TestDevicePageMultiTableResDto;
import com.swd.ljdw.device.entity.po.TestDevice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;


/**
 * 测试设备mapper
 * @author ivanhuang
 */
@Mapper
public interface TestDeviceMapper extends BaseMapper<TestDevice> {

    IPage<TestDevicePageMultiTableResDto> findUserByPage(Page<TestDevicePageMultiTableResDto> page, @Param("params") Map<String, Object> params);
}
