package com.swd.ljdw.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.SysConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.convertor.EnterpriseConvertor;
import com.swd.ljdw.user.entity.pojo.Proclamat;
import com.swd.ljdw.user.entity.pojo.ProclamatRead;
import com.swd.ljdw.user.entity.pojo.ProclamatRecipients;
import com.swd.ljdw.user.entity.pojo.query.ProclamatReq;
import com.swd.ljdw.user.entity.vo.EnterpriseVo;
import com.swd.ljdw.user.enums.NotificationRulesEnum;
import com.swd.ljdw.user.enums.NotificationScopeEnum;
import com.swd.ljdw.user.mapper.core.ProclamatDao;
import com.swd.ljdw.user.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import com.swd.ljdw.user.service.ProclamatPushService;
import com.swd.ljdw.user.service.ProclamatReadService;
import com.swd.ljdw.user.service.ProclamatService;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 *
 *
 * @author saiuna
 * @date 2020-12-18 15:19:19
 */
@Slf4j
@Service("proclamatService")
public class ProclamatServiceImpl implements ProclamatService {

    @Autowired
    private ProclamatDao proclamatDao;

    @Autowired
    private ProclamatReadService proclamatReadService;

    @Autowired
    private ProclamatRecipientsService proclamatRecipientsService;

    @Autowired
    private EnterpriseService enterpriseService;

    @Autowired
    private EmployeeService employeeService;

    @Value("${oss.accessEndpoint}")
    private String DEMO_ACCESS_ENDPOINT;

    @Value("${spring.profiles.active}")
    private String proFilesActive;

    @Autowired
    private ProclamatPushService proclamatPushService;

    /**
     * 获取列表
     * @author saiuna
     * @date 2020-12-18 15:19:19
     */
    @Override
    public List<Proclamat> getList(Map<String, Object> params){
        return proclamatDao.getList(params);
    }

    @Override
    public Integer getListCount(Map<String, Object> params) {
        return proclamatDao.getListCount(params);
    }


