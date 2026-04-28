package com.swd.ljdw.alarm.service.function;

import com.google.common.collect.Lists;
import com.swd.ljdw.alarm.service.RedisService;
import com.swd.ljdw.alarm.service.VersionService;
import com.swd.ljdw.commons.constant.VersionConstant;
import com.swd.ljdw.commons.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
public class VersionServiceImpl implements VersionService {

    @Autowired
    private RedisService redisService;


    @Override
    public List<Long> getVersionIdListByFunctionId(Long functionId) {
        List<Long> versionIds = Lists.newArrayList();
        Set<String> basicVersionFunctionIds = this.getFunctionIdSetByVersionId(VersionConstant.BASE_VERSION_ID);
        if (CollectionUtils.isNotEmpty(basicVersionFunctionIds) && basicVersionFunctionIds.contains(functionId.toString())){
            versionIds.add(VersionConstant.BASE_VERSION_ID);
        }
        Set<String> standardVersionFunctionIds = this.getFunctionIdSetByVersionId(VersionConstant.STANDAR_VERSION_ID);
        if (CollectionUtils.isNotEmpty(standardVersionFunctionIds) && standardVersionFunctionIds.contains(functionId.toString())){
            versionIds.add(VersionConstant.STANDAR_VERSION_ID);
        }
        Set<String> professionVersionFunctionIds = this.getFunctionIdSetByVersionId(VersionConstant.PROFESSION_VERSION_ID);
        if (CollectionUtils.isNotEmpty(professionVersionFunctionIds) && professionVersionFunctionIds.contains(functionId.toString())){
            versionIds.add(VersionConstant.PROFESSION_VERSION_ID);
        }
        Set<String> videoVersionFunctionIds = this.getFunctionIdSetByVersionId(VersionConstant.VIDEO_VERSION_ID);
        if (CollectionUtils.isNotEmpty(videoVersionFunctionIds) && videoVersionFunctionIds.contains(functionId.toString())){
            versionIds.add(VersionConstant.VIDEO_VERSION_ID);
        }
        return versionIds;
    }

    public Set<String> getFunctionIdSetByVersionId(Long versionId){
        return redisService.members(RedisUtil.getVersionKey(versionId));
    }


}
