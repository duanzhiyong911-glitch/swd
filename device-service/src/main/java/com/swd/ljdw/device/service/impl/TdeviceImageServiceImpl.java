package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.device.entity.pojo.Tdeviceimage;
import com.swd.ljdw.device.mapper.core.TdeviceimageDao;
import com.swd.ljdw.device.service.TdeviceImageService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * (Tdeviceimage)表服务实现类
 *
 * @author makejava
 * @since 2023-12-21 11:50:53
 */
@Service("tdeviceimageService")
public class TdeviceImageServiceImpl implements TdeviceImageService {
    @Resource
    private TdeviceimageDao tdeviceimageDao;

    /**
     * 通过ID查询单条数据
     *
     * @param deviceId 主键
     * @param type
     * @return 实例对象
     */
    @Override
    public Tdeviceimage queryByDeviceId(Long deviceId, Integer type) {
        return this.tdeviceimageDao.queryByDeviceId(deviceId, type);
    }

    @Override
    public List<Tdeviceimage> queryByDeviceIdList (List<Long> deviceIdList, Integer type) {

        return tdeviceimageDao.queryByDeviceIdList(deviceIdList, type);
    }


    /**
     * 新增数据
     *
     * @param tdeviceimage 实例对象
     * @return 实例对象
     */
    @Override
    public Tdeviceimage insert(Tdeviceimage tdeviceimage) {
        tdeviceimage.setDeleted(0);
        this.tdeviceimageDao.insert(tdeviceimage);
        return tdeviceimage;
    }

    /**
     * 修改数据
     *
     * @param tdeviceimage 实例对象
     * @return 实例对象
     */
    @Override
    public Tdeviceimage update(Tdeviceimage tdeviceimage) {
        this.tdeviceimageDao.update(tdeviceimage);
        return this.queryByDeviceId(tdeviceimage.getId(), tdeviceimage.getImageType());
    }

    /**
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    @Override
    public boolean deleteById(Long id) {
        return this.tdeviceimageDao.deleteById(id) > 0;
    }

    @Override
    public Tdeviceimage queryById(Long deviceImageId) {
        return tdeviceimageDao.queryById(deviceImageId);
    }


}
