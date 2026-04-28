package com.swd.ljdw.user.util;

import cn.hutool.core.util.ArrayUtil;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.user.entity.dto.res.enterprise.EnterpriseTreeResDto;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.service.EnterpriseService;
import com.swd.ljdw.user.service.RedisService;
import io.swagger.annotations.ApiModelProperty;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;
import org.apache.commons.collections4.MapUtils;

/**
 * @Description EnterpriseTreeDelUtil
 * @Author wangyi
 * @Date 2025-01-09
 */
@Slf4j
@Component
public class EnterpriseTreeDelUtil {
    
    private static RedisService redisService;

    private static EnterpriseService enterpriseService;

    private static ThreadPoolTaskExecutor commonUserThreadPool;
    
    @Autowired
    public EnterpriseTreeDelUtil(RedisService redisService, EnterpriseService enterpriseService, ThreadPoolTaskExecutor commonUserThreadPool) {
        EnterpriseTreeDelUtil.redisService = redisService;
        EnterpriseTreeDelUtil.enterpriseService = enterpriseService;
        EnterpriseTreeDelUtil.commonUserThreadPool = commonUserThreadPool;
    }
    
    /**
     * 此方法会删除自己、父节点和爷爷节点的缓存
     * @param parentLink
     */
    public static void addOrUpdateMethod(String parentLink) {
        if (StringUtils.isBlank(parentLink)) {
            return;
        }
        String[] split = parentLink.split("\\.");
        List<String> parentIdKeyList = Arrays.stream(split).map(Long::valueOf).map(RedisConstant::getSassEntTreeKey).collect(Collectors.toList());
        Collections.reverse(parentIdKeyList);
        for (int i = 0; i < Math.min(parentIdKeyList.size(), 3); i++) {
            redisService.delPipeline(ArrayUtil.toArray(parentIdKeyList, String.class));
        }
    }

    public static Long getRootEntId(String parentLink){
        if (StringUtils.isBlank(parentLink)) {
            return 0L;
        }
        String[] split = parentLink.split("\\.");
        return Long.valueOf(split[0]);
    }

    public static Long getRootEntId(List<Long> entIds){
        if (CollectionUtils.isEmpty(entIds)) {
            return 0L;
        }
        Long rootEntId = 0L;
        for (Long entId : entIds) {
            rootEntId = Math.min(entId, rootEntId);
        }
        return rootEntId;
    }

    public static List<Long> getEntIdByParentLink(String parentLink){
        if (StringUtils.isBlank(parentLink)) {
            return Collections.EMPTY_LIST;
        }
        String[] split = parentLink.split("\\.");
        return  Arrays.stream(split).map(Long::valueOf).collect(Collectors.toList());
    }
    
    /**
     * 这个方法会一直删除到两个对象的最小共同上级
     * @param targetEnt
     */
    public static void deleteRedisTree(String targetEntParentLink, String newEntParentLink) {
        if (StringUtils.isBlank(targetEntParentLink)) {
            return;
        }
        List<Long> parentIds = Arrays.stream(targetEntParentLink.split("\\.")).map(Long::valueOf).collect(Collectors.toList());
        if (StringUtils.isBlank(newEntParentLink)) {
            // 删除当前用户的所有父级缓存
//            deleteRedisTreeByIndex(parentIds, 0);
            refreshChildStruct(EnterpriseTreeDelUtil.getRootEntId(targetEntParentLink), EnterpriseTreeDelUtil.getEntIdByParentLink(targetEntParentLink), false);
            return;
        }
        List<Long> newParentIds = Arrays.stream(newEntParentLink.split("\\.")).map(Long::valueOf).collect(Collectors.toList());
        List<Long> shouldDelIds = new ArrayList<>();
        int index = 0;
        for (int i = 0; i < Math.min(parentIds.size(), newParentIds.size()); i++) {
            // 寻找最小共同父级的下标
            if (!parentIds.get(i).equals(newParentIds.get(i))) {
                break;
            }
            index = i ;
        }
        for (int i = index; i < parentIds.size(); i++) {
            shouldDelIds.add(parentIds.get(i));
        }
        for (int i = index; i < newParentIds.size(); i++) {
            shouldDelIds.add(newParentIds.get(i));
        }
//        deleteRedisTreeByIndex(shouldDelIds, 0);
        refreshChildStruct(EnterpriseTreeDelUtil.getRootEntId(targetEntParentLink), shouldDelIds, false);
    }
    
