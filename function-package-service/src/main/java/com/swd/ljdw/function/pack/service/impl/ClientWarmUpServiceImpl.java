package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.constant.ActivityConstant;
import com.swd.ljdw.function.pack.constant.CustomPackageTypeConstant;
import com.swd.ljdw.function.pack.constant.YseOrNoConstant;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackage;
import com.swd.ljdw.function.pack.entity.pojo.activity.*;
import com.swd.ljdw.function.pack.entity.pojo.activity.vo.GetActivityPopupVO;
import com.swd.ljdw.function.pack.entity.pojo.activity.vo.ListLabelVO;
import com.swd.ljdw.function.pack.entity.pojo.activity.vo.MenuButtonIconVO;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientOrder;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.VirtualOrderDTO;
import com.swd.ljdw.function.pack.entity.pojo.phone.ClientUserRelate;
import com.swd.ljdw.function.pack.entity.pojo.user.ToClientUser;
import com.swd.ljdw.function.pack.service.*;
import com.swd.ljdw.function.pack.service.common.*;
import com.swd.ljdw.function.pack.service.feign.ClientFriendsInviteService;
import com.swd.ljdw.function.pack.service.feign.ClientUserCarBoundService;
import com.swd.ljdw.function.pack.service.feign.ClientUserRelateService;
import com.swd.ljdw.function.pack.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author yanzu
 * @description 活动预热
 * @create 2023-10-13 09:45
 **/
@Service
@Slf4j
public class ClientWarmUpServiceImpl implements ClientWarmUpService {

    @Autowired
    private ClientOrderService clientOrderService;

    @Autowired
    private ClientPackageService clientPackageService;

    @Autowired
    private ClientPayService clientPayService;

    @Autowired
    private ClientFriendsInviteService clientFriendsInviteService;

    @Autowired
    private IPopUpWindowService popUpWindowService;

    @Autowired
    private IBuriedSceneService buriedSceneService;

    @Autowired
    private ClientUserRelateService clientUserRelateService;

    @Autowired
    private IActivityService activityService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private IButtonService buttonService;

    @Autowired
    private ILabelService labelService;

    @Autowired
    private ClientOrderServiceImpl orderServiceImpl;

    @Autowired
    private ClientUserCarBoundService clientUserCarBoundService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startActivity(ToClientUser user) {
        Activity activity = activityService.selectActiviting();
        if (Objects.isNull(activity)){
            return;
        }
        Long activityId = activity.getId();
        if (ActivityConstant.WARM_UP_ACTIVITY_ID.compareTo(activityId) == 0){
            startWarmUpActivity(user,activity);
        }
    }

    private void startWarmUpActivity(ToClientUser user, Activity activity) {
        //用户是否符合开始活动
        Integer flag = checkUserStartActivity(user,activity);
        if (ActivityConstant.WARM_UP_OLD_USER.compareTo(flag) != 0
        && ActivityConstant.WARM_UP_INVITED_USER.compareTo(flag)!= 0){
            return;
        }
        //获取活动的套餐
        String packageName = ActivityConstant.WARM_UP_PACKAGE;
        List<ClientPackage> clientPackages = clientPackageService.selectCustomPackageByConditions(packageName, null, null, CustomPackageTypeConstant.FREE_OF_CHARGE);
        if (CollUtil.isEmpty(clientPackages) || clientPackages.size() > 1){
            log.info("获取活动套餐异常");
            return;
        }
        //创建虚拟订单
        //套餐日志
        ClientPackage pack = clientPackages.get(0);
        Long packageLogId = clientPayService.saveVirtualOrderPackageLog(pack);
        //生成虚拟订单
        String imei = user.getImei();
        Long userId = user.getUserId();
        ClientUserRelate userRelate = clientUserRelateService.selectByUserIdAndTargetUserId(userId, userId);
        Long deviceId = userRelate.getDeviceId();
        List<String> imeis = new ArrayList<>();
        imeis.add(imei);
        Map<String, Long> maps = new HashMap<>(16);
        maps.put(imei,deviceId);
        VirtualOrderDTO virtualOrderDTO = clientOrderService.generateVirtualOrder(imeis, pack.getPackId(), maps, packageLogId, pack);
        //发货
        List<String> busTradeNos = virtualOrderDTO.getBusTradeNos();
        clientPayService.ship(busTradeNos.get(0));
        //更新缓存
        updateRedis(flag,user);
        log.info("用户{}成功参与预热活动",user.getUserId());
    }

