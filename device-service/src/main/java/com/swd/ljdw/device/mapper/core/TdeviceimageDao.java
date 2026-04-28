package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.pojo.Tdeviceimage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * (Tdeviceimage)表数据库访问层
 *
 * @author makejava
 * @since 2023-12-21 11:50:27
 */
@Mapper
public interface TdeviceimageDao {

    /**
     * 通过ID查询单条数据
     *
     * @param id 主键
     * @return 实例对象
     */
    Tdeviceimage queryById(Long id);

    /**
     * 通过ID查询单条数据
     *
     * @param deviceId 主键
     * @param type 类型
     * @return 实例对象
     */
    Tdeviceimage queryByDeviceId(@Param("deviceId") Long deviceId,@Param("type") Integer type);

    /**
     * 新增数据
     *
     * @param tdeviceimage 实例对象
     * @return 影响行数
     */
    int insert(Tdeviceimage tdeviceimage);

    /**
     * 修改数据
     *
     * @param tdeviceimage 实例对象
     * @return 影响行数
     */
    int update(Tdeviceimage tdeviceimage);

    /**
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 通过设备ID列表查询图片列表
     *
     * @param deviceIdList 设备ID列表
     * @param type 图片类型
     * @return 图片列表
     */
    List<Tdeviceimage> queryByDeviceIdList (@Param ("deviceIdList") List<Long> deviceIdList, @Param ("type") Integer type);
}

