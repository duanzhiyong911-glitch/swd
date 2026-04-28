package com.swd.ljdw.user.service.impl;

import cn.hutool.core.util.IdUtil;
import com.google.common.collect.Maps;
import com.swd.ljdw.base.core.util.RoleUtils;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.constant.MenuConstant;
import com.swd.ljdw.user.convertor.RoleConvertor;
import com.swd.ljdw.user.entity.dto.RoleQueryDto;
import com.swd.ljdw.user.entity.dto.RoleSaveDto;
import com.swd.ljdw.user.entity.dto.RoleUpdateDto;
import com.swd.ljdw.user.entity.dto.res.role.EnterpriseRoleResDto;
import com.swd.ljdw.user.entity.dto.res.role.GetRoleMenuResDto;
import com.swd.ljdw.user.entity.po.Employee;
import com.swd.ljdw.user.entity.po.Menu;
import com.swd.ljdw.user.entity.po.Role;
import com.swd.ljdw.user.entity.po.UserRole;
import com.swd.ljdw.user.entity.vo.EntTypeSuperAdminRoleVo;
import com.swd.ljdw.user.entity.vo.RoleVo;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.MenuDao;
import com.swd.ljdw.user.mapper.core.RoleDao;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.util.BeanUtil;
import com.swd.ljdw.user.util.StringUtil;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author zcone
 */
@Service
public class RoleServiceImpl implements RoleService {
	
	@Resource
	private RoleDao roleDao;
	@Autowired
	private RoleMenuService roleMenuService;
	@Autowired
	private LanguageTransService languageTransService;
	@Autowired
	private UserRoleService userRoleService;
	@Autowired
	private EmployeeService employeeService;
	@Autowired
	private MenuDao menuDao;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void save(RoleSaveDto saveDto, TokenUser user) {
		Long tokenUserId = user.getUserId();
		String roleName = saveDto.getRoleName();
		// 检查是否存在该角色
		Boolean flag = this.isExistRole(roleName, tokenUserId);
		if (flag) {
			throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
		}
		// Role loginUserRole = roleDao.getByRoleId(user.getRoleId());
		Role role = RoleConvertor.INSTANCE.saveDtoToPo(saveDto);
		// 默认启用
		role.setStatus(RoleConstant.RoleStatus.ENABLE.getStatus());
		// 默认逻辑不删除
		role.setDeleted(YesOrNoConstant.NO);
		Date utcDate = DateTimeUtil.getUTCDate();
		role.setCreateTime(utcDate);
		role.setUpdateTime(utcDate);
		role.setCreateUser(tokenUserId);
		role.setUpdateUser(tokenUserId);
		role.setType(2);
		role.setGroupId(user.getEntId());
		role.setRoleId(IdUtil.getSnowflakeNextId());
		roleDao.insert(role);

		// todo 校验创建菜单权限

		// 新增角色菜单关联
		roleMenuService.save(role.getRoleId(), saveDto.getPcMenuIds(), MenuConstant.ClientType.PC.getClientType());
		roleMenuService.save(role.getRoleId(), saveDto.getAppMenuIds(), MenuConstant.ClientType.APP.getClientType());
	}

