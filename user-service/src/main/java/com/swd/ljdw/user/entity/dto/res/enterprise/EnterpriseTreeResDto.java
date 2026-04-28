package com.swd.ljdw.user.entity.dto.res.enterprise;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.google.common.collect.Maps;
import com.swd.ljdw.api.pojo.device.EnterpriseDeviceCountResDto;
import com.swd.ljdw.commons.constant.EntType;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.AbstractTree;
import com.swd.ljdw.user.constant.EhcacheConstant;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.service.EnterpriseService;
import com.swd.ljdw.user.service.RedisService;
import com.swd.ljdw.user.util.BeanUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CachePut;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2024/2/29
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "企业树接口(包含对应设备数量)响应实体", parent = AbstractTree.class)
public class EnterpriseTreeResDto extends AbstractTree<EnterpriseTreeResDto> {
    @ApiModelProperty("企业id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;
    @ApiModelProperty("企业类型")
    private Integer entType;
    @ApiModelProperty("企业名称")
    private String entName;
    @ApiModelProperty("管理账号")
    private String userName;
    @ApiModelProperty("父级id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;
    @ApiModelProperty("层级")
    private Integer entLevel;
    @ApiModelProperty("直属设备数量")
    private Integer deviceCount;
    @ApiModelProperty("直属视频设备数量")
    private Integer videoDeviceCount;

    @ApiModelProperty("所有设备数量（包含下级）")
    private Integer allDeviceCount;
    @ApiModelProperty("所有视频设备数量（包含下级）")
    private Integer allVideoDeviceCount;

    @ApiModelProperty("用户到期设备数量")
    private Integer customExpireDeviceCount;
    @ApiModelProperty("用户到期7天到期设备数量")
    private Integer custom7DayExpireDeviceCount;
    @ApiModelProperty("用户到期30天到期设备数量")
    private Integer custom30DayExpireDeviceCount;
    @ApiModelProperty("平台到期设备数量")
    private Integer serviceExpireDeviceCount;
    @ApiModelProperty("平台到期7天到期设备数量")
    private Integer service7DayExpireDeviceCount;
    @ApiModelProperty("平台到期30天到期设备数量")
    private Integer service30DayExpireDeviceCount;
    @ApiModelProperty("所有到期设备数量")
    private Integer allExpireDeviceCount;
    @ApiModelProperty("所有7天到期设备数量")
    private Integer all7DayExpireDeviceCount;
    @ApiModelProperty("所有30天到期设备数量")
    private Integer all30DayExpireDeviceCount;

    @ApiModelProperty("用户到期设备数量（包含下级）")
    private Integer customExpireDeviceCountSub;
    @ApiModelProperty("用户到期7天到期设备数量（包含下级）")
    private Integer custom7DayExpireDeviceCountSub;
    @ApiModelProperty("用户到期30天到期设备数量（包含下级）")
    private Integer custom30DayExpireDeviceCountSub;
    @ApiModelProperty("平台到期设备数量（包含下级）")
    private Integer serviceExpireDeviceCountSub;
    @ApiModelProperty("平台到期7天到期设备数量（包含下级）")
    private Integer service7DayExpireDeviceCountSub;
    @ApiModelProperty("平台到期30天到期设备数量（包含下级）")
    private Integer service30DayExpireDeviceCountSub;
    @ApiModelProperty("所有到期设备数量（包含下级）")
    private Integer allExpireDeviceCountSub;
    @ApiModelProperty("所有7天到期设备数量（包含下级）")
    private Integer all7DayExpireDeviceCountSub;
    @ApiModelProperty("所有30天到期设备数量（包含下级）")
    private Integer all30DayExpireDeviceCountSub;

    @ApiModelProperty("父链路")
    private String parentLink;
    @ApiModelProperty("状态, 0,可用  1,禁用")
    private Integer status;
    @ApiModelProperty("直属下级（经销商）数量")
    private Integer subDistributorCount;
    @ApiModelProperty("直属下级（服务商）数量")
    private Integer subServiceProviderCount;
    @ApiModelProperty("直属下级（政企）数量")
    private Integer subGovernmentEnterpriseCount;
    @ApiModelProperty("直属下级总数")
    private Integer subCount;
    @ApiModelProperty("是否有下级")
    private Boolean hasChild;
    
    private EnterpriseDeviceCountResDto empEntDeviceResDto = new EnterpriseDeviceCountResDto(null, 0, 0,
            0, 0, 0,
            0, 0, 0, 0, 0, 0);
    
    public static EnterpriseTreeResDto asTree(List<EnterpriseTreeResDto> nodeList, Long rootParentId) {
        return EnterpriseTreeResDto.asTree(nodeList,
                EnterpriseTreeResDto::getEntLevel, EnterpriseTreeResDto::getEntId, EnterpriseTreeResDto::getParentId, EnterpriseTreeResDto::getParentLinkIdList,
                rootParentId);
    }

    public EnterpriseDeviceCountResDto setAndSumDeviceCount(Map<Long, EnterpriseDeviceCountResDto> enterpriseDeviceCount) {
        EnterpriseDeviceCountResDto deviceCountResDto = enterpriseDeviceCount.get(getEntId());
        int deviceCount = Objects.isNull(deviceCountResDto) ? 0 : deviceCountResDto.getDeviceCount();
        int videoDeviceCount = Objects.isNull(deviceCountResDto) ? 0 : deviceCountResDto.getVideoDeviceCount();
        int customExpireDeviceCount = Objects.isNull(deviceCountResDto)||Objects.isNull(deviceCountResDto.getCustomExpireDeviceCount()) ? 0 : deviceCountResDto.getCustomExpireDeviceCount();
        int custom7DayExpireDeviceCount = Objects.isNull(deviceCountResDto)||Objects.isNull(deviceCountResDto.getCustom7DayExpireDeviceCount()) ? 0 : deviceCountResDto.getCustom7DayExpireDeviceCount();
        int custom30DayExpireDeviceCount = Objects.isNull(deviceCountResDto)||Objects.isNull(deviceCountResDto.getCustom30DayExpireDeviceCount()) ? 0 : deviceCountResDto.getCustom30DayExpireDeviceCount();

        int serviceExpireDeviceCount = Objects.isNull(deviceCountResDto)||Objects.isNull(deviceCountResDto.getServiceExpireDeviceCount()) ? 0 : deviceCountResDto.getServiceExpireDeviceCount();
        int service7DayExpireDeviceCount = Objects.isNull(deviceCountResDto)||Objects.isNull(deviceCountResDto.getService7DayExpireDeviceCount()) ? 0 : deviceCountResDto.getService7DayExpireDeviceCount();
        int service30DayExpireDeviceCount = Objects.isNull(deviceCountResDto)||Objects.isNull(deviceCountResDto.getService30DayExpireDeviceCount()) ? 0 : deviceCountResDto.getService30DayExpireDeviceCount();

        int allExpireDeviceCount = Objects.isNull(deviceCountResDto)||Objects.isNull(deviceCountResDto.getAllExpireDeviceCount()) ? 0 : deviceCountResDto.getAllExpireDeviceCount();
        int all7DayExpireDeviceCount = Objects.isNull(deviceCountResDto)||Objects.isNull(deviceCountResDto.getAll7DayExpireDeviceCount()) ? 0 : deviceCountResDto.getAll7DayExpireDeviceCount();
        int all30DayExpireDeviceCount = Objects.isNull(deviceCountResDto)||Objects.isNull(deviceCountResDto.getAll30DayExpireDeviceCount()) ? 0 : deviceCountResDto.getAll30DayExpireDeviceCount();

        setDeviceCount(deviceCount);
        setVideoDeviceCount(videoDeviceCount);

        setCustomExpireDeviceCount(customExpireDeviceCount);
        setCustom7DayExpireDeviceCount(custom7DayExpireDeviceCount);
        setCustom30DayExpireDeviceCount(custom30DayExpireDeviceCount);
        setServiceExpireDeviceCount(serviceExpireDeviceCount);
        setService7DayExpireDeviceCount(service7DayExpireDeviceCount);
        setService30DayExpireDeviceCount(service30DayExpireDeviceCount);
        setAllExpireDeviceCount(allExpireDeviceCount);
        setAll7DayExpireDeviceCount(all7DayExpireDeviceCount);
        setAll30DayExpireDeviceCount(all30DayExpireDeviceCount);

        if(CollectionUtils.isNotEmpty(getSubList())) {
            for (EnterpriseTreeResDto enterpriseTreeResDto : getSubList()) {
                // 递归获取直属下级所有车辆设备数量
                EnterpriseDeviceCountResDto subEntDeviceCountResDto = enterpriseTreeResDto.setAndSumDeviceCount(enterpriseDeviceCount);
                deviceCount += subEntDeviceCountResDto.getDeviceCount();
                videoDeviceCount += subEntDeviceCountResDto.getVideoDeviceCount();

                customExpireDeviceCount += subEntDeviceCountResDto.getCustomExpireDeviceCount();
                custom7DayExpireDeviceCount += subEntDeviceCountResDto.getCustom7DayExpireDeviceCount();
                custom30DayExpireDeviceCount += subEntDeviceCountResDto.getCustom30DayExpireDeviceCount();
                serviceExpireDeviceCount += subEntDeviceCountResDto.getServiceExpireDeviceCount();
                service7DayExpireDeviceCount += subEntDeviceCountResDto.getService7DayExpireDeviceCount();
                service30DayExpireDeviceCount += subEntDeviceCountResDto.getService30DayExpireDeviceCount();
                allExpireDeviceCount += subEntDeviceCountResDto.getAllExpireDeviceCount();
                all7DayExpireDeviceCount += subEntDeviceCountResDto.getAll7DayExpireDeviceCount();
                all30DayExpireDeviceCount += subEntDeviceCountResDto.getAll30DayExpireDeviceCount();
            }
        }
        setAllDeviceCount(deviceCount);
        setAllVideoDeviceCount(videoDeviceCount);

        setCustomExpireDeviceCountSub(customExpireDeviceCount);
        setCustom7DayExpireDeviceCountSub(custom7DayExpireDeviceCount);
        setCustom30DayExpireDeviceCountSub(custom30DayExpireDeviceCount);
        setServiceExpireDeviceCountSub(serviceExpireDeviceCount);
        setService7DayExpireDeviceCountSub(service7DayExpireDeviceCount);
        setService30DayExpireDeviceCountSub(service30DayExpireDeviceCount);
        setAllExpireDeviceCountSub(allExpireDeviceCount);
        setAll7DayExpireDeviceCountSub(all7DayExpireDeviceCount);
        setAll30DayExpireDeviceCountSub(all30DayExpireDeviceCount);

        empEntDeviceResDto.setDeviceCount(deviceCount);
        empEntDeviceResDto.setVideoDeviceCount(videoDeviceCount);

        empEntDeviceResDto.setCustomExpireDeviceCount(customExpireDeviceCount);
        empEntDeviceResDto.setCustom7DayExpireDeviceCount(custom7DayExpireDeviceCount);
        empEntDeviceResDto.setCustom30DayExpireDeviceCount(custom30DayExpireDeviceCount);
        empEntDeviceResDto.setServiceExpireDeviceCount(serviceExpireDeviceCount);
        empEntDeviceResDto.setService7DayExpireDeviceCount(service7DayExpireDeviceCount);
        empEntDeviceResDto.setService30DayExpireDeviceCount(service30DayExpireDeviceCount);
        empEntDeviceResDto.setAllExpireDeviceCount(allExpireDeviceCount);
        empEntDeviceResDto.setAll7DayExpireDeviceCount(all7DayExpireDeviceCount);
        empEntDeviceResDto.setAll30DayExpireDeviceCount(all30DayExpireDeviceCount);
        return empEntDeviceResDto;
    }

    /**
     * 递归设置hasChild属性
     */
    public void setSubHasChild() {
        List<EnterpriseTreeResDto> subList = getSubList();
        setHasChild(CollectionUtils.isNotEmpty(subList));
        if (CollectionUtils.isNotEmpty(subList)){
            for (EnterpriseTreeResDto subDto : subList) {
                subDto.setSubHasChild();
            }
        }
    }

    /**
     * 递归设置hasChild属性
     */
    public void setSubCache(RedisService redisService, List<Long> refreshEntIdList, Boolean needRefreshDeviceCount, Map<String, String> oldChildStructCache) {
        List<EnterpriseTreeResDto> subList = getSubList();
        Map<String, String> map = new HashMap<>();
        if (CollectionUtils.isNotEmpty(subList)) {
            List<EnterpriseTreeResDto> enterpriseTreeResDtos = BeanUtil.copyToList(subList, EnterpriseTreeResDto.class);
            enterpriseTreeResDtos.forEach(enterpriseTreeResDto -> enterpriseTreeResDto.setSubList(null));
            map = enterpriseTreeResDtos.parallelStream().collect(Collectors.toMap(enter -> enter.getEntId().toString(), JSON::toJSONString, (oldValue, newValue) -> newValue));
        }
        EnterpriseTreeResDto enterpriseTreeResDtoCache = new EnterpriseTreeResDto();
        BeanUtils.copyProperties(this, enterpriseTreeResDtoCache);
        enterpriseTreeResDtoCache.setSubList(null);
        map.put(getEntId().toString(), JSON.toJSONString(enterpriseTreeResDtoCache));
        if (CollectionUtils.isEmpty(refreshEntIdList)){
            redisService.del(RedisConstant.getSassEntTreeKey(getEntId()));
            redisService.setAll(RedisConstant.getSassEntTreeKey(getEntId()), map);
        } else if (refreshEntIdList.contains(getEntId())){
            // 不需要刷新缓存，则沿用上一次的缓存
            if (!needRefreshDeviceCount) {
                map = mergeOldChildStructCache(map, oldChildStructCache);
            }
            redisService.del(RedisConstant.getSassEntTreeKey(getEntId()));
            redisService.setAll(RedisConstant.getSassEntTreeKey(getEntId()), map);
        }
        if (CollectionUtils.isNotEmpty(subList)) {
            for (EnterpriseTreeResDto subDto : subList) {
                subDto.setSubCache(redisService, refreshEntIdList, needRefreshDeviceCount, oldChildStructCache);
            }
        }
    }

    private Map<String, String> mergeOldChildStructCache(Map<String, String> newChildStructMap,  Map<String, String> oldChildStructCache) {
//        Map<String, String> oldChildStructCache = getoldChildStructCache(refreshEntIdList, redisService, entId);
        Map<String, String> newMap = new HashMap<>();
        for (Map.Entry<String, String> childStructEntry : newChildStructMap.entrySet()) {
            String entIdStr = childStructEntry.getKey();
            EnterpriseTreeResDto enterpriseTreeResDtoNew = JSON.parseObject(childStructEntry.getValue(), EnterpriseTreeResDto.class);
            String deviceCountStr = oldChildStructCache.get(entIdStr);
            if (StringUtils.isNoneBlank(deviceCountStr)){
                EnterpriseTreeResDto enterpriseTreeResDtoOld = JSON.parseObject(deviceCountStr, EnterpriseTreeResDto.class);
                setDeviceNum(enterpriseTreeResDtoNew, enterpriseTreeResDtoOld);
            }
            newMap.put(entIdStr, JSON.toJSONString(enterpriseTreeResDtoNew));
        }
        return newMap;
    }

    private Map<String, String> getoldChildStructCache(List<Long> refreshEntIdList, RedisService redisService, Long entId) {
        Map<String, String> oldChildStructCache = Maps.newHashMap();
        for (Long refreshEntId : refreshEntIdList) {
            Map<String, String> temp = redisService.getAll(RedisConstant.getSassEntTreeKey(refreshEntId));
            if (MapUtils.isNotEmpty(temp)){
                oldChildStructCache.putAll(temp);
            }
        }
        Map<String, String> temp = redisService.getAll(RedisConstant.getSassEntTreeKey(entId));
        if (MapUtils.isNotEmpty(temp)){
            oldChildStructCache.putAll(temp);
        }
        return oldChildStructCache;
    }

    private void setDeviceNum(EnterpriseTreeResDto enterpriseTreeResDtoNew, EnterpriseTreeResDto enterpriseTreeResDtoOld) {
        enterpriseTreeResDtoNew.setDeviceCount(enterpriseTreeResDtoOld.getDeviceCount());
        enterpriseTreeResDtoNew.setVideoDeviceCount(enterpriseTreeResDtoOld.getVideoDeviceCount());
        enterpriseTreeResDtoNew.setAllDeviceCount(enterpriseTreeResDtoOld.getAllDeviceCount());
        enterpriseTreeResDtoNew.setAllVideoDeviceCount(enterpriseTreeResDtoOld.getAllVideoDeviceCount());
        enterpriseTreeResDtoNew.setCustomExpireDeviceCount(enterpriseTreeResDtoOld.getCustomExpireDeviceCount());
        enterpriseTreeResDtoNew.setCustom7DayExpireDeviceCount(enterpriseTreeResDtoOld.getCustom7DayExpireDeviceCount());
        enterpriseTreeResDtoNew.setCustom30DayExpireDeviceCount(enterpriseTreeResDtoOld.getCustom30DayExpireDeviceCount());
        enterpriseTreeResDtoNew.setServiceExpireDeviceCount(enterpriseTreeResDtoOld.getServiceExpireDeviceCount());
        enterpriseTreeResDtoNew.setService7DayExpireDeviceCount(enterpriseTreeResDtoOld.getService7DayExpireDeviceCount());
        enterpriseTreeResDtoNew.setService30DayExpireDeviceCount(enterpriseTreeResDtoOld.getService30DayExpireDeviceCount());
        enterpriseTreeResDtoNew.setAllExpireDeviceCount(enterpriseTreeResDtoOld.getAllExpireDeviceCount());
        enterpriseTreeResDtoNew.setAll7DayExpireDeviceCount(enterpriseTreeResDtoOld.getAll7DayExpireDeviceCount());
        enterpriseTreeResDtoNew.setAll30DayExpireDeviceCount(enterpriseTreeResDtoOld.getAll30DayExpireDeviceCount());
        enterpriseTreeResDtoNew.setCustomExpireDeviceCountSub(enterpriseTreeResDtoOld.getCustomExpireDeviceCountSub());
        enterpriseTreeResDtoNew.setCustom7DayExpireDeviceCountSub(enterpriseTreeResDtoOld.getCustom7DayExpireDeviceCountSub());
        enterpriseTreeResDtoNew.setCustom30DayExpireDeviceCountSub(enterpriseTreeResDtoOld.getCustom30DayExpireDeviceCountSub());
        enterpriseTreeResDtoNew.setServiceExpireDeviceCountSub(enterpriseTreeResDtoOld.getServiceExpireDeviceCountSub());
        enterpriseTreeResDtoNew.setService7DayExpireDeviceCountSub(enterpriseTreeResDtoOld.getService7DayExpireDeviceCountSub());
        enterpriseTreeResDtoNew.setService30DayExpireDeviceCountSub(enterpriseTreeResDtoOld.getService30DayExpireDeviceCountSub());
        enterpriseTreeResDtoNew.setAllExpireDeviceCountSub(enterpriseTreeResDtoOld.getAllExpireDeviceCountSub());
        enterpriseTreeResDtoNew.setAll7DayExpireDeviceCountSub(enterpriseTreeResDtoOld.getAll7DayExpireDeviceCountSub());
        enterpriseTreeResDtoNew.setAll30DayExpireDeviceCountSub(enterpriseTreeResDtoOld.getAll30DayExpireDeviceCountSub());
    }

    public void calSubCount() {
        if(CollectionUtils.isNotEmpty(getSubList())) {
            for (EnterpriseTreeResDto enterpriseTreeResDto : getSubList()) {
                Integer type = enterpriseTreeResDto.getEntType();
                if (Objects.equals(enterpriseTreeResDto.getParentId(), getEntId())) {
                    if (EntType.DISTRIBUTOR.isMatch(type)) {
                        int count = Objects.isNull(getSubDistributorCount()) ? 0 : getSubDistributorCount();
                        setSubDistributorCount(count + 1);
                    } else if (EntType.SERVICE_PROVIDER.isMatch(type)) {
                        int count = Objects.isNull(getSubServiceProviderCount()) ? 0 : getSubServiceProviderCount();
                        setSubServiceProviderCount(count + 1);
                    } else if (EntType.GOVERNMENT_ENTERPRISE.isMatch(type)) {
                        int count = Objects.isNull(getSubGovernmentEnterpriseCount()) ? 0 : getSubGovernmentEnterpriseCount();
                        setSubGovernmentEnterpriseCount(count + 1);
                    }
                }
                enterpriseTreeResDto.calSubCount();
            }
        }
        setSubDistributorCount(Objects.isNull(getSubDistributorCount()) ? 0 : getSubDistributorCount());
        setSubServiceProviderCount(Objects.isNull(getSubServiceProviderCount()) ? 0 : getSubServiceProviderCount());
        setSubGovernmentEnterpriseCount(Objects.isNull(getSubGovernmentEnterpriseCount()) ? 0 : getSubGovernmentEnterpriseCount());
//        setSubCount(getSubDistributorCount() + getSubServiceProviderCount() + getSubGovernmentEnterpriseCount());
        setSubCount(CollectionUtils.isNotEmpty(getSubList())?getSubList().size():0);
    }

    @ApiModelProperty(hidden = true)
    public List<Long> getParentLinkIdList() {
        return Arrays.stream(StringUtils.split(getParentLink(), '.'))
                .map(Long::parseLong)
                .collect(Collectors.toList());
    }
}
