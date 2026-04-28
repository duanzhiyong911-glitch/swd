package com.swd.ljdw.device.service;

import com.swd.ljdw.device.entity.pojo.Tdeviceimage;

import java.util.List;

/**
 * (Tdeviceimage)表服务接口
 *
 * @author makejava
 * @since 2023-12-21 11:50:53
 */
public interface TdeviceImageService {

    /**
     * 通过ID查询单条数据
     *
     * @param deviceId 主键
     * @param type
     * @return 实例对象
     */
    Tdeviceimage queryByDeviceId(Long deviceId, Integer type);

    /**
     * 新增数据
     *
     * @param tdeviceimage 实例对象
     * @return 实例对象
     */
    Tdeviceimage insert(Tdeviceimage tdeviceimage);

    /**
     * 修改数据
     *
     * @param tdeviceimage 实例对象
     * @return 实例对象
     */
    Tdeviceimage update(Tdeviceimage tdeviceimage);

    /**
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    boolean deleteById(Long id);

    /**
     * 通过id查询
     * @param deviceImageId
     * @return
     */
    Tdeviceimage queryById(Long deviceImageId);

    /**
     * 通过设备批量查询数据
     * @param deviceIdList
     * @param type
     * @return
     */
    List<Tdeviceimage> queryByDeviceIdList (List<Long> deviceIdList, Integer type);
}
