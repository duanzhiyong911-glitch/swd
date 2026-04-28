package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.base.core.util.VersionUtil;
import com.swd.ljdw.commons.constant.ClientTypeConstant;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.dto.req.ProclamationReadReq;
import com.swd.ljdw.user.entity.pojo.Proclamat;
import com.swd.ljdw.user.entity.pojo.ProclamatRead;
import com.swd.ljdw.user.enums.NotificationRulesEnum;
import com.swd.ljdw.user.mapper.core.ProclamatDao;
import com.swd.ljdw.user.mapper.core.ProclamatReadDao;
import com.swd.ljdw.user.service.ProclamatReadService;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;


/**
 *
 *
 * @author saiuna
 * @date 2020-12-18 15:19:19
 */
@Service("proclamatReadServiceImpl")
public class ProclamatReadServiceImpl implements ProclamatReadService {

    @Autowired
    private ProclamatReadDao proclamatReadDao;

    @Autowired
    private ProclamatDao proclamatDao;

    /**
     * 获取 公告-用户已读 列表
     *
     * @author saiuna
     * @date 2020-12-18 15:19:19
     */
    @Override
    public List<ProclamatRead> getList(Map<String, Object> params){
        return proclamatReadDao.getList(params);
    }

    @Override
    public void update(ProclamatRead proclamatead){
        proclamatReadDao.update(proclamatead);
    }

    @Override
    public ProclamatRead selectById(Long readId){
        return proclamatReadDao.selectById(readId);
    }

    @Override
    public ProclamatRead selectByProclamatId(Map<String, Object> params){
        return proclamatReadDao.selectByProclamatId(params);
    }

    @Override
    public void insert(ProclamatRead proclamatread){
        proclamatReadDao.insert(proclamatread);
    }

    @Override
    public void removeByIds(List<Long> asList) {
    }

    @Override
    @Transactional
    public void updateBatchRead(Map<String, Object> params) {
        proclamatReadDao.updateBatchRead(params);
    }

    @Override
    @Transactional
    public void updateBatchRead(TokenUser user, List<Long> proclamatIds, String clientType, String appVersion) {
        Map<String, Object> params = new HashMap<>();
        params.put("fkId", user.getUserId());
        params.put("fkIdType", FkIdType.fromUserType(user.getUserType()));
        params.put("proclamatIds", proclamatIds);
        List<Proclamat> proclamatList = proclamatDao.getListByIds(proclamatIds);

        List<ProclamatRead> proList = getList(params);
        //用户是否存在这条数据,如果存在，进行更新，否则插入
        List<Long> existIds = proList.stream()
                .map(ProclamatRead::getProclamatId)
                .collect(Collectors.toList());

        List<ProclamatRead> proclamatInserts = new ArrayList<>();
        List<ProclamatRead> proclamatUpdates = new ArrayList<>();

        for (Proclamat proclamat : proclamatList) {
            Long proclamatId = proclamat.getProclamatId();
            Integer notificationRules = proclamat.getNotificationRules();
            if (existIds.contains(proclamatId)) {
                proclamatUpdates.add(new ProclamatRead(proclamatId, user.getUserId(), FkIdType.fromUserType(user.getUserType()), Boolean.TRUE, null, null));
                params.put("readFlag", Boolean.TRUE);
                params.put("disabled", null);
                params.put("remindFlag", null);

                //兼容旧版本
                if (notificationRules.equals(NotificationRulesEnum.REPEAT_WITH_SUPPRESS.getType()) &&
                        ClientTypeConstant.IOS.equals(clientType) &&
                        StringUtils.isNoneBlank(appVersion) &&
                        !VersionUtil.match(String.format(VersionUtil.SAAS_IOS_VERSION, "5.6.0"), appVersion)) {
                    params.put("remindFlag", Boolean.FALSE);
                }
                if (notificationRules.equals(NotificationRulesEnum.REPEAT_WITH_SUPPRESS.getType()) &&
                        ClientTypeConstant.ANDROID.equals(clientType) &&
                        StringUtils.isNoneBlank(appVersion) &&
                        !VersionUtil.match(String.format(VersionUtil.SAAS_ANDROID_VERSION, "5.6.0"), appVersion)) {
                    params.put("remindFlag", Boolean.FALSE);
                }
                if (notificationRules.equals(NotificationRulesEnum.REPEAT_WITH_FORCE_VIEW.getType())) {
                    params.put("remindFlag", Boolean.FALSE);
                }
            } else {
                ProclamatRead proclamatRead = new ProclamatRead(proclamatId, user.getUserId(), FkIdType.fromUserType(user.getUserType()), Boolean.TRUE, Boolean.FALSE, Boolean.TRUE);
                //兼容旧版本
                if (notificationRules.equals(NotificationRulesEnum.REPEAT_WITH_SUPPRESS.getType()) &&
                        ClientTypeConstant.IOS.equals(clientType) &&
                        StringUtils.isNoneBlank(appVersion) &&
                        !VersionUtil.match(String.format(VersionUtil.SAAS_IOS_VERSION, "5.6.0"), appVersion)) {
                    proclamatRead.setRemindFlag(Boolean.FALSE);
                }
                if (notificationRules.equals(NotificationRulesEnum.REPEAT_WITH_SUPPRESS.getType()) &&
                        ClientTypeConstant.ANDROID.equals(clientType) &&
                        StringUtils.isNoneBlank(appVersion) &&
                        !VersionUtil.match(String.format(VersionUtil.SAAS_ANDROID_VERSION, "5.6.0"), appVersion)) {
                    proclamatRead.setRemindFlag(Boolean.FALSE);
                }
                if (notificationRules.equals(NotificationRulesEnum.REPEAT_WITH_FORCE_VIEW.getType())) {
                    proclamatRead.setRemindFlag(Boolean.FALSE);
                }
                proclamatInserts.add(proclamatRead);
            }
        }
        params.put("list", proclamatInserts);
        params.put("updateList", proclamatUpdates);
        if (CollectionUtils.isNotEmpty(proclamatInserts)) {
            batchInsert(params);
        }
        if (CollectionUtils.isNotEmpty(proclamatUpdates)) {
            updateBatchReadOrDeleted(params);
        }
    }

