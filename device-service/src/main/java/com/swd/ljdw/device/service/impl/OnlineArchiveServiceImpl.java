package com.swd.ljdw.device.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.google.common.collect.Maps;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.ObjectTypeEnum;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import com.swd.ljdw.device.entity.dto.mid.OnlineArchiveDto;
import com.swd.ljdw.device.entity.po.OnlineArchive;
import com.swd.ljdw.device.entity.po.OnlineArchiveNoSub;
import com.swd.ljdw.device.entity.pojo.vo.OnlineListVo;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.mapper.core.OnlineArchiveDao;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.OnlineArchiveService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.*;


/**
 *
 *
 * @author saiuna
 * @date 2021-01-20 18:41:26
 */
@Slf4j
@Service("onlineArchiveService")
public class OnlineArchiveServiceImpl implements OnlineArchiveService {

    @Autowired
    private OnlineArchiveDao onlineArchiveDao;
    @Autowired
    private UserService userService;
    @Autowired
    private CarService carService;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private ThreadPoolTaskExecutor monitorThreadPool;

    /**
     * 获取  列表
     *
     * @author saiuna
     * @date 2021-01-20 18:41:26
     */
    @Override
    public List<OnlineArchive> getList(Map<String, Object> params){
        return  onlineArchiveDao.getList(params);
    }

