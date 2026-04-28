package com.swd.ljdw.user.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.LangEnum;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.config.SnowFlakeComponent;
import com.swd.ljdw.user.config.properties.CustomAppProperties;
import com.swd.ljdw.user.constant.appScopeConstant;
import com.swd.ljdw.user.convertor.CustomAppConvertor;
import com.swd.ljdw.user.convertor.CustomAppSslConvertor;
import com.swd.ljdw.user.entity.dto.customapp.CustomAppDTO;
import com.swd.ljdw.user.entity.dto.customapp.CustomAppListQueryDTO;
import com.swd.ljdw.user.entity.dto.customapp.CustomAppSslDTO;
import com.swd.ljdw.user.entity.dto.res.enterprise.ResDto;
import com.swd.ljdw.user.entity.pojo.customapp.CustomApp;
import com.swd.ljdw.user.entity.pojo.customapp.CustomAppSsl;
import com.swd.ljdw.user.entity.vo.CustomAppInfoVO;
import com.swd.ljdw.user.entity.vo.CustomAppListVO;
import com.swd.ljdw.user.entity.vo.CustomAppVO;
import com.swd.ljdw.user.enums.UploadTypeEnum;
import com.swd.ljdw.user.mapper.core.CustomAppMapper;
import com.swd.ljdw.user.oss.AliOSSUtil;
import com.swd.ljdw.user.service.CustomAppService;
import com.swd.ljdw.user.service.CustomAppSslService;
import com.swd.ljdw.user.service.EnterpriseService;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

/**
* @author 20438
* @description 针对表【t_custom_app(定制应用配置表)】的数据库操作Service实现
* @createDate 2025-10-31 10:33:01
*/
@Service
public class CustomAppServiceImpl extends ServiceImpl<CustomAppMapper, CustomApp> implements CustomAppService{

    @Autowired
    private CustomAppMapper customAppMapper;

    @Autowired
    private CustomAppSslService customAppSslService;

    @Autowired
    private EnterpriseService enterpriseService;