    @Override
    public void updateBatchReadOrDeleted(Map<String, Object> params) {
        proclamatReadDao.updateBatchReadOrDeleted(params);
    }

    @Override
    public void batchInsert(Map<String, Object> params){
        proclamatReadDao.batchInsert(params);
    }

    @Override
    @Transactional
    public void deleteByProclamatIds(List<Long> list) {
        proclamatReadDao.deleteByProclamatIds(list);
    }

    @Override
    public List<Long> getByUser(Map<String, Object> params) {
        return proclamatReadDao.getByUser(params);
    }

    @Override
    public void updateReadAll(TokenUser user, ProclamationReadReq readReq) {
        Map<String, Object> params = new HashMap<>();
        params.put("fkId", user.getUserId());
        params.put("fkIdType", FkIdType.fromUserType(user.getUserType()));

        params.put("platform", readReq.getPlatform());
        params.put("publishFlag", YesOrNoConstant.YES);
        params.put("deleted", YesOrNoConstant.NO);
        List<Proclamat> list = proclamatDao.getList(params);
        List<Long> proclamatIds = list.stream().map(Proclamat::getProclamatId).collect(Collectors.toList());

        List<ProclamatRead> proList = getListByUser(params);
        //用户是否存在这条数据,如果存在，进行更新，否则插入
        List<Long> existIds = proList.stream()
                .map(ProclamatRead::getProclamatId)
                .collect(Collectors.toList());

        List<ProclamatRead> proclamatInserts = new ArrayList<>();
        List<ProclamatRead> proclamatUpdates = new ArrayList<>();

        for (Long proclamatId : proclamatIds) {
            if (existIds.contains(proclamatId)) {
                proclamatUpdates.add(new ProclamatRead(proclamatId, user.getUserId(), FkIdType.fromUserType(user.getUserType()), Boolean.TRUE, null,null));
                params.put("readFlag", Boolean.TRUE);
                params.put("disabled", null);
                params.put("remindFlag", null);
            } else {
                proclamatInserts.add(new ProclamatRead(proclamatId, user.getUserId(), FkIdType.fromUserType(user.getUserType()), Boolean.TRUE, Boolean.FALSE, Boolean.TRUE));
                params.put("readFlag", Boolean.TRUE);
                params.put("disabled", Boolean.FALSE);
                params.put("remindFlag", Boolean.TRUE);
            }
        }
        params.put("list", proclamatInserts);
        params.put("updateList", proclamatUpdates);
        if (CollectionUtils.isNotEmpty(proclamatInserts)) {
            batchInsert(params);
        }
        if (CollectionUtils.isNotEmpty(proclamatUpdates)) {
            updateBatchReadOrDeleted(params);
        }
    }