    /**
     * 这个方法会根据下标删除缓存，删除列表中从给定下标开始的所有缓存
     * @param entIds
     * @param index
     */
    public static void deleteRedisTreeByIndex(List<Long> entIds, Integer index) {
        index = index == null ? 0 : index;
        index = index >= entIds.size() ? entIds.size() - 1 : index;
        Integer finalIndex = index;
        List<String> parentKey = entIds.stream().filter(e -> entIds.indexOf(e) >= finalIndex).map(RedisConstant::getSassEntTreeKey).collect(Collectors.toList());
        redisService.delPipeline(ArrayUtil.toArray(parentKey, String.class));
    }

    public static void refreshChildStruct(Long rootEntId, List<Long> refreshEntIdList, Boolean needRefreshDeviceCount) {
        commonUserThreadPool.submit(()->{
            log.info("组织树刷新客户树缓存");
            long l = System.currentTimeMillis();
            enterpriseService.countAllChildrenDeviceByEntId(rootEntId, refreshEntIdList, needRefreshDeviceCount);
            log.info("组织树刷新客户树缓存完成，耗时：{}ms, refreshEntIdList:{}", System.currentTimeMillis() - l, refreshEntIdList);
        });
    }

    public static void updateEntChildStructCache(Enterprise oldEnterprise) {
        commonUserThreadPool.submit(()->{
            Long entId = oldEnterprise.getEntId();
            Long parentId = oldEnterprise.getParentId();
            String updateEntIdKey = RedisConstant.getSassEntTreeKey(entId);
            String pUpdateEntIdKey = RedisConstant.getSassEntTreeKey(parentId);
            long l = System.currentTimeMillis();
            log.info("更新客户，组织树刷新客户树缓存");

            String updateEntString = redisService.get(updateEntIdKey, entId.toString());
            if (StringUtils.isNotBlank(updateEntString)){
                EnterpriseTreeResDto updateEntDto = JSON.parseObject(updateEntString, EnterpriseTreeResDto.class);
                updateEnterpriseTreeResDto(oldEnterprise, updateEntDto);
                redisService.set(updateEntIdKey, entId.toString() ,JSON.toJSONString(updateEntDto));
            }

            String uEntString = redisService.get(pUpdateEntIdKey, entId.toString());
            if (StringUtils.isNotBlank(uEntString)){
                EnterpriseTreeResDto updateEntDto = JSON.parseObject(uEntString, EnterpriseTreeResDto.class);
                updateEnterpriseTreeResDto(oldEnterprise, updateEntDto);
                redisService.set(pUpdateEntIdKey, entId.toString() ,JSON.toJSONString(updateEntDto));
            }
            log.info("更新客户，组织树刷新客户树缓存完成，耗时：{}ms, oldEnterprise：{}", System.currentTimeMillis() - l, JSON.toJSONString(oldEnterprise));
        });
    }

    private static void updateEnterpriseTreeResDto(Enterprise oldEnterprise, EnterpriseTreeResDto updateEntDto) {
        updateEntDto.setEntName(oldEnterprise.getEntName());
        updateEntDto.setEntType(oldEnterprise.getEntType());
        updateEntDto.setParentId(oldEnterprise.getParentId());
        updateEntDto.setEntLevel(oldEnterprise.getEntLevel());
        updateEntDto.setParentLink(oldEnterprise.getParentLink());
        updateEntDto.setStatus(oldEnterprise.getStatus());
    }


