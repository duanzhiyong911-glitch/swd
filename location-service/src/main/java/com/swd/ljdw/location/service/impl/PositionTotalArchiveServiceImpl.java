package com.swd.ljdw.location.service.impl;

import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.location.entity.dto.position.PositionTotalArchiveDateDTO;
import com.swd.ljdw.location.entity.po.PositionTotalArchive;
import com.swd.ljdw.location.mapper.loc.PositionTotalArchiveDao;
import com.swd.ljdw.location.service.PositionTotalArchiveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;


/**
 *
 *
 * @author saiuna
 * @date 2021-04-12 15:37:51
 */
@Service("positionTotalArchiveService")
public class PositionTotalArchiveServiceImpl implements PositionTotalArchiveService {

    @Autowired
    private PositionTotalArchiveDao positionTotalArchiveDao;

    /**
     * 获取列表
     *
     * @author saiuna
     * @date 2021-04-12 15:37:51
     */
    @Override
    public List<PositionTotalArchive> getList(Map<String, Object> params){
        return  positionTotalArchiveDao.getList(params);
    }

    @Override
    public Integer getListCount(Map<String, Object> params){
        return  positionTotalArchiveDao.getListCount(params);
    }

    @Override
    public void update(PositionTotalArchive positionTotalArchive){
        positionTotalArchive.setUpdateTime(DateTimeUtil.getUTCNowTime());
        positionTotalArchiveDao.update(positionTotalArchive);
    }

    @Override
    public PositionTotalArchive selectById(Long carId){
        return positionTotalArchiveDao.selectById(carId);
    }

    @Override
    public List<PositionTotalArchive> selectByIds(List<Long> carIds){
        return positionTotalArchiveDao.selectByIds(carIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insert(PositionTotalArchive positionTotalArchive){
         positionTotalArchiveDao.insert(positionTotalArchive);
    }

    @Override
    public void removeByIds(List<Long> carIds){
         positionTotalArchiveDao.removeByIds(carIds);
    }

    @Override
    public void deleteByImei(String imei) {
        positionTotalArchiveDao.deleteByImei(imei);
    }

    @Override
    public PositionTotalArchive selectByImei(String imei){
        return positionTotalArchiveDao.selectByImei(imei);
    }

    @Override
    public void delByImeiList(List<String> imeiList) {
        positionTotalArchiveDao.delByImeiList(imeiList);
    }

    @Override
    public void delByImeiStr(String imeiStr) {
        positionTotalArchiveDao.delByImeiStr(imeiStr);
    }

    @Override
    public List<PositionTotalArchiveDateDTO> getByImeis(String month, List<String> imeis) {
       return positionTotalArchiveDao.getMonthlyArchiveSummary(month, imeis);
    }

}