package com.swd.ljdw.multimedia.service.impl;

import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseBriefInfoDto;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.SaasFunctionIdConstant;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.PageUtils;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.multimedia.entity.dto.CaptureCenterRespVo;
import com.swd.ljdw.multimedia.entity.dto.PageDto;
import com.swd.ljdw.multimedia.entity.dto.Point;
import com.swd.ljdw.multimedia.entity.dto.req.CaptureCenterReqVo;
import com.swd.ljdw.multimedia.mapper.core.CaptureCenterMapper;
import com.swd.ljdw.multimedia.service.CalibrateService;
import com.swd.ljdw.multimedia.service.CaptureCenterService;
import com.swd.ljdw.multimedia.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CaptureCenterServiceImpl implements CaptureCenterService {

    @Autowired
    private CaptureCenterMapper captureCenterDao;

    @Autowired
    private RemoteCarFunctionService carFunctionService;

    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;

    @Autowired
    private CalibrateService calibrateService;


    @Override
    public List<CaptureCenterRespVo> getCaptureList(PageDto pageDto, CaptureCenterReqVo reqVo) {
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        List<Long> carIds = new ArrayList<>();
        reqVo.setCarId(UserUtils.singleDevice(tokenUser)?tokenUser.getUserId():reqVo.getCarId());
        Integer subFlage = reqVo.getSubFlag() == null?0:reqVo.getSubFlag()?1:0;
        if (reqVo.getCarId() != null) {
            if (!carFunctionService.checkCarVersion(reqVo.getCarId(), SaasFunctionIdConstant.SAAS_FUNCTION_CAPTURE_STATISTICS)) {
                InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                        tokenUser.getEntId(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
                ).getData();
                throw new BaseException("10070", "40005", "版本管控", informationCard);
            }
            //查看具体的设备的抓拍信息
            carIds.add(reqVo.getCarId());
        } else {
            //查看用户的设备抓拍信息（版本校验）
            if (!carFunctionService.checkEntVersionCar(SaasFunctionIdConstant.SAAS_FUNCTION_CAPTURE_STATISTICS, reqVo.getEntId(), subFlage, null).getData()){
                // 版本校验
                throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT, Boolean.TRUE);
            }
//            List<Long> cars = carFunctionService.listCarByVersionByActive(SaasFunctionIdConstant.SAAS_FUNCTION_CAPTURE_STATISTICS,
//                            reqVo.getEntId(),
//                            subFlage,
//                            0L, true, null).getData()
//                    .stream().map(CarDto::getCarId).collect(Collectors.toList());
//            carIds.addAll(cars);
        }
        if (reqVo.getCarId() != null && CollectionUtils.isEmpty(carIds)) {
            // 版本校验
            throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT, Boolean.TRUE);
        }
        Long entId = reqVo.getEntId();
        String parentLink = null;
        if (subFlage.equals(1)){
            RemoteEnterpriseBriefInfoDto enterpriseBriefInfoDto = remoteEnterpriseService.getEnterpriseById(entId).getData();
            parentLink = enterpriseBriefInfoDto.getParentLink();
        }
        //carIds转String
        String collectToString = StringUtil.getCollectToString(carIds);
        //查询抓拍信息
        Integer offset = PageUtils.toOffset(reqVo.getPageIndex(), reqVo.getPageSize());
        List<CaptureCenterRespVo> captureList = captureCenterDao.getCaptureList(offset, reqVo.getPageSize(), collectToString, reqVo.getStartTime(), reqVo.getEndTime(), entId, parentLink, subFlage);
        if (CollectionUtils.isEmpty(captureList)){
            return Collections.EMPTY_LIST;
        }
        Integer mapType = reqVo.getMapType()==null?MapConstant.MAP_BAIDU:reqVo.getMapType();
        //经度
        StringBuilder lons = new StringBuilder();
        //纬度
        StringBuilder lats = new StringBuilder();
        for (CaptureCenterRespVo captureCenterRespVo : captureList) {
            lons.append(captureCenterRespVo.getLon()).append(",");
            lats.append(captureCenterRespVo.getLat()).append(",");
        }
        //处理校准
        List<Point> points = setPoint(lons.toString(), lats.toString(), mapType);
        for (int i = 0; i < captureList.size(); i++) {
            CaptureCenterRespVo captureCenterRespVo = captureList.get(i);
            Point point = points.get(i);
            captureCenterRespVo.setLonc(point.getX());
            captureCenterRespVo.setLatc(point.getY());
        }
        int total = captureCenterDao.getCaptureListTotal(collectToString, reqVo.getStartTime(), reqVo.getEndTime(), entId, parentLink, subFlage);
        pageDto.setTotal(total);
        return captureList;
    }

    private List<Point> setPoint(String lons, String lats, Integer mapType) {
        List<Double> lonsTmp = StringUtil.getDoubleList(lons);
        List<Double> latsTmp = StringUtil.getDoubleList(lats);

        List<Point> clibratePoints = new ArrayList<>();
        for (int i = 0, length = lonsTmp.size(); i < length; i++) {
            Point p = new Point(lonsTmp.get(i), latsTmp.get(i));
            clibratePoints.add(calibrateService.calibrate(p, MapConstant.MAP_ORI, mapType));
        }
        return clibratePoints;
    }

    @Override
    public Integer deleteAttachment(List<String> attachmentId) {
        return captureCenterDao.deleteCapturePicture(attachmentId);
    }
}