    public static void delEntChildStructCache(Long parentDelEntId, Long delEntId) {
        commonUserThreadPool.submit(()->{
            long l = System.currentTimeMillis();
            log.info("删除客户，组织树刷新客户树缓存");
            String delEntIdKey = RedisConstant.getSassEntTreeKey(delEntId);
            String parentDelEntIdKey = RedisConstant.getSassEntTreeKey(parentDelEntId);
            redisService.del(delEntIdKey);
            redisService.del(parentDelEntIdKey, delEntId.toString());
            String parentDelEntString = redisService.get(parentDelEntIdKey, parentDelEntId.toString());

            if (StringUtils.isNotBlank(parentDelEntString)){
                EnterpriseTreeResDto enterpriseTreeResDtoOld = JSON.parseObject(parentDelEntString, EnterpriseTreeResDto.class);
                enterpriseTreeResDtoOld.setSubCount(enterpriseTreeResDtoOld.getSubCount() - 1);
                enterpriseTreeResDtoOld.setHasChild(enterpriseTreeResDtoOld.getSubCount() > 0);
                redisService.set(parentDelEntIdKey, parentDelEntId.toString() ,JSON.toJSONString(enterpriseTreeResDtoOld));
            }

            Enterprise parentEnt = enterpriseService.getEnterpriseByEntId(parentDelEntId);
            Long ppId = parentEnt.getParentId();
            String ppIdKey = RedisConstant.getSassEntTreeKey(ppId);
            String pString = redisService.get(ppIdKey, parentDelEntId.toString());
            if (StringUtils.isNotBlank(pString)){
                EnterpriseTreeResDto parentTreeResDto = JSON.parseObject(pString, EnterpriseTreeResDto.class);
                parentTreeResDto.setSubCount(parentTreeResDto.getSubCount() - 1);
                parentTreeResDto.setHasChild(parentTreeResDto.getSubCount() > 0);
                redisService.set(ppIdKey, parentDelEntId.toString() ,JSON.toJSONString(parentTreeResDto));
            }
            log.info("删除客户，组织树刷新客户树缓存完成，耗时：{}ms, parentDelEntId:{}，delEntId：{}", System.currentTimeMillis() - l, parentDelEntId, delEntId);
        });
    }

    public static void addEntChildStructCache(Long parentAddEntId, Long addEntId, Enterprise addEnterprise) {
        commonUserThreadPool.submit(()->{
            long l = System.currentTimeMillis();
            log.info("新增客户，组织树刷新客户树缓存");
            EnterpriseTreeResDto addEnterpriseTreeResDto = initAddEnterpriseTreeResDto(addEnterprise);
            String addEntIdKey = RedisConstant.getSassEntTreeKey(addEntId);
            redisService.set(addEntIdKey, addEntId.toString() ,JSON.toJSONString(addEnterpriseTreeResDto));
            String parentAddEntIdKey = RedisConstant.getSassEntTreeKey(parentAddEntId);
            redisService.set(parentAddEntIdKey, addEntId.toString() ,JSON.toJSONString(addEnterpriseTreeResDto));

            String parentAddEntString = redisService.get(parentAddEntIdKey, parentAddEntId.toString());
            if (StringUtils.isNotBlank(parentAddEntString)){
                EnterpriseTreeResDto parentAddEntDto = JSON.parseObject(parentAddEntString, EnterpriseTreeResDto.class);
                parentAddEntDto.setSubCount(parentAddEntDto.getSubCount() + 1);
                parentAddEntDto.setHasChild(true);
                redisService.set(parentAddEntIdKey, parentAddEntId.toString() ,JSON.toJSONString(parentAddEntDto));
            }

            Enterprise ParentEnterprise = enterpriseService.getEnterpriseByEntId(parentAddEntId);
            Long ppId = ParentEnterprise.getParentId();
            String ppIdKey = RedisConstant.getSassEntTreeKey(ppId);
            String s = redisService.get(ppIdKey, parentAddEntId.toString());
            if (StringUtils.isNotBlank(s)){
                EnterpriseTreeResDto parentParentIdDto = JSON.parseObject(s, EnterpriseTreeResDto.class);
                parentParentIdDto.setSubCount(parentParentIdDto.getSubCount() + 1);
                parentParentIdDto.setHasChild(true);
                redisService.set(ppIdKey, parentAddEntId.toString() ,JSON.toJSONString(parentParentIdDto));
            }
            log.info("新增客户，组织树刷新客户树缓存完成，耗时：{}ms, parentAddEntId:{}，addEntId：{}, addEnterprise:{}", System.currentTimeMillis() - l, parentAddEntId, addEntId, JSON.toJSONString(addEnterprise));
        });
    }

