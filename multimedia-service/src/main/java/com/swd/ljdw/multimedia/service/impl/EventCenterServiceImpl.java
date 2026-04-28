package com.swd.ljdw.multimedia.service.impl;

import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.alarm.GetEventListDto;
import com.swd.ljdw.api.pojo.alarm.GetEventListPageDto;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.AttachmentConstant;
import com.swd.ljdw.commons.constant.ObjectTypeEnum;
import com.swd.ljdw.commons.constant.SaasFunctionIdConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.PageUtils;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.multimedia.entity.dto.*;
import com.swd.ljdw.multimedia.entity.dto.req.EventCenterReqDto;
import com.swd.ljdw.multimedia.entity.dto.res.EventCenterResDto;
import com.swd.ljdw.multimedia.entity.po.AttachmentPo;
import com.swd.ljdw.multimedia.service.AttachmentBatchService;
import com.swd.ljdw.multimedia.service.EventCenterService;
import com.swd.ljdw.multimedia.service.VersionService;
import com.swd.ljdw.multimedia.service.feign.CarService;
import com.swd.ljdw.multimedia.service.feign.MachineAlarmService;
import com.swd.ljdw.multimedia.util.MapUtils;
import com.swd.ljdw.multimedia.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author LJY
 */
@Slf4j
@Service
public class EventCenterServiceImpl implements EventCenterService {

    @Autowired
    private CarService carService;
    @Autowired
    private MachineAlarmService machineAlarmService;
    @Autowired
    private AttachmentBatchService attachmentBatchService;
    @Autowired
    private VersionService versionService;

    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;
    @Autowired
    private RemoteCarFunctionService remoteCarFunctionService;

    @Override
    public int getEventListTotal(EventCenterReqDto reqDto, TokenUser user) {
        //记录总数
        String carIds = this.getCarIds(reqDto, user);
        GetEventListPageDto getEventListPageDto = new GetEventListPageDto();
        BeanUtils.copyProperties(reqDto, getEventListPageDto);
        getEventListPageDto.setCarIds(carIds);
        getEventListPageDto.setUtcZero(DateTimeUtil.getUTCNowTime());
        reqDto.setCarIds(carIds);

        return machineAlarmService.getEventListTotal(getEventListPageDto);
    }

    @Override
    public List<MachineAlarmDto> getEventListPage(EventCenterReqDto reqDto, TokenUser user) {
        //记录总数
        reqDto.setOffset((reqDto.getPageIndex() - 1) * reqDto.getPageSize());
        GetEventListPageDto getEventListPageDto = new GetEventListPageDto();
        BeanUtils.copyProperties(reqDto, getEventListPageDto);
        Integer offset = PageUtils.toOffset(reqDto.getPageIndex(), reqDto.getPageSize());
        getEventListPageDto.setOffset(offset);
        getEventListPageDto.setUtcZero(DateTimeUtil.getUTCNowTime());
        MachineAlarmPageDto eventListByPage = machineAlarmService.getEventListByPage(getEventListPageDto);
        if (eventListByPage != null) {
            if (!CollectionUtils.isEmpty(eventListByPage.getMachineAlarmDtos())) {
                //处理设备名称
                this.setMachineName(eventListByPage.getMachineAlarmDtos());
                //查询附件
                this.setAttachment(eventListByPage.getMachineAlarmDtos());
            } else {
                return Collections.emptyList();
            }
            return eventListByPage.getMachineAlarmDtos();
        }
        return Collections.emptyList();
    }