    @Override
    @Transactional
    public void update(Proclamat proclamat){
        Assert.notNull(proclamat.getProclamatId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(proclamat.getPlatform(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(proclamat.getNotificationRules(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(proclamat.getNotificationScope(), DetailedErrorType.PARAM_IS_NULL);
        Assert.isNotBank(proclamat.getEffectiveStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.isNotBank(proclamat.getEffectiveEndTime(), DetailedErrorType.PARAM_IS_NULL);
        if (proclamat.getTitle().length() > 100) {
            throw new BaseException(ErrorTranslateCode.TITLE_LENGTH_IS_TOO_LONG);
        }
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        if (DateTimeUtil.compare_date2(proclamat.getEffectiveEndTime(), utcNowTime)) {
            throw new BaseException(ErrorTranslateCode.PERIOD_INVALID);
        }
        if (proclamat.getNotificationScope().equals(NotificationScopeEnum.SPECIFIED_USERS.getType())) {
            List<Long> notificationRecipient = proclamat.getNotificationRecipient();
            Assert.notEmptyCollect(notificationRecipient, ErrorTranslateCode.NUMBER_OF_CUSTOMERS_CANNOT_BE_0);
            if (notificationRecipient.size() > 2000) {
                throw new BaseException(ErrorTranslateCode.IMPORT_LIMIT_2000);
            }
        }

        proclamat.setUpdateTime(utcNowTime);
        proclamatDao.update(proclamat);

        proclamatRecipientsService.deleteByProclamationId(proclamat.getProclamatId());

        specifiedProclamationPublish(proclamat);

        if (BooleanUtils.isTrue(proclamat.getPublishFlag())) {
            proclamatPushService.schedulePushProclamat2App(proclamat);
        }
    }

    @Override
    public Proclamat selectById(Long proclamatId){
        return proclamatDao.selectById(proclamatId);
    }

    @Override
    @Transactional
    public void insert(Proclamat proclamat){
        TokenUser user = UserContextHolder.getCurrentUser().get();
        Assert.isNotBank(proclamat.getContent(), DetailedErrorType.PARAM_IS_NULL);
        Assert.isNotBank(proclamat.getTitle(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(proclamat.getNotificationRules(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(proclamat.getNotificationScope(), DetailedErrorType.PARAM_IS_NULL);
        if (Objects.isNull(proclamat.getPlatform())){
            throw new BaseException(ErrorTranslateCode.PLATFORM_NULL_ERROR);
        }
        if (StringUtils.isBlank(proclamat.getEffectiveStartTime()) || StringUtils.isBlank(proclamat.getEffectiveEndTime())){
            throw new BaseException(ErrorTranslateCode.EFFECTIVE_TIME_ERROR);
        }

        String nowTime = DateTimeUtil.getUTCNowTime();
        if (proclamat.getTitle().length() > 100) {
            throw new BaseException(ErrorTranslateCode.TITLE_LENGTH_IS_TOO_LONG);
        }
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        if (DateTimeUtil.compare_date2(proclamat.getEffectiveEndTime(), utcNowTime)) {
            throw new BaseException(ErrorTranslateCode.PERIOD_INVALID);
        }
        if (proclamat.getNotificationScope().equals(NotificationScopeEnum.SPECIFIED_USERS.getType())) {
            List<Long> notificationRecipient = proclamat.getNotificationRecipient();
            Assert.notEmptyCollect(notificationRecipient, ErrorTranslateCode.NUMBER_OF_CUSTOMERS_CANNOT_BE_0);
            if (notificationRecipient.size() > 2000) {
                throw new BaseException(ErrorTranslateCode.IMPORT_LIMIT_2000);
            }
        }

        proclamat.setUserId(user.getUserId());
        proclamat.setUserName(user.getUserName());
        proclamat.setShowStatu(proclamat.getShowStatu() == null ? Boolean.TRUE : proclamat.getShowStatu());
        proclamat.setCreateTime(nowTime);
        proclamat.setUpdateTime(nowTime);
        if(proclamat.getProclamaType()==null){
            proclamat.setProclamaType(1);
        }
        proclamat.setDeleted(Boolean.FALSE);
        if (StringUtils.isBlank(proclamat.getPublishTime())) {
            proclamat.setPublishTime(null);
        }
        proclamatDao.insert(proclamat);

        specifiedProclamationPublish(proclamat);
        if (BooleanUtils.isTrue(proclamat.getPublishFlag())) {
            proclamatPushService.schedulePushProclamat2App(proclamat);
        }
    }

    private void specifiedProclamationPublish(Proclamat proclamat) {
        if (proclamat.getNotificationScope().equals(NotificationScopeEnum.SPECIFIED_USERS.getType())) {
            List<Long> notificationRecipient = proclamat.getNotificationRecipient();
            if (CollectionUtils.isEmpty(notificationRecipient)) {
                return;
            }

            // 分批异步处理，每批500条记录
            int batchSize = 500;
            for (int i = 0; i < notificationRecipient.size(); i += batchSize) {
                int endIndex = Math.min(i + batchSize, notificationRecipient.size());
                List<Long> batchRecipients = notificationRecipient.subList(i, endIndex);

                List<ProclamatRecipients> proclamationRecipients = batchRecipients.stream().map(recipient ->
                        new ProclamatRecipients(proclamat.getProclamatId(), recipient)
                ).collect(Collectors.toList());

                proclamatRecipientsService.saveBatch(proclamationRecipients);
            }
        }
    }


    @Override
    @Transactional
    public void removeByIds(Long[] asList) {
        List<Long> list = Arrays.asList(asList);
        proclamatDao.removeByIds(list);

        proclamatReadService.deleteByProclamatIds(list);
    }

    @Override
    public Integer getByUserListCount(Map<String, Object> map) {
        return null;
    }

    @Override
    public List<Proclamat> getByUserList(Map<String, Object> map) {
        return null;
    }

    @Override
    public Integer getUnReadCount(Map<String, Object> map) {
        int total = getTotal() - getReadCount(map);
        return total < 0?0:total;
    }

    @Override
    public Integer getTotal() {
        return proclamatDao.getTotal();
    }

    @Override
    public Integer getReadCount(Map<String, Object> map) {
        return proclamatDao.getReadCount(map);
    }

    @Override
    public Integer getReadUnDelCount(Map<String, Object> map) {
        return proclamatDao.getReadUnDelCount(map);
    }

    @Override
    public List<EnterpriseVo> getRecipient(List<String> employeeStrList) {
        List<String> employeeNameList = new ArrayList<>();
        for (int i = 1; i < employeeStrList.size(); i++) {
            String employeeStr = StringUtils.substringBefore(employeeStrList.get(i), ",");
            if (StringUtils.isNotBlank(employeeStr)) {
                employeeNameList.add(employeeStr);
            }
        }
        List<Long> enIdList = employeeService.getEntIdByUserNameList(employeeNameList);
        return EnterpriseConvertor.INSTANCE.toEnterpriseVoList(enterpriseService.getEnterpriseList(enIdList));
    }

    @Override
    public String getRecipientInfoExcelUrl(TokenUser tokenUser) {
        String fileName;
        if(SysConstant.PROFILE_ABROAD.equals(proFilesActive)){
            fileName = SysConstant.DEMO_ADD_CUSTOMER_EN;
        }else  {
            fileName = SysConstant.DEMO_ADD_CUSTOMER_CN;
        }
        return DEMO_ACCESS_ENDPOINT + "file/" + fileName;
    }

    @Override
    public Proclamat popUp(ProclamatReq req, TokenUser user) {
        Map<String, Object> map = BeanUtil.beanToMap(req);
        // tProclamat表参数
        map.put("showStatu", Boolean.TRUE);
        map.put("publishFlag", Boolean.TRUE);
        map.put("deleted", Boolean.FALSE);
        List<Proclamat> proclamats = proclamatDao.popUp(map);
        if (CollUtil.isEmpty(proclamats)) {
            return null;
        }
        List<Long> proclamatIds = proclamats.stream().map(Proclamat::getProclamatId).collect(Collectors.toList());
        // tProclamatRead表参数
        Map<String, Object> readMap = new HashMap<>();
        readMap.put("proclamatIds", proclamatIds);
        readMap.put("fkId", user.getUserId());
        readMap.put("fkIdType", FkIdType.fromUserType(user.getUserType()));
        List<ProclamatRead> readList = proclamatReadService.getList(readMap);

        // 无需提示或已删除
        List<Long> noRemindOrDeletedList = new ArrayList<>();

        for (ProclamatRead item : readList) {
            Long proclamatId = item.getProclamatId();
            if (Boolean.FALSE.equals(item.getRemindFlag()) || Boolean.TRUE.equals(item.getDisabled())) {
                noRemindOrDeletedList.add(proclamatId);
            }
        }

        List<Long> proclamationIdList = proclamatRecipientsService.selectByProclamationIdsAndEntId(proclamatIds, user.getEntId());

        for (Proclamat proclamat : proclamats) {
            Long proclamationId = proclamat.getProclamatId();
            Integer notificationScope = proclamat.getNotificationScope();
            Integer notificationRules = proclamat.getNotificationRules();
            if (noRemindOrDeletedList.contains(proclamationId)) {
                continue;
            }
            //指定用户公告配置表没有则不展示
            if (notificationScope.equals(NotificationScopeEnum.SPECIFIED_USERS.getType())
                    && (CollectionUtils.isEmpty(proclamationIdList) || !proclamationIdList.contains(proclamationId))) {
                continue;
            }
            if (notificationRules.equals(NotificationRulesEnum.ONLY_ONCE.getType())) {
                proclamatReadService.cancelRemind(user, proclamationId);
            }
            return proclamat;
        }

        return null;
    }

    @Override
    @Transactional
    public void publish(Long proclamatId) {
        Proclamat proclamat = proclamatDao.selectById(proclamatId);
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        if (DateTimeUtil.compare_date2(proclamat.getEffectiveEndTime(), utcNowTime)) {
            throw new BaseException(ErrorTranslateCode.PERIOD_INVALID);
        }
        proclamat.setPublishFlag(Boolean.TRUE);
        proclamat.setPublishTime(utcNowTime);
        proclamat.setUpdateTime(utcNowTime);
        proclamatDao.update(proclamat);

        specifiedProclamationPublish(proclamat);

        // 异步定时执行APP推送
        proclamatPushService.schedulePushProclamat2App(proclamat);
    }

    @Override
    public void deleteByIds(Long[] asList) {
        if (asList == null) {
            return;
        }
        List<Long> list = Arrays.asList(asList);

        Map<String, Object> claparams = new HashMap<>();
        claparams.put("deleted", Boolean.TRUE);
        claparams.put("list", list);
        proclamatDao.batchUpdate(claparams);
    }

}