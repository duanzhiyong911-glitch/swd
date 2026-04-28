package com.swd.ljdw.function.pack.controller.pack;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.LangConstant;
import com.swd.ljdw.commons.constant.RoleConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.controller.AbstractController;
import com.swd.ljdw.function.pack.entity.pojo.Package.PackageTransferRecord;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PackageTransferRecordDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PackageTransferRecordExcelDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PackageTransferRecordListDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PackageTransferRecordQueryDTO;
import com.swd.ljdw.function.pack.service.IPackageTransferRecordService;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 *
 * PackageTransferRecordController 控制层
 * @author : icxx
 * @since 2023-08-30
 * @version 1.0
 */
@Api(tags = "web端-套餐转移记录")
@RestController
@RequestMapping("/packageTransferRecord")
@RequiredArgsConstructor
public class PackageTransferRecordController extends AbstractController {

	private final IPackageTransferRecordService packageTransferRecordService;

	@Value("${client.specialUserId}")
	private Long specialUserId;

	/**
	 * 分页查询
	 * @param queryDTO
	 * @return result 结果对象
	 */
	@ApiImplicitParam(name = "queryDTO", value = "套餐转移记录查询dto", dataType = "PackageTransferRecordQueryDTO", dataTypeClass = PackageTransferRecordQueryDTO.class)
	@ApiOperation("转移记录列表分页查询")
	@GetMapping("/selectPage")
	public JsonResult<List<PackageTransferRecordListDTO>> selectPage(PackageTransferRecordQueryDTO queryDTO) {
		TokenUser userToken = getTokenUser();
		Integer userType = userToken.getUserType();
		Long userId = userToken.getUserId();
		// 管理员、财务角色可查看所有数据，服务商仅能查看操作账号为自己的数据
		if (!RoleConstant.ADMIN_ROLE_ID.equals(userToken.getRoleId()) && !specialUserId.equals(userId)
				&& ObjectUtil.notEqual(UserConstant.USER_TYPE_SAAS, userType)) {
			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
		}
		// 如果是特殊用户或者服务商
		if (specialUserId.equals(userId) || ObjectUtil.equals(UserConstant.USER_TYPE_SAAS, userType)) {
			if (CharSequenceUtil.isBlank(queryDTO.getOperateAccount())
					|| CharSequenceUtil.equals(userToken.getUserName(), queryDTO.getOperateAccount())){
				// 设置操作账户为自己
				queryDTO.setOperateAccount(userToken.getUserName());
			}else {
				return JsonResponseUtil.succ(new ArrayList<>(0));
			}
		}
		PageVO<PackageTransferRecordListDTO> pageVO = packageTransferRecordService.selectPage(queryDTO);
		JsonResult<List<PackageTransferRecordListDTO>> result = JsonResponseUtil.succ(pageVO.getData());
		Integer total = (int)pageVO.getTotal();
		result.setTotal(total);
		return result;
	}

	@ApiOperation("导出转移记录列表")
	@GetMapping(value = "/exportList")
	public void exportList(PackageTransferRecordQueryDTO queryDTO, HttpServletResponse response) {
		TokenUser userToken = getTokenUser();
		Integer userType = userToken.getUserType();
		Long userId = userToken.getUserId();
		// 管理员、财务角色可查看所有数据，服务商仅能查看操作账号为自己的数据
		if (!RoleConstant.ADMIN_ROLE_ID.equals(userToken.getRoleId()) && !specialUserId.equals(userId)
				&& ObjectUtil.notEqual(UserConstant.USER_TYPE_SAAS, userType)) {
			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
		}
		/*导出标题*/
		List<String[]> result=new ArrayList<>();
		String lang=userToken.getLang().toUpperCase();
		String[] titles = getExportTitles(lang);
		result.add(titles);
		// 如果是特殊用户或者服务商
		if (specialUserId.equals(userId) || ObjectUtil.equals(UserConstant.USER_TYPE_SAAS, userType)) {
			if (CharSequenceUtil.isBlank(queryDTO.getOperateAccount())
					|| CharSequenceUtil.equals(userToken.getUserName(), queryDTO.getOperateAccount())){
				// 设置操作账户为自己
				queryDTO.setOperateAccount(userToken.getUserName());
			}else {
				ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
				return;
			}
		}
		// 查询 client_package_transfer_record和 client_package_transfer_detail的数据
		List<PackageTransferRecordExcelDTO> list = packageTransferRecordService.listExport(queryDTO);
		Integer timeZoneSecond = userToken.getTimeZone();
		if (ArrayUtil.isNotEmpty(list)) {
			for (PackageTransferRecordExcelDTO dto : list) {
				String[] item = mapVOToExportItem(dto, timeZoneSecond);
				result.add(item);
			}
		}
		ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
	}