    //todo 优化
    private void setAttachment(List<MachineAlarmDto> machineAlarmDtos) {
        List<AttachmentPo> attachmentPoAllList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(machineAlarmDtos)) {
            List<String> attachmentBatchId = machineAlarmDtos.stream().map(MachineAlarmDto::getAttachmentBatchId).collect(Collectors.toList());
            attachmentPoAllList.addAll(attachmentBatchService.listByAttachBatchIds(attachmentBatchId));
        }
        Map<String, List<AttachmentPo>> attachmentbatchMap = attachmentPoAllList.stream()
                .collect(Collectors.groupingBy(AttachmentPo::getAttachmentBatchId));
        for (MachineAlarmDto machineAlarmDto : machineAlarmDtos) {
//            List<AttachmentPo> attachmentPoList = attachmentBatchService.getByAttachBatchId(machineAlarmDto.getAttachmentBatchId());
            List<AttachmentPo> attachmentPoList = attachmentbatchMap.get(machineAlarmDto.getAttachmentBatchId());
            AttachmentBatchDto attachmentBatch = machineAlarmDto.getAttachmentBatch();
            if (attachmentBatch == null) {
                machineAlarmDto.setAttachmentBatch(new AttachmentBatchDto());
                attachmentBatch = machineAlarmDto.getAttachmentBatch();
            }
            attachmentBatch.setAttachmentList(attachmentPoList);
        }
    }

    @Override
    public List<MachineAlarmDto> getEventList(EventCenterReqDto eventCenterVO, TokenUser user) {
        //获取设备Id
        this.getCarIds(eventCenterVO, user);

        GetEventListDto getEventListDto = new GetEventListDto();
        BeanUtils.copyProperties(eventCenterVO, getEventListDto);
        getEventListDto.setUtcZero(DateTimeUtil.getUTCNowTime());
        List<MachineAlarmDto> eventList = machineAlarmService.getEventList(getEventListDto);
        //处理设备名称
        if (!CollectionUtils.isEmpty(eventList)) {
            // TODO 优化
            this.setMachineName(eventList);
            this.setAttachment(eventList);
        }
        return eventList;
    }

    @Override
    public JsonResult<EventCenterResDto> doEventList(EventCenterReqDto reqDto, TokenUser user) {
        EventCenterResDto resDto = new EventCenterResDto();
        reqDto.setTargetObjectId(reqDto.getTargetUserId());
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        if (reqDto.getTargetObjectId() == null) {
            reqDto.setObjectType(objectDto.getObjectType());
            reqDto.setTargetObjectId(objectDto.getObjectId());
        }
        reqDto.setObjectType(reqDto.getObjectType() == null ? objectDto.getObjectType() : reqDto.getObjectType());
        if (reqDto.getUserType() == null) {
            reqDto.setUserType(user.getUserType());
        }
        //查询总数
        int total = this.getEventListTotal(reqDto, user);
        if (total <= 0) {
            return JsonResponseUtil.succ(resDto, total, reqDto.getPageIndex(), reqDto.getPageSize());
        }
        //过滤bin文件
        List<MachineAlarmDto> list = this.getEventListPage(reqDto, user);
        for (MachineAlarmDto machineAlarmVo : list) {
            AttachmentBatchDto attachmentBatch = machineAlarmVo.getAttachmentBatch();
            if (ObjectUtils.isEmpty(attachmentBatch) || CollectionUtils.isEmpty(attachmentBatch.getAttachmentList())) {
                continue;
            }
            for (int i = 0; i < attachmentBatch.getAttachmentList().size(); i++) {
                AttachmentPo attachment = attachmentBatch.getAttachmentList().get(i);
                if (StringUtil.isNotEmpty(attachment.getUrl()) && attachment.getUrl().toLowerCase().endsWith(AttachmentConstant.FORMAT_BIN)) {
                    attachmentBatch.getAttachmentList().remove(i);
                    i--;
                }
            }
        }
        resDto.setMachineAlarmList(list);
        return JsonResponseUtil.succ(resDto, total, reqDto.getPageIndex(), reqDto.getPageSize());
    }

    @Override
    public void doExportExcel(HttpServletResponse response, EventCenterReqDto reqVo, TokenUser user) throws IOException {
        Assert.isNotBank(reqVo.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.isNotBank(reqVo.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        reqVo.setTargetObjectId(reqVo.getTargetUserId());
        if (reqVo.getObjectType() == null) {
            ObjectDto objectDto = UserUtils.getObjectDto(user);
            reqVo.setObjectType(objectDto.getObjectType());
        }
        if (reqVo.getUserType() == null) {
            reqVo.setUserType(user.getUserType());
        }
        List<MachineAlarmDto> list = this.getEventList(reqVo, user);
        //过滤bin文件
        for (MachineAlarmDto machineAlarmVo : list) {
            AttachmentBatchDto attachmentBatch = machineAlarmVo.getAttachmentBatch();
            if (ObjectUtils.isEmpty(attachmentBatch) || CollectionUtils.isEmpty(attachmentBatch.getAttachmentList())) {
                continue;
            }
            for (int i = 0; i < attachmentBatch.getAttachmentList().size(); i++) {
                AttachmentPo attachment = attachmentBatch.getAttachmentList().get(i);
                if (StringUtil.isNotEmpty(attachment.getUrl()) && attachment.getUrl().toLowerCase().endsWith(AttachmentConstant.FORMAT_BIN)) {
                    attachmentBatch.getAttachmentList().remove(i);
                    i--;
                }
            }
        }
        //封装
        ArrayList<EventCenterExcelDto> eventCenterExcelDtoArrayList = new ArrayList<>();
        List<PointDto> pointDtoArrayList = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            MachineAlarmDto machineAlarmVo = list.get(i);
            AttachmentBatchDto attachmentBatch = machineAlarmVo.getAttachmentBatch();
            EventCenterExcelDto eventCenterExcelDto = new EventCenterExcelDto();
            eventCenterExcelDto.setSerialNum(i + 1);
            eventCenterExcelDto.setEventName(machineAlarmVo.getAlarmType());
            eventCenterExcelDto.setSpeed(machineAlarmVo.getSpeed());
            eventCenterExcelDto.setMachineName(machineAlarmVo.getMachineName());
            StringBuilder pictureUrl = new StringBuilder();
            StringBuilder videoUrl = new StringBuilder();
            if (!ObjectUtils.isEmpty(attachmentBatch) && CollectionUtils.isNotEmpty(attachmentBatch.getAttachmentList())) {
                for (AttachmentPo attachment : attachmentBatch.getAttachmentList()) {
                    if (StringUtils.isNotBlank(attachment.getUrl()) &&
                            (attachment.getUrl().toLowerCase().endsWith(AttachmentConstant.FORMAT_JPG)
                                    || attachment.getUrl().toLowerCase().endsWith(AttachmentConstant.FORMAT_JPEG))) {
                        pictureUrl.append(attachment.getUrl()).append(";");
                    }
                    if (StringUtils.isNotBlank(attachment.getUrl()) &&
                            attachment.getUrl().toLowerCase().endsWith(AttachmentConstant.FORMAT_MP4)) {

                        videoUrl.append(attachment.getUrl()).append(";");
                    }
                }
            }
            //删除末尾分号
            if (pictureUrl.length() > 1) {
                pictureUrl.deleteCharAt(pictureUrl.length() - 1);
            }
            if (videoUrl.length() > 1) {
                videoUrl.deleteCharAt(videoUrl.length() - 1);
            }
            eventCenterExcelDto.setPictureUrl(String.valueOf(pictureUrl));
            eventCenterExcelDto.setVideoUrl(String.valueOf(videoUrl));
            eventCenterExcelDto.setDateTime(DateTimeUtil.converUtC0ToLoaclTime(DateTimeUtil.DateTimeToString(machineAlarmVo.getAlarmTime()), user.getTimeZone()));
            //换种方式处理地址解析返回
            String url = MapUtils.GetURL(user.getLang(), machineAlarmVo.getLon(), machineAlarmVo.getLat());
            eventCenterExcelDto.setLocation(url);
            eventCenterExcelDtoArrayList.add(eventCenterExcelDto);
            pointDtoArrayList.add(new PointDto(machineAlarmVo.getLon(), machineAlarmVo.getLat()));
        }
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DateTimeUtil.YMD_FORMAT);
        String format = simpleDateFormat.format(new Date());
        try {
            String fileName = URLEncoder.encode(format + "事件中心", "UTF-8").replaceAll("\\+", "%20");
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            // 这里需要设置不关闭流
            EasyExcelFactory.write(response.getOutputStream(), EventCenterExcelDto.class).autoCloseStream(Boolean.FALSE).sheet("事件中心")
                    .doWrite(eventCenterExcelDtoArrayList);
        } catch (Exception e) {
            log.error("exportExcel error,reqVo:{}", JSON.toJSONString(reqVo), e);
            // 重置response
            response.reset();
            response.setContentType("application/json");
            response.setCharacterEncoding("utf-8");
            Map<String, String> map = new HashMap<>();
            map.put("ret", "-1");
            map.put("code", "1000");
            map.put("message", "下载文件失败" + e.getMessage());
            response.getWriter().println(JSON.toJSONString(map));
        }
    }

    private void setMachineName(List<MachineAlarmDto> eventList) {
        List<Long> carIdList = new ArrayList<>();
        for (MachineAlarmDto machineAlarmVo : eventList) {
            carIdList.add(machineAlarmVo.getCarId());
        }
        List<RemoteCarResDto> cars = carService.queryByCarIdBatch(carIdList);
        Map<Long, String> machineNameMap = new HashMap<>(cars.size());
        for (RemoteCarResDto car : cars) {
            machineNameMap.put(car.getCarId(), car.getMachineName());
        }
        for (MachineAlarmDto machineAlarmVo : eventList) {
            machineAlarmVo.setMachineName(machineNameMap.get(machineAlarmVo.getCarId()));
        }
    }

    private String getCarIds(EventCenterReqDto reqDto, TokenUser user) {
        List<Long> allCarIds = new ArrayList<>();
        if (user.getUserType().equals(UserConstant.USER_TYPE_CAR)) {
            allCarIds.add(user.getUserId());
        }

        //是否是具体的设备
        if (StringUtil.isNotEmpty(reqDto.getCarId())) {
            allCarIds.addAll(StringUtil.getList(reqDto.getCarId(), ",", Long.class));
        }

        // 版本检查
        if (!remoteCarFunctionService.checkEntVersionCar(SaasFunctionIdConstant.SAAS_FUNCTION_EVENT_CENTER,
                reqDto.getTargetObjectId(),
                reqDto.getSubFlag() != null && reqDto.getSubFlag() ? 1 : 0, null).getData()) {
            throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT, Boolean.TRUE);
        }

        // 补充版本标记
        List<Long> versionIds = versionService.getVersionIdListByFunctionId(SaasFunctionIdConstant.SAAS_FUNCTION_EVENT_CENTER);
        if (CollectionUtils.isEmpty(versionIds)) {
            throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT, Boolean.TRUE);
        }
        reqDto.setVersionIds(versionIds);
        if (reqDto.getObjectType().equals(ObjectTypeEnum.ORGANIZATION.getType())) {
            // 组织用户，需要查询parentLink
            RemoteEnterprise enterprise = remoteEnterpriseService.getEnterpriseByEntId(reqDto.getTargetObjectId()).getData();
            Assert.notNull(enterprise, DetailedErrorType.DATA_NOT_EXISTS);
            reqDto.setEntId(enterprise.getEntId());
            reqDto.setParentLink(enterprise.getParentLink());
        }

        String collectToString = StringUtil.getCollectToString(allCarIds);
        reqDto.setCarIds(collectToString);
        return collectToString;
    }

}