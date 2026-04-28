package com.swd.ljdw.user.service.impl;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.VersionUtil;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.Env;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.enums.UserSource;
import com.swd.ljdw.commons.pojo.LoginLogMsg;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.JwtUtil;
import com.swd.ljdw.commons.util.NormalizeTransUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.user.constant.EnterpriseConstant;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.dto.req.SudoReqDto;
import com.swd.ljdw.user.entity.po.Employee;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.po.SaasUser;
import com.swd.ljdw.user.mapper.core.DepartmentEmployeeDao;
import com.swd.ljdw.user.mapper.core.EmployeeDao;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.util.BeanUtil;
import com.swd.ljdw.user.util.ImeiUtil;
import com.swd.ljdw.user.util.JacksonUtils;
import com.swd.ljdw.user.util.MD5PasswordUtil;
import io.seata.common.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SaasUserServiceImpl implements SaasUserService, InitializingBean {

    private Map<String,Map<String, Object>> promoteMap = new HashMap<>();

    @Autowired
    private CarService carService;
    @Autowired
    private EmployeeDao employeeDao;
    @Autowired
    DepartmentEmployeeDao departmentEmployeeDao;
    @Autowired
    private UserRoleService userRoleService;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private LoginLogService loginLogService;
    @Autowired
    private ThreadPoolTaskExecutor commonUserThreadPool;
    @Value("${remote.loginUrl}")
    private String remoteLoginUrl;
    @Autowired
    private LanguageService languageService;
    @Value("${remote.saasIOSBeginVersion}")
    private String saasIOSBeginVersion;
    @Value("${remote.saasAndroidBeginVersion}")
    private String saasAndroidBeginVersion;
    @Value("${spring.profiles.active}")
    private String active;

    @Override
    public void afterPropertiesSet() throws Exception {
        log.info("初始化各语言登录翻译");
        for (String lang : LangConstant.allLanCodes) {
            Map<String, Object> updatePromote = getUpdatePromote(lang);
            promoteMap.put(lang, updatePromote);
        }
        log.info("完成初始化各语言登录翻译");
    }

    /**
     * @param name
     * @param password
     * @param timeZoneSecond
     * @param lang
     * @param userAgent
     * @param clientType
     * @return 登录用户信息
     *
     * @see UserServiceImpl#sudo(TokenUser, SudoReqDto)
     */
    @Override
    public SaasUser login(String name, String password, Integer timeZoneSecond, String lang, String userAgent, String clientType, String ip) {
        TokenUser user = null;
        /**判断是用户还是单车*/
        Boolean isImei = ImeiUtil.isImei(name);
        if (isImei) {
            CarDto carDto = carService.getByImei(name);
            if (carDto == null || !MD5PasswordUtil.MD5(password).equalsIgnoreCase(carDto.getPassword())) {
                throw new BaseException(ErrorTranslateCode.INCORRECT_ACCOUNT_OR_PASSWORD);
            }
            if (carDto.getImeiLoginFlag() != null && !carDto.getImeiLoginFlag()) {
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
            }
            user = new TokenUser();
            user.setUserType(UserConstant.USER_TYPE_CAR);
            user.setUserId(carDto.getCarId());
            user.setUserName(carDto.getImei());
            user.setNickName(carDto.getMachineName());
            user.setEntId(carDto.getEntId());
            user.setBuzType(carDto.getClientServiceStatus()==0?UserConstant.USER_BUZ_TOB:UserConstant.USER_BUZ_TOC);
        } else {
            // 判断登录账号的角色是不是业务员？如果是业务员登录APP提示“账号不支持登录”，登录web正常登录。
            if (isBusinessRole(name) && !ClientTypeConstant.PC.equals(clientType)){
                throw new BaseException(DetailedErrorType.NO_FUNCTION_PERMISSION);
            }
            /**普通账号*/
            Employee employee = employeeDao.getByUserName(name);
            if (employee == null) {
                throw new BaseException(ErrorTranslateCode.INCORRECT_ACCOUNT_OR_PASSWORD);
            }
            if (!MD5PasswordUtil.MD5(password).equalsIgnoreCase(employee.getPassword())) {
                throw new BaseException(ErrorTranslateCode.INCORRECT_ACCOUNT_OR_PASSWORD);
            }
            //update lang and timeZone
            employeeDao.updateZoneAndLang(employee.getEmployeeId(),timeZoneSecond, lang);
            user = BeanUtil.copyToEntity(employee, TokenUser.class);
            user.setUserType(UserConstant.USER_TYPE_SAAS);
            user.setUserId(employee.getEmployeeId());
            user.setEntId(employee.getEntId());
            Enterprise enterpriseByEntId = enterpriseService.getEnterpriseByEntId(employee.getEntId());
            if (Objects.isNull(enterpriseByEntId)) {
                throw new BaseException(ErrorTranslateCode.INCORRECT_ACCOUNT_OR_PASSWORD);
            }
            if (!Objects.equals(enterpriseByEntId.getStatus(), EnterpriseConstant.EntStatus.ENABLE.getCode())) {
                throw new BaseException(DetailedErrorType.USER_DISABLE);
            }
            user.setEntType(enterpriseByEntId.getEntType());
            Long roleId = userRoleService.getRoleId(user.getUserId());
            Long deptId = departmentEmployeeDao.getDeptIdByUserId(user.getUserId());
            user.setImageUrl(enterpriseByEntId.getImageUrl());
            user.setDeptId(deptId);
            user.setBuzType(enterpriseByEntId.getEntType()== EnterpriseEnum.SERVICE_PROVIDER.getEntType()?UserConstant.USER_BUZ_TOC:UserConstant.USER_BUZ_TOB);
            user.setRoleId(roleId);
            user.setRootEntEmployee(Objects.equals(enterpriseByEntId.getParentId(), EnterpriseConstant.ROOT_PARENT_ID));
        }
        log.info("[" + name + "]登陆成功");
        user.setPassword(null);
        /*设置时区毫秒数*/
        user.setTimeZone(timeZoneSecond);
        user.setClientType(ClientTypeConstant.getClientType(clientType));
        /*设置客户端语言*/
        user.setLang(lang);
        user.setObjectType(UserUtils.getObjectDto(user).getObjectType());
        String jwtToken = JwtUtil.createJWT(JacksonUtils.getBeanToJson(user));
        SaasUser saasUser = BeanUtil.copyToEntity(user, SaasUser.class);
        saasUser.setToken(jwtToken);
        String mapStatus=redisService.get(RedisConstant.MAP_STATUS);
        saasUser.setMapStatus(mapStatus!=null?mapStatus: MapConstant.MAPSTATUS_YES);
        /** 异步登陆日志 */
        commonUserThreadPool.submit(()->insertLoginLog(userAgent, ip, saasUser));
        return saasUser;
    }

    @Override
    public JsonResult<SaasUser> commonLogin(String name, String password, Integer timeZoneSecond, String lang, String userAgent, String clientType, String ip, String userSource, String appVersion) {
        SaasUser user = null;
        if (UserSource.SAAS.getUserSource().equals(userSource)
                || Env.getAllInternalEnvs().contains(active)
        ){
            // 全部saas用户
            user = this.login(name, password, timeZoneSecond, lang, userAgent, clientType, ip);
            user.setUserSource(UserSource.SAAS.getUserSource());
        } else {

            try {
                // 兼容app体验账号
                if ("test01".equals(name) &&
                    ClientTypeConstant.getAppClientType().contains(clientType)){
                    JsonResult<SaasUser> saasUserJsonResult = this.loginRemoteB(name, password, timeZoneSecond, lang, userAgent, clientType, ip);
                    if (Objects.isNull(saasUserJsonResult.getData())){
                        return JsonResponseUtil.fail(ErrorTranslateCode.B_INCORRECT_ACCOUNT_OR_PASSWORD);
//                        throw new BaseException(ErrorTranslateCode.B_INCORRECT_ACCOUNT_OR_PASSWORD);
                    }
                    user = saasUserJsonResult.getData();
                    user.setUserSource(UserSource.CUSTOMIZE_USER.getUserSource());
                    return JsonResponseUtil.succ(user);
                }
                // 标准用户的openApi
                user = this.login(name, password, timeZoneSecond, lang, userAgent, clientType, ip);
                // 没有升级标准用户
                if (ClientTypeConstant.IOS.equals(clientType) &&
                        org.apache.commons.lang3.StringUtils.isNoneBlank(appVersion) &&
                        !VersionUtil.match(String.format(VersionUtil.SAAS_IOS_VERSION, saasIOSBeginVersion) ,appVersion)){
                    Map<String, Object> updatePromote = getUpdatePromoteByOriginalLang(lang);
                    throw new BaseException("", "-11001", "", updatePromote);
                }
                if (ClientTypeConstant.ANDROID.equals(clientType) &&
                        org.apache.commons.lang3.StringUtils.isNoneBlank(appVersion) &&
                        !VersionUtil.match(String.format(VersionUtil.SAAS_ANDROID_VERSION, saasAndroidBeginVersion) ,appVersion)){
                    Map<String, Object> updatePromote = getUpdatePromoteByOriginalLang(lang);
                    throw new BaseException("", "-11001", "", updatePromote);
                }
                // app旧的，但是被识别成非定制用户，实际上是定制用户 旧接口&clientType（android/ios）
                if (ClientTypeConstant.getAppClientType().contains(clientType)){
                    throw new BaseException("10158", "10004", "请更新至最新版本后才可使用", null);
                }
                user.setUserSource(UserSource.SAAS.getUserSource());
            } catch (BaseException e){
                if (e.getErrorCode().equals(DetailedErrorType.LOGIN_ERROR.getErrorCode())){
                    // 旧B端登录
                    // 定制用户
                    JsonResult<SaasUser> saasUserJsonResult = this.loginRemoteB(name, password, timeZoneSecond, lang, userAgent, clientType, ip);
                    if (Objects.isNull(saasUserJsonResult.getData())){
                        throw new BaseException(ErrorTranslateCode.B_INCORRECT_ACCOUNT_OR_PASSWORD);
                    }
                    user = saasUserJsonResult.getData();
                    user.setUserSource(UserSource.CUSTOMIZE_USER.getUserSource());
                } else {
                    throw e;
                }
            }
        }
        // 监管员不开放APP登录
        if (Objects.equals(RoleConstant.Role.TOB_SUPERVISOR.getRoleId(), user.getRoleId()) && !StringUtils.equalsIgnoreCase(ClientTypeConstant.PC, clientType)) {
            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        return JsonResponseUtil.succ(user);
    }

    @Override
    public void delTheLocationWatchlistCache(SaasUser user) {
        ObjectDto objectDto = new ObjectDto();
        if (EnterpriseEnum.getEntTypeList().contains(user.getEntType())) {
            objectDto.setObjectId(user.getEntId());
        } else{
            objectDto.setObjectId(user.getUserId());
        }
        // 删除缓存
        redisService.del(RedisConstant.MONITOR_GROUP_USER + objectDto.getObjectId()+":"+1);
        redisService.del(RedisConstant.MONITOR_GROUP_USER + objectDto.getObjectId()+":"+0);
        redisService.del(RedisConstant.MONITOR_GROUP_USER + objectDto.getObjectId()+":"+2);
    }

    private Map<String, Object> getUpdatePromoteByOriginalLang(String originalLang) {
        String lang = NormalizeTransUtil.normalizeLang(originalLang);
        return promoteMap.get(lang);
    }

        /**
         * TODO 翻译
         * @return
         */
    private Map<String, Object> getUpdatePromote(String lang){
        Map<String, Object> map1 = new HashMap<>();
        Map<String, String> map2 = new HashMap<>();
        RemoteGetLanguageByCodeReqDto remoteGetLanguageByCodeReqDto = new RemoteGetLanguageByCodeReqDto();
        List<Integer> codes = Lists.newArrayList();
        codes.add(80005);
        codes.add(80000);
        codes.add(80001);
        codes.add(80007);
        codes.add(80003);
        codes.add(80004);
        remoteGetLanguageByCodeReqDto.setCodes(codes);
        remoteGetLanguageByCodeReqDto.setLang(lang);
        List<LanguageTransVo> languageByCodes = languageService.getLanguageByCodes(remoteGetLanguageByCodeReqDto);

        Map<Integer, LanguageTransVo> resultMap = languageByCodes.stream()
                .collect(Collectors.toMap(
                        LanguageTransVo::getCode,
                        Function.identity(),
                        (existing, replacement) -> existing // 或 replacement，根据你需要保留哪个
                ));

        map2.put("msg", resultMap.get(80005).getTrans()); // 80005   系统维护中，服务暂时无法使用，维护时间为：2025-02-13 20:00 ～2025-02-14 08:00
        map2.put("serviceName", resultMap.get(80000).getTrans());  //80000  立即定位
        map2.put("linkName", resultMap.get(80001).getTrans()); //80001   林先生
        map2.put("address", resultMap.get(80007).getTrans()); //80007  广州市科学大道121号
        map2.put("email", resultMap.get(80003).getTrans()); //80003   support@seeworld.com
        map2.put("linkPhone", resultMap.get(80004).getTrans()); //80004  020-82258780
        map1.put("saasErrorVo", map2);
        return map1;
    }

    private JsonResult<SaasUser> loginRemoteB(String name, String password, Integer timeZoneSecond, String lang, String userAgent, String clientType, String ip) {
        try {
            // 对参数进行URL编码
            String encodedName = URLEncoder.encode(name, "UTF-8");
            String encodedPassword = URLEncoder.encode(password, "UTF-8");
//            String encodedLang = URLEncoder.encode(lang, "UTF-8");

            String url = remoteLoginUrl+"name="+encodedName+"&password="+encodedPassword+"&timeZoneSecond="+timeZoneSecond+"&lang="+lang;
            JSONObject reqJsonObject = new JSONObject();
            reqJsonObject.put("name", name);
            reqJsonObject.put("password", password);
            reqJsonObject.put("timeZoneSecond", timeZoneSecond);
            reqJsonObject.put("lang", lang);
            String respJson = HttpUtil.post(url, reqJsonObject.toJSONString(), 3000);
            JSONObject respJsonObject = JSON.parseObject(respJson, JSONObject.class);
            if (Objects.isNull(respJsonObject)){
                return JsonResponseUtil.fail(ErrorTranslateCode.B_INCORRECT_ACCOUNT_OR_PASSWORD);
//                throw new BaseException(ErrorTranslateCode.B_INCORRECT_ACCOUNT_OR_PASSWORD);
            }
            Integer ret = (Integer)respJsonObject.get(ResponseCode.RET);
            if (ResponseCode.SUCC.equals(ret)){
                String userData = respJsonObject.get(ResponseCode.DATA).toString();
                return JsonResponseUtil.succ(JSON.parseObject(userData, SaasUser.class));
            } else {
                // String transCode, String errorCode, String defaultMsg, Object errorData
                String msg = respJsonObject.get(ResponseCode.MSG).toString();
                /**
                 * -10001  用户名不能为空
                 * -10002  密码不能为空
                 * -10003  用户名或者密码错误
                 * -4006   该设备属于C端，请检查设备服务信息
                 * -10026  IMEI login forbbiden!
                 * -103    账号已停用
                 * -3      权限不足
                 */
                String code = respJsonObject.get(ResponseCode.CODE).toString();
//                String reqId = respJsonObject.get("reqId").toString();
                String transCode = getTransCode(code);
                throw new BaseException(transCode, code, msg, null);
            }
        } catch (Exception e){
            log.error("loginRemoteB error!!!name:{} password:{} timeZoneSecond:{} lang:{} userAgent:{} clientType:{} ip:{}",
                    name, password, timeZoneSecond, lang, userAgent,clientType, ip, e);
            return JsonResponseUtil.fail(ErrorTranslateCode.B_INCORRECT_ACCOUNT_OR_PASSWORD);
//            throw new BaseException(ErrorTranslateCode.B_INCORRECT_ACCOUNT_OR_PASSWORD);
        }
    }

    /**
     * TODO 翻译库增加以下旧B端的翻译数据
     */
    private static final Map<String, String> codeMap = Maps.newHashMap();
    static {
        codeMap.put("-10001", "");
        codeMap.put("-10002", "");
        codeMap.put("-10003", "395");
        codeMap.put("-4006", "");
        codeMap.put("-10026", "");
        codeMap.put("-103", "3050");
        codeMap.put("-3", "");
    }

    private String getTransCode(String code) {
        return codeMap.get(code);
    }

    private void insertLoginLog(String userAgent, String ip, SaasUser saasUser) {
        LoginLogMsg loginLog = new LoginLogMsg();
        loginLog.setFkIdType(FkIdType.fromUserType(saasUser.getUserType()));
        loginLog.setFkId(saasUser.getUserId());
        loginLog.setIp(ip);
        loginLog.setAgent(userAgent);
        loginLog.setEntId(saasUser.getEntId());
        loginLogService.insert(loginLog);
    }

    @Override
    public String generateShareToken(Integer fkIdType, Long fkId) {
        TokenUser user;
        if (Objects.equals(FkIdType.DEVICE, fkIdType)) {
            CarDto carDto = carService.getByCarId(fkId);
            if (carDto == null) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }

            user = new TokenUser();
            user.setUserType(UserConstant.USER_TYPE_CAR);
            user.setUserId(carDto.getCarId());
            user.setUserName(carDto.getImei());
            user.setNickName(carDto.getMachineName());
            user.setEntId(carDto.getEntId());
            user.setBuzType(carDto.getClientServiceStatus()==0?UserConstant.USER_BUZ_TOB:UserConstant.USER_BUZ_TOC);
        } else {
            Employee employee = employeeService.getSupperAdminOfEnt(fkId);

            /**普通账号*/
//            Employee employee = employeeDao.get(fkId);

            if (employee == null) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }

            user = BeanUtil.copyToEntity(employee, TokenUser.class);
            user.setUserType(UserConstant.USER_TYPE_SAAS);
            user.setUserId(employee.getEmployeeId());
            user.setEntId(employee.getEntId());
            Enterprise enterpriseByEntId = enterpriseService.getEnterpriseByEntId(employee.getEntId());
            if (Objects.isNull(enterpriseByEntId)) {
                throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
            }
            if (!Objects.equals(enterpriseByEntId.getStatus(), EnterpriseConstant.EntStatus.ENABLE.getCode())) {
                throw new BaseException(DetailedErrorType.USER_DISABLE);
            }
            user.setEntType(enterpriseByEntId.getEntType());
            Long roleId = userRoleService.getRoleId(user.getUserId());
            Long deptId = departmentEmployeeDao.getDeptIdByUserId(user.getUserId());
            user.setImageUrl(enterpriseByEntId.getImageUrl());
            user.setDeptId(deptId);
            user.setBuzType(EnterpriseEnum.SERVICE_PROVIDER.getEntType().equals(enterpriseByEntId.getEntType())?UserConstant.USER_BUZ_TOC:UserConstant.USER_BUZ_TOB);
            user.setRoleId(roleId);
            user.setRootEntEmployee(Objects.equals(enterpriseByEntId.getParentId(), EnterpriseConstant.ROOT_PARENT_ID));
        }
        user.setPassword(null);
        return JwtUtil.createJWT(JacksonUtils.getBeanToJson(user));
    }

    /**
     * 根据账号判断是否为业务员角色：
     * role_perm = tob_swd_business 或 toc_swd_business
     * @param name 账号
     * @return 账号对应的role_perm tob_swd_business 或 toc_swd_business 返回true；否则返回false
     */
    private boolean isBusinessRole(String name) {
        return employeeDao.hasBusinessRole(name) > 0;
    }

    @Override
    public Employee getByUserName(String userName) {
        return employeeDao.getByUserName(userName);
    }

    @Override
    public Employee getByUserId(Long userId) {
        return employeeDao.getByUserId(userId);
    }
}
