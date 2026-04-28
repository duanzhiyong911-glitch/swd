package com.swd.ljdw.device.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.constant.LabelConstant;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.req.LabelLinkedHisDto;
import com.swd.ljdw.device.entity.pojo.label.Label;
import com.swd.ljdw.device.entity.pojo.label.LabelLink;
import com.swd.ljdw.device.entity.pojo.label.LabelLinkedHistory;
import com.swd.ljdw.device.entity.pojo.vo.label.LabelLinkedHisVo;
import com.swd.ljdw.device.mapper.core.LabelLinkedHistoryMapper;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.LabelLinkedHistoryService;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.LogUtil;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
* @author 74023
* @description 针对表【label_linked_history(标签关联历史)】的数据库操作Service实现
* @createDate 2024-07-29 18:35:01
*/
@Service
public class LabelLinkedHistoryServiceImpl extends ServiceImpl<LabelLinkedHistoryMapper, LabelLinkedHistory> implements LabelLinkedHistoryService {

    @Autowired
    private CarService carService;

    @Autowired
    private LabelLinkedHistoryMapper labelLinkedHistoryMapper;
    
    /**
     * 获取关联历史分页
     *
     * @param labelLinkedHisDto 前端参数
     * @param carIds            设备ids
     * @return 分页查询结果
     */
    @Override
    public JsonResult<List<LabelLinkedHisVo>> getPage(LabelLinkedHisDto labelLinkedHisDto, List<Long> carIds) {
        if (CollUtil.isEmpty(carIds)) {
            LogUtil.info("用户可查询的车辆id为空");
            return JsonResponseUtil.succ(new ArrayList<>(), 0);
        }
        // 查询历史记录
        Page<LabelLinkedHistory> pageResult = this.getLabelLinkedHistoryPage(labelLinkedHisDto, carIds);
        List<LabelLinkedHistory> labelLinkedHistoryList = pageResult.getRecords();
        Map<Long, CarDto> imeiMap = carService.getByCarIds(carIds).stream().collect(Collectors.toMap(CarDto::getCarId, car -> car));
        // 构造查询结果
        List<LabelLinkedHisVo> resultData = labelLinkedHistoryList.stream().map(labelLinkedHistory -> {
            LabelLinkedHisVo labelLinkedHisVo = BeanUtil.copyToEntity(labelLinkedHistory, LabelLinkedHisVo.class);
            CarDto car = imeiMap.get(labelLinkedHistory.getCarId());
            labelLinkedHisVo.setCarId(labelLinkedHistory.getCarId());
            labelLinkedHisVo.setImei(car.getImei());
            labelLinkedHisVo.setMachineName(car.getMachineName());
            labelLinkedHisVo.setCreateTime(DateTimeUtil.removeMillisecond(labelLinkedHisVo.getCreateTime()));
            labelLinkedHisVo.setCancelTime(DateTimeUtil.removeMillisecond(labelLinkedHisVo.getCancelTime()));
            return labelLinkedHisVo;
        }).collect(Collectors.toList());
        
        return JsonResponseUtil.succ(resultData, (int) pageResult.getTotal(), labelLinkedHisDto.getPageIndex(), labelLinkedHisDto.getPageSize());
    }

    /**
     * 根据linkIds取消关联
     *
     * @param linkIds
     * @param userId
     * @param userType
     */
    @Override
    public void cancelStatusByLinkIds(List<Long> linkIds, Long userId, Integer userType) {
        if (CollUtil.isEmpty(linkIds)) {
            LogUtil.info("无法取消关联标签历史记录，linkIds为空");
            return;
        }
        labelLinkedHistoryMapper.cancelStatusByLinkIds(linkIds, userId, userType, DateTimeUtil.getUTCNowTime());
    }
    
    private Page<LabelLinkedHistory> getLabelLinkedHistoryPage(LabelLinkedHisDto labelLinkedHisDto, List<Long> carIds) {
        // 拼接查询条件
        Page<LabelLinkedHistory> page = new Page<>(labelLinkedHisDto.getPageIndex(), labelLinkedHisDto.getPageSize());
        LambdaQueryWrapper<LabelLinkedHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.between(StringUtils.isNotBlank(labelLinkedHisDto.getStartTime()) && StringUtils.isNotBlank(labelLinkedHisDto.getEndTime()),
                LabelLinkedHistory::getCreateTime, labelLinkedHisDto.getStartTime(), labelLinkedHisDto.getEndTime());
        wrapper.in(CollectionUtils.isNotEmpty(carIds), LabelLinkedHistory::getCarId, carIds);
        wrapper.eq(labelLinkedHisDto.getLabelId() != null, LabelLinkedHistory::getLabelId, labelLinkedHisDto.getLabelId());
        wrapper.eq(labelLinkedHisDto.getStatus() != null, LabelLinkedHistory::getStatus, labelLinkedHisDto.getStatus());
        wrapper.orderByDesc(LabelLinkedHistory::getCreateTime);
        // 查询结果
        return this.page(page, wrapper);
    }

    /**
     * 插入关联历史
     *
     * @param labelLinks
     * @param labels
     * @param userId
     * @param userType
     */
    @Override
    public void saveHis(List<LabelLink> labelLinks, List<Label> labels, Long userId, Integer userType) {
        Map<Long, Label> tagNameMap = labels.stream().collect(Collectors.toMap(Label::getLabelId, label -> label));
        List<LabelLinkedHistory> labelLinkedHistories = labelLinks.stream().map(labelLink ->
                LabelLinkedHistory.builder()
                        .carId(labelLink.getCarId())
                        .labelId(labelLink.getLabelId())
                        .linkId(labelLink.getId())
                        .tagId(tagNameMap.get(labelLink.getLabelId()).getTagId())
                        .tagName(tagNameMap.get(labelLink.getLabelId()).getTagName())
                        .status(LabelConstant.LINK_STATUS_LINKING)
                        .createTime(DateTimeUtil.getUTCNowTime())
                        .fkId(userId)
                        .fkIdType(userType)
                        .build()
        ).collect(Collectors.toList());
        labelLinkedHistoryMapper.saveBatch(labelLinkedHistories);
    }
}