    private void updateRedis(Integer flag, ToClientUser user) {
        Long userId = user.getUserId();
        //标识用户已参与,活动到期时间
        Date now = DateTimeUtil.getUTCDate();
        DateTime expireTime = DateUtil.date(now).offset(DateField.DAY_OF_MONTH, 7);
        String expireTimeStr = DateTimeUtil.dateTimeToString(expireTime);
        DateTime noDisplayLabelTime = DateUtil.date(now).offset(DateField.DAY_OF_MONTH, 10);
        String noDisplayLabelTimeStr = DateTimeUtil.dateTimeToString(noDisplayLabelTime);
        String clientActivityKey = RedisUtil.getClientActivityKey(userId);
        //十天后过期
        redisService.expire(clientActivityKey,10, TimeUnit.DAYS);
        redisService.set(clientActivityKey,RedisConstant.WARM_UP_START,String.valueOf(YseOrNoConstant.YES));
        redisService.set(clientActivityKey,RedisConstant.WARM_UP_START_TIME,DateUtil.date(now).toString());
        redisService.set(clientActivityKey,RedisConstant.WARM_UP_EXPIRE_TIME,expireTimeStr);
        redisService.set(clientActivityKey,RedisConstant.WARM_UP_USER_TYPE,String.valueOf(flag));
        redisService.set(clientActivityKey,RedisConstant.WARM_UP_NO_DISPLAY_LABEL_TIME,noDisplayLabelTimeStr);
        redisService.expire(clientActivityKey,10, TimeUnit.DAYS);
    }

    private Boolean isActiviting(Activity activity) {
        if (Objects.isNull(activity)){
            return Boolean.FALSE;
        }
        Date now = DateTimeUtil.getUTCDate();
        Date startTime = activity.getStartTime();
        Date endTime = activity.getEndTime();
        return DateUtil.isIn(now, startTime, endTime);
    }

    private Integer checkUserStartActivity(ToClientUser user, Activity activity) {
        //是否已经参与活动
        Boolean isJoin = isJoinedActivity(user);
        if (isJoin){
            log.info("用户 {} 已参与活动，不能重复参与",user.getUserId());
            return ActivityConstant.WARM_UP_NOT_TARGET;
        }
        //活动期间内受邀注册的新用户
        Boolean isInvited = isInvited(user,activity);
        if (!isInvited){
            log.info("用户 {} 不是活动期间内受邀注册的新用户，不能参与此活动",user.getUserId());
        }else {
            return ActivityConstant.WARM_UP_INVITED_USER;
        }
        //注册满30天的设备用户
        Boolean isExceed = isRegisterExceedFifteenDay(user);
        if (!isExceed){
            log.info("用户 {} 未注册满30天，不能参与此活动",user.getUserId());
        }else {
            return ActivityConstant.WARM_UP_OLD_USER;
        }
        return ActivityConstant.WARM_UP_NOT_TARGET;
    }

