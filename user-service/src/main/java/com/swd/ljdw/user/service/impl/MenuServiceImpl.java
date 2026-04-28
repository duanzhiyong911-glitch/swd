package com.swd.ljdw.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.general.RemoteLanguageTransService;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.commons.constant.ClientTypeConstant;
import com.swd.ljdw.commons.constant.MenuBusinessEnum;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.translate.AccStaDetailTableHeaders;
import com.swd.ljdw.commons.result.BaseResult;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.constant.HelpCenterMenuConstant;
import com.swd.ljdw.user.constant.MenuConstant;
import com.swd.ljdw.user.constant.RoleTypeConstant;
import com.swd.ljdw.user.convertor.MenuConvertor;
import com.swd.ljdw.user.entity.dto.MenuDelDto;
import com.swd.ljdw.user.entity.dto.MenuSaveDto;
import com.swd.ljdw.user.entity.dto.MenuUpdateDto;
import com.swd.ljdw.user.entity.dto.req.MenuTreeReq;
import com.swd.ljdw.user.entity.po.Employee;
import com.swd.ljdw.user.entity.po.Menu;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.vo.MenuTreeVo;
import com.swd.ljdw.user.entity.vo.MenuVo;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.MenuDao;
import com.swd.ljdw.user.service.EmployeeService;
import com.swd.ljdw.user.service.MenuService;
import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Slf4j
@Service
public class MenuServiceImpl implements MenuService {

    @Resource
    private MenuDao menuDao;
    @Resource
    private RemoteCarService remoteCarService;
    
    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private RemoteLanguageTransService languageTransService;

    @Override
    public void save(MenuSaveDto saveDto) {
        Menu menu = MenuConvertor.INSTANCE.saveDtoToPo(saveDto);
        //数据校验
        verifyForm(menu);

        Date utcDate = DateTimeUtil.getUTCDate();
        menu.setCreateTime(utcDate);
        menu.setUpdateTime(utcDate);
        menuDao.insert(menu);
    }

    @Override
    public void update(MenuUpdateDto updateDto) {
        Menu menu = MenuConvertor.INSTANCE.updateDtoToPo(updateDto);
        //数据校验
        verifyForm(menu);

        menu.setUpdateTime(DateTimeUtil.getUTCDate());
        menuDao.update(menu);
    }

    /**
     * 验证参数是否正确
     */
    private void verifyForm(Menu menu) {
        if (StringUtil.isBlank(menu.getName())) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }

