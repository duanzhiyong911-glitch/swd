package com.swd.ljdw.device.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.user.RemoteUserService;
import com.swd.ljdw.api.pojo.device.RemoteCarIdReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.commons.constant.DataSizeConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.VideoDataUtils;
import com.swd.ljdw.device.entity.VideoDataDetail;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.res.BandwidthBatchDetailDto;
import com.swd.ljdw.device.entity.dto.res.BandwidthBatchDetailVO;
import com.swd.ljdw.device.entity.dto.res.BandwidthRecharge;
import com.swd.ljdw.device.entity.dto.res.BandwidthRechargeDto;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.mapper.sharding.VideoDataDetailDao;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.VideoDataDetailService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * @author lrk
 * @date 2025/4/28
 */
@Service
public class VideoDataDetailServiceImpl extends ServiceImpl<VideoDataDetailDao, VideoDataDetail>
        implements VideoDataDetailService {

    @Autowired
    private CarService carService;

    @Autowired
    private EnterpriseService enterpriseService;

    @Autowired
    private VideoDataDetailDao videoDataDetailDao;

    @Override
    public Page<BandwidthBatchDetailVO> getBandwidthBatchDetailList(BandwidthBatchDetailDto req, List<Long> carIds) {
        // 设置分页参数
        req.setOffset((req.getPageIndex() - 1) * req.getPageSize());
        Page<BandwidthBatchDetailVO> retPage = new Page<>(req.getPageIndex(), req.getPageSize());
        Integer total = videoDataDetailDao.getBandwidthBatchDetailCount(req, carIds);
        retPage.setTotal(total);
        if (total <= 0) {
            return retPage;
        }

        List<CarDto> cars = carService.getBasebyCarIds(carIds);
        if (CollectionUtils.isEmpty(cars)) {
            return retPage;
        }
        Map<String, CarDto> carMap = cars.stream().collect(Collectors.toMap(CarDto::getImei, car -> car));
        List<Long> entIds = cars.stream().map(CarDto::getEntId).distinct().collect(Collectors.toList());

        Map<Long, String> entId2NameMap = enterpriseService.getEnterpriseByEntIdList(entIds)
                .stream().collect(Collectors.toMap(RemoteEnterpriseDto::getEntId, RemoteEnterpriseDto::getEntName));

        // 查询批次详情数据
        List<BandwidthBatchDetailVO> bandwidthBatchDetailList = videoDataDetailDao.getBandwidthBatchDetailList(req, carIds);
        for (BandwidthBatchDetailVO bandwidthBatchDetailVO : bandwidthBatchDetailList) {
            CarDto car = carMap.get(bandwidthBatchDetailVO.getImei());
            if (car != null) {
                bandwidthBatchDetailVO.setMachineName(car.getMachineName());
                bandwidthBatchDetailVO.setEnterpriseName(entId2NameMap.get(car.getEntId()));
            }
            bandwidthBatchDetailVO.setDataSize(VideoDataUtils.formatDataSize(bandwidthBatchDetailVO.getProDataSize()));
        }
        retPage.setRecords(bandwidthBatchDetailList);
        return retPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insert(BandwidthRechargeDto req, TokenUser user, Long batchId) {
        if (CollectionUtils.isEmpty(req.getBandwidthRecharge())) {
            return;
        }

        List<VideoDataDetail> detailList = new ArrayList<>();
        String utcNowTime = DateTimeUtil.getUTCNowTime();

        for (BandwidthRecharge recharge : req.getBandwidthRecharge()) {
            VideoDataDetail detail = new VideoDataDetail();
            detail.setDetailId(VideoDataUtils.generateDetailId(recharge.getCarId(),
                    req.getRechargeType(),
                    100,
                    System.currentTimeMillis()));
            detail.setCarId(recharge.getCarId());
            detail.setImei(recharge.getImei());
            detail.setDetailType(req.getRechargeType());
            detail.setBatchId(batchId);
            detail.setStandardDataSize(0L);
            detail.setProDataSize((long) Math.ceil(recharge.getDataSize() * DataSizeConstant.ONE_GB));
            detail.setOperator(user.getNickName());
            detail.setDetailTime(utcNowTime);
            detail.setCreateTime(utcNowTime);

            detailList.add(detail);
        }

        // 批量保存明细记录
        saveBatch(detailList);
    }

}