    @Autowired
    private CustomAppProperties customAppProperties;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(CustomAppDTO dto) {
        String domainNameTrim = dto.getDomainName().trim();
        // 检查域名
        ensureDomainUnique(domainNameTrim);
        // 检查客户
        ensureEntUnique(dto.getEntId());

        // 保存App
        CustomApp customApp = CustomAppConvertor.INSTANCE.customAppDTOtoCustomApp(dto);
        customApp.setDomainName(domainNameTrim);
        customApp.setStatus(YesOrNoConstant.NO);
        Date utcDate = DateTimeUtil.getUTCDate();
        customApp.setCreateTime(utcDate);
        customApp.setUpdateTime(utcDate);
        this.save(customApp);

        // 处理SSL
        List<CustomAppSslDTO> customAppSslDTOList = dto.getCustomAppSslList();
        List<CustomAppSsl> appSslArrayList = new ArrayList<>();
        customAppSslDTOList.forEach(sslDTO -> {
            CustomAppSsl ssl = CustomAppSslConvertor.INSTANCE.customAppSslDTOtoCustomAppSsl(sslDTO);
            ssl.setAppId(customApp.getId());
            ssl.setCreateTime(utcDate);
            ssl.setUpdateTime(utcDate);
            appSslArrayList.add(ssl);
        });
        customAppSslService.saveBatch(appSslArrayList);
    }



    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(CustomAppDTO dto) {
        CustomApp customApp = this.getById(dto.getId());
        if (Objects.isNull( customApp)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        String domainNameTrim = dto.getDomainName().trim();
        if(!customApp.getDomainName().equals(domainNameTrim)){
            // 检查域名
            ensureDomainUnique(domainNameTrim);
        }
        BeanUtils.copyProperties(dto, customApp);
        customApp.setDomainName(domainNameTrim);
        customApp.setUpdateTime(DateTimeUtil.getUTCDate());
        this.updateById(customApp);

        // 处理SSL
        List<CustomAppSslDTO> customAppSslDTOList = dto.getCustomAppSslList();
        if(CollectionUtils.isEmpty(customAppSslDTOList)){
            return;
        }
        customAppSslService.removeByAppId(dto.getId());
        List<CustomAppSsl> appSslArrayList = new ArrayList<>();
        customAppSslDTOList.forEach(sslDTO -> {
            CustomAppSsl ssl = CustomAppSslConvertor.INSTANCE.customAppSslDTOtoCustomAppSsl(sslDTO);
            ssl.setAppId(customApp.getId());
            ssl.setCreateTime(DateTimeUtil.getUTCDate());
            ssl.setUpdateTime(DateTimeUtil.getUTCDate());
            appSslArrayList.add(ssl);
        });
        customAppSslService.saveBatch(appSslArrayList);
    }

    @Override
    public void publish(CustomAppDTO dto) {
        CustomApp customApp = this.getById(dto.getId());
        if (Objects.isNull(customApp)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        customApp.setStatus(dto.getStatus());
        customApp.setUpdateTime(DateTimeUtil.getUTCDate());
        this.updateById(customApp);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeById(Long id) {
        // 删除App
        customAppMapper.deleteById(id);
        // 删除SSL
        customAppSslService.removeByAppId(id);
    }

    @Override
    public Page<CustomAppListVO> listCustomApps(CustomAppListQueryDTO query) {
        String parentLink = enterpriseService.getIndexParentLinkStr(query.getEntId());
        IPage<CustomAppListVO> customAppPages = customAppMapper.listCustomApps(Page.of(query.getPageIndex(), query.getPageSize()), query, parentLink);
        if(customAppPages.getTotal() == 0){
            return new Page<>();
        }

        customAppPages.getRecords().forEach(vo -> {
            vo.setLogo(computeLogo(vo));
        });
        return (Page<CustomAppListVO>) customAppPages;
    }

    @Override
    public CustomApp getAppInfoByEntId(Long entId) {
        return customAppMapper.getAppInfoByEntId(entId);
    }

    @Override
    public List<CustomApp> getAppInfoByEntIds(List<Long> entIds) {
        return customAppMapper.getAppInfoByEntIds(entIds);
    }

    @Override
    public CustomAppInfoVO getInfo(Long id) {
        //构造默认app
        if (id == -1L) {
            CustomApp customApp = initDefaultCustomApp();
            CustomAppInfoVO vo = new CustomAppInfoVO();
            vo.setCustomApp(CustomAppConvertor.INSTANCE.customAppToCustomAppVO(customApp));
            return vo;
        }

        CustomApp customApp = this.getById(id);
        if (Objects.isNull(customApp)) {
            return null;
        }
        ResDto baseEnt = enterpriseService.getBaseEnt(customApp.getEntId());
        CustomAppVO customAppVO = CustomAppConvertor.INSTANCE.customAppToCustomAppVO(customApp);
        customAppVO.setEntName(baseEnt.getEntName());
        List<CustomAppSsl> customAppSslList = customAppSslService.selectByAppId(id);

        // 返回结果
        CustomAppInfoVO vo = new CustomAppInfoVO();
        vo.setCustomApp(customAppVO);
        vo.setCustomAppSslList(customAppSslList);
        return vo;
    }

    private CustomApp initDefaultCustomApp() {
        return CustomApp.builder().id(-1L)
                .customScope(appScopeConstant.PC_AND_APP)
                .status(YesOrNoConstant.NO)
                .pcNavLogoPath(AliOSSUtil.getAccessEndpoint() + customAppProperties.getPcNavLogoPath())
                .pcLoginLogoPath(AliOSSUtil.getAccessEndpoint() + customAppProperties.getPcLoginLogoPath())
                .pcBackgroundImagePath(AliOSSUtil.getAccessEndpoint() + customAppProperties.getPcBackgroundImagePath())
                .pcSidebarExpandLogoPath(AliOSSUtil.getAccessEndpoint() + customAppProperties.getPcSidebarExpandLogoPath())
                .pcSidebarCollapseLogoPath(AliOSSUtil.getAccessEndpoint() + customAppProperties.getPcSidebarCollapseLogoPath())
                .pcMobileNavLogoPath(AliOSSUtil.getAccessEndpoint() + customAppProperties.getPcMobileNavLogoPath())
                .pcTabIconPath(AliOSSUtil.getAccessEndpoint() + customAppProperties.getPcTabIconPath())
                .pcShowExperience(YesOrNoConstant.YES)
                .pcDefaultLanguage(LangEnum.EN.getNormalizeLang())
                .appLaunchLogo2xPath(AliOSSUtil.getAccessEndpoint() + customAppProperties.getAppLaunchLogo2xPath())
                .appLaunchLogo3xPath(AliOSSUtil.getAccessEndpoint() + customAppProperties.getAppLaunchLogo3xPath())
                .appLoginLogo2xPath(AliOSSUtil.getAccessEndpoint() + customAppProperties.getAppLoginLogo2xPath())
                .appLoginLogo3xPath(AliOSSUtil.getAccessEndpoint() + customAppProperties.getAppLoginLogo3xPath())
                .appLaunchBottomLogo2xPath(AliOSSUtil.getAccessEndpoint() + customAppProperties.getAppLaunchBottomLogo2xPath())
                .appLaunchBottomLogo3xPath(AliOSSUtil.getAccessEndpoint() + customAppProperties.getAppLaunchBottomLogo3xPath())
                .build();
    }

    @Override
    public CustomAppInfoVO getAppInfo(Long entId) {
        // 构建查找顺序：从当前企业开始，然后依次查找父级企业
        List<Long> searchPath = enterpriseService.buildReversePath(entId);

        List<CustomApp> customAppList = this.getAppInfoByEntIds(searchPath);
        if (CollectionUtils.isEmpty(customAppList)) {
            return null;
        }
        Map<Long, CustomApp> entIdAppMap = customAppList.stream().collect(Collectors.toMap(CustomApp::getEntId, customApp -> customApp));
        // 依次查找直到找到定制APP或搜索完所有层级
        for (Long searchEntId : searchPath) {
            CustomApp customApp = entIdAppMap.get(searchEntId);
            if (Objects.nonNull(customApp)) {
                CustomAppInfoVO vo = new CustomAppInfoVO();
                vo.setCustomApp(CustomAppConvertor.INSTANCE.customAppToCustomAppVO(customApp));
                return vo;
            }
        }
        return null;
    }

    @Override
    public CustomAppInfoVO getPcInfo(String domainName) {
        // 域名合法性校验
        if (Objects.isNull(domainName) || !isValidDomain(domainName.trim())) {
            throw new BaseException(ErrorTranslateCode.MALFORMED_DOMAIN_NAME);
        }

        CustomApp customApp = customAppMapper.getAppInfoByDomainName(domainName.trim());
        if (Objects.isNull(customApp)) {
            return null;
        }
        CustomAppInfoVO vo = new CustomAppInfoVO();
        vo.setCustomApp(CustomAppConvertor.INSTANCE.customAppToCustomAppVO(customApp));
        return vo;
    }

    @Override
    public String uploadFile(MultipartFile file, Integer uploadType) {
        String originalFilename = file.getOriginalFilename();
        if (Objects.isNull(originalFilename)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }

        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();

        if (uploadType.equals(UploadTypeEnum.SSL_CERT.getType())) {
            // 校验证书文件后缀
            if (!".pem.crt.cer.txt".contains(fileExtension)) {
                throw new BaseException(DetailedErrorType.FILE_TYPE_NOT_SUPPORT);
            }
        } else if (uploadType.equals(UploadTypeEnum.SSL_PRIVATE_KEY.getType())) {
            // 校验私钥文件后缀
            if (!".key.pem.txt".contains(fileExtension)) {
                throw new BaseException(DetailedErrorType.FILE_TYPE_NOT_SUPPORT);
            }
        } else if (uploadType.equals(UploadTypeEnum.PC_IMAGE.getType())) {
            // 校验pc图片文件后缀
            if (!".png.jpg.jpeg.gif.ico".contains(fileExtension)) {
                throw new BaseException(DetailedErrorType.FILE_TYPE_NOT_SUPPORT);
            }
        } else if (uploadType.equals(UploadTypeEnum.APP_IMAGE.getType())) {
            // 校验app图片文件后缀
            if (!".png.jpg.jpeg.gif".contains(fileExtension)) {
                throw new BaseException(DetailedErrorType.FILE_TYPE_NOT_SUPPORT);
            }
        }

        String directory = "customApp/" + DateUtil.format(new Date(), DatePattern.SIMPLE_MONTH_PATTERN) + "/" + UploadTypeEnum.getNameFromType(uploadType) + "/";
        String objectName = directory + SnowFlakeComponent.getInstance().nextId() + "-" + originalFilename;
        return AliOSSUtil.upload(file, objectName);
    }

    /**
     * 检查客户是否存在定制应用
     * @param entId: 客户ID
     */
    private void ensureEntUnique(Long entId) {
        Boolean existEnt = customAppMapper.countByEntId(entId);
        if (existEnt) {
            throw new BaseException(ErrorTranslateCode.ENT_ALREADY_HAS_APP);
        }
    }

    /**
     * 检查域名是否存在定制应用
     * @param domainName: 域名
     */
    private void ensureDomainUnique(String domainName) {
        // 域名合法性校验
        if (Objects.isNull(domainName) || !isValidDomain(domainName)) {
            throw new BaseException(ErrorTranslateCode.MALFORMED_DOMAIN_NAME);
        }

        Boolean existDomainName = customAppMapper.countByDomainName(domainName);
        if (existDomainName) {
            throw new BaseException(ErrorTranslateCode.DUPLICATE_DOMAIN_NAME);
        }
    }

    /**
     * 校验域名格式
     * @param domainName: 域名
     * @return: true: 合法, false: 非法
     */
    private boolean isValidDomain(String domainName) {
        // 正则表达式校验域名格式
        String domainRegex = "^(?=.{1,253}$)(?!.*\\.\\..*)([a-zA-Z0-9]([a-zA-Z0-9\\-]{0,61}[a-zA-Z0-9])?\\.)+[a-zA-Z]{2,}$";
        return domainName.matches(domainRegex);
    }

    /**
     * 填充logo字段
     * @param app: 定制应用
     * @return: logo
     */
    private String computeLogo(CustomAppListVO app) {
        Integer scope = app.getCustomScope();
        if (Objects.equals(scope, appScopeConstant.PC) || Objects.equals(scope, appScopeConstant.PC_AND_APP)) {
            return app.getPcLoginLogoPath();
        }
        return app.getAppLaunchLogo2xPath();
    }

}