	private String[] getExportTitles(String lang) {
		String[] titles;
		if (lang.contains(LangConstant.Chinese.toUpperCase())) {
			titles = new String[]{"旧设备号", "新设备号", "功能项", "生效时间", "到期时间", "剩余余量", "操作用户", "操作账号", "操作时间"};
		} else if (lang.contains(LangConstant.HongKong.toUpperCase()) || lang.contains("TW")) {
			titles = new String[]{"舊設備號", "新設備號", "功能項目", "生效時間", "到期時間", "剩余餘量", "操作用戶", "操作帳號", "操作時間"};
		} else {
			titles = new String[]{"Old Imei", "New Imei", "Feature Item", "Effective Time", "Expiration Time", "Remaining Balance", "Operator", "Operation Account", "Operation Time"};
		}
		return titles;
	}

	private String[] mapVOToExportItem(PackageTransferRecordExcelDTO dto, Integer timeZoneSecond) {
		//UTC 转客户本地时间
		String validTime = "";
		String expireTime = "";
		String createTime = "";
		if (ObjectUtil.isNotEmpty(dto.getValidTime())){
			validTime = DateTimeUtil.convertUtc0ToLocalTime(DateUtil.formatDateTime(dto.getValidTime()), timeZoneSecond);
		}
		if (ObjectUtil.isNotEmpty(dto.getExpireTime())){
			expireTime = DateTimeUtil.convertUtc0ToLocalTime(DateUtil.formatDateTime(dto.getExpireTime()), timeZoneSecond);
		}
		if (ObjectUtil.isNotEmpty(dto.getCreateTime())){
			createTime = DateTimeUtil.convertUtc0ToLocalTime(DateUtil.formatDateTime(dto.getCreateTime()), timeZoneSecond);
		}

		return new String[]{
				dto.getOldImei(),
				dto.getNewImei(),
				dto.getFuncName(),
				validTime,
				expireTime,
				dto.getAllowance(),
				dto.getOperateUser(),
				dto.getOperateAccount(),
				createTime
		};
	}

	/**
	 * 将DTO转换成PO
	 *
	 * @param packageTransferRecordDTO DTO实体
	 * @return DTO
	 */
	private PackageTransferRecord convert2Po(PackageTransferRecordDTO packageTransferRecordDTO){
		if(ObjectUtil.isEmpty(packageTransferRecordDTO)){
			return null;
		}
		//拷贝属性
		PackageTransferRecord po = BeanUtil.copyProperties(packageTransferRecordDTO,PackageTransferRecord.class);
		//todo 展示字段需要自行转换
		return po;
	}

	/**
	 * 将DTO列表转换成PO列表
	 *
	 * @param packageTransferRecordDTOList DTO实体列表
	 * @return List
	 */
	private List<PackageTransferRecord> convert2PoList(List<PackageTransferRecordDTO> packageTransferRecordDTOList){
		if(CollUtil.isEmpty(packageTransferRecordDTOList)){
			return Collections.emptyList();
		}
		List<PackageTransferRecord> results = new ArrayList<>();
		packageTransferRecordDTOList.forEach(e-> {
			PackageTransferRecord po = convert2Po(e);
			if(ObjectUtil.isNotNull(po)){
				results.add(po);
			}
		});

		return results;
	}

	/**
	 * 将PO转换成DTO
	 *
	 * @param packageTransferRecord DTO实体
	 * @return DTO
	 */
	private PackageTransferRecordDTO convert2DTO(PackageTransferRecord packageTransferRecord){
		if(ObjectUtil.isEmpty(packageTransferRecord)){
			return null;
		}
		//拷贝属性
		PackageTransferRecordDTO dto = BeanUtil.copyProperties(packageTransferRecord,PackageTransferRecordDTO.class);
		//todo 展示字段需要自行转换
		return dto;
	}