    /**
     *
     * @param entId
     * @param entSwitch 0 启用 1 禁用
     */
    public static void updateSwitchEntChildStructCache(Long entId, Integer entSwitch, Long parentId) {
        commonUserThreadPool.submit(()->{
            String updateEntIdKey = RedisConstant.getSassEntTreeKey(entId);
            String pUpdateEntIdKey = RedisConstant.getSassEntTreeKey(parentId);
            long l = System.currentTimeMillis();
            log.info("更新客户状态，组织树刷新客户树缓存");
            String pUpdateEntString = redisService.get(updateEntIdKey, entId.toString());
            if (StringUtils.isNotBlank(pUpdateEntString)){
                EnterpriseTreeResDto updateEntDto = JSON.parseObject(pUpdateEntString, EnterpriseTreeResDto.class);
                updateEntDto.setStatus(entSwitch);
                redisService.set(updateEntIdKey, entId.toString() ,JSON.toJSONString(updateEntDto));
            }

            String pEntString = redisService.get(pUpdateEntIdKey, entId.toString());
            if (StringUtils.isNotBlank(pEntString)){
                EnterpriseTreeResDto updateEntDto = JSON.parseObject(pEntString, EnterpriseTreeResDto.class);
                updateEntDto.setStatus(entSwitch);
                redisService.set(pUpdateEntIdKey, entId.toString() ,JSON.toJSONString(updateEntDto));
            }
            log.info("更新客户状态，组织树刷新客户树缓存完成，耗时：{}ms, entId：{}", System.currentTimeMillis() - l, entId);
        });
    }

    public static void transferEntChildStructCache(Long oldParentId, Long newParentId, Long entId) {
        commonUserThreadPool.submit(()->{
            String oldParentIdKey = RedisConstant.getSassEntTreeKey(oldParentId);
            String newParentIdKey = RedisConstant.getSassEntTreeKey(newParentId);
            long l = System.currentTimeMillis();
            log.info("转移客户，组织树刷新客户树缓存");
            // 移除
            Map<String, String> oldParentIdKeyMap = redisService.getAll(oldParentIdKey);
            redisService.del(oldParentIdKey, entId.toString());
            // 新增
            Map<String, String> newParentIdKeyMap = redisService.getAll(newParentIdKey);
            if (MapUtils.isNotEmpty(oldParentIdKeyMap) && oldParentIdKeyMap.containsKey(entId.toString())){
                String entString = oldParentIdKeyMap.get(entId.toString());

                // 新增到新父级下面,以及设置新父级的子级数量和是否包含下级
                if (StringUtils.isNotBlank(entString)){
                    EnterpriseTreeResDto entDto = JSON.parseObject(entString, EnterpriseTreeResDto.class);
                    redisService.set(newParentIdKey, entId.toString() ,JSON.toJSONString(entDto));
                    String newParentString = newParentIdKeyMap.get(newParentId.toString());
                    if (StringUtils.isNotBlank(newParentString)){
                        EnterpriseTreeResDto newParentEntDto = JSON.parseObject(newParentString, EnterpriseTreeResDto.class);
                        newParentEntDto.setHasChild(true);
                        newParentEntDto.setSubCount(newParentEntDto.getSubCount() + 1);
                        redisService.set(newParentIdKey, newParentId.toString() ,JSON.toJSONString(newParentEntDto));
                    }
                }
                // 设置新爷爷级下的父级的直属数量和是否包含下级
                Enterprise newParentEnt = enterpriseService.getEnterpriseByEntId(newParentId);
                Long newPPId = newParentEnt.getParentId();
                if (newPPId > 0){
                    String newPPIdKey = RedisConstant.getSassEntTreeKey(newPPId);
                    String parentString = redisService.get(newPPIdKey, newParentId.toString());
                    if (StringUtils.isNotBlank(parentString)){
                        EnterpriseTreeResDto newPPIdDto = JSON.parseObject(parentString, EnterpriseTreeResDto.class);
                        newPPIdDto.setHasChild(true);
                        newPPIdDto.setSubCount(newPPIdDto.getSubCount() + 1);
                        redisService.set(newPPIdKey, newParentId.toString() ,JSON.toJSONString(newPPIdDto));
                    }
                }

                String oldParentEntString = redisService.get(oldParentIdKey, oldParentId.toString());
                // 设置原父级的直属子级数量和是否包含下级
                if (StringUtils.isNotBlank(oldParentEntString)){
                    EnterpriseTreeResDto oldParentEntDto = JSON.parseObject(oldParentEntString, EnterpriseTreeResDto.class);
                    oldParentEntDto.setSubCount(oldParentEntDto.getSubCount() - 1);
                    oldParentEntDto.setHasChild(oldParentEntDto.getSubCount() > 0);
                    redisService.set(oldParentIdKey, oldParentId.toString() ,JSON.toJSONString(oldParentEntDto));
                }

                // 设置原爷爷级的父级的否包含下级和直属数量
                Enterprise parentEnterprise = enterpriseService.getEnterpriseByEntId(oldParentId);
                Long oldPPId = parentEnterprise.getParentId();
                String oldPPIdKey = RedisConstant.getSassEntTreeKey(oldPPId);
                String parentString = redisService.get(oldPPIdKey, oldParentId.toString());
                if (StringUtils.isNotBlank(parentString)){
                    EnterpriseTreeResDto parentEntDto = JSON.parseObject(parentString, EnterpriseTreeResDto.class);
                    parentEntDto.setSubCount(parentEntDto.getSubCount() - 1);
                    parentEntDto.setHasChild(parentEntDto.getSubCount() > 0);
                    redisService.set(oldPPIdKey, oldParentId.toString() ,JSON.toJSONString(parentEntDto));
                }
            }
            log.info("转移客户，组织树刷新客户树缓存完成，耗时：{}ms, entId：{}, oldParentId：{}, newParentId：{}", System.currentTimeMillis() - l, entId, oldParentId, newParentId);
        });
    }