    private Boolean isInvited(ToClientUser user, Activity activity) {
        String createTime = user.getCreateTime();
        DateTime time = DateUtil.parse(createTime, "yyyy-MM-dd HH:mm:ss");
        Date startTime = activity.getStartTime();
        Date endTime = activity.getEndTime();
        boolean in = DateUtil.isIn(time, startTime, endTime);
        Long userId = user.getUserId();
        Long count = clientFriendsInviteService.selectBySenderId(userId);
        if (Objects.isNull(count) || count.compareTo(0L) == 0){
            log.info("用户 {} 不是受邀用户，不能参与此活动",userId);
            return Boolean.FALSE;
        }
        if (in && count>0){
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    private Boolean isRegisterExceedFifteenDay(ToClientUser user) {
        List<Long> carIds = clientUserCarBoundService.getCarIdsByUserId(user.getUserId());
        if (CollUtil.isEmpty(carIds)){
            return Boolean.TRUE;
        }else {
            String createTime = user.getCreateTime();
            DateTime time = DateUtil.parse(createTime, "yyyy-MM-dd HH:mm:ss");
            Date now = DateTimeUtil.getUTCDate();
            DateTime offset = time.offset(DateField.DAY_OF_YEAR, 30);
            if (now.after(offset)){
                return Boolean.TRUE;
            }
        }
        return Boolean.FALSE;
    }

    private Boolean isJoinedActivity(ToClientUser user) {
        String clientActivityKey = RedisUtil.getClientActivityKey(user.getUserId());
        //判断是否已有活动套餐订单
        ClientUserRelate userRelate = clientUserRelateService.selectByUserIdAndTargetUserId(user.getUserId(), user.getUserId());
        Long deviceId = userRelate.getDeviceId();
        Long orderId = clientOrderService.selectOrderByPackageName(deviceId,ActivityConstant.WARM_UP_PACKAGE);
        if (Objects.nonNull(orderId)){
            return Boolean.TRUE;
        }
        String value = redisService.get(clientActivityKey, RedisConstant.WARM_UP_START);
        if (StrUtil.isEmpty(value) || String.valueOf(YseOrNoConstant.NO).equals(value)){
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    @Override
    public GetActivityPopupVO getActivityPopup(ToClientUser user) {
        Long activityId = ActivityConstant.WARM_UP_ACTIVITY_ID;
        Activity activity = activityService.getById(activityId);
        Date now = DateTimeUtil.getUTCDate();
        String clientActivityKey = RedisUtil.getClientActivityKey(user.getUserId());
        String expireTimeStr = redisService.get(clientActivityKey, RedisConstant.WARM_UP_EXPIRE_TIME);
        if (StrUtil.isEmpty(expireTimeStr)){
            return null;
        }
        DateTime expireTime = DateUtil.parse(expireTimeStr, "yyyy-MM-dd HH:mm:ss");
        PopUpWindow popUpWindow = null;
        if (now.before(expireTime)){
            //免费体验弹窗
            if (ActivityConstant.WARM_UP_ACTIVITY_ID.compareTo(activityId) == 0){
                popUpWindow = freeWindow(user,activity);
            }
        }else {
            popUpWindow = expireWindow(user,ActivityConstant.WARM_UP_ACTIVITY_ID,expireTime);
        }
        if (Objects.isNull(popUpWindow)){
            return null;
        }
        return buildActivityPopupVo(popUpWindow,activityId);
    }

    private GetActivityPopupVO buildActivityPopupVo(PopUpWindow popUpWindow, Long activityId) {
        GetActivityPopupVO activityPopupVo = GetActivityPopupVO.builder()
                .popupId(popUpWindow.getWindowType())
                .imgUrl(popUpWindow.getImgUrl())
                .clickEvent(popUpWindow.getClickBehavior())
                .h5Url(popUpWindow.getH5Url())
                .isShowNoPopupButton(popUpWindow.getIsShowNopopupbutton())
                .isPopupOnce(popUpWindow.getIsPopupOnce())
                .isNoLongerPopupWhenClick(popUpWindow.getIsNolongerpopupWhenclick())
                .build();
        BuriedScene buriedScene = buriedSceneService.selectScene(activityId,ActivityConstant.LAYOUT_TYPE_WINDOW,popUpWindow.getWindowType());
        if (Objects.nonNull(buriedScene)){
            activityPopupVo.setBuriedScene(buriedScene.getBuriedScene());
        }
        return activityPopupVo;
    }

    private PopUpWindow expireWindow(ToClientUser user, Long activityId, DateTime expireTime) {
        Date now = DateTimeUtil.getUTCDate();
        String clientActivityKey = RedisUtil.getClientActivityKey(user.getUserId());
        String expireWindow = redisService.get(clientActivityKey, RedisConstant.WARM_UP_EXPIRE_WINDOW);
        if (StrUtil.isNotEmpty(expireWindow) && String.valueOf(YseOrNoConstant.YES).equals(expireWindow)){
            return null;
        }
        String noDisPlayTimeStr = redisService.get(clientActivityKey, RedisConstant.WARM_UP_NO_DISPLAY_LABEL_TIME);
        if (Objects.isNull(noDisPlayTimeStr)){
            return null;
        }
        DateTime noDisPlayTime = DateUtil.parse(noDisPlayTimeStr, "yyyy-MM-dd HH:mm:ss");
        boolean isIn = DateUtil.isIn(now, expireTime, noDisPlayTime);
        if (!isIn){
            return null;
        }
        Integer warmUpFreeWindow = ActivityConstant.WARM_UP_EXPIRE_WINDOW;
        PopUpWindow popUpWindow = popUpWindowService.selectWindow(warmUpFreeWindow, activityId);
        //更新缓存
        redisService.set(clientActivityKey,RedisConstant.WARM_UP_EXPIRE_WINDOW, String.valueOf(YseOrNoConstant.YES));
        return popUpWindow;
    }

    private PopUpWindow freeWindow(ToClientUser user, Activity activity) {
        Date now = DateTimeUtil.getUTCDate();
        Long activityId = activity.getId();
        String clientActivityKey = RedisUtil.getClientActivityKey(user.getUserId());
        String closeWindow = redisService.get(clientActivityKey, RedisConstant.WARM_UP_CLOSE_ACTIVITY_WINDOW);
        if (StrUtil.isNotEmpty(closeWindow) && String.valueOf(YseOrNoConstant.YES).equals(closeWindow)){
            return null;
        }
        String value = redisService.get(clientActivityKey, RedisConstant.WARM_UP_START);
        if (StrUtil.isEmpty(value) || String.valueOf(YseOrNoConstant.NO).equals(value)){
            return null;
        }
        String openAppTime = redisService.get(clientActivityKey, RedisConstant.WARM_UP_OPEN_APP_TIME);
        if (StrUtil.isNotEmpty(openAppTime)){
            DateTime time = DateUtil.parse(openAppTime, "yyyy-MM-dd HH:mm:ss");
            time = time.offset(DateField.HOUR, 24);
            if (now.before(time)){
                return null;
            }
        }
        Integer warmUpFreeWindow = ActivityConstant.WARM_UP_FREE_WINDOW;
        PopUpWindow popUpWindow = popUpWindowService.selectWindow(warmUpFreeWindow, activityId);
        //更新弹出时间
        redisService.set(clientActivityKey,RedisConstant.WARM_UP_OPEN_APP_TIME, DateTimeUtil.dateTimeToString(now));
        return popUpWindow;
    }

    @Override
    public void noLongerPopup(ToClientUser user, Integer popupId) {
        Activity activity = activityService.selectActiviting();
        if (Objects.nonNull(activity)){
            Long activityId = activity.getId();
            if (ActivityConstant.WARM_UP_ACTIVITY_ID.compareTo(activityId) == 0){
                noLongerPopupWarmUp(user,popupId);
            }
        }
    }

    private void noLongerPopupWarmUp(ToClientUser user, Integer popupId) {
        if (ActivityConstant.WARM_UP_FREE_WINDOW.compareTo(popupId) == 0){
            String clientActivityKey = RedisUtil.getClientActivityKey(user.getUserId());
            //不再弹窗
            redisService.set(clientActivityKey,RedisConstant.WARM_UP_CLOSE_ACTIVITY_WINDOW, String.valueOf(YseOrNoConstant.YES));
        }
    }

    @Override
    public List<MenuButtonIconVO> getMenuButtonIcon(ToClientUser user) {
        String clientActivityKey = RedisUtil.getClientActivityKey(user.getUserId());
        // 判断缓存是否过期
        Map<String, String> allParams = redisService.getAll(clientActivityKey);
        if(CollectionUtils.isEmpty(allParams)){
            return Collections.emptyList();
        }
        // 用户类型 1.老用户 2.活动受邀用户
        String warmUpUserType = redisService.get(clientActivityKey, RedisConstant.WARM_UP_USER_TYPE);
        if(ActivityConstant.WARM_UP_NOT_TARGET.equals(Integer.valueOf(warmUpUserType))){
            return Collections.emptyList();
        }
        // 获取用户开启活动时间
        Date currentTime = DateTimeUtil.getUTCDate();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date warmUpExpireTime;
        Date warmUpNoDisplayLabelTime;
        try {
            warmUpExpireTime = sdf.parse(redisService.get(clientActivityKey, RedisConstant.WARM_UP_EXPIRE_TIME));
            warmUpNoDisplayLabelTime = sdf.parse(redisService.get(clientActivityKey, RedisConstant.WARM_UP_NO_DISPLAY_LABEL_TIME));
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        Long buttonId = ActivityConstant.WARM_UP_BUTTON_7_DAYS_FREE;
        // 判断活动是否过期
        int expired = currentTime.compareTo(warmUpExpireTime);
        // 受邀用户
        if(ActivityConstant.WARM_UP_INVITED_USER.equals(Integer.valueOf(warmUpUserType))){
            if (expired > 0){
                int res = warmUpNoDisplayLabelTime.compareTo(currentTime);
                LambdaUpdateWrapper<ClientOrder> queryWrapper = Wrappers.lambdaUpdate(ClientOrder.class);
                queryWrapper.gt(ClientOrder::getCreateTime,warmUpExpireTime)
                        .lt(ClientOrder::getCreateTime,warmUpNoDisplayLabelTime)
                        .eq(ClientOrder::getPayUserId,user.getUserId())
                        .eq(ClientOrder::getStatus,1);
                List<ClientOrder> list = orderServiceImpl.list(queryWrapper);
                if(list.size() > 0){
                    log.info("已购买过折扣套餐！");
                    return Collections.emptyList();
                }
                if (res > 0){
                    buttonId = ActivityConstant.WARM_UP_BUTTON_DISCOUNT;
                }
            }
        }
        // 老用户
        if(ActivityConstant.WARM_UP_OLD_USER.equals(Integer.valueOf(warmUpUserType))){
            if (expired > 0){
                return Collections.emptyList();
            }
        }
        LambdaQueryWrapper<Button> queryWrap = Wrappers.lambdaQuery(Button.class)
                .eq(Button::getId,buttonId);
        List<Button> buttonList = buttonService.list(queryWrap);
        ArrayList<MenuButtonIconVO> menuButtonIconVOS = new ArrayList<>();
        buttonList.stream().forEach(item->{
            MenuButtonIconVO menuButtonIconVO = new MenuButtonIconVO();
            menuButtonIconVO.setImgUrl(item.getButtonimgUrl());
            menuButtonIconVO.setButtonId(item.getButtonType());
            menuButtonIconVOS.add(menuButtonIconVO);
        });
        return menuButtonIconVOS;
    }

    @Override
    public List<ListLabelVO> getListLabel(ToClientUser user) {
        String clientActivityKey = RedisUtil.getClientActivityKey(user.getUserId());
        // 判断缓存是否过期
        Map<String, String> allParams = redisService.getAll(clientActivityKey);
        if(CollectionUtils.isEmpty(allParams)){
            return Collections.emptyList();
        }
        // 用户类型 1.老用户 2.活动受邀用户
        String warmUpUserType = redisService.get(clientActivityKey, RedisConstant.WARM_UP_USER_TYPE);
        if(ActivityConstant.WARM_UP_NOT_TARGET.equals(warmUpUserType)){
            return Collections.emptyList();
        }

        // 获取当前时间
        Date currentTime = DateTimeUtil.getUTCDate();
        String warmUpExpireTime = redisService.get(clientActivityKey, RedisConstant.WARM_UP_EXPIRE_TIME);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date expireTime;
        try {
            expireTime = sdf.parse(warmUpExpireTime);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }

        if (currentTime.compareTo(expireTime) > 0){
            return Collections.emptyList();
        }

        LambdaQueryWrapper<Label> queryWrapper = Wrappers.lambdaQuery(Label.class).in(Label::getActivityId, ActivityConstant.WARM_UP_ACTIVITY_ID);
        List<Label> labelList = labelService.list(queryWrapper);
        ArrayList<ListLabelVO> menuButtonIconVOS = new ArrayList<>();
        labelList.stream().forEach(item->{
            ListLabelVO listLabelVO = new ListLabelVO();
            listLabelVO.setImgUrl(item.getLabelimgUrl());
            listLabelVO.setRowId(item.getRowType());
            menuButtonIconVOS.add(listLabelVO);
        });
        return menuButtonIconVOS;
    }

    @Override
    public Long countdown() {
        Activity activity = activityService.selectActiviting();
        if (Objects.nonNull(activity)){
            return activity.getEndTime().getTime();
        }
        return null;
    }
}