        if (menu.getParentId() == null) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }

        //菜单
        if (menu.getType() == MenuConstant.MenuType.MENU.getValue()) {
            if (StringUtil.isBlank(menu.getUrl())) {
                throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
            }
        }

        //上级菜单类型
        int parentType = MenuConstant.MenuType.CATALOG.getValue();
        if (menu.getParentId() != 0) {
            MenuVo parentMenu = this.getById(menu.getParentId());
            parentType = parentMenu.getType();
        }

        //目录、菜单
        if (menu.getType() == MenuConstant.MenuType.CATALOG.getValue() ||
                menu.getType() == MenuConstant.MenuType.MENU.getValue()) {
            if (parentType != MenuConstant.MenuType.CATALOG.getValue()) {
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
            }
            return;
        }

        //按钮
        if (menu.getType() == MenuConstant.MenuType.BUTTON.getValue()) {
            if (parentType != MenuConstant.MenuType.MENU.getValue()) {
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
            }
        }
    }

    @Override
    public void delete(MenuDelDto delDto, User user) {
        Long menuId = delDto.getMenuId();

        if (menuId <= 31) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }

        //判断是否有子菜单或按钮
        List<Menu> menuList = menuDao.getByParentId(menuId);
        if (menuList.size() > 0) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }

        menuDao.delete(menuId);
    }

    @Override
    public MenuVo getById(Long menuId) {
        Menu menu = menuDao.getById(menuId);
        return MenuConvertor.INSTANCE.poToVo(menu);
    }

    @Override
    public List<MenuVo> list() {
        List<Menu> menuList = menuDao.getAll();
        List<MenuVo> menuVoList = MenuConvertor.INSTANCE.poListToVoList(menuList);
        handleMenuParentName(menuVoList);
        return menuVoList;
    }

    @Override
    public List<Menu> getByParentId(Long parentId) {
        return menuDao.getByParentId(parentId);
    }

    @Override
    public List<MenuVo> getRoleMenuByUser(TokenUser user) {
        HttpServletRequest request = ((ServletRequestAttributes) Objects.requireNonNull(RequestContextHolder.getRequestAttributes())).getRequest();
        String clientType = ClientTypeConstant.getClientTypeStr(request);

        Long roleId= user.getRoleId();
        Integer business = MenuBusinessEnum.getMenuBusinessByClientType(clientType, user.getBuzType());

        //单设备登录的用户，单独处理，返回菜单
        boolean isSingleDeviceLogin = (user.getUserType() == UserConstant.USER_TYPE_CAR);
        boolean isVideoDevice = false;
        List<Menu> menuList = new ArrayList<>();
        if (isSingleDeviceLogin) {
           //判断该设备是不是视频设备，如果不是视频设备，隐藏掉视频相关的菜单
            BaseResult<Boolean> isVideoDeviceResult = remoteCarService.isVideoDevice(user.getUserName());
            isVideoDevice = isVideoDeviceResult.getRet() == 1 && isVideoDeviceResult.getData();
            menuList = menuDao.getMenuListByRolePerm(RoleTypeConstant.TOB_SINGLE_DEVICE_LOGIN_USERS, business);
        } else {
            menuList = getMenus(user, roleId, business);
        }

        if (isSingleDeviceLogin && !isVideoDevice) {
            menuList = menuList.stream()
                    .filter(menu -> !MenuConstant.MENU_MAP.containsKey(menu.getPerms()))
                    .collect(Collectors.toList());
        }
        List<MenuVo> menuVoList = MenuConvertor.INSTANCE.poListToVoList(menuList);
        handleMenuParentName(menuVoList);
        return menuVoList;
    }
    
    private List<Menu> getMenus(TokenUser user, Long roleId, Integer business) {
        List<Menu> menuList = menuDao.getMenuListByRoleId(roleId, business);
        // 获取顶级用户的菜单
        Employee supperAdminOfEnt = employeeService.getSupperAdminOfEnt(user.getEntId());
        // 如果登录用户不是顶级用户，则要获取顶级用户的菜单，与该用户菜单取交集
        if (!user.getUserId().equals(supperAdminOfEnt.getEmployeeId())) {
            Set<Menu> adminMenuList = menuDao.getMenuListByUserId(supperAdminOfEnt.getEmployeeId(), business);
            menuList = menuList.stream().filter(adminMenuList::contains).collect(Collectors.toList());
        }
        return menuList;
    }
    
    
    private void handleMenuParentName(List<MenuVo> menuVoList) {
        Map<Long, String> map = new HashMap<>((int) (menuVoList.size() / 0.75) + 1);
        for (MenuVo menuVo : menuVoList) {
            map.put(menuVo.getMenuId(), menuVo.getName());
        }
        for (MenuVo menuVo : menuVoList) {
            if (map.containsKey(menuVo.getParentId())) {
                menuVo.setParentName(map.get(menuVo.getParentId()));
            }
        }
    }

    @Override
    public List<String> getMenuPermsByRoleId(Long roleId, Integer business) {
        return menuDao.getMenuPermsByRoleId(roleId, business);
    }

    @Override
    public List<MenuTreeVo> getMenuTree(MenuTreeReq req) {
        //只要一二级（目录和菜单） 有个问题：menuType枚举定义0-1-2 数据库用1-2-3，也不知道规不规范的
        List<Menu> menuList = menuDao.getAllByType(req.getMenuTypes());
        if (CollectionUtil.isEmpty(menuList)) {
            return Collections.emptyList();
        }

        List<Integer> codes = menuList.stream()
                .map(Menu::getTrans)
                .filter(Objects::nonNull)
                .map(Integer::valueOf)
                .distinct()
                .collect(Collectors.toList());

        RemoteGetLanguageByCodeReqDto reqDto = new RemoteGetLanguageByCodeReqDto();
        reqDto.setLang(req.getLang());
        reqDto.setCodes(codes);

        Map<Integer, String> transMap = getTranslationMap(reqDto);

        List<MenuTreeVo> voList = menuList.stream().map(menu -> {
            MenuTreeVo vo = new MenuTreeVo();
            BeanUtil.copyProperties(menu, vo);
            vo.setOrgName(vo.getName());
            // 匹配翻译逻辑
            if (menu.getTrans() != null) {
                String translatedName = transMap.get(Integer.valueOf(menu.getTrans()));
                if (translatedName != null) {
                    vo.setName(translatedName);
                }
            }
            return vo;
        }).collect(Collectors.toList());

        // 构建树形结构 (根节点 parentId 默认为 0)
        return buildTree(voList, 0L);
    }

    private Map<Integer, String> getTranslationMap(RemoteGetLanguageByCodeReqDto reqDto) {
        if (CollectionUtil.isEmpty(reqDto.getCodes())) {
            return Collections.emptyMap();
        }

        JsonResult<List<LanguageTransVo>> response = languageTransService.getLanguageByCodes(reqDto);

        if (response != null && response.getData() != null) {
            return response.getData().stream()
                    .collect(Collectors.toMap(
                            LanguageTransVo::getCode,
                            LanguageTransVo::getTrans,
                            // 避免 code 重复导致报错
                            (existing, replacement) -> existing
                    ));
        }
        return Collections.emptyMap();
    }

    private List<MenuTreeVo> buildTree(List<MenuTreeVo> allMenus, Long parentId) {
        return allMenus.stream()
                .filter(menu -> Objects.equals(menu.getParentId(), parentId))
                .peek(menu -> {
                    List<MenuTreeVo> children = buildTree(allMenus, menu.getMenuId());
                    menu.setChildren(children);
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<MenuTreeVo> getMenuTreeForHelpCenter(MenuTreeReq req) {
        List<MenuTreeVo> menuTree = getMenuTree(req);
        return filterMenuTreeForHelpCenter(menuTree);
    }

    /**
     * 过滤菜单树，按层级严格匹配白名单
     */
    private List<MenuTreeVo> filterMenuTreeForHelpCenter(List<MenuTreeVo> menuList) {
        if (CollectionUtil.isEmpty(menuList)) {
            return menuList;
        }
        return menuList.stream()
                // 过滤一级菜单
                .filter(menu -> HelpCenterMenuConstant.isLevelOneAllowed(menu.getOrgName()))
                .peek(menu -> {
                    if (CollectionUtil.isNotEmpty(menu.getChildren())) {
                        // 过滤二级菜单，需要传入父级名称
                        String parentName = menu.getOrgName();
                        List<MenuTreeVo> filteredChildren = menu.getChildren().stream()
                                .filter(child -> HelpCenterMenuConstant.isLevelTwoAllowed(parentName, child.getOrgName()))
                                // 清空三级菜单
                                .peek(child -> child.setChildren(Collections.emptyList()))
                                .collect(Collectors.toList());
                        menu.setChildren(filteredChildren);
                    }
                })
                .collect(Collectors.toList());
    }

}