	/**
	 * 将PO列表转换成DTO列表
	 *
	 * @param packageTransferRecordList DTO实体列表
	 * @return List
	 */
	private List<PackageTransferRecordDTO> convert2DTOList(List<PackageTransferRecord> packageTransferRecordList){
		if(CollUtil.isEmpty(packageTransferRecordList)){
			return Collections.emptyList();
		}
		List<PackageTransferRecordDTO> results = new ArrayList<>();
		packageTransferRecordList.forEach(e-> {
			PackageTransferRecordDTO dto = convert2DTO(e);
			if(ObjectUtil.isNotNull(dto)){
				results.add(dto);
			}
		});

		return results;
	}



//	/**
//	 * 根据主键查询
//	 *
//	 * @param id 主键id
//	 * @return result 结果对象
//	 */
//	@ApiImplicitParams(value = {@ApiImplicitParam(name = "id", value = "主键id", dataType = "java.lang.String")})
//	@ApiOperation("根据主键查询")
//	@GetMapping("get/{id}")
//	public JsonResult<PackageTransferRecordDTO> selectById(@PathVariable String id) {
//		PackageTransferRecord packageTransferRecord = packageTransferRecordService.selectById(id);
//		return JsonResponseUtil.succ(convert2DTO(packageTransferRecord));
//	}
//
//	/**
//	 * 批量删除
//	 *
//	 * @param ids 主键id，多个都好分隔
//	 * @return result 结果对象
//	 */
//	@ApiImplicitParams(value = {@ApiImplicitParam(name = "ids", value = "主键id，多个逗号分隔", dataType = "java.lang.String[]")})
//	@ApiOperation("批量删除")
//	@GetMapping("delete/{ids}")
//	public JsonResult<Integer> deleteBatchIds(@PathVariable("ids") String[] ids) {
//		List<String> list = Arrays.asList(ids);
//		int i = packageTransferRecordService.deleteBatchIds(list);
//		return JsonResponseUtil.succ(i);
//	}
//
//	/**
//	 * 新增或修改记录
//	 *
//	 * @param packageTransferRecordDTO 实体DTO
//	 * @return result 结果对象
//	 */
//	@ApiOperation("新增或修改记录")
//	@PostMapping("saveOrUpdate")
//	public JsonResult<Integer> saveOrUpdate(@ApiParam(name = "packageTransferRecordDTO", value = "实体VO") @RequestBody PackageTransferRecordDTO packageTransferRecordDTO) {
//		Long id = packageTransferRecordDTO.getId();
//		PackageTransferRecord packageTransferRecord = convert2Po(packageTransferRecordDTO);
//		if(id==null){
//			return JsonResponseUtil.succ(packageTransferRecordService.insert(packageTransferRecord));
//		}else{
//			return JsonResponseUtil.succ(packageTransferRecordService.update(packageTransferRecord));
//		}
//	}
//
//
//	/**
//	 * 新增记录
//	 *
//	 * @param packageTransferRecordDTO 实体DTO
//	 * @return result 结果对象
//	 */
//	@ApiOperation("新增记录")
//	@PostMapping("insert")
//	public JsonResult<Integer> insert(@ApiParam(name = "packageTransferRecordDTO", value = "实体VO") @RequestBody PackageTransferRecordDTO packageTransferRecordDTO) {
//		int i = packageTransferRecordService.insert(convert2Po(packageTransferRecordDTO));
//		return JsonResponseUtil.succ(i);
//	}
//
//	/**
//	 * 修改记录
//	 *
//	 * @param packageTransferRecordDTO 实体DTO
//	 * @return result 结果对象
//	 */
//	@ApiOperation("修改记录")
//	@PostMapping("update")
//	public JsonResult<Integer> update(@ApiParam(name = "packageTransferRecordDTO", value = "实体VO") @RequestBody PackageTransferRecordDTO packageTransferRecordDTO) {
//		int i = packageTransferRecordService.update(convert2Po(packageTransferRecordDTO));
//		return JsonResponseUtil.succ(i);
//	}
//
//	/**
//	 * 批量新增
//	 *
//	 * @param packageTransferRecordDTOList 实体DTO
//	 * @return result 结果对象
//	 */
//@ApiOperation("批量新增")
//	@PostMapping("insertBatch")
//	public JsonResult<String> insertBatch(@ApiParam(name = "packageTransferRecordDTO", value = "实体列表") @RequestBody List<PackageTransferRecordDTO> packageTransferRecordDTOList) {
//		packageTransferRecordService.insertBatch(convert2PoList(packageTransferRecordDTOList));
//		return JsonResponseUtil.succ("success");
//	}
//
//	/**
//	 * 批量更新
//	 *
//	 * @param packageTransferRecordDTOList 实体DTO
//	 * @return result 结果对象
//	 */
//	@ApiOperation("批量更新")
//	@PostMapping("updateBatch")
//	public JsonResult<String> updateBatch(@ApiParam(name = "packageTransferRecordDTO", value = "实体列表") @RequestBody List<PackageTransferRecordDTO> packageTransferRecordDTOList) {
//		packageTransferRecordService.updateBatch(convert2PoList(packageTransferRecordDTOList));
//		return JsonResponseUtil.succ("success");
//	}
}