	private Boolean isExistRole(String roleName, Long userId) {
		Role role = roleDao.getByRoleName(roleName, userId);
		return Objects.nonNull(role) ? Boolean.TRUE : Boolean.FALSE;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void update(RoleUpdateDto updateDto, TokenUser user) {
		Long tokenUserId = user.getUserId();
		Long roleId = updateDto.getRoleId();
		Role dbRole = this.getByRoleId(roleId);
		if (Objects.isNull(dbRole)) {
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
		// 只可查看，不可编辑和删除
		if (RoleUtils.isSuperAdmin(roleId)){
			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
		}
		Role role = BeanUtil.copyToEntity(dbRole, Role.class);
		role.setRoleName(updateDto.getRoleName());
		role.setDataPerm(updateDto.getDataPerm());
		if (Objects.nonNull(updateDto.getStatus())) {
			role.setStatus(updateDto.getStatus());
		}
		if (StringUtil.isNotBlank(updateDto.getRemark())) {
			role.setRemark(updateDto.getRemark());
		}
		role.setUpdateTime(DateTimeUtil.getUTCDate());
		role.setUpdateUser(tokenUserId);
		roleDao.update(role);

		// todo 校验创建菜单权限
		roleMenuService.deleteByRoleId(roleId);
		// 新增角色菜单关联
		roleMenuService.update(role.getRoleId(), updateDto.getPcMenuIds(), MenuConstant.ClientType.PC.getClientType());
		roleMenuService.update(role.getRoleId(), updateDto.getAppMenuIds(), MenuConstant.ClientType.APP.getClientType());
	}

	@Override
	public void delete(Long roleId) {
		// 只可查看，不可编辑和删除
		if (RoleUtils.isSuperAdmin(roleId)){
			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
		}
		List<UserRole> userRoles = userRoleService.getByRoleId(roleId);
		if (CollectionUtils.isNotEmpty(userRoles)){
			throw new BaseException(ErrorTranslateCode.ROLE_DELETE_ERROR);
		}
		roleDao.delete(roleId);
	}

	@Override
	public Role getByRoleId(Long roleId) {
	   return roleDao.getByRoleId(roleId);
	}

	@Override
	public List<Role> getList(RoleQueryDto queryDto) {
		return roleDao.getList(queryDto.getStartTime(), queryDto.getEndTime(), queryDto.getOffset(), queryDto.getPageSize());
	}

    @Override
    public List<RoleVo> getRoleList(String queryStr, Long roleId) {
		TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
		List<String> rolePerms = RoleUtils.getRolePerms(tokenUser);
		List<RoleVo> records = roleDao.getRoleList(queryStr, roleId, rolePerms, tokenUser.getEntId());

		Map<Integer, String> translateMap;
		List<Integer> transcodes = records.stream()
				.map(RoleVo::getRoleNameTranscode)
				.filter(Objects::nonNull)
				.collect(Collectors.toList());
		if (!CollectionUtils.isEmpty(transcodes)) {
			translateMap = languageTransService.translate(TranslationTypeEnum.OTHER.getType(), transcodes, tokenUser.getLang());
			records.forEach(item -> Optional.ofNullable(item.getRoleNameTranscode())
					.map(translateMap::get)
					.filter(StringUtil::isNotBlank)
					.ifPresent(item::setRoleName));
		}
		return records;
    }

    @Override
    public JsonResult<List<EnterpriseRoleResDto>> getEnterpriseRoleList(Integer pageIndex, Integer pageSize) {
		TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
		Long entId = tokenUser.getEntId();
		Long roleId = tokenUser.getRoleId();
		Integer offset =(pageIndex - 1) * pageSize;
		List<String> rolePerms = RoleUtils.getRolePerms(tokenUser);
		Integer total = roleDao.countEnterpriseRoleList(entId, roleId, rolePerms);
		if (Objects.isNull(total) || total == 0){
			return JsonResponseUtil.succ(Collections.emptyList(), 0, pageIndex, pageSize);
		}
		List<EnterpriseRoleResDto> enterpriseRoleList = roleDao.getEnterpriseRoleList(entId, roleId, offset, pageSize, rolePerms);
		// 使用 Stream 提取所有非空的 transCode
		List<Integer> transCodes = enterpriseRoleList.stream()
				.flatMap(item -> Stream.of(
						item.getRoleNameTranscode(),
						item.getRemarkTranscode()
				))
				.filter(Objects::nonNull)
				.collect(Collectors.toList());
		// 调用翻译服务
		Map<Integer, String> translateMap = languageTransService.translate(TranslationTypeEnum.OTHER.getType(), transCodes, tokenUser.getLang());

		Map<Long, List<UserRole>> groupedByRoleId = Maps.newHashMap();
		if (CollectionUtils.isNotEmpty(enterpriseRoleList)){
			List<Long> roleIds = enterpriseRoleList.stream().map(EnterpriseRoleResDto::getRoleId).collect(Collectors.toList());
			List<UserRole> userRoles = userRoleService.listByRoleIds(roleIds, entId);
			groupedByRoleId = userRoles.stream().collect(Collectors.groupingBy(UserRole::getRoleId));
		}
		for (EnterpriseRoleResDto enterpriseRoleResDto : enterpriseRoleList) {
			List<UserRole> userRoles = groupedByRoleId.get(enterpriseRoleResDto.getRoleId());
			enterpriseRoleResDto.setCount(org.apache.commons.collections4.CollectionUtils.isEmpty(userRoles)?0:userRoles.size());
			enterpriseRoleResDto.setSuperAdmin(RoleUtils.isSuperAdmin(enterpriseRoleResDto.getRoleId())?1:0);
			enterpriseRoleResDto.setAppMenuIdList(
					this.getRoleMenuList(
							enterpriseRoleResDto.getRoleId(),
							MenuBusinessEnum.getMenuBusinessByMenuBusinessType("app", tokenUser.getBuzType())
					).stream().map(GetRoleMenuResDto::getMenuId).collect(Collectors.toList())
			);
			enterpriseRoleResDto.setPcMenuIdList(
					this.getRoleMenuList(
							enterpriseRoleResDto.getRoleId(),
							MenuBusinessEnum.getMenuBusinessByMenuBusinessType("pc", tokenUser.getBuzType())
					).stream().map(GetRoleMenuResDto::getMenuId).collect(Collectors.toList())
			);
			// 翻译角色名称 和 角色描述
			if (Objects.nonNull(enterpriseRoleResDto.getRoleNameTranscode())){
				enterpriseRoleResDto.setRoleName(translateMap.get(enterpriseRoleResDto.getRoleNameTranscode()));
			}
			if (Objects.nonNull(enterpriseRoleResDto.getRemarkTranscode())){
				enterpriseRoleResDto.setRemark(translateMap.get(enterpriseRoleResDto.getRemarkTranscode()));
			}
		}
		return JsonResponseUtil.succ(enterpriseRoleList, total, pageIndex, pageSize);
    }

	@Override
	public List<GetRoleMenuResDto> getRoleMenuList(Long roleId, Integer business) {
		TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
		List<GetRoleMenuResDto> roleMenuList = roleDao.getRoleMenuList(roleId, business);
		if (Objects.isNull(roleId)) {
			roleMenuList = roleMenuList.stream()
					.collect(Collectors.toMap(GetRoleMenuResDto::getMenuId, menu -> menu, (existing, replacement) -> existing))
					.values()
					.stream()
					.collect(Collectors.toList());
		}
		if (3 == business && Objects.isNull(roleId) && CollectionUtils.isNotEmpty(roleMenuList)){
			// 根据用户类型返回车队版或者基础版
			String appNameByEntType = RoleUtils.getAppNameByEntType(tokenUser.getEntType());
			roleMenuList = filterByAppName(appNameByEntType, roleMenuList);
		}
		Employee supperAdminOfEnt = employeeService.getSupperAdminOfEnt(tokenUser.getEntId());
		if (!Objects.equals(supperAdminOfEnt.getEmployeeId(), tokenUser.getUserId())) {
			roleMenuList = getMenus(roleMenuList, supperAdminOfEnt.getEmployeeId(), business);
		}
		List<Integer> transCodes = roleMenuList.stream().map(GetRoleMenuResDto::getTrans).collect(Collectors.toList());

		if (StringUtil.isBlank(tokenUser.getLang()) || tokenUser.getLang().contains("cn") || CollectionUtils.isEmpty(transCodes)){
			return roleMenuList;
		}
		Map<Integer, String> translateMap = languageTransService.translate(TranslationTypeEnum.EXPORT, transCodes, tokenUser.getLang());
		roleMenuList.forEach(item->{
			String name = translateMap.get(item.getTrans());
			if (Objects.nonNull(item.getTrans()) && StringUtil.isNotBlank(name)){
				item.setName(name);
			}
		});
		return roleMenuList;
	}
	
	private List<GetRoleMenuResDto> getMenus(List<GetRoleMenuResDto> roleMenuList, Long userId, Integer business) {
		Set<Menu> adminMenuList = menuDao.getMenuListByUserId(userId, business);
		Set<Long> adminMenuIds = adminMenuList.stream().map(Menu::getMenuId).collect(Collectors.toSet());
		return roleMenuList.stream().filter(menu -> adminMenuIds.contains(menu.getMenuId())).collect(Collectors.toList());
	}
	
	private List<GetRoleMenuResDto> filterByAppName(String appNameByEntType, List<GetRoleMenuResDto> roleMenuList) {
		GetRoleMenuResDto root = roleMenuList.stream().filter(menu -> menu.getName().equals(appNameByEntType)).findFirst().orElse(null);
		List<GetRoleMenuResDto> childNodes = findChildNodes(root, roleMenuList);
		childNodes.add(root);
		return childNodes;
	}

	private static List<GetRoleMenuResDto> findChildNodes(GetRoleMenuResDto root, List<GetRoleMenuResDto> roleMenuList) {
		List<GetRoleMenuResDto> result = new ArrayList<>();
		// 查找以根节点为父节点的子节点
		for (GetRoleMenuResDto node : roleMenuList) {

			if (root.getMenuId().equals(node.getParentId())) {
				result.add(node);
				result.addAll(findChildNodes(node, roleMenuList)); // 递归查找子节点的子节点
			}

		}
		return result;
	}

	@Override
    public Long getRoleId(Long employeeId) {
		return roleDao.getRoleId(employeeId);
    }

    @Override
    public List<EntTypeSuperAdminRoleVo> getSuperAdminListOfEntType(Integer buzType, String lang) {
		Map<Integer, String> translate = languageTransService.translate(EntType.TRANS_TYPE, EntType.TRANS_CODE_LIST, lang);
		List<EntType> entTypeList = EntType.BUZ_TYPE_ENT_TYPE_MAP.get(buzType);

		List<Long> roleIdList = entTypeList.stream()
				.map(entType -> RoleConstant.ENT_TYPE_SUPER_ROLE_MAP.get(entType.getValue()))
				.map(RoleConstant.Role::getRoleId)
				.collect(Collectors.toList());
		List<RoleVo> roleList = roleDao.getListByRoleIds(roleIdList);
		Map<Long, RoleVo> roleVoMap = roleList.stream()
				.collect(Collectors.toMap(RoleVo::getRoleId, Function.identity()));
		List<EntTypeSuperAdminRoleVo> resList = new ArrayList<>();
		for (EntType entType : entTypeList) {
			RoleConstant.Role role = RoleConstant.ENT_TYPE_SUPER_ROLE_MAP.get(entType.getValue());
			RoleVo roleVo = roleVoMap.get(role.getRoleId());
			EntTypeSuperAdminRoleVo vo = RoleConvertor.INSTANCE.roleVoToEntTypeSuperAdminRoleVo(roleVo);
			vo.setEntTypeName(translate.get(entType.getTransCode()));
			resList.add(vo);
		}
		return resList;
    }

	@Override
	public List<RoleVo> listAllRole() {
		return roleDao.listAllRole();
	}

}
