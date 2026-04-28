package com.swd.ljdw.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.ObjectTypeEnum;
import com.swd.ljdw.commons.constant.SysConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.EasyExcelUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.dto.DriverDTO;
import com.swd.ljdw.user.entity.excel.DriverExcelVO;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.pojo.Driver;
import com.swd.ljdw.user.entity.vo.DriverVO;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.DriverDao;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.util.*;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @Description 司机serviceImpl
 * @Author ZCone
 * @Since 2023/6/21 9:42
 */
@Service
@Slf4j
public class DriverServiceImpl extends ServiceImpl<DriverDao, Driver> implements DriverService {

    /**
     * 司机卡号最大长度
     */
    private static final Integer CARD_NUMBER_MAX_LENGTH = 20;

    @Autowired
    private UserService userService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private AuthService authService;
    @Value("${spring.profiles.active}")
    private String proFilesActive;
    @Autowired
    private Environment env;
    @Autowired
    private EnterpriseService enterpriseService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer insert(DriverDTO driverDTO,String lang) {
        Date utcDate = DateTimeUtil.getUTCDate();
//        User user = userService.getByUserId(driverDTO.getBelongUserId());
        String cardNumber = driverDTO.getCardNumber();
        String employeeNumber = driverDTO.getEmployeeNumber();
        String idCard = driverDTO.getIdCard();
        // 校验司机卡号是否已被绑定
        validCardNumberIsBound(cardNumber, lang);
        // 校验员工号
        validEmployeeNumber(employeeNumber, lang);
        // 校验身份证号
        validIdNumber(idCard, lang);
        Driver driver = BeanUtil.copyToEntity(driverDTO, Driver.class);
//        driver.setBelongName(user.getName());
        driver.setCreateTime(utcDate);
        driver.setUpdateTime(utcDate);
        Enterprise enterprise = enterpriseService.getEnterpriseByEntId(driver.getBelongEntId());
        driver.setBelongName(enterprise.getEntName());
        driver.setObjectId(driver.getBelongEntId());
        driver.setObjectType(ObjectTypeEnum.ORGANIZATION.getType());
        return baseMapper.insert(driver);
    }

    @Override
    public String getImprotExcelUrl(TokenUser tokenUser) {
        String fileName;
        if(!tokenUser.getLang().toLowerCase().contains("cn")){
            fileName = SysConstant.DEMO_DRIVER_MANAGE_EN;
        }else  {
            fileName = SysConstant.DEMO_DRIVER_MANAGE_CN;
        }
        String url = env.getProperty("oss.accessEndpoint");
        return url + "file/" + fileName;
    }

    @Override
    public String improtExcel(MultipartFile multipartFile, TokenUser user, Long belongEntId) {
        log.info("------------improtExcel start");
        String lang = user.getLang();
        List<DriverExcelVO> driverExcelVOS = null;
        try {
            // 解析excel
            driverExcelVOS = EasyExcelUtils.readExcel(multipartFile, DriverExcelVO.class);
        } catch (IOException e) {
            throw new BaseException(SourceErrorType.SERVICE);
        }
        int size = driverExcelVOS.size();
        int errorCount = 0;
        StringBuilder errorMsg = new StringBuilder();
        // 处理数据
        for (int i = 1; i <= size; i++) {
            DriverExcelVO driverExcelVO = driverExcelVOS.get(i - 1);
            if(StringUtils.isEmpty(driverExcelVO.getDriverName())){
                log.error("improtExcel BaseException ：{} 行，错误：{}",i+1, "司机名称为空");
                errorMsg.append(i+1).append(",");
                errorCount++;
                continue;
            }
            DriverDTO driverDTO = new DriverDTO();
            BeanUtils.copyProperties(driverExcelVO, driverDTO);
            driverDTO.setBelongEntId(belongEntId);

            try {
                insert(driverDTO,user.getLang());
            }catch (BaseException e){
                log.error("improtExcel BaseException ：{} 行，错误：{}",i+1, e.getMessage());
                errorCount++;
                errorMsg.append(i+1).append(",");
            }
        }
        //String transMsg = languageTransService.transByCodeOnCache(UserErrorType.ANALYSIS_EXCEL_ERROR.getCode(), lang);
        String transMsg = "%s条数据导入成功，有%s条数据导入失败，第%s行失败";
        return String.format(transMsg, (size-errorCount), errorCount, StringUtils.isEmpty(errorMsg)?"":errorMsg.toString().substring(0, errorMsg.toString().length() - 1));
    }




    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer update(DriverDTO driverDTO,String lang) {
//        User user = userService.getByUserId(driverDTO.getBelongUserId());
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        LambdaQueryWrapper<Driver> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Driver::getId, driverDTO.getId());
        Driver dbDriver = baseMapper.selectOne(wrapper);
        if (Objects.isNull(dbDriver)) {
            throw new BaseException(ErrorTranslateCode.DRIVER_IS_NULL);
        }
        dbDriver.setObjectType(ObjectTypeEnum.ORGANIZATION.getType());
        dbDriver.setObjectId(driverDTO.getBelongEntId());
        dbDriver.setBelongEntId(driverDTO.getBelongEntId());
        Enterprise enterprise = enterpriseService.getEnterpriseByEntId(driverDTO.getBelongEntId());
        dbDriver.setBelongName(enterprise.getEntName());
        String cardNumber = driverDTO.getCardNumber();
        String employeeNumber = driverDTO.getEmployeeNumber();
        String idCard = driverDTO.getIdCard();
        // 校验司机卡号是否已被绑定
        if (!Objects.equals(cardNumber, dbDriver.getCardNumber())) {
            validCardNumberIsBound(cardNumber, lang);
        }
        // 校验员工号
        if (!Objects.equals(employeeNumber, dbDriver.getEmployeeNumber())) {
            validEmployeeNumber(employeeNumber, lang);
        }
        // 校验身份证号
        if (!Objects.equals(idCard, dbDriver.getIdCard())) {
            validIdNumber(idCard, lang);
        }
        dbDriver.setDriverName(driverDTO.getDriverName());
        dbDriver.setCardNumber(driverDTO.getCardNumber());
        dbDriver.setPhone(driverDTO.getPhone());
        dbDriver.setEmail(driverDTO.getEmail());
        dbDriver.setAddress(driverDTO.getAddress());
        dbDriver.setRemark(driverDTO.getRemark());
        dbDriver.setEmployeeNumber(employeeNumber);
        dbDriver.setIdCard(idCard);
        dbDriver.setGroupName(driverDTO.getGroupName());
        dbDriver.setRegion(driverDTO.getRegion());
        dbDriver.setHub(driverDTO.getHub());
        dbDriver.setUpdateTime(DateTimeUtil.getUTCDate());
        return baseMapper.updateById(dbDriver);
    }

    /**
     * 校验司机卡号是否被绑定
     * @param cardNumber 司机卡号
     */
    private void validCardNumberIsBound(String cardNumber, String lang) {
        if (StringUtils.isBlank(cardNumber)) {
            return;
        }
        if (cardNumber.length() > CARD_NUMBER_MAX_LENGTH) {
            throw new BaseException(ErrorTranslateCode.DRIVER_CARD_NUMBER_IS_TOO_LONG);
        }
        // 校验是否在库里
        LambdaQueryWrapper<Driver> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Driver::getCardNumber, cardNumber);
        Driver dbDriver = baseMapper.selectOne(wrapper);
        if (Objects.nonNull(dbDriver)) {
            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS, ErrorTranslateCode.DRIVER_CARD_NUMBER_IS_BOUND.getTransCode(), cardNumber);
        }
    }

    /**
     * 校验员工号
     * @param str 员工号
     */
    private void validEmployeeNumber(String str, String lang) {
        if (StringUtil.isBlank(str)) {
            return;
        }
        // 校验是否在库里
        LambdaQueryWrapper<Driver> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Driver::getEmployeeNumber, str);
        Driver dbDriver = baseMapper.selectOne(wrapper);
        if (Objects.nonNull(dbDriver)) {
            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS, ErrorTranslateCode.DUPLICATE_EMPLOYEE_NUMBER.getTransCode(), str);
        }
    }

    /**
     * 校验身份证号
     * @param str 身份证号
     */
    private void validIdNumber(String str, String lang) {
        if (StringUtil.isBlank(str)) {
            return;
        }
        // 校验是否在库里
        LambdaQueryWrapper<Driver> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Driver::getIdCard, str);
        Driver dbDriver = baseMapper.selectOne(wrapper);
        if (Objects.nonNull(dbDriver)) {
            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS, ErrorTranslateCode.DUPLICATE_ID_NUMBER.getTransCode(), str);
        }
    }

    @Override
    public JsonResult<List<DriverVO>> getList(DriverDTO driverDTO, TokenUser user) {
        driverDTO.setIsChild(Objects.isNull(driverDTO.getIsChild()) ? 0 : driverDTO.getIsChild());
        driverDTO.setBelongEntId(driverDTO.getBelongEntId() == null ? user.getEntId() : driverDTO.getBelongEntId());
        
        if (driverDTO.getIsChild() == 1) {
            Enterprise enterprise = enterpriseService.getEnterpriseByEntId(driverDTO.getBelongEntId());
            driverDTO.setParentLink(enterprise.getParentLink());
        }
        Integer total = baseMapper.getDriverCount(driverDTO);
        if (total == 0) {
            return JsonResponseUtil.succ(Collections.emptyList(), 0, driverDTO.getPageIndex(), driverDTO.getPageSize());
        }
        List<Driver> driverPage = baseMapper.getDriverList(driverDTO);
        
        List<Long> objectIds = driverPage.stream().map(Driver::getObjectId).distinct().collect(Collectors.toList());
        // 获取企业信息
        List<Enterprise> enterpriseList = enterpriseService.getEnterpriseList(objectIds);
        Map<Long, String> entNameMap = enterpriseList.stream().collect(Collectors.toMap(Enterprise::getEntId, Enterprise::getEntName, (v1, v2) -> v1));
        driverPage.forEach(record ->
            record.setBelongName(Objects.nonNull(entNameMap.get(record.getObjectId())) ? entNameMap.get(record.getObjectId()):""));
        return JsonResponseUtil.succ(
                BeanUtil.copyToList(driverPage, DriverVO.class),
                total,
                driverDTO.getPageIndex(),
                driverDTO.getPageSize()
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void boundBatch(List<DriverDTO> driverDTOS, TokenUser user) {
        List<String> cardNumbers = driverDTOS.stream().map(DriverDTO::getCardNumber).collect(Collectors.toList());
        for (String cardNumber : cardNumbers) {
            validCardNumberIsBound(cardNumber, user.getLang());
        }
        Map<Long, String> cardMap = driverDTOS.stream().collect(Collectors.toMap(DriverDTO::getId, DriverDTO::getCardNumber));
        LambdaQueryWrapper<Driver> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Driver::getId, cardMap.keySet());
        List<Driver> drivers = baseMapper.selectList(wrapper);
        for (Driver driver : drivers) {
            Long id = driver.getId();
            if (cardMap.containsKey(id)) {
                driver.setCardNumber(cardMap.get(id));
                driver.setUpdateTime(DateTimeUtil.getUTCDate());
                baseMapper.updateById(driver);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unBoundBatch(List<String> ids) {
        LambdaQueryWrapper<Driver> wrapper = new LambdaQueryWrapper<>();
        List<Long> collect = ids.stream().map(Long::valueOf).collect(Collectors.toList());
        wrapper.in(Driver::getId, collect);
        List<Driver> drivers = baseMapper.selectList(wrapper);
        for (Driver driver : drivers) {
            driver.setCardNumber(null);
            driver.setUpdateTime(DateTimeUtil.getUTCDate());
            baseMapper.updateById(driver);
        }
    }

    @Override
    public void getListExport(DriverDTO driverDTO, TokenUser user, HttpServletResponse response) {
        driverDTO.setPageSize(null);
        List<DriverVO> drivers = this.getList(driverDTO, user).getData();
        // Excel表头
        String tableHeaders = excelHeaderBuilderService.getDriverTableHeaders(user);
        // 导出标题,国际化
        List<List<String>> result = new ArrayList<>();
        String lang = user.getLang().toUpperCase();
        List<String> items;
        int index = 1;
        for (DriverVO driver : drivers) {
            items = new ArrayList<>();
            items.add(String.valueOf(index++));
            items.add(Optional.ofNullable(driver.getDriverName()).orElse("未知司机"));
            items.add(driver.getBelongName());
            items.add(Optional.ofNullable(driver.getCardNumber()).orElse("-"));
            items.add(Optional.ofNullable(driver.getPhone()).orElse("-"));
            items.add(Optional.ofNullable(driver.getEmail()).orElse("-"));
            items.add(Optional.ofNullable(driver.getIdCard()).orElse("-"));
            items.add(Optional.ofNullable(driver.getEmployeeNumber()).orElse("-"));
            items.add(Optional.ofNullable(driver.getGroupName()).orElse("-"));
            items.add(Optional.ofNullable(driver.getRegion()).orElse("-"));
            items.add(Optional.ofNullable(driver.getHub()).orElse("-"));
            items.add(Optional.ofNullable(driver.getRemark()).orElse("-"));
            result.add(items);
        }
        if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }
        ExportExcelUtils.exportExcelByList(response, tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    private LambdaQueryWrapper<Driver> driverQueryCondition(DriverDTO driverDTO, ObjectDto objectDto) {
        LambdaQueryWrapper<Driver> wrapper = new LambdaQueryWrapper<>();
        if (StringUtil.isNotBlank(driverDTO.getDriverName())) {
            wrapper.like(Driver::getDriverName, driverDTO.getDriverName());
        }
        if (StringUtil.isNotBlank(driverDTO.getCardNumber())) {
            wrapper.like(Driver::getCardNumber, driverDTO.getCardNumber());
        }
        if (StringUtil.isNotBlank(driverDTO.getEmployeeNumber())) {
            wrapper.like(Driver::getEmployeeNumber, driverDTO.getEmployeeNumber());
        }
        if (StringUtil.isNotBlank(driverDTO.getIdCard())) {
            wrapper.like(Driver::getIdCard, driverDTO.getIdCard());
        }
        Long entId = driverDTO.getBelongEntId();
        List<Long> objectIds = new ArrayList<>();
        if (Objects.nonNull(entId)) {
            if(driverDTO.getIsChild() == 1){
                objectIds = enterpriseService.queryChildrenIdList(entId, true, true);
            } else {
                objectIds.add(entId);
            }
        } else {
            if(driverDTO.getIsChild() == 1){
                objectIds = enterpriseService.queryChildrenIdList(objectDto.getObjectId(), true, true);
            }else{
                objectIds.add(objectDto.getObjectId());
            }
        }
        wrapper.in(Driver::getObjectId, objectIds);
        wrapper.eq(Driver::getObjectType, objectDto.getObjectType());
        wrapper.orderByDesc(Driver::getCreateTime);
        return wrapper;
    }

    @Override
    public DriverVO getById(Long id, TokenUser user) {
        Driver driver = baseMapper.selectById(id);
        // 登录用户不能查看其上级司机归属的司机信息
        if (Objects.nonNull(driver) && Objects.nonNull(driver.getObjectId())) {
            authService.checkEntAuth(user, driver.getObjectId());
        }
        return BeanUtil.copyToEntity(driver, DriverVO.class);
    }



}
