package com.swd.ljdw.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.api.pojo.device.RemoteClientUserCarBoundQueryDto;
import com.swd.ljdw.api.pojo.user.userdto.GetPhoneByClientUserResDto;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.constant.ClientTypeConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.LoginLogMsg;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.JwtUtil;
import com.swd.ljdw.commons.util.MD5PasswordUtil;
import com.swd.ljdw.user.constant.*;
import com.swd.ljdw.user.constant.SceneTypeConstant;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.dto.mid.MachineTypeDto;
import com.swd.ljdw.user.entity.dto.mq.EmailPushDto;
import com.swd.ljdw.user.entity.pojo.*;
import com.swd.ljdw.user.entity.pojo.profit.ServiceProvider;
import com.swd.ljdw.user.entity.pojo.business.EmailUser;
import com.swd.ljdw.user.entity.pojo.phone.ClientUserRelate;
import com.swd.ljdw.user.entity.pojo.user.*;
import com.swd.ljdw.user.entity.pojo.profit.ServiceProviderDTO;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.ClientUserRelateDao;
import com.swd.ljdw.user.mapper.core.ToClientUserDao;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.service.ToClientUserService;
import com.swd.ljdw.user.service.mq.MQProducer;
import com.swd.ljdw.user.util.*;
import com.swd.ljdw.user.util.sms.AliyunSmsUtil;
import com.swd.ljdw.user.util.validator.ValidatorUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletRequest;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @Description C端APP-用户
 * @Author ZCone
 * @Since 2022/11/12 11:13
 */
@Slf4j
@Service
public class ToClientUserServiceImpl extends ServiceImpl<ToClientUserDao, ToClientUser> implements ToClientUserService {

    @Autowired
    private UserImageService userImageService;
    @Autowired
    private LoginLogService loginLogService;
    @Autowired
    private RedisService redisService;
//    @Autowired
//    private ToClientCarServiceDao toClientCarServiceDao;
    @Autowired
    private ToClientUserDao toClientUserDao;
    @Autowired
    private ToClientTokenService tokenService;
    @Autowired
    private CarService carService;
    @Autowired
    private ClientUserCarBoundService clientUserCarBoundService;
    @Autowired
    @Lazy
    private ClientCarServiceService clientCarServiceService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private ClientUserRelateDao clientUserRelateDao;

    @Autowired
    private UserService userService;

    @Autowired
    private IServiceProviderService serviceProviderService;

    @Autowired
    private MachineTypeService machineTypeService;


    @Autowired
    private MQProducer mqProducer;


    @Autowired
    private JointLoginCommonServiceImpl jointLoginCommonServiceImpl;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ToClientUser toClientLogin(ToClientLoginDto toClientLoginDto, HttpServletRequest request) {
        String name = toClientLoginDto.getName();
        String password = toClientLoginDto.getPassword();
        /** 时区秒数,相对于UTC时间 */
        Integer timeZoneSecond = toClientLoginDto.getTimeZoneSecond() == null ? 8 * 3600 : toClientLoginDto.getTimeZoneSecond();
        /** 语言，默认简体中文 */
        String lang = toClientLoginDto.getLang() == null ? "zh_CN" : toClientLoginDto.getLang();
        /** 登录日志 */
        String ip = request.getHeader("X-Real-IP");
        if (ip == null || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        String userAgent = request.getHeader("User-Agent") == null ? "" : request.getHeader("User-Agent");

        ToClientUser toClientUser;
        /** 判断是C端用户还是单车 */
        Boolean isImei = ImeiUtil.isImei(name);
        /** 是否是国际版（0.否，1.是） */
        Integer abroad = toClientLoginDto.getAbroad();
        if (isImei && Objects.equals(abroad, 0)) {
            //设备号登录
            toClientUser = carLoginStructure(name, password);
        } else if (isImei && Objects.equals(abroad, 1)) {
            // 国际版不支持设备号登录
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        } else {
            // 手机号或邮箱登录
            toClientUser = userLoginStructure(name, password, timeZoneSecond, lang);
        }
        log.info("[" + name + "]登陆成功");

        // 设置第三方登录信息
        jointLoginCommonServiceImpl.setExternalAccountInfo(toClientUser);

        /** 设置时区秒数和语言 */
        toClientUser.setTimeZone(timeZoneSecond);
        toClientUser.setLang(lang);
        /** 查询用户头像信息 */
        UserImage userImage = userImageService.getByTypeAndId(toClientUser.getUserType(), toClientUser.getUserId());
        if (userImage != null) {
            toClientUser.setImageUrl(userImage.getImageId());
        }
        /** 生成token */
        TokenUser tokenUser = BeanUtil.copyToEntityIgnoreNull(toClientUser, TokenUser.class);
        tokenUser.setBuzType(UserConstant.USER_BUZ_TOC);
        tokenUser.setClientType(ClientTypeConstant.getClientType(request));
        String jwtToken = JwtUtil.createJWT(JacksonUtils.getBeanToJson(tokenUser));
        toClientUser.setToken(jwtToken);
        /** 放到内存中  */
        tokenService.setToClientUser(jwtToken, toClientUser);

        String mapStatus = redisService.get(RedisConstant.MAP_STATUS);
        toClientUser.setMapStatus(mapStatus != null ? mapStatus : MapConstant.MAPSTATUS_YES);

        /** 登陆日志 */
        LoginLogMsg loginLog = new LoginLogMsg();
        loginLog.setFkIdType(FkIdType.fromUserType(toClientUser.getUserType()));
        loginLog.setFkId(toClientUser.getUserId());
        loginLog.setIp(ip);
        loginLog.setAgent(userAgent);
        loginLog.setEntId(toClientUser.getEntId());
        loginLogService.insert(loginLog);
        return toClientUser;
    }

    /**
     * 设备imei登录构造用户
     * @param name 登录imei
     * @param password 密码
     * @return ToClientUser
     */
    private ToClientUser carLoginStructure(String name, String password) {
        CarDto car = carService.getByImei(name);
        // 校验密码
        if (Objects.isNull(car) || !Objects.equals(MD5PasswordUtil.MD5(password), car.getPassword())) {
            throw new BaseException(DetailedErrorType.LOGIN_ERROR);
        }
        if (Objects.nonNull(car.getImeiLoginFlag()) && !car.getImeiLoginFlag()) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        // 校验设备是否属于C端
        ToClientCarServiceVo carService = clientCarServiceService.getByCarId(car.getCarId());
        if (Objects.isNull(carService)) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        Long carId = car.getCarId();

        ToClientUser toClientUser = ToClientUser
                .builder()
                .userId(carId)
                .userType(UserConstant.USER_TYPE_CAR)
                .entId(car.getUserId())
                .userName(car.getImei())
                .nickName(car.getMachineName())
                .password(car.getPassword())
                .carId(carId)
                .build();
        return toClientUser;
    }

    public static void main(String[] args) {
        System.out.println(MD5PasswordUtil.MD5("049992"));
    }

    /**
     * C端手机用户登录构造用户
     * @param name 登录imei
     * @param password 密码
     * @return ToClientUser
     */
    private ToClientUser userLoginStructure(String name, String password, Integer timeZoneSecond, String lang) {
        ToClientUser toClientUser = getByUserName(name);
        if (Objects.isNull(toClientUser)) {
            throw new BaseException(DetailedErrorType.LOGIN_ERROR);
        }
        // 校验密码
        if (!Objects.equals(MD5PasswordUtil.MD5(password), toClientUser.getPassword())) {
            throw new BaseException(DetailedErrorType.LOGIN_ERROR);
        }
        // 增加用户是否停用判断
        if (toClientUser.getStatus() != null && Objects.equals(toClientUser.getStatus(), YesOrNoConstant.YES)){
            throw new BaseException(DetailedErrorType.USER_DISABLE);
        }
        // 更新时区和语言
        toClientUser.setTimeZone(timeZoneSecond);
        toClientUser.setLang(LangConstant.getLanCode(lang));
        this.updateTimeAndLang(toClientUser);

        List<Long> boundCarIds = clientUserCarBoundService.getCarIdsByUserId(toClientUser.getUserId());
        if (CollUtil.isNotEmpty(boundCarIds)) {
            // 获取一台绑定的设备用作app首页展示
            toClientUser.setCarId(boundCarIds.get(0));
        }
        //获取手机设备对应的imei
        Device device = deviceService.selectPhoneByUserId(toClientUser.getUserId());
        if(Objects.nonNull(device)){
            toClientUser.setImei(device.getImei());
        }
        return toClientUser;
    }

    @Override
    public void sendSmsMsg(ToClientSmsDto smsDto) {
        String uuid = smsDto.getUuid();
        String phone = smsDto.getPhone();
        // 一个手机号，一分钟内仅能获取一次短信验证码
        String cachePhone = redisService.get(RedisConstant.getSmsCodeKey(phone));
        if (StringUtil.isNotBlank(cachePhone)) {
            throw new BaseException(DetailedErrorType.FREQUENT_OPERATIONS);
        }
        // 一个手机号，一天仅能最多获取10条验证码
        String sendCount = redisService.get(RedisConstant.getSmsCodeCountKey(DateTimeUtil.getNowTimeyyyyMMdd(), phone));
        if (StringUtil.isNotBlank(sendCount) && Integer.parseInt(sendCount) > 10) {
            throw new BaseException(DetailedErrorType.FREQUENT_OPERATIONS);
        }
        // 发送短信获取验证码
        String verificationCode = AliyunSmsUtil.pushSmsMsg(phone);
        if (StringUtil.isBlank(verificationCode)) {
            throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
        }
        try {
            // 短信验证码有效期30分钟
            redisService.setAndLockIfAbsent(RedisConstant.getSmsUuidKey(uuid, phone), verificationCode, 30, TimeUnit.MINUTES);
            // 单个手机号获取验证码保存1分钟
            redisService.setAndLockIfAbsent(RedisConstant.getSmsCodeKey(phone), phone, 1, TimeUnit.MINUTES);
            // 添加一次请求次数
            redisService.increOne(RedisConstant.getSmsCodeCountKey(DateTimeUtil.getNowTimeyyyyMMdd(), phone));
        } catch (Exception e) {
            log.error("redis操作出现问题：" + e);
            throw new BaseException(SourceErrorType.SERVICE);
        }
    }

    @Override
    public EmailUser sendEmailMsg(ToClientEmailDto toClientEmailDto, String lang) {
        String uuid = toClientEmailDto.getUuid();
        String email = toClientEmailDto.getEmail();
        //校验邮箱是否合法
        if (!ValidatorUtils.isEmail(email)){
            throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
        }
        // 设置收件人
        ToClientUser toClientUser = getByUserName(email);
        String name = "";
        if (toClientUser != null) {
            name = toClientUser.getNickName();
        }
        // 生成redis缓存key
        String emailCodeKey = RedisConstant.getEmailCodeKey(email);
        String emailUuidKey = RedisConstant.getEmailUuidKey(email, uuid);
        // 如果缓存里有验证码就删除
        if(null != redisService.get(emailUuidKey)){
            redisService.del(emailUuidKey);
        }
        // 一分钟内仅能获取一次邮箱验证码，但产品说让前端置灰3分钟，翻译文本也要改为3分钟
        String cacheEmail = redisService.get(emailCodeKey);
        if (StringUtil.isNotBlank(cacheEmail)) {
            throw new BaseException(DetailedErrorType.FREQUENT_OPERATIONS);
        }
        // 生成6位数验证码
        String captcha = RandomUtil.randomNumbers(6);

        // 存放验证码到Redis缓存
        try{
            // 邮箱验证码有效期 30分钟
            redisService.setAndLockIfAbsent(emailUuidKey, captcha, 30, TimeUnit.MINUTES);
            // 单个邮箱获取验证码保存1分钟
            redisService.setAndLockIfAbsent(emailCodeKey, email , 1, TimeUnit.MINUTES);
        }catch (Exception e){
            log.error("redis操作出现问题：" + e);
            throw new BaseException(SourceErrorType.SERVICE);
        }

        EmailUser emailUser = new EmailUser();
        emailUser.setCode(captcha);
        emailUser.setLang(lang);
        emailUser.setEmail(email);
        emailUser.setName(name);
        handleEmailCaptcha(emailUser);
        return emailUser;
    }

    private void handleEmailCaptcha(EmailUser emailUser) {
        if (emailUser == null) {
            return;
        }
        String title = getValueConfiguration("Email verification code", emailUser.getLang());
        String context1 = getValueConfiguration("Dear user, the platform verification code is", emailUser.getLang());
        String context2 = getValueConfiguration("which is valid for 30 minutes. If it is not your own operation, please ignore it", emailUser.getLang());
        String context = context1 + " " + emailUser.getCode() + " ," + context2;
        EmailPushDto emailPushDto = new EmailPushDto(title, context, emailUser.getEmail(), EmailChannelConstant.BUSINESS);
        mqProducer.send(RocketMQConstant.TOPIC_EMAIL_PUSH, JSON.toJSONString(emailPushDto));
    }

    private String getValueConfiguration(String context, String lang) {
        String tranContext = "";
        String JSON = redisService.get(RedisConstant.LANG_TRANS, context);
        if (JSON == null) {
            // todo 翻译
//			Tlanguagetrans tlanguagetrans = tlanguagetransDao.findTlanguagetrans(alarm);
//			if (lang.equals("id")) {
//				alarmType = getFieldValueByName("yn", tlanguagetrans);
//			} else {
//				alarmType = getFieldValueByName(lang, tlanguagetrans);
//			}
        } else {
            JSONObject jsonObject = JSONObject.parseObject(JSON);
            if (lang.equals("id")) {
                tranContext = jsonObject.getString("yn");
            } else {
                tranContext = jsonObject.getString(lang);
            }
        }
        return tranContext;
    }

    @Override
    public ToClientUser register(ToClientUserDto userDto) {
        String uuid = userDto.getUuid();
        String newPassword = userDto.getNewPassword();
        String verificationCode = userDto.getVerificationCode();
        String linkPhone = StringUtil.isEmpty(userDto.getPhone()) ? null : userDto.getPhone();
        String email = userDto.getEmail();
        String lang = userDto.getLang();
        //userName可能是邮箱或手机号
        String userName = !StringUtil.isEmpty(linkPhone) ? linkPhone : email;
        // 判断用户名称是否存在
        ToClientUser dbUser = this.getByUserName(userName);
        if (Objects.nonNull(dbUser)) {
            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
        }
        //校验数据合法性
        validate(userName, newPassword, uuid, verificationCode,lang);
        //幂等性校验
        String jsonStr = JSONUtil.toJsonStr(userDto);
        String result = redisService.get(jsonStr);
        if(StrUtil.isNotBlank(result)){
            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
        }else {
            redisService.add(jsonStr, "1", 5);
        }
        // 生成8位数唯一微信邀请码
        String invitationCode;
        do {
            invitationCode = RandomGeneratorUtil.generateRandomString(8);
        }while(isDuplicateInviteCode(invitationCode));
        //生成默认昵称
        if(CharSequenceUtil.isEmpty(userDto.getName()) && CharSequenceUtil.isNotEmpty(userDto.getPhone())){
            userDto.setName("here" + "#" + userDto.getPhone().substring(userDto.getPhone().length() - 4) + "#");
        }
        ToClientUser toClientUser = ToClientUser
                .builder()
                .userId(new Snowflake().nextId())
                .entId(EntConstant.ADMIN_CLIENT_ENT_ID)
                .userName(userName)
//                .userType(UserConstant.USER_TYPE_CLIENT)
                .password(MD5PasswordUtil.MD5(newPassword))
                .nickName(userDto.getName())
                .linkMan("")
                .phone(linkPhone)
                .invitationCode(invitationCode)
                .email(email)
                .address("")
                .remark("")
                .deleted(YesOrNoConstant.NO)
                .createTime(DateTimeUtil.getUTCNowTime())
                .updateTime(DateTimeUtil.getUTCNowTime())
                .build();
        this.insert(toClientUser);
        //用户注册成功后的后续操作
        if(linkPhone != null){
            registerAfter(toClientUser.getUserId(),toClientUser.getPhone());
        }
        // 生成redis缓存key
        String emailUuidKey = RedisConstant.getEmailUuidKey(email, uuid);
        //如果是邮箱登录，删除缓存里的邮箱验证码
        if(email != null){
            redisService.del(emailUuidKey);
        }
        return toClientUser;
    }

    @Override
    public void registerAfter(Long userId, String phone) {
        //b端设备表添加用户信息
        String imei = generateImei(phone);
        Long deviceId = deviceService.saveDeviceInfo(phone,userId,imei);
        //好友关联表添加自我关联
        relateMyself(deviceId,userId);
        //初始化缓存
        HashMap<String, String> map = new HashMap<>();
        map.put(RedisConstant.REDIS_TER_RUN, PhonePositionStatus.MOTIONLESS);
        map.put(RedisConstant.REDIS_TER_ID,String.valueOf(deviceId));
        map.put(RedisConstant.REDIS_TER_SCENE_TYPE, SceneTypeConstant.PHONE);
        redisService.setAll(RedisConstant.getTerHashId(imei),map);
    }

    private void relateMyself(Long deviceId, Long userId) {
        ClientUserRelate userRelate = ClientUserRelate.builder()
                .userId(userId)
                .targetUserId(userId)
                .deviceId(deviceId)
                .nickName("我")
                .initiator(YesOrNoConstant.YES)
                .deleted(YesOrNoConstant.NO)
                .effectiveness(YesOrNoConstant.YES)
                .build();
        clientUserRelateDao.insert(userRelate);
    }


    @Override
    public String generateImei(String phone) {
        StringBuffer buffer = new StringBuffer();
        String s = buffer.append("9").append(phone).append("156").toString();
        return s;
    }

    @Override
    public ToClientUser forgetPwd(ToClientUserDto userDto) {
        String newPassword = userDto.getNewPassword();
        String uuid = userDto.getUuid();
        String verificationCode = userDto.getVerificationCode();
        String linkPhone = userDto.getPhone();
        String email = userDto.getEmail();
        String lang = userDto.getLang();
        //userName可能是邮箱或手机号
        String userName = linkPhone != null ? linkPhone : email;
        ToClientUser toClientUser = this.getByUserName(userName);
        // 该用户不存在
        if (Objects.isNull(toClientUser)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        //校验数据合法性
         validate(userName, newPassword, uuid, verificationCode,lang);
        // 更新密码和更新时间
        toClientUser.setPassword(MD5PasswordUtil.MD5(newPassword));
        toClientUser.setUpdateTime(DateTimeUtil.getUTCNowTime());
        this.updatePsw(toClientUser);
        // 生成redis缓存key
        String emailUuidKey = RedisConstant.getEmailUuidKey(email, uuid);
        //如果是邮箱登录，删除缓存里的邮箱验证码
        if(email != null){
            redisService.del(emailUuidKey);
        }
        return toClientUser;
    }

    /**
     * 注册账号、忘记密码校验数据合法性
     * @param userName 邮箱或手机号
     * @param newPassword 密码
     * @param uuid uuid
     * @param verificationCode 验证码
     */
    public void validate(String userName, String newPassword, String uuid, String verificationCode,String lang) {
        boolean isPhone = PhoneNumberUtil.checkPhoneNumber(userName);
        boolean isEmail = ValidatorUtils.isEmail(userName);
        // 密码格式错误
        if (!ValidatorUtils.checkPassword(newPassword)) {
            throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
        }
        // 登录名不是手机号且不是邮箱
        if (!isPhone && !isEmail) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        // 登录名是手机号
        if (isPhone) {
            // 验证码错误（通过手机号验证）
            String cacheVerificationCode = redisService.get(RedisConstant.getSmsUuidKey(uuid, userName));
            if (StringUtil.isBlank(cacheVerificationCode) || !cacheVerificationCode.equals(verificationCode)) {
                throw new BaseException(DetailedErrorType.VERIFIED_CODE_ERROR);
            }
        }
        // 登录名是邮箱
        if (isEmail) {
            // 生成redis缓存key
            String emailUuidKey = RedisConstant.getEmailUuidKey(userName, uuid);
            String cacheVerificationCode = redisService.get(emailUuidKey);
            // 注册、重置密码的邮箱和发验证码的邮箱不一致，或者验证码失效
            if (StringUtil.isBlank(cacheVerificationCode)) {
                throw new BaseException(DetailedErrorType.VERIFIED_CODE_ERROR);
            }
            // 验证码错误（通过邮箱验证）
            if (!cacheVerificationCode.equals(verificationCode)) {
                throw new BaseException(DetailedErrorType.VERIFIED_CODE_ERROR);
            }
        }
    }

    @Override
    public ToClientUser getByUserName(String userName) {
        return toClientUserDao.getByUserName(userName);
    }

    @Override
    public ToClientUser getByUserId(Long userId) {
        return toClientUserDao.getByUserId(userId);
    }

    @Override
    public ToClientUser getByInvitationCode(String invitationCode) {
        return toClientUserDao.getByInvitationCode(invitationCode);
    }

    @Override
    public List<ToClientUser> selectByUserIds(List<Long> userIds) {
        return toClientUserDao.selectByUserIds(userIds);
    }

    @Override
    public void insert(ToClientUser user) {
        toClientUserDao.insert(user);
    }

    @Override
    public void updatePsw(ToClientUser user) {
        toClientUserDao.updatePsw(user);
    }

    @Override
    public void del(Long userId) {
        toClientUserDao.del(userId);
    }

    @Override
    public void updateSelective(ToClientUser user) {
        toClientUserDao.updateSelective(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public void updateTimeAndLang(ToClientUser user) {
        toClientUserDao.updateTimeAndLang(user);
    }

    @Override
    public ToClientUser getBoundUserByCarId(Long carId) {
        Long boundUserId = clientUserCarBoundService.getBoundUserIdByCarId(carId);
        return toClientUserDao.getByUserId(boundUserId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logout(ToClientUserDto userDto, ToClientUser tokenUser) {
        String uuid = userDto.getUuid();
        String phone = userDto.getPhone();
        String verificationCode = userDto.getVerificationCode();
        String email = userDto.getEmail();
        Long userId = tokenUser.getUserId();
        String lang = tokenUser.getLang();
        //userName可能是邮箱或手机号
        String userName = phone != null ? phone : email;
        // 输入的邮箱或手机号跟当前登录用户的不相同
        if(!userName.equals(tokenUser.getUserName())){
            throw new BaseException(DetailedErrorType.LOGIN_ERROR);
        }
        String cacheVerificationCode = null;
        //手机注销
        if (phone != null){
            cacheVerificationCode = redisService.get(RedisConstant.getSmsUuidKey(uuid, phone));
        }
        // redis缓存key
        String emailUuidKey = RedisConstant.getEmailUuidKey(email, uuid);
        //邮箱注销
        if(email != null){
            cacheVerificationCode = redisService.get(emailUuidKey);
        }
        //验证码错误
        if (StringUtil.isBlank(cacheVerificationCode) || !cacheVerificationCode.equals(verificationCode)) {
            throw new BaseException(DetailedErrorType.VERIFIED_CODE_ERROR);
        }
        ToClientUser toClientUser = toClientUserDao.getByUserName(tokenUser.getUserName());
        // 该手机用户不存在
        if (Objects.isNull(toClientUser)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        //删除用户
        toClientUserDao.del(userId);
        log.info("用户 {} 手动调用注销操作",userId);
        //解绑设备
        List<Long> boundCarIds = clientUserCarBoundService.getCarIdsByUserId(userId);
        if (boundCarIds.size() > 0) {
            int count = clientUserCarBoundService.batchUpdate(boundCarIds, userId, 0, DateTimeUtil.getUTCNowTime());
            log.info("解绑设备数为：{}",count);
            //清理设备关联用户缓存
            redisService.delPipeline(boundCarIds.stream().map(RedisConstant::getUserBoundCarKey).toArray(String[]::new));
        }
        //清理手机设备在缓存中的信息
        ClientUserRelate userRelate = clientUserRelateDao.selectByUserIdAndTargetUserId(userId, userId);
        if(userRelate != null){
            Device device = deviceService.selectById(userRelate.getDeviceId());
            delUserImeiInfoInRedis(device);
            //删除device
            deviceService.deleteDeviceById(device.getId());
        }
        //好友取消关联
        clientUserRelateDao.deleteAllRelateAboutMe(userId);
        // 解绑用户所有三方账号绑定关系
        jointLoginCommonServiceImpl.unbindAllAccount(userId);
        //清理用户缓存
        tokenService.clearToken(tokenUser);
    }

    private void delUserImeiInfoInRedis(Device device) {
        ArrayList<String> list = new ArrayList<>();
        list.add(RedisConstant.REDIS_TER_RUN);
        list.add(RedisConstant.REDIS_TER_ID);
        list.add(RedisConstant.REDIS_TER_STOP);
        list.add(RedisConstant.REDIS_TER_ONLINE);
        list.add(RedisConstant.REDIS_TER_LAST_POS);
        list.add(RedisConstant.REDIS_TER_LAST_PKGDT);
        list.add(RedisConstant.REDIS_TER_ACTIVE_TIME);
        list.add(RedisConstant.PHONE_POSITION_STEP_NUMBER);
        list.add(RedisConstant.REDIS_TER_SCENE_TYPE);
        redisService.hdel(RedisConstant.getTerHashId(device.getImei()),list);
    }

    @Override
    public ToClientUser getUserInfo(ToClientUser toClientUser) {
        if (Objects.isNull(toClientUser)) {
            throw new BaseException(DetailedErrorType.TOKEN_ERROR);
        }
        // 校验token里的carId是否绑定用户，如果没有则认为设备是被B端用户删除/重置
        Long carId = Optional.ofNullable(toClientUser.getCarId()).orElse(null);
        if (Objects.nonNull(carId)) {
            String userIdString = redisService.get(RedisConstant.getUserBoundCarKey(carId));
            if (StringUtil.isBlank(userIdString)) {
                ToClientUser redisUser = BeanUtil.copyToEntity(toClientUser, ToClientUser.class);
                List<Long> boundCarIds = clientUserCarBoundService.getCarIdsByUserId(toClientUser.getUserId());
                redisUser.setCarId(CollUtil.isNotEmpty(boundCarIds) ? boundCarIds.get(0) : null);
                tokenService.setToClientUser(toClientUser.getToken(), redisUser);
                toClientUser = redisUser;
            }
        }
        /** 查询用户头像信息 */
        UserImage userImage = userImageService.getByTypeAndId(toClientUser.getUserType(), toClientUser.getUserId());
        if (userImage != null) {
            toClientUser.setImageUrl(userImage.getImageId());
        }
        return toClientUser;
    }

    @Override
    public JsonResult<List<ToClientUserVO>> list(ClientUserListDto clientUserListDto, ToClientUser toClientUser) {

        List<ToClientUserVO> bisUserInfoList = new ArrayList<>();
        Integer totalCount = 0;
        // 查询下级服务商id
        List<Long> serviceProviderSubordinate = serviceProviderService.getServiceProviderSubordinate(clientUserListDto.getServiceProviderId());
        if (StringUtil.isNotEmpty(clientUserListDto.getImei())){
            CarDto carInfo = carService.getByImei(clientUserListDto.getImei());
            ToClientUser clientUser = null;
            if (!Objects.isNull(carInfo)){
                clientUser = this.getBoundUserByCarId(carInfo.getCarId());
            }
            // 判断服务商id和查询条件服务商id是否一致
            if(!Objects.isNull(clientUser)
                    && !Objects.isNull(clientUserListDto.getServiceProviderId())
                    && !clientUser.getEntId().equals(clientUserListDto.getServiceProviderId())){
                clientUser = null;
            }
            // 判断手机号和查询条件手机号是否一致
            if(!Objects.isNull(clientUser)
                    && StringUtil.isNotEmpty(clientUserListDto.getPhoneNumber())
                    && !clientUser.getPhone().equals(clientUserListDto.getPhoneNumber())){
                clientUser = null;
            }

            //
            try {
                if (!Objects.isNull(clientUser)
                        && Objects.nonNull(clientUserListDto.getStartTime())
                        && Objects.nonNull(clientUserListDto.getEndTime())){
                    SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    Date createTime = format.parse(clientUser.getCreateTime());
                    if (createTime.before(clientUserListDto.getStartTime())
                            || createTime.after(clientUserListDto.getEndTime()) ){
                        clientUser = null;
                    }
                }
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }

            if (clientUser!=null){
                RemoteClientUserCarBoundQueryDto queryDto = new RemoteClientUserCarBoundQueryDto();
                queryDto.setUserId(clientUser.getUserId());
                List<ToClientUserCarBound> toClientUserCarBounds = clientUserCarBoundService.getBoundList(queryDto);
                List<Long> carBounds = toClientUserCarBounds.stream().map(ToClientUserCarBound::getCarId).collect(Collectors.toList());

                ToClientUserVO toClientUserVO = new ToClientUserVO();
                BeanUtils.copyProperties(clientUser,toClientUserVO);
                toClientUserVO.setCarIds(carBounds);
                bisUserInfoList.add(toClientUserVO);
                totalCount = 1;
            }

        }else {

            LambdaQueryWrapper<ToClientUser> queryWrapper = Wrappers.lambdaQuery(ToClientUser.class);
            // 如果1（超级管理员）则查询所有用户信息，如果非1（超级管理员），则只查询当前服务商及其下级服务商的所有用户
            if (clientUserListDto.getServiceProviderId() != 1){

                serviceProviderSubordinate.add(clientUserListDto.getServiceProviderId());
                if (!CollectionUtils.isEmpty(serviceProviderSubordinate)){
                    queryWrapper.in(ToClientUser::getEntId,serviceProviderSubordinate);
                }
            }

            if (Objects.nonNull(clientUserListDto.getStartTime()) && Objects.nonNull(clientUserListDto.getEndTime())){
                queryWrapper.ge(ToClientUser::getCreateTime,clientUserListDto.getStartTime())
                        .le(ToClientUser::getCreateTime,clientUserListDto.getEndTime());
            }
            if (StringUtil.isNotEmpty(clientUserListDto.getPhoneNumber())){
                queryWrapper.eq(ToClientUser::getPhone,clientUserListDto.getPhoneNumber());
            }
            queryWrapper.orderByDesc(ToClientUser::getCreateTime);
            // 分页查询用户信息
            PageDTO<ToClientUser> page = new PageDTO();
            page.setCurrent(clientUserListDto.getPageIndex());
            page.setSize(clientUserListDto.getPageSize());
            PageDTO<ToClientUser> userList = baseMapper.selectPage(page, queryWrapper);
            userList.getRecords().stream().forEach(clientUser->{
                ToClientUserVO toClientUserVO = new ToClientUserVO();
                BeanUtils.copyProperties(clientUser,toClientUserVO);
                // 获取用户绑定设备id
                // 用户绑定设备Id集合
                RemoteClientUserCarBoundQueryDto queryDto = new RemoteClientUserCarBoundQueryDto();
                queryDto.setUserId(clientUser.getUserId());
                List<ToClientUserCarBound> toClientUserCarBounds = clientUserCarBoundService.getBoundList(queryDto);
                List<Long> carIds = toClientUserCarBounds.stream().map(ToClientUserCarBound::getCarId).collect(Collectors.toList());
                toClientUserVO.setCarIds(carIds);
                bisUserInfoList.add(toClientUserVO);
            });
            // 总数据条数
            totalCount = Integer.valueOf(String.valueOf(userList.getTotal()));
        }

        bisUserInfoList.forEach(item->{
            // 查询所属服务商
            List<Long> carIds = item.getCarIds();

            if (!CollectionUtils.isEmpty(carIds)){
                List<ServiceProvider> list = new ArrayList<>();
                carIds.forEach(carId->{
                    // 通过carId获取服务商信息,如果服务商信息为null，则为经销商，查询上级服务商
                    ServiceProvider serviceProvider = serviceProviderService.getServiceProviderInfoByCarId(carId);
                    if (Objects.isNull(serviceProvider)){
                        CarDto car = carService.getByCarId(carId);
                        if(!Objects.isNull(car)){
                            User userInfo = userService.getByUserId(car.getUserId());
                            String[] userIds = userInfo.getParentLink().split("\\.");
                            for (int i = 1; i < userIds.length; i++) {
                                String userId = userIds[i];
                                ServiceProviderDTO parentServiceInfoDTO = serviceProviderService.selectByBisUserId(Long.valueOf(userId));
                                if(!Objects.isNull(parentServiceInfoDTO)){
                                    ServiceProvider parentServiceInfo = new ServiceProvider();
                                    BeanUtils.copyProperties(parentServiceInfoDTO,parentServiceInfo);
                                    serviceProvider = parentServiceInfo;
                                    break;
                                }
                            }
                        }
                    }

                    if (!Objects.isNull(serviceProvider)){
                        list.add(serviceProvider);
                    }
                });
                // 判断是否是管理员
                Set<String> ownedServiceProvider = list.stream().filter(userFilter -> {
                    // 管理员
                    if (clientUserListDto.getServiceProviderId().equals(1L)) {
                        return true;
                    }
                    // 非管理员只能查询本级及他的下级服务商设备
                    if (serviceProviderSubordinate.contains(userFilter.getId())) {
                        return true;
                    }
                    return false;
                }).map(userInfo -> {
                    User user = userService.getByUserId(userInfo.getBisUserId());
                    return user.getName() + "(" + user.getUserName() + ")";
                }).distinct().collect(Collectors.toSet());
                item.setOwnedServiceProvider(ownedServiceProvider);
            } else {
                ServiceProviderDTO serviceProviderId = serviceProviderService.selectById(1L);
                HashSet<String> ownedServiceProvider = new HashSet<>();
                User user = userService.getByUserId(serviceProviderId.getBisUserId());
                ownedServiceProvider.add(user.getName()+"("+user.getUserName()+")");
                item.setOwnedServiceProvider(ownedServiceProvider);
            }

            // 关联好友
            List<ClientRelevanceVO> clientUserRelates = clientUserRelateDao.getFriendByUserId(item.getUserId());
            Set<String> associateFriends = clientUserRelates.stream().map(userRelate -> {
                return userRelate.getName() + "(" + userRelate.getPhoneNumber() + ")";
            }).collect(Collectors.toSet());
            item.setAssociateFriends(associateFriends);
            String userId = String.valueOf(item.getUserId());
            // 最近上线时间
            String lastLoginTimeStr = redisService.get(RedisConstant.LAST_LOGIN_TIME + ":" + userId);
            if(!StringUtil.isEmpty(lastLoginTimeStr)){
                DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
                String lastLoginTime = DateUtil.format(new Date(Long.valueOf(lastLoginTimeStr)), dateFormat);
                item.setLastOnlineTime(lastLoginTime);
            } else {
                item.setLastOnlineTime("");
            }
            // 默认设置为可用状态
            if (Objects.isNull(item.getStatus())){
                item.setStatus(YesOrNoConstant.NO);
            }
        });

        return JsonResponseUtil.succ(bisUserInfoList, totalCount, clientUserListDto.getPageIndex(), clientUserListDto.getPageSize());
    }

    @Override
    public int enable(ToClientUserEnableDto toClientUserEnableDto) {
        LambdaUpdateWrapper<ToClientUser> updateWrapper = Wrappers.lambdaUpdate(ToClientUser.class);
        updateWrapper.eq(ToClientUser::getUserId,toClientUserEnableDto.getUserId());

        ToClientUser toClientUser = new ToClientUser();
        toClientUser.setStatus(toClientUserEnableDto.getAvailable() == 1 ? UserStatusConstant.ENABLE : UserStatusConstant.UNABLE);
        return toClientUserDao.update(toClientUser,updateWrapper);
    }

    @Override
    public JsonResult<List<DeviceListVO>> listDevice(Long serviceProviderId,Long userId) {
        List<ToClientUserCarBound> toClientUserCarBounds = null;
       if(serviceProviderId.equals(1L)){
           // 查询该用户所有的设备
           RemoteClientUserCarBoundQueryDto queryDto = new RemoteClientUserCarBoundQueryDto();
           queryDto.setUserId(userId);
           toClientUserCarBounds = clientUserCarBoundService.getBoundList(queryDto);
       } else {
           List<Long> serviceProviderSubordinate = serviceProviderService.getServiceProviderSubordinate(serviceProviderId);
           Set<Long> serviceProviderSubordinateSet = serviceProviderSubordinate.stream().collect(Collectors.toSet());
           List<Long> carIdList = new ArrayList<>();

           serviceProviderSubordinateSet.forEach(id->{
               ServiceProviderDTO serviceProviderDTO = serviceProviderService.selectById(id);
               Long bisUserId = serviceProviderDTO.getBisUserId();
               // 查询所有设备
               List<CarDto> carList = carService.getByUserId(bisUserId);
               List<Long> carIds = carList.stream().map(CarDto::getCarId).collect(Collectors.toList());
               carIdList.addAll(carIds);
           });
           RemoteClientUserCarBoundQueryDto queryDto = new RemoteClientUserCarBoundQueryDto();
           queryDto.setUserId(userId);
           if (CollUtil.isNotEmpty(carIdList)) {
               queryDto.setCarIds(carIdList);
           }
           // 查询该用户所有的设备
           toClientUserCarBounds = clientUserCarBoundService.getBoundList(queryDto);
       }

        // 保存设备绑定时间
        HashMap<Long, String> deviceBindingTimeMap = new HashMap<>();
        // 设备id集合
        List<Long> carIds = toClientUserCarBounds.stream().map(item->{
            deviceBindingTimeMap.put(item.getCarId(),item.getCreateTime());
            return item.getCarId();
        }).collect(Collectors.toList());

        List<DeviceListVO> deviceListVOS = new ArrayList<>();

        if (!CollectionUtils.isEmpty(carIds)){
            // 设备id查询设备信息
            List<CarDto> carInfoList = carService.getBaseByCarIds(carIds);
            if (!CollectionUtils.isEmpty(carInfoList)){
                deviceListVOS = carInfoList.stream().map(carItem -> {
                    DeviceListVO deviceListVO = new DeviceListVO();
                    BeanUtils.copyProperties(carItem, deviceListVO);
                    // 查询服务到期时间,设备激活状态
                    ToClientCarServiceVo byCarId = clientCarServiceService.getByCarId(carItem.getCarId());
                    MachineTypeDto byMachineType = machineTypeService.getByMachineTypeId(carItem.getMachineType());
                    deviceListVO.setMachineType(byMachineType.getMachineTypeName());
                    deviceListVO.setExpTime(byCarId.getExpTime());
                    deviceListVO.setServiceStatus(byCarId.getServiceStatus());
                    deviceListVO.setBindingTime(deviceBindingTimeMap.get(carItem.getCarId()));
                    // 通过carId获取服务商信息,如果服务商信息为null，则为经销商，查询上级服务商
                    ServiceProvider serviceProvider = serviceProviderService.getServiceProviderInfoByCarId(carItem.getCarId());
                    Long userid = carItem.getUserId();
                    if (Objects.isNull(serviceProvider)){
                        User userInfo = userService.getByUserId(carItem.getUserId());
                        String[] userIds = userInfo.getParentLink().split("\\.");
                        for (int i = 1; i < userIds.length; i++) {
                            userid = Long.valueOf(userIds[i]);
                            ServiceProviderDTO parentServiceInfoDTO = serviceProviderService.selectByBisUserId(userid);
                            if(!Objects.isNull(parentServiceInfoDTO)){
                                break;
                            }
                        }
                    }
                    User user = userService.getByUserId(userid);
                    deviceListVO.setUserName(user.getName());
                    deviceListVO.setServiceProviderAccount(user.getUserName());
                    return deviceListVO;
                }).collect(Collectors.toList());
            }
        }

        return JsonResponseUtil.succ(deviceListVOS);
    }

    @Override
    public void exitClearInfo(ToClientUser tokenUser) {
        if (!Objects.isNull(tokenUser) && UserConstant.ACCOUNT_CLIENT_USER.equals(tokenUser.getUserType())){
            String tokenId = redisService.get(RedisConstant.REDIS_TOKEN + tokenUser.getToken());
            // 清空用户缓存
            if (StringUtil.isNotEmpty(tokenId)) {
                redisService.del(tokenId);
                redisService.del(RedisConstant.REDIS_TOKEN + tokenUser.getToken());
                redisService.delToSet(RedisConstant.REDIS_CLIENT_INVALID_TOKEN + tokenUser.getUserId(),tokenUser.getToken());
            }
        }
    }

    @Override
    public void updateLastLoginTime(ToClientUser toClientUser) {
        String userId = String.valueOf(toClientUser.getUserId());
        redisService.add(RedisConstant.LAST_LOGIN_TIME+":"+userId,String.valueOf(DateUtil.current()));
    }

    @Override
    public int updateServiceUserId(ToClientUser tokenUser) {
        return toClientUserDao.updateServiceUserId(tokenUser);
    }

    @Override
    public void initUserInfo() {
        ArrayList<Long> success = new ArrayList<>();
        ArrayList<Long> fail = new ArrayList<>();
        ArrayList<Long> noExit = new ArrayList<>();
        LambdaQueryWrapper<ClientUserRelate> query = Wrappers.lambdaQuery(ClientUserRelate.class)
                .eq(ClientUserRelate::getDeleted,YesOrNoConstant.NO);
        List<ClientUserRelate> users = clientUserRelateDao.selectList(query);
        for (ClientUserRelate user : users) {
            try {
                //初始化缓存
                HashMap<String, String> map = new HashMap<>();
                map.put(RedisConstant.REDIS_TER_RUN, PhonePositionStatus.MOTIONLESS);
                map.put(RedisConstant.REDIS_TER_ID,String.valueOf(user.getDeviceId()));
                map.put(RedisConstant.REDIS_TER_SCENE_TYPE, SceneTypeConstant.PHONE);
                Device device = deviceService.selectById(user.getDeviceId());
                if (Objects.nonNull(device)){
                    redisService.setAll(RedisConstant.getTerHashId(device.getImei()),map);
                    success.add(user.getUserId());
                }else {
                    noExit.add(user.getUserId());
                }
            }catch (Exception e){
                e.printStackTrace();
                fail.add(user.getUserId());
            }
        }
        log.info("历史用户数据初始化结束");
        log.info("成功的用户 {}",success);
        log.info("失败的用户 {}",fail);
        log.info("不存在设备的用户 {}",noExit);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void initServiceUserId() {
        ArrayList<Long> success = new ArrayList<>();
        ArrayList<Long> fail = new ArrayList<>();
        ArrayList<Long> exist = new ArrayList<>();
        LambdaQueryWrapper<ToClientUser> query = Wrappers.lambdaQuery(ToClientUser.class)
                .isNull(ToClientUser::getStatus)
                .or()
                .eq(ToClientUser::getStatus, UserStatusConstant.ENABLE)
                .eq(ToClientUser::getDeleted, YesOrNoConstant.NO)
                .isNull(ToClientUser::getEntId);
        List<ToClientUser> users = toClientUserDao.selectList(query);
        for (ToClientUser user : users) {
            Long serviceUserId = 0L;
            if (user.getEntId() != null && user.getEntId() != 0){
                exist.add(user.getUserId());
                continue;
            }else {
                try {
                    //查询是否有绑定设备
                    log.info("用户 {} 开始初始化",user.getUserId());
                    List<Long> carIds = clientUserCarBoundService.getCarIdsByUserId(user.getUserId());
                    if (CollUtil.isEmpty(carIds)){
                        serviceUserId = 1L;
                    }else {
                        Long firstCarId = carIds.get(0);
                        CarDto carDto = carService.getByCarId(firstCarId);
                        ServiceProviderDTO dto = serviceProviderService.selectByBisUserId(carDto.getUserId());
                        serviceUserId = dto.getId();
                        if (Objects.isNull(serviceUserId)){
                            CarDto car = carService.getByCarId(firstCarId);
                            ServiceProviderDTO serviceProviderDTO = serviceProviderService.getServiceProviderByImei(car.getImei());
                            if (Objects.nonNull(serviceProviderDTO)){
                                serviceUserId = serviceProviderDTO.getId();
                            }
                        }
                    }
                    LambdaUpdateWrapper<ToClientUser> update = Wrappers.lambdaUpdate(ToClientUser.class)
                            .set(ToClientUser::getEntId, serviceUserId)
                            .eq(ToClientUser::getUserId, user.getUserId());
                    toClientUserDao.update(null,update);
                    success.add(user.getUserId());
                }catch (Exception e){
                    e.printStackTrace();
                    fail.add(user.getUserId());
                }
            }
        }
        log.info("历史用户服务商数据初始化结束");
        log.info("成功的用户 {}",success);
        log.info("失败的用户 {}",fail);
        //log.info("已存在的用户 {}",exist);
    }

    @Override
    public boolean isDuplicateInviteCode(String invitationCode) {
        LambdaQueryWrapper<ToClientUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ToClientUser::getInvitationCode, invitationCode)
                .eq(ToClientUser::getDeleted,0);
        return toClientUserDao.selectCount(wrapper) > 0;
    }

    @Override
    public int updateUserFlag(ToClientUser userToken) {
        LambdaUpdateWrapper<ToClientUser> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ToClientUser::getUserId, userToken.getUserId());
        // 更新为老用户
        userToken.setNewUserFlag(0);
        userToken.setUpdateTime(DateTimeUtil.getUTCNowTime());
        return toClientUserDao.update(userToken, updateWrapper);
    }

    @Override
    public UserFlagVo getUserFlag(ToClientUser userToken) {
        LambdaQueryWrapper<ToClientUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ToClientUser::getUserId, userToken.getUserId())
                .eq(ToClientUser::getDeleted, 0);
        ToClientUser toClientUser = toClientUserDao.selectOne(queryWrapper);
        if (null == toClientUser){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        UserFlagVo userFlagVo = new UserFlagVo();
        userFlagVo.setNewUserFlag(toClientUser.getNewUserFlag());
        return userFlagVo;
    }

    @Override
    public List<Long> getUserIdByTime(Date time) {
        return toClientUserDao.getUserIdByTime(DateTimeUtil.dateTimeToString(time));
    }

    @Override
    public JsonResult<List<ToClientUserVO>> abroadList(ClientAbroadUserListDto clientUserListDto) {
        List<ToClientUserVO> bisUserInfoList = new ArrayList<>();
        Integer totalCount = 0;
        // 查询下级服务商id
        List<Long> serviceProviderSubordinate = serviceProviderService.getServiceProviderSubordinate(clientUserListDto.getServiceProviderId());
        if (StringUtil.isNotEmpty(clientUserListDto.getImei())){
            CarDto carInfo = carService.getByImei(clientUserListDto.getImei());
            ToClientUser clientUser = null;
            if (!Objects.isNull(carInfo)){
                clientUser = this.getBoundUserByCarId(carInfo.getCarId());
            }
            // 判断服务商id和查询条件服务商id是否一致
            if(!Objects.isNull(clientUser)
                    && !Objects.isNull(clientUserListDto.getServiceProviderId())
                    && !clientUser.getEntId().equals(clientUserListDto.getServiceProviderId())){
                clientUser = null;
            }
            // 判断邮箱和查询条件邮箱是否一致
            if(!Objects.isNull(clientUser)
                    && StringUtil.isNotEmpty(clientUserListDto.getEmail())
                    && !clientUser.getEmail().equals(clientUserListDto.getEmail())){
                clientUser = null;
            }
            try {
                if (!Objects.isNull(clientUser)
                        && Objects.nonNull(clientUserListDto.getStartTime())
                        && Objects.nonNull(clientUserListDto.getEndTime())){
                    SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    Date createTime = format.parse(clientUser.getCreateTime());
                    if (createTime.before(clientUserListDto.getStartTime())
                            || createTime.after(clientUserListDto.getEndTime()) ){
                        clientUser = null;
                    }
                }
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
            if (clientUser!=null){
                RemoteClientUserCarBoundQueryDto queryDto = new RemoteClientUserCarBoundQueryDto();
                queryDto.setUserId(clientUser.getUserId());
                List<ToClientUserCarBound> toClientUserCarBounds = clientUserCarBoundService.getBoundList(queryDto);
                List<Long> carBounds = toClientUserCarBounds.stream().map(ToClientUserCarBound::getCarId).collect(Collectors.toList());

                ToClientUserVO toClientUserVO = new ToClientUserVO();
                BeanUtils.copyProperties(clientUser,toClientUserVO);
                toClientUserVO.setCarIds(carBounds);
                bisUserInfoList.add(toClientUserVO);
                totalCount = 1;
            }
        }else {
            LambdaQueryWrapper<ToClientUser> queryWrapper = Wrappers.lambdaQuery(ToClientUser.class);
            // 如果1（超级管理员）则查询所有用户信息，如果非1（超级管理员），则只查询当前服务商及其下级服务商的所有用户
            if (clientUserListDto.getServiceProviderId() != 1){
                serviceProviderSubordinate.add(clientUserListDto.getServiceProviderId());
                if (!CollectionUtils.isEmpty(serviceProviderSubordinate)){
                    queryWrapper.in(ToClientUser::getEntId,serviceProviderSubordinate);
                }
            }
            if (Objects.nonNull(clientUserListDto.getStartTime()) && Objects.nonNull(clientUserListDto.getEndTime())){
                queryWrapper.ge(ToClientUser::getCreateTime,clientUserListDto.getStartTime())
                        .le(ToClientUser::getCreateTime,clientUserListDto.getEndTime());
            }
            if (StringUtil.isNotEmpty(clientUserListDto.getEmail())){
                queryWrapper.eq(ToClientUser::getEmail,clientUserListDto.getEmail());
            }
            queryWrapper.orderByDesc(ToClientUser::getCreateTime);
            // 分页查询用户信息
            PageDTO<ToClientUser> page = new PageDTO();
            page.setCurrent(clientUserListDto.getPageIndex());
            page.setSize(clientUserListDto.getPageSize());
            PageDTO<ToClientUser> userList = baseMapper.selectPage(page, queryWrapper);
            userList.getRecords().stream().forEach(clientUser->{
                ToClientUserVO toClientUserVO = new ToClientUserVO();
                BeanUtils.copyProperties(clientUser,toClientUserVO);
                // 获取用户绑定设备id
                // 用户绑定设备Id集合
                RemoteClientUserCarBoundQueryDto queryDto = new RemoteClientUserCarBoundQueryDto();
                queryDto.setUserId(clientUser.getUserId());
                List<ToClientUserCarBound> toClientUserCarBounds = clientUserCarBoundService.getBoundList(queryDto);
                List<Long> carIds = toClientUserCarBounds.stream().map(ToClientUserCarBound::getCarId).collect(Collectors.toList());
                toClientUserVO.setCarIds(carIds);
                bisUserInfoList.add(toClientUserVO);
            });
            // 总数据条数
            totalCount = Integer.valueOf(String.valueOf(userList.getTotal()));
        }

        bisUserInfoList.forEach(item->{
            // 查询所属服务商
            List<Long> carIds = item.getCarIds();

            if (!CollectionUtils.isEmpty(carIds)){
                List<ServiceProvider> list = new ArrayList<>();
                carIds.forEach(carId->{
                    // 通过carId获取服务商信息,如果服务商信息为null，则为经销商，查询上级服务商
                    ServiceProvider serviceProvider = serviceProviderService.getServiceProviderInfoByCarId(carId);
                    if (Objects.isNull(serviceProvider)){
                        CarDto car = carService.getByCarId(carId);
                        if(!Objects.isNull(car)){
                            User userInfo = userService.getByUserId(car.getUserId());
                            String[] userIds = userInfo.getParentLink().split("\\.");
                            for (int i = 1; i < userIds.length; i++) {
                                String userId = userIds[i];
                                ServiceProviderDTO parentServiceInfoDTO = serviceProviderService.selectByBisUserId(Long.valueOf(userId));
                                if(!Objects.isNull(parentServiceInfoDTO)){
                                    ServiceProvider parentServiceInfo = new ServiceProvider();
                                    BeanUtils.copyProperties(parentServiceInfoDTO,parentServiceInfo);
                                    serviceProvider = parentServiceInfo;
                                    break;
                                }
                            }
                        }
                    }

                    if (!Objects.isNull(serviceProvider)){
                        list.add(serviceProvider);
                    }
                });
                // 判断是否是管理员
                Set<String> ownedServiceProvider = list.stream().filter(userFilter -> {
                    // 管理员
                    if (clientUserListDto.getServiceProviderId().equals(1L)) {
                        return true;
                    }
                    // 非管理员只能查询本级及他的下级服务商设备
                    if (serviceProviderSubordinate.contains(userFilter.getId())) {
                        return true;
                    }
                    return false;
                }).map(userInfo -> {
                    User user = userService.getByUserId(userInfo.getBisUserId());
                    return user.getName() + "(" + user.getUserName() + ")";
                }).distinct().collect(Collectors.toSet());
                item.setOwnedServiceProvider(ownedServiceProvider);
            } else {
                ServiceProviderDTO serviceProviderId = serviceProviderService.selectById(1L);
                HashSet<String> ownedServiceProvider = new HashSet<>();
                User user = userService.getByUserId(serviceProviderId.getBisUserId());
                ownedServiceProvider.add(user.getName()+"("+user.getUserName()+")");
                item.setOwnedServiceProvider(ownedServiceProvider);
            }

            // 关联好友
            List<ClientRelevanceVO> clientUserRelates = clientUserRelateDao.getFriendByUserId(item.getUserId());
            Set<String> associateFriends = clientUserRelates.stream().map(userRelate -> {
                return userRelate.getName() + "(" + userRelate.getPhoneNumber() + ")";
            }).collect(Collectors.toSet());
            item.setAssociateFriends(associateFriends);

            String userId = String.valueOf(item.getUserId());
            // 最近上线时间
            String lastLoginTimeStr = redisService.get(RedisConstant.LAST_LOGIN_TIME + ":" + userId);
            if(!StringUtil.isEmpty(lastLoginTimeStr)){
                DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
                String lastLoginTime = DateUtil.format(new Date(Long.valueOf(lastLoginTimeStr)), dateFormat);
                item.setLastOnlineTime(lastLoginTime);
            } else {
                item.setLastOnlineTime("");
            }
            // 默认设置为可用状态
            if (Objects.isNull(item.getStatus())){
                item.setStatus(UserStatusConstant.ENABLE);
            }
        });

        return JsonResponseUtil.succ(bisUserInfoList, totalCount, clientUserListDto.getPageIndex(), clientUserListDto.getPageSize());
    }



    @Override
    public JsonResult<List<DeviceListVO>> abroadListDevice(Long serviceProviderId, Long userId) {
        return listDevice(serviceProviderId,userId);
    }

    @Override
    public List<ToClientUser> getListByPhone(List<String> phones) {
        LambdaQueryWrapper<ToClientUser> query = Wrappers.lambdaQuery(ToClientUser.class)
                .in(ToClientUser::getPhone, phones)
                .eq(ToClientUser::getDeleted, YesOrNoConstant.NO);
        return list(query);
    }

    @Override
    public ToClientUser getUserByPhone(String phone) {
        return toClientUserDao.getUserByPhone(phone);
    }

    @Override
    public List<GetPhoneByClientUserResDto> getPhoneByClientUser(List<Long> userIdList) {
        return toClientUserDao.getPhoneByClientUser(userIdList);
    }

}