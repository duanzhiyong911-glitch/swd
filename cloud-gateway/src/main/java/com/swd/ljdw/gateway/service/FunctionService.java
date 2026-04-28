package com.swd.ljdw.gateway.service;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.swd.ljdw.gateway.constant.RedisConstant;
import com.swd.ljdw.gateway.constant.SaasConstant;
import com.swd.ljdw.gateway.entity.TokenUser;
import com.swd.ljdw.gateway.entity.dto.FunctionDto;
import com.swd.ljdw.gateway.util.EhcacheUtils;
import com.swd.ljdw.gateway.util.RedisUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class FunctionService {
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private EhcacheUtils ehcacheUtils;
//    private Map<String, List<FunctionDto>> funMap = new HashMap<>();

    public List<FunctionDto> getFunctionConfig(String url){
        Set<String> configs = (Set<String>)ehcacheUtils.get(RedisConstant.FUNCTION_ALL_KEY);
        if(CollectionUtils.isEmpty(configs)) {
            configs = redisUtils.sGet(RedisConstant.FUNCTION_ALL_KEY);
            if(configs!=null && configs.size()>0){
                ehcacheUtils.put(RedisConstant.FUNCTION_ALL_KEY,configs);
            }
            return getFunctionByUrl(configs, url);
        }
//        //兜底，防止异常情况
//        if(funMap.keySet().size()==0) {
        return getFunctionByUrl(configs, url);
//        }
//        return funMap.get(url);
    }

    private List<FunctionDto> getFunctionByUrl(Set<String> configs, String reqUrl){
//        if(CollectionUtils.isEmpty(configs)){
//            funMap = new HashMap<>();
//        } else {
            Map<String, List<FunctionDto>> tmpMap = new HashMap<>();
            List<FunctionDto> fs = configs.stream()
                    .map(config -> JSON.parseObject(config, FunctionDto.class))
                    .collect(Collectors.toList());
            for(FunctionDto dto :fs){
                String urlStr = dto.getUrl();
                if(StringUtils.isEmpty(urlStr)){
                    continue;
                }
                String[] urls = urlStr.split(SaasConstant.URL_SPLIT);
                for(String url:urls){
                    if (tmpMap.containsKey(url)){
                        tmpMap.get(url).add(dto);
                    } else {
                        tmpMap.put(url, Lists.newArrayList(dto));
                    }
                }
            }
        return tmpMap.get(reqUrl);
//            funMap = tmpMap;
//        }
    }

    /**
     * 判断是否有这个接口的功能
     * @param user
     * @param configFuncIds url对应的功能ID
     * @return
     */
    public boolean checkRightsByUser(TokenUser user, List<String> configFuncIds){
        //普通业务员只能看自己部门&子部门
        Set<String> deptIds = new HashSet<>();
        if(SaasConstant.USER_SWD_BUSSINESSER.equals(user.getRoleId()) ||
                SaasConstant.USER_SWD_ENTERPRISER.equals(user.getRoleId())){

//            long deptId = user.getDeptId();
//            deptIds = redisUtils.sGet(RedisConstant.DEPT_SUB_DEPT_KEY+deptId);

            long entId = user.getEntId();
            // 查询组织下的所有部门
            deptIds = getAllDeptIdsByEntId(entId);
        } else {
            //管理员查看企业下所有设备
            long entId = user.getEntId();
            // TODO 应该还要查询这个组织对应的所有下属的组织，然后再通过所有组织去查组织对应的部门
            deptIds = getAllDeptIdsByEntId(entId);
        }
        if(CollectionUtils.isEmpty(deptIds)) {
            return false;
        }
        for(String subDeptId: deptIds){
            Set<String> myFunctionIdSet = getAllFuncIdsByDeptId(subDeptId);
            for (String myFunctionId : myFunctionIdSet) {
                if (configFuncIds.contains(myFunctionId)){
                    return true;
                }
            }
        }
        return false;
    }


    public boolean checkRightsByDevice(String deviceId,long funcId){
        String version = redisUtils.get(RedisConstant.DEVICE_VERSION_KEY+deviceId);
        if(StringUtils.isNotEmpty(version)){
            Set<String>funcIds = redisUtils.sGet(RedisConstant.VERSION_FUNS_KEY+version);
            if(CollectionUtils.isNotEmpty(funcIds)){
                return funcIds.contains(String.valueOf(funcId));
            }
        }
        return false;
    }

    private Set<String> getAllDeptIdsByEntId(long entId){
        return redisUtils.sGet(RedisConstant.ENT_DEPTIDS_KEY+entId);
//        Set<String> deptIds = redisUtils.sGet(RedisConstant.ENT_DEPTIDS_KEY+entId);
//        Set<String> allDeptIds = new HashSet<>();
//        if(deptIds==null) return allDeptIds;
//        for(String deptId : deptIds){
//            Set<String> ds = redisUtils.sGet(RedisConstant.DEPT_SUB_DEPT_KEY+deptId);
//            if(ds!=null)allDeptIds.addAll(ds);
//        }
//        return allDeptIds;
    }


    private Set<String> getAllFuncIdsByDeptId(String deptId){
        Set<String> functions = new HashSet<>();
        Set<String> versions = redisUtils.sGet(RedisConstant.DEPT_VERSION_KEY+deptId);
        if(CollectionUtils.isEmpty(versions)){
            return functions;
        }
        for(String version:versions){
            Set<String>funcIds = redisUtils.sGet(RedisConstant.VERSION_FUNS_KEY+version);
            if(CollectionUtils.isNotEmpty(funcIds)){
                functions.addAll(funcIds);
            }
        }
        return functions;
    }


    /**
     * 单设别用户权限校验
     * @param commonTokenUser
     * @param configFuncIds
     * @return
     */
    public boolean checkRightsBySingleDevice(com.swd.ljdw.commons.pojo.TokenUser commonTokenUser, List<String> configFuncIds) {
        Long userId = commonTokenUser.getUserId();
        String versionStr = redisUtils.get(RedisConstant.DEVICE_VERSION_KEY+userId);
        if (StringUtils.isBlank(versionStr)){
            return false;
        }
        Long version = Long.valueOf(versionStr);
        Set<String> myFunctionIdSet = redisUtils.sGet(RedisConstant.VERSION_FUNS_KEY+version);
        for (String myFunctionId : myFunctionIdSet) {
            if (configFuncIds.contains(myFunctionId)){
                return true;
            }
        }
        return false;
    }
}
