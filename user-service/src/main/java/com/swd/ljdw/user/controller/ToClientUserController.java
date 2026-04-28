package com.swd.ljdw.user.controller;

import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.api.feign.user.RemoteClientUserService;
import com.swd.ljdw.api.pojo.user.userdto.*;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.SysConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.pojo.ToClientUser;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.UserImage;
import com.swd.ljdw.user.entity.pojo.Userperfence;
import com.swd.ljdw.user.entity.pojo.profit.ServiceProviderDTO;
import com.swd.ljdw.user.entity.pojo.business.EmailUser;
import com.swd.ljdw.user.entity.pojo.user.*;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.minio.MinIoCommon;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.service.friend.ClientFriendsInviteService;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.user.util.BeanUtil;
import com.swd.ljdw.user.util.MD5PasswordUtil;
import com.swd.ljdw.user.util.StringUtil;
import com.swd.ljdw.user.util.validator.ValidatorUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Description C端APP-用户
 * @Author ldy
 * @Since 2022/11/15 10:34
 */
@Api(tags = "C端APP-用户")
@RestController
@RequestMapping(RemoteClientUserService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class ToClientUserController extends AbstractController implements RemoteClientUserService {

    @Value("${spring.profiles.active}")
    private String environment;

    @Autowired
    private ToClientUserService toClientUserService;
    @Autowired
    private UserService userService;
    @Autowired
    private CarService carService;
    @Autowired
    private UserPerfenceService userPerfenceService;
    @Autowired
    private UserImageService userImageService;
    @Autowired
    private ImageService imageService;
    @Autowired
    private ToClientTokenService tokenService;
    @Autowired
    private IServiceProviderService serviceProviderService;
    @Autowired
    private ClientFriendsInviteService clientFriendsInviteServiceImpl;


    @ApiOperation("登录（v1.7修改）")
    @PostMapping(value = "/login", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ToClientUser> login(@RequestBody ToClientLoginDto toClientLoginDto, HttpServletRequest request) {
        /* 校验 */
        Assert.hasLength(toClientLoginDto.getName(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(toClientLoginDto.getPassword(), DetailedErrorType.PARAM_IS_NULL);
        ToClientUser toClientUser = toClientUserService.toClientLogin(toClientLoginDto, request);
        setAlwaysSelectSelf(toClientUser);
        if (!Objects.equals(SysConstant.PROFILE_ABROAD, environment)) {
            // 检查好友位并更新好友状态
            clientFriendsInviteServiceImpl.checkFriendNumAndUpdateStatus(toClientUser.getUserId());
        }
        return JsonResponseUtil.succ(toClientUser);
    }

    private void setAlwaysSelectSelf(ToClientUser toClientUser){
        //todo 判定注册满30天用户，设置默认进入我,设置成手机定位
        String createTime = toClientUser.getCreateTime();
        if(CharSequenceUtil.isEmpty(createTime)){
            toClientUser.setIsAlwaysSelectSelf(0);
            return;
        }
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        long l = DateTimeUtil.diffDays(utcNowTime, createTime);
        if(l>30){
            toClientUser.setIsAlwaysSelectSelf(1);
        }else {
            toClientUser.setIsAlwaysSelectSelf(0);
        }
    }

    @ApiOperation("获取用户信息（v1.7修改）")
    @GetMapping(value = "/getUserInfo", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ToClientUser> getUserInfo() {
        ToClientUser toClientUser = getToClientUser();
        ToClientUser userInfo = toClientUserService.getUserInfo(toClientUser);
        setAlwaysSelectSelf(toClientUser);
        if (!Objects.equals(SysConstant.PROFILE_ABROAD, environment)) {
            // 检查好友位并更新好友状态
            clientFriendsInviteServiceImpl.checkFriendNumAndUpdateStatus(toClientUser.getUserId());
        }
        return JsonResponseUtil.succ(userInfo);
    }

    @ApiOperation("获取服务商信息")
    @GetMapping(value = "/getParentUserInfo")
    public JsonResult<List<ToClientServiceUserVo>> getParentUserInfo() {
        ToClientUser userToken = getToClientUser();
        List<ToClientServiceUserVo> voList = new ArrayList<>();

        if (UserConstant.ACCOUNT_CAR.equals(userToken.getUserType())) {
            CarDto car = carService.getByCarId(userToken.getUserId());
            if (Objects.nonNull(car)) {
                User parentUser = userService.getByUserId(car.getUserId());
                /**查询用户头像信息*/
                UserImage userImage = userImageService.getByTypeAndId(parentUser.getUserType(), parentUser.getUserId());
                if (userImage != null) {
                    parentUser.setImageURL(userImage.getImageId());
                }
                voList.add(BeanUtil.copyToEntity(parentUser, ToClientServiceUserVo.class));
            }
        } else if (UserConstant.ACCOUNT_CLIENT_USER.equals(userToken.getUserType())) {
            ToClientServiceUserVo toClientServiceUserVo = new ToClientServiceUserVo();
            // 获取用户信息
            LambdaUpdateWrapper<ToClientUser> queryWrapper = Wrappers.lambdaUpdate(ToClientUser.class);
            queryWrapper.eq(ToClientUser::getUserId,userToken.getUserId());
            ToClientUser one = toClientUserService.getOne(queryWrapper);
            if (Objects.isNull(one)){
                List<ToClientServiceUserVo> list = new ArrayList<>();
                voList.addAll(list);
            } else {
                BeanUtils.copyProperties(one, toClientServiceUserVo);
                // 获取服务商信息
                ServiceProviderDTO serviceProvider = serviceProviderService.selectById(one.getEntId());
                BeanUtils.copyProperties(serviceProvider, toClientServiceUserVo);

                List<ToClientServiceUserVo> list = new ArrayList<>();
                list.add(toClientServiceUserVo);
                voList.addAll(list);
            }
        }

        return JsonResponseUtil.succ(voList);
    }

    @ApiOperation("修改密码")
    @PostMapping(value = "/updatePsw", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult updatePsw(@RequestBody UserUpdatePswDto userUpdatePswDto) {
        ToClientUser userToken = getToClientUser();
        /* 校验 */
        Assert.notNull(userUpdatePswDto, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(userUpdatePswDto.getOldPassword(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(userUpdatePswDto.getNewPassword(), DetailedErrorType.PARAM_IS_NULL);
        String newPassword=userUpdatePswDto.getNewPassword();
        String oldPassword=userUpdatePswDto.getOldPassword();

        boolean valid = ValidatorUtils.checkPassword(newPassword);
        if (!valid) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_FORMAT_ERROR);
        }

        /** 判断旧密码是否正确 */
        /** 判断是C端用户，还是单车 */
        if (userToken.getUserType().equals(UserConstant.ACCOUNT_CAR)) {
            CarDto car = carService.getByCarId(userToken.getUserId());
            if (!Objects.equals(MD5PasswordUtil.MD5(oldPassword), car.getPassword())) {
                throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
            }
            carService.updatePsw(userToken.getUserId(), newPassword);
        } else {
            ToClientUser toClientUser = toClientUserService.getByUserId(userToken.getUserId());
            if (!Objects.equals(MD5PasswordUtil.MD5(oldPassword), toClientUser.getPassword())) {
                throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
            }
            toClientUser.setPassword(MD5PasswordUtil.MD5(newPassword));
            toClientUser.setUpdateTime(DateTimeUtil.getUTCNowTime());
            toClientUserService.updatePsw(toClientUser);
        }

        return JsonResponseUtil.succ();
    }

    @ApiOperation("添加用户偏好设置")
    @PostMapping(value = "/addPerfence", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult add(@RequestBody ToClientUserperfenceAddDto toClientUserperfenceAddDto) {
        ToClientUser user = getToClientUser();

        Assert.notNull(toClientUserperfenceAddDto.getPerfenceId(),DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(toClientUserperfenceAddDto.getUserId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(toClientUserperfenceAddDto.getPerfenceString(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(toClientUserperfenceAddDto.getUserName(), DetailedErrorType.PARAM_IS_NULL);

        Integer fkIdType = FkIdType.fromUserType(user.getUserType());

        Userperfence p = userPerfenceService.queryByUserIdAndPerfenceId(toClientUserperfenceAddDto.getUserId(), fkIdType, toClientUserperfenceAddDto.getPerfenceId());

        if (p != null) {
            userPerfenceService.update(toClientUserperfenceAddDto.getUserId(), fkIdType, toClientUserperfenceAddDto.getPerfenceId(), toClientUserperfenceAddDto.getPerfenceString());
        }else {
            Userperfence  userperfence= BeanUtil.copyToEntity(toClientUserperfenceAddDto, Userperfence.class);
            userPerfenceService.add(userperfence);
        }
        return JsonResponseUtil.succ();
    }
    @ApiOperation("查询用户偏好设置")
    @GetMapping(value = "/getPerfenceInfo")
    public JsonResult<ToClientUserperfenceAddDto> queryByUserIdAndPId(ToClientUserperfenceDto toClientUserperfenceDto) {
        ToClientUser user = getToClientUser();
        Assert.notNull(toClientUserperfenceDto, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(toClientUserperfenceDto.getPerfenceId(),DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(toClientUserperfenceDto.getUserId(), DetailedErrorType.PARAM_IS_NULL);

        Integer fkIdType = FkIdType.fromUserType(user.getUserType());

        Userperfence p = userPerfenceService.queryByUserIdAndPerfenceId(toClientUserperfenceDto.getUserId(), fkIdType, toClientUserperfenceDto.getPerfenceId());
        ToClientUserperfenceAddDto toClientUserperfenceAddDto = BeanUtil.copyToEntity(p, ToClientUserperfenceAddDto.class);
        return JsonResponseUtil.succ(toClientUserperfenceAddDto);
    }

    @ApiOperation("发送短信验证码")
    @PostMapping(value = "/sendSmsMsg", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult sendSmsMsg(@RequestBody ToClientSmsDto smsDto) {
        // 非空校验
        Assert.notNull(smsDto.getUuid(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(smsDto.getPhone(), DetailedErrorType.PARAM_IS_NULL);

        toClientUserService.sendSmsMsg(smsDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("发送邮箱验证码")
    @PostMapping(value = "/sendEmailMsg", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<EmailUser> sendEmailMsg(@RequestBody ToClientEmailDto toClientEmailDto){
        String lang = getLang();
        //非空校验
        Assert.notNull(toClientEmailDto.getEmail(), DetailedErrorType.PARAM_IS_NULL);

        toClientUserService.sendEmailMsg(toClientEmailDto, lang);
        return JsonResponseUtil.succ();

    }

    @ApiOperation("注册C端用户（v1.7修改）")
    @PostMapping(value = "/register", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ToClientUser> register(@RequestBody ToClientUserDto userDto) {
        String lang = Objects.equals(SysConstant.PROFILE_ABROAD, environment) ? "en" : "cn";
        userDto.setLang(lang);
        boolean phoneNotBlank = StringUtil.isNotBlank(userDto.getPhone());
        boolean emailNotBlank = StringUtil.isNotBlank(userDto.getEmail());
        // 非空校验
        Assert.notNull(userDto.getNewPassword(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(userDto.getVerificationCode(), DetailedErrorType.VERIFIED_CODE_ERROR);
        Assert.notNull(userDto.getUuid(), DetailedErrorType.VERIFIED_CODE_ERROR);
        if (!phoneNotBlank && !emailNotBlank){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        ToClientUser user = toClientUserService.register(userDto);
        return JsonResponseUtil.succ(user);
    }

    @ApiOperation("忘记密码")
    @PostMapping(value = "/forgetPwd", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ToClientUser> forgetPwd(@RequestBody ToClientUserDto userDto) {
        String lang = Objects.equals(SysConstant.PROFILE_ABROAD, environment) ? "en" : "cn";
        userDto.setLang(lang);
        boolean phoneNotBlank = StringUtil.isNotBlank(userDto.getPhone());
        boolean emailNotBlank = StringUtil.isNotBlank(userDto.getEmail());
        // 非空校验
        Assert.notNull(userDto.getVerificationCode(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(userDto.getNewPassword(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(userDto.getUuid(), DetailedErrorType.PARAM_IS_NULL);
        if (!phoneNotBlank && !emailNotBlank){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        ToClientUser user = toClientUserService.forgetPwd(userDto);
        return JsonResponseUtil.succ(user);
    }

    @ApiOperation("修改用户信息，包含头像")
    @PostMapping(value = "/updateUserInfo")
    public JsonResult<String> updateUserInfo(ToClientUserUpdateDto userUpdateDto, MultipartFile file) {
        ToClientUser toClientUser = getToClientUser();
        String lang = toClientUser.getLang();
        // 修改头像
        if (Objects.nonNull(file)) {
            MinIoCommon.checkImageFileIllage(file, 1, "M",lang);
            /** 图片类型 */
            String imageType = "image/" + FilenameUtils.getExtension(file.getOriginalFilename());
            String imageId = imageService.addAndBound(toClientUser.getUserType(), toClientUser.getUserId(), imageType, file);
            return JsonResponseUtil.succ(imageId);
        }
        // 修改用户信息
        toClientUser.setNickName(Objects.isNull(userUpdateDto.getName()) ? toClientUser.getNickName() : userUpdateDto.getName());
        toClientUser.setEmail(Objects.isNull(userUpdateDto.getEmail()) ? toClientUser.getEmail() : userUpdateDto.getEmail());
        toClientUserService.updateSelective(toClientUser);
        //数据库更新后，也更新Redis中的值
        tokenService.setToClientUser(toClientUser.getToken(), toClientUser);
        return JsonResponseUtil.succ("success");
    }

    @ApiOperation("注销用户")
    @PostMapping("/logout")
    public JsonResult<Integer> logout(@ApiParam(value = "用户入参") @RequestBody ToClientUserDto userDto) {
        ToClientUser tokenUser = getToClientUser();
        String lang = tokenUser.getLang();
        boolean phoneNotBlank = StringUtil.isNotBlank(userDto.getPhone());
        boolean emailNotBlank = StringUtil.isNotBlank(userDto.getEmail());
        // 非空校验
        Assert.notNull(userDto.getVerificationCode(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(userDto.getUuid(), DetailedErrorType.PARAM_IS_NULL);
        if (!phoneNotBlank && !emailNotBlank){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        //不属于C端用户则无权操作
        if (!Objects.equals(tokenUser.getUserType(), UserConstant.ACCOUNT_CLIENT_USER)) {
            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        toClientUserService.logout(userDto, tokenUser);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("登出清除用户缓存信息")
    @PostMapping("/exitClearInfo")
    public JsonResult<Integer> exitClearInfo() {
        ToClientUser tokenUser = getToClientUser();
        toClientUserService.exitClearInfo(tokenUser);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("获取服务器时间：请求时间T1（时间戳），服务器收到请求时间T2（时间戳），服务器返回请求时间T3（时间戳）")
    @GetMapping("/getServerTime")
    public JsonResult<Map<String, Object>> getServerTime(@RequestParam Long clientTime) {
        return JsonResponseUtil.succ(userService.getServerTime(clientTime));
    }

    @ApiOperation(value = "心跳检测", notes = "返回'成功'")
    @GetMapping(value = "/heartbeat")
    public JsonResult<Object> heartbeat() {
        return JsonResponseUtil.succ();
    }

    //@GetMapping(value = "/initUserInfo")
    public JsonResult initUserInfo(){
        toClientUserService.initUserInfo();
        return JsonResponseUtil.succ();
    }

    @GetMapping(value = "/initServiceUserId")
    public JsonResult initServiceUserId(){
        toClientUserService.initServiceUserId();
        return JsonResponseUtil.succ();
    }

    @ApiOperation("更新用户新老用户状态标记（v1.7）")
    @PostMapping(value = "/updateUserFlag", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<String> updateUserFlag() {
        ToClientUser userToken = getToClientUser();
        int i = toClientUserService.updateUserFlag(userToken);
        if (i > 0){
            return JsonResponseUtil.succ();
        }else {
            return JsonResponseUtil.fail(SourceErrorType.SERVICE);
        }
    }

    @ApiOperation("查询新老用户状态标记（v1.7）")
    @PostMapping(value = "/getNewUserFlag", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<UserFlagVo> getUserFlag() {
        ToClientUser userToken = getToClientUser();
        UserFlagVo userFlag = toClientUserService.getUserFlag(userToken);
        return JsonResponseUtil.succ(userFlag);
    }

    @Override
    @GetMapping("/getByUserId")
    public JsonResult<RemoteClientUserVo> getByUserId(@RequestParam("userId") Long userId) {
        ToClientUser clientUser = toClientUserService.getByUserId(userId);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(clientUser, RemoteClientUserVo.class));
    }

    @Override
    @PostMapping("/getUserIdByTime")
    public JsonResult<List<Long>> getUserIdByTime(@RequestBody RemoteClientUserTimeDto remoteClientUserTimeDto) {
        List<Long> userIds = toClientUserService.getUserIdByTime(remoteClientUserTimeDto.getTime());
        return JsonResponseUtil.succ(userIds);
    }

    @Override
    @PostMapping("/getListByPhone")
    public JsonResult<List<RemoteClientUserVo>> getListByPhone(@RequestBody RemoteClientUserPhoneDto remoteClientUserPhoneDto) {
        List<ToClientUser> list = toClientUserService.getListByPhone(remoteClientUserPhoneDto.getPhones());
        return JsonResponseUtil.succ(BeanUtil.copyToList(list, RemoteClientUserVo.class));
    }

    @Override
    @PostMapping("/insert")
    public JsonResult<Void> insert(@RequestBody RemoteClientUserDto userDto) {
        toClientUserService.insert(BeanUtil.copyToEntity(userDto, ToClientUser.class));
        return JsonResponseUtil.succ();
    }

    @Override
    @GetMapping("/getByUserName")
    public JsonResult<RemoteClientUserVo> getByUserName(@RequestParam("userName") String userName) {
        ToClientUser toClientUser = toClientUserService.getByUserName(userName);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(toClientUser, RemoteClientUserVo.class));
    }

    @Override
    @PostMapping("/updateServiceUserId")
    public JsonResult<Integer> updateServiceUserId(@RequestBody RemoteClientUserDto userDto) {
        int i = toClientUserService.updateServiceUserId(BeanUtil.copyToEntity(userDto, ToClientUser.class));
        return JsonResponseUtil.succ(i);
    }

    @Override
    @PostMapping("/updateSelective")
    public JsonResult<Void> updateSelective(@RequestBody RemoteClientUserDto userDto) {
        toClientUserService.updateSelective(BeanUtil.copyToEntity(userDto, ToClientUser.class));
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping("/registerAfter")
    public JsonResult<Void> registerAfter(@RequestParam("userId") Long userId, @RequestParam("userName") String userName) {
        toClientUserService.registerAfter(userId, userName);
        return JsonResponseUtil.succ();
    }

    @Override
    @GetMapping("/getUserByPhone")
    public JsonResult<RemoteClientUserVo> getUserByPhone(@RequestParam("phone") String phone) {
        ToClientUser toClientUser = toClientUserService.getUserByPhone(phone);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(toClientUser, RemoteClientUserVo.class));
    }

    @Override
    @PostMapping("/selectByUserIds")
    public JsonResult<List<RemoteClientUserVo>> selectByUserIds(@RequestBody List<Long> userIds) {
        List<ToClientUser> list = toClientUserService.selectByUserIds(userIds);
        return JsonResponseUtil.succ(BeanUtil.copyToList(list, RemoteClientUserVo.class));
    }

    @Override
    public JsonResult<List<GetPhoneByClientUserResDto>> getPhoneByClientUser(GetPhoneByClientUserReqDto getPhoneByClientUserReqDto) {
        return JsonResponseUtil.succ(toClientUserService.getPhoneByClientUser(getPhoneByClientUserReqDto.getUserIdList()));
    }

}