    @Override
    public List<ProclamatRead> getListByUser(Map<String, Object> params){
        return proclamatReadDao.getListByUser(params);
    }


    @Override
    public void deleteUserMsg(TokenUser user, List<Long> proclamatIds) {
        Map<String, Object> params = new HashMap<>();
        params.put("fkId", user.getUserId());
        params.put("fkIdType", FkIdType.fromUserType(user.getUserType()));
        params.put("proclamatIds", proclamatIds);

        List<ProclamatRead> proList = getList(params);
        //用户是否存在这条数据,如果存在，删除时进行更新，否则插入
        List<Long> existIds = proList.stream()
                .map(ProclamatRead::getProclamatId)
                .collect(Collectors.toList());

        List<ProclamatRead> proclamatInserts = new ArrayList<>();
        List<ProclamatRead> proclamatUpdates = new ArrayList<>();

        for (Long proclamatId : proclamatIds) {
            if (existIds.contains(proclamatId)) {
                proclamatUpdates.add(new ProclamatRead(proclamatId, user.getUserId(), FkIdType.fromUserType(user.getUserType()), null, Boolean.TRUE, null));
                params.put("readFlag", null);
                params.put("disabled", Boolean.TRUE);
                params.put("remindFlag", null);
            } else {
                proclamatInserts.add(new ProclamatRead(proclamatId, user.getUserId(), FkIdType.fromUserType(user.getUserType()), Boolean.FALSE, Boolean.TRUE, Boolean.TRUE));
                params.put("readFlag", Boolean.FALSE);
                params.put("disabled", Boolean.TRUE);
                params.put("remindFlag", Boolean.TRUE);
            }
        }
        params.put("list", proclamatInserts);
        params.put("updateList", proclamatUpdates);
        if (CollectionUtils.isNotEmpty(proclamatInserts)) {
            batchInsert(params);
        }
        if (CollectionUtils.isNotEmpty(proclamatUpdates)) {
            updateBatchReadOrDeleted(params);
        }
    }

    @Override
    public void cancelRemind(TokenUser user, Long proclamatId) {
        Map<String, Object> params = new HashMap<>();
        params.put("fkId", user.getUserId());
        params.put("fkIdType", FkIdType.fromUserType(user.getUserType()));
        params.put("proclamatId", proclamatId);

        ProclamatRead proclamatRead = selectByProclamatId(params);
        //用户是否存在这条数据,如果存在，进行更新，否则插入

        List<ProclamatRead> proclamatInserts = new ArrayList<>();
        List<ProclamatRead> proclamatUpdates = new ArrayList<>();

        if (Objects.nonNull(proclamatRead)) {
            proclamatUpdates.add(new ProclamatRead(proclamatId, user.getUserId(), FkIdType.fromUserType(user.getUserType()), null, null, Boolean.FALSE));
            params.put("readFlag", null);
            params.put("disabled", null);
            params.put("remindFlag", Boolean.FALSE);
        } else {
            proclamatInserts.add(new ProclamatRead(proclamatId, user.getUserId(), FkIdType.fromUserType(user.getUserType()), Boolean.FALSE, Boolean.FALSE, Boolean.FALSE));
            params.put("readFlag", Boolean.FALSE);
            params.put("disabled", Boolean.FALSE);
            params.put("remindFlag", Boolean.FALSE);
        }

        params.put("list", proclamatInserts);
        params.put("updateList", proclamatUpdates);
        if (CollectionUtils.isNotEmpty(proclamatInserts)) {
            batchInsert(params);
        }
        if (CollectionUtils.isNotEmpty(proclamatUpdates)) {
            updateBatchReadOrDeleted(params);
        }
    }
}