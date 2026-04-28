package com.swd.ljdw.alarm.service.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.alarm.entity.dto.res.CarVo;
import com.swd.ljdw.alarm.service.DeviceService;
import com.swd.ljdw.alarm.service.TreeService;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.TreeResponseCode;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.zzc.treecache.pojo.inner.TreeResult;
import com.zzc.treecache.server.ITreeForRedisServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author LSY
 * @since 2023/8/17
 */
@Slf4j
@Service
public class TreeServiceImpl implements TreeService {
    @Autowired
    private ITreeForRedisServer zzTreeServer;
    @Autowired
    private DeviceService deviceService;

    @Override
    public void nodeAuthCheck(Long currentGroupId, Long nodeId) {

        CarVo carDto = deviceService.getByCarId(nodeId);
        Long userId = carDto.getUserId();

        TreeResult treeResult = zzTreeServer.groupHitTest(currentGroupId, userId);

        if(treeResult.code!= TreeResponseCode.TREE_OK){
            if(treeResult.code==TreeResponseCode.TREE_NOT_RIGHT){
                throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
            }else{
                log.error("节点操作权限判断,错误代码="+treeResult.code+",currentGroupId="+currentGroupId+",nodeId="+nodeId);
                throw new BaseException(SourceErrorType.SERVICE);
            }
        }
    }


    @Override
    public void groupAuthCheck(Long currentGroupId, Long targetGroupId) {

        TreeResult treeResult = zzTreeServer.groupHitTest(currentGroupId, targetGroupId);

        if(treeResult.code!=TreeResponseCode.TREE_OK){
            if(treeResult.code==TreeResponseCode.TREE_NOT_RIGHT){
                throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
            }else{
                log.error("组操作权限判断,错误代码="+treeResult.code+",currentGroupId="+currentGroupId+",targetGroupId="+targetGroupId);
                throw new BaseException(SourceErrorType.SERVICE);
            }
        }

    }

    @Override
    public Boolean NodeAuthCheck(Long currentGroupId, Long nodeId) {

        CarVo carDto = deviceService.getByCarId(nodeId);
        Long userId = carDto.getUserId();

        TreeResult treeResult = zzTreeServer.groupHitTest(currentGroupId, userId);

        if(treeResult.code!=TreeResponseCode.TREE_OK){
            if(treeResult.code==TreeResponseCode.TREE_NOT_RIGHT){
                return Boolean.FALSE;
            }else{
                log.error("节点操作权限判断,错误代码="+treeResult.code+",currentGroupId="+currentGroupId+",nodeId="+nodeId);
                return Boolean.FALSE;
            }
        }

        return Boolean.TRUE;
    }

    @Override
    public Boolean GroupAuthCheck(Long currentGroupId, Long targetGroupId) {
        Boolean succ=Boolean.TRUE;

        TreeResult treeResult = zzTreeServer.groupHitTest(currentGroupId, targetGroupId);

        if(treeResult.code!=TreeResponseCode.TREE_OK){
            if(treeResult.code==TreeResponseCode.TREE_NOT_RIGHT){
                succ=Boolean.FALSE;
            }else if (treeResult.code == TreeResponseCode.TRR_PARAM_INV) {
                succ = Boolean.FALSE;
            }
        }

        return succ;
    }

    @Override
    public List<Long> getNodeParentList(Long nodeId) {

        TreeResult treeResult = zzTreeServer.getNodeParentList(nodeId);
        String jsonString = JSON.toJSONString(treeResult);
        log.info("获取节点的父id列表返回值{}",jsonString);

        if(treeResult.code!= TreeResponseCode.TREE_OK){
            log.error("获取节点父节点id,错误代码="+treeResult.code+",nodeId="+nodeId);
            throw new BaseException(SourceErrorType.SERVICE);
        }
        List<Long> groupIds=new ArrayList<Long>();
        long[] parentIds=treeResult.groupIds;
        if(parentIds.length>0){
            for(long parentId:parentIds){
                groupIds.add(parentId);
            }
        }

        return groupIds;
    }
}