    private static EnterpriseTreeResDto initAddEnterpriseTreeResDto(Enterprise addEnterprise) {
        EnterpriseTreeResDto enterpriseTreeResDto = new EnterpriseTreeResDto();

        enterpriseTreeResDto.setEntId(addEnterprise.getEntId());
        enterpriseTreeResDto.setEntType(addEnterprise.getEntType());
        enterpriseTreeResDto.setEntName(addEnterprise.getEntName());
        enterpriseTreeResDto.setParentId(addEnterprise.getParentId());
        enterpriseTreeResDto.setEntLevel(addEnterprise.getEntLevel());

        enterpriseTreeResDto.setDeviceCount(0);
        enterpriseTreeResDto.setVideoDeviceCount(0);
        enterpriseTreeResDto.setAllDeviceCount(0);
        enterpriseTreeResDto.setAllVideoDeviceCount(0);
        enterpriseTreeResDto.setCustomExpireDeviceCount(0);
        enterpriseTreeResDto.setCustom7DayExpireDeviceCount(0);
        enterpriseTreeResDto.setCustom30DayExpireDeviceCount(0);
        enterpriseTreeResDto.setServiceExpireDeviceCount(0);
        enterpriseTreeResDto.setService7DayExpireDeviceCount(0);
        enterpriseTreeResDto.setService30DayExpireDeviceCount(0);
        enterpriseTreeResDto.setAllExpireDeviceCount(0);
        enterpriseTreeResDto.setAll7DayExpireDeviceCount(0);
        enterpriseTreeResDto.setAll30DayExpireDeviceCount(0);
        enterpriseTreeResDto.setCustomExpireDeviceCountSub(0);
        enterpriseTreeResDto.setCustom7DayExpireDeviceCountSub(0);
        enterpriseTreeResDto.setCustom30DayExpireDeviceCountSub(0);
        enterpriseTreeResDto.setServiceExpireDeviceCountSub(0);
        enterpriseTreeResDto.setService7DayExpireDeviceCountSub(0);
        enterpriseTreeResDto.setService30DayExpireDeviceCountSub(0);
        enterpriseTreeResDto.setAllExpireDeviceCountSub(0);
        enterpriseTreeResDto.setAll7DayExpireDeviceCountSub(0);
        enterpriseTreeResDto.setAll30DayExpireDeviceCountSub(0);

        enterpriseTreeResDto.setParentLink(addEnterprise.getParentLink());
        enterpriseTreeResDto.setStatus(0);
        enterpriseTreeResDto.setSubDistributorCount(0);
        enterpriseTreeResDto.setSubServiceProviderCount(0);
        enterpriseTreeResDto.setSubGovernmentEnterpriseCount(0);
        enterpriseTreeResDto.setSubCount(0);
        enterpriseTreeResDto.setHasChild(false);

        return enterpriseTreeResDto;
    }
}