    @Override
    public OnlineListVo onLineListObject(String startTime, String endTime, Boolean includeSubFlag) {
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        Long entId = tokenUser.getEntId();
        EnterpriseDto enterpriseDto = enterpriseService.getBaseEntById(entId);
        if (Objects.isNull(enterpriseDto)){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        String parentLink = enterpriseDto.getParentLink();

        CompletableFuture<List<OnlineArchiveDto>> onLineListResultFuture = CompletableFuture.supplyAsync(
                () -> getOnlineArchiveDtosV2(parentLink, startTime, endTime, entId, includeSubFlag), monitorThreadPool);

        CompletableFuture<Integer> getActiveCarCountFuture = CompletableFuture.supplyAsync(
                () -> carService.getActiveCarCount(startTime, endTime, parentLink, entId, includeSubFlag), monitorThreadPool);

        CompletableFuture<Void> allSteps = CompletableFuture.allOf(onLineListResultFuture, getActiveCarCountFuture);
        OnlineListVo onlineListVo = new OnlineListVo();
        try {
            // 等待所有步骤完成
            allSteps.get(30000, TimeUnit.MILLISECONDS);
            List<OnlineArchiveDto> onLineListResult = onLineListResultFuture.get();
            Integer activeCarCount = getActiveCarCountFuture.get();
            onlineListVo.setOnlineArchiveList(onLineListResult);
            onlineListVo.setActiveCount(activeCarCount);
            return onlineListVo;
        } catch (Exception e) {
            log.error("onLineListObject error", e);
        }
        return onlineListVo;
    }

    private  List<OnlineArchiveDto> getOnlineArchiveDtos(String parentLink,  String startTime, String endTime, Long entId, Boolean includeSubFlag) {
        List<OnlineArchive> onlineArchives = onlineArchiveDao.onLineListObject(startTime, endTime, parentLink, entId, includeSubFlag);
        List<OnlineArchiveDto> onLineList = Lists.newArrayList();
        for (OnlineArchive onlineArchive : onlineArchives) {
            OnlineArchiveDto onlineArchiveDto = new OnlineArchiveDto();
            onlineArchiveDto.setEntId(onlineArchive.getObjectId());
            onlineArchiveDto.setOnlineCount(onlineArchive.getOnlineCount());
            onlineArchiveDto.setCreateTime(onlineArchive.getCreateTime());
            onLineList.add(onlineArchiveDto);
        }
        //合并相同时间的在线数量
        long betweenDay = DateUtil.between(DateUtil.parseDate(startTime), DateUtil.parse(endTime), DateUnit.DAY);
        return getOnlineArchiveDtos((int) betweenDay, onLineList, startTime, endTime);
    }

    private  List<OnlineArchiveDto> getOnlineArchiveDtosV2(String parentLink,  String startTime, String endTime, Long entId, Boolean includeSubFlag) {
        List<OnlineArchive> onlineArchives = Lists.newArrayList();
        if (Objects.isNull(includeSubFlag) || includeSubFlag){
            onlineArchives = onlineArchiveDao.onLineListObjectV2(startTime, endTime, entId);
        } else {
            List<OnlineArchiveNoSub> onlineArchivesNoSub = onlineArchiveDao.onLineListObjectNoSub(startTime, endTime, entId);
            onlineArchives.addAll(BeanUtil.copyToList(onlineArchivesNoSub, OnlineArchive.class));
        }
        List<OnlineArchiveDto> onLineList = Lists.newArrayList();
        for (OnlineArchive onlineArchive : onlineArchives) {
            OnlineArchiveDto onlineArchiveDto = new OnlineArchiveDto();
            onlineArchiveDto.setEntId(onlineArchive.getObjectId());
            onlineArchiveDto.setOnlineCount(onlineArchive.getOnlineCount());
            onlineArchiveDto.setCreateTime(onlineArchive.getCreateTime());
            onLineList.add(onlineArchiveDto);
        }
        //合并相同时间的在线数量
        long betweenDay = DateUtil.between(DateUtil.parseDate(startTime), DateUtil.parse(endTime), DateUnit.DAY);

        return getOnlineArchiveDtos((int) betweenDay, onLineList, startTime, endTime);
    }

    @NotNull
    private static List<OnlineArchiveDto> getOnlineArchiveDtos(int betweenDay, List<OnlineArchiveDto> onLineList, String startTime, String endTime) {
        List<String> monthList  = Lists.newArrayList();
        try {
            monthList = DateTimeUtil.getDaysByTimeInterval(startTime, endTime);
            monthList.remove(0);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        Map<String, Integer> timeToNumber = new HashMap<>(betweenDay);
        for (OnlineArchiveDto onlineArchiveDto : onLineList) {
            timeToNumber.put(onlineArchiveDto.getCreateTime(), timeToNumber.getOrDefault(onlineArchiveDto.getCreateTime(), 0) + onlineArchiveDto.getOnlineCount());
        }
        Map<String, OnlineArchiveDto> OnlineArchiveDtoMap = Maps.newHashMap();
        for (String createTime : monthList) {
            String key = createTime+ " 00:00:00";
            Integer onlineCount = timeToNumber.getOrDefault(key, 0);
            OnlineArchiveDto onlineArchiveDto = OnlineArchiveDtoMap.get(createTime);
            if (onlineArchiveDto == null) {
                onlineArchiveDto = new OnlineArchiveDto();
                onlineArchiveDto.setCreateTime(createTime);
                onlineArchiveDto.setOnlineCount(onlineCount);
                OnlineArchiveDtoMap.put(createTime, onlineArchiveDto);
            } else {
                onlineArchiveDto.setOnlineCount(onlineArchiveDto.getOnlineCount() + onlineCount);
            }
        }
        List<OnlineArchiveDto> onLineListResult = new ArrayList<>(OnlineArchiveDtoMap.values());
        // 将onLineListResult 按照createTime进行顺序排序
        onLineListResult.sort((o1, o2) -> o1.getCreateTime().compareTo(o2.getCreateTime()));
        return onLineListResult;
    }

    @Override
    public Integer getListCount(Map<String, Object> params){
        return  onlineArchiveDao.getListCount(params);
    }

    @Override
    public void update(OnlineArchive onlineArchive){
        onlineArchiveDao.update(onlineArchive);
    }

    @Override
    public OnlineArchive selectById(Long onlineId){
        return onlineArchiveDao.selectById(onlineId);
    }

    @Override
    public void removeByIds(List<Long> onlineIds){
         onlineArchiveDao.removeByIds(onlineIds);
    }

    @Override
    public void insertBatch(List<OnlineArchive> onlineArchives) {
        if (onlineArchives == null || onlineArchives.size() == 0) {
            return;
        }
        onlineArchiveDao.insertBatch(onlineArchives);
    }

    @Override
    public void insertBatchNoSub(List<OnlineArchiveNoSub> onlineArchives) {
        if (onlineArchives == null || onlineArchives.size() == 0) {
            return;
        }
        onlineArchiveDao.insertBatchNoSub(onlineArchives);
    }

    @Override
    public void deleteByTime(String entTime) {
        onlineArchiveDao.deleteByTime(entTime);
    }

    @Override
    public void deleteByTimeNoSub(String entTime) {
        onlineArchiveDao.deleteByTimeNoSub(entTime);
    }


}