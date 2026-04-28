package com.swd.ljdw.function.pack.controller.pack;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RoleConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.controller.AbstractController;
import com.swd.ljdw.function.pack.entity.pojo.Package.PackageTransferDetail;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PackageTransferDetailDTO;
import com.swd.ljdw.function.pack.service.IPackageTransferDetailService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * PackageTransferDetailController 控制层
 *
 * @author : icxx
 * @version 1.0
 * @since 2023-08-30
 */
@Api(tags = "web端-套餐转移记录详情")
@RestController
@RequestMapping("/packageTransferDetail")
@RequiredArgsConstructor
public class PackageTransferDetailController extends AbstractController {

    private final IPackageTransferDetailService packageTransferDetailService;

    @Value("${client.specialUserId}")
    private Long specialUserId;

    /**
     * 根据记录id查询转移记录详情
     *
     * @param recordId 主键id
     * @return result 结果对象
     */
    @ApiOperation("根据记录id查询转移记录详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "recordId", value = "记录id", dataType = "java.lang.String", required = true)

    })
    @GetMapping("/getByRecordId")
    public JsonResult<List<PackageTransferDetailDTO>> getByRecordId(@RequestParam String recordId) {
        TokenUser userToken = getTokenUser();
        Integer userType = userToken.getUserType();
        Long userId = userToken.getUserId();
        // 管理员、财务角色可查看所有数据，服务商仅能查看操作账号为自己的数据
        if (!RoleConstant.ADMIN_ROLE_ID.equals(userToken.getRoleId()) && !specialUserId.equals(userId)
                && ObjectUtil.notEqual(UserConstant.USER_TYPE_SAAS, userType)) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        // 如果是特殊用户或者服务商
//        if (specialUserId.equals(userId) || ObjectUtil.equals(UserConstant.ACCOUNT_CLIENT, userType)) {
//            // 设置操作账户为自己
//            dto.setOperateAccount(userToken.getUserName());
//        }
        if (CharSequenceUtil.isBlank(recordId)){
            JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        // 权限校验
        List<PackageTransferDetail> list = packageTransferDetailService.getByRecordId(recordId);
        return JsonResponseUtil.succ(convert2DTOList(list));
    }

//    /**
//     * 分页查询
//     *
//     * @param pageNo   页码
//     * @param pageSize 行数
//     * @return result 结果对象
//     */
//    @ApiImplicitParams(value = {@ApiImplicitParam(name = "pageNo", value = "页码", dataType = "int", example = "1"),
//            @ApiImplicitParam(name = "pageSize", value = "行数", dataType = "int", example = "10")})
//    @ApiOperation("分页查询")
//    @GetMapping("selectPage")
//    public JsonResult<PageVO<PackageTransferDetail>> selectPage(@RequestParam int pageNo, @RequestParam int pageSize) {
//        PackageTransferDetailDTO packageTransferDetailDTO = new PackageTransferDetailDTO();
//        //自行填充查询条件
//        PageVO<PackageTransferDetail> pagePo = packageTransferDetailService.selectPage(pageNo, pageSize, convert2Po(packageTransferDetailDTO));
//        return JsonResponseUtil.succ(pagePo);
//    }

    /**
     * 将DTO转换成PO
     *
     * @param packageTransferDetailDTO DTO实体
     * @return DTO
     */
    private PackageTransferDetail convert2Po(PackageTransferDetailDTO packageTransferDetailDTO) {
        if (ObjectUtil.isEmpty(packageTransferDetailDTO)) {
            return null;
        }
        //拷贝属性
        PackageTransferDetail po = BeanUtil.copyProperties(packageTransferDetailDTO, PackageTransferDetail.class);
        //todo 展示字段需要自行转换
        return po;
    }

    /**
     * 将DTO列表转换成PO列表
     *
     * @param packageTransferDetailDTOList DTO实体列表
     * @return List
     */
    private List<PackageTransferDetail> convert2PoList(List<PackageTransferDetailDTO> packageTransferDetailDTOList) {
        if (CollUtil.isEmpty(packageTransferDetailDTOList)) {
            return Collections.emptyList();
        }
        List<PackageTransferDetail> results = new ArrayList<>();
        packageTransferDetailDTOList.forEach(e -> {
            PackageTransferDetail po = convert2Po(e);
            if (ObjectUtil.isNotNull(po)) {
                results.add(po);
            }
        });

        return results;
    }

    /**
     * 将PO转换成DTO
     *
     * @param packageTransferDetail DTO实体
     * @return DTO
     */
    private PackageTransferDetailDTO convert2DTO(PackageTransferDetail packageTransferDetail) {
        if (ObjectUtil.isEmpty(packageTransferDetail)) {
            return null;
        }
        //拷贝属性
        PackageTransferDetailDTO dto = BeanUtil.copyProperties(packageTransferDetail, PackageTransferDetailDTO.class);
        //todo 展示字段需要自行转换
        return dto;
    }

    /**
     * 将PO列表转换成DTO列表
     *
     * @param packageTransferDetailList DTO实体列表
     * @return List
     */
    private List<PackageTransferDetailDTO> convert2DTOList(List<PackageTransferDetail> packageTransferDetailList) {
        if (CollUtil.isEmpty(packageTransferDetailList)) {
            return Collections.emptyList();
        }
        List<PackageTransferDetailDTO> results = new ArrayList<>();
        packageTransferDetailList.forEach(e -> {
            PackageTransferDetailDTO dto = convert2DTO(e);
            if (ObjectUtil.isNotNull(dto)) {
                results.add(dto);
            }
        });

        return results;
    }

//    /**
//     * 根据主键查询
//     *
//     * @param id 主键id
//     * @return result 结果对象
//     */
//    @ApiImplicitParams(value = {@ApiImplicitParam(name = "id", value = "主键id", dataType = "java.lang.String")})
//    @ApiOperation("根据主键查询")
//    @GetMapping("get/{id}")
//    public JsonResult<PackageTransferDetailDTO> selectById(@PathVariable String id) {
//        PackageTransferDetail packageTransferDetail = packageTransferDetailService.selectById(id);
//        return JsonResponseUtil.succ(convert2DTO(packageTransferDetail));
//    }
//
//    /**
//     * 批量删除
//     *
//     * @param ids 主键id，多个都好分隔
//     * @return result 结果对象
//     */
//    @ApiImplicitParams(value = {@ApiImplicitParam(name = "ids", value = "主键id，多个逗号分隔", dataType = "java.lang.String[]")})
//    @ApiOperation("批量删除")
//    @GetMapping("delete/{ids}")
//    public JsonResult<Integer> deleteBatchIds(@PathVariable("ids") String[] ids) {
//        List<String> list = Arrays.asList(ids);
//        int i = packageTransferDetailService.deleteBatchIds(list);
//        return JsonResponseUtil.succ(i);
//    }
//
//    /**
//     * 新增或修改记录
//     *
//     * @param packageTransferDetailDTO 实体DTO
//     * @return result 结果对象
//     */
//    @ApiOperation("新增或修改记录")
//    @PostMapping("saveOrUpdate")
//    public JsonResult<Integer> saveOrUpdate(@ApiParam(name = "packageTransferDetailDTO", value = "实体VO") @RequestBody PackageTransferDetailDTO packageTransferDetailDTO) {
//        Long id = packageTransferDetailDTO.getId();
//        PackageTransferDetail packageTransferDetail = convert2Po(packageTransferDetailDTO);
//        if (id == null) {
//            return JsonResponseUtil.succ(packageTransferDetailService.insert(packageTransferDetail));
//        } else {
//            return JsonResponseUtil.succ(packageTransferDetailService.update(packageTransferDetail));
//        }
//    }
//
//
//    /**
//     * 新增记录
//     *
//     * @param packageTransferDetailDTO 实体DTO
//     * @return result 结果对象
//     */
//    @ApiOperation("新增记录")
//    @PostMapping("insert")
//    public JsonResult<Integer> insert(@ApiParam(name = "packageTransferDetailDTO", value = "实体VO") @RequestBody PackageTransferDetailDTO packageTransferDetailDTO) {
//        int i = packageTransferDetailService.insert(convert2Po(packageTransferDetailDTO));
//        return JsonResponseUtil.succ(i);
//    }
//
//    /**
//     * 修改记录
//     *
//     * @param packageTransferDetailDTO 实体DTO
//     * @return result 结果对象
//     */
//    @ApiOperation("修改记录")
//    @PostMapping("update")
//    public JsonResult<Integer> update(@ApiParam(name = "packageTransferDetailDTO", value = "实体VO") @RequestBody PackageTransferDetailDTO packageTransferDetailDTO) {
//        int i = packageTransferDetailService.update(convert2Po(packageTransferDetailDTO));
//        return JsonResponseUtil.succ(i);
//    }
//
//    /**
//     * 批量新增
//     *
//     * @param packageTransferDetailDTOList 实体DTO
//     * @return result 结果对象
//     */
//    @ApiOperation("批量新增")
//    @PostMapping("insertBatch")
//    public JsonResult<String> insertBatch(@ApiParam(name = "packageTransferDetailDTO", value = "实体列表") @RequestBody List<PackageTransferDetailDTO> packageTransferDetailDTOList) {
//        packageTransferDetailService.insertBatch(convert2PoList(packageTransferDetailDTOList));
//        return JsonResponseUtil.succ("success");
//    }
//
//    /**
//     * 批量更新
//     *
//     * @param packageTransferDetailDTOList 实体DTO
//     * @return result 结果对象
//     */
//    @ApiOperation("批量更新")
//    @PostMapping("updateBatch")
//    public JsonResult<String> updateBatch(@ApiParam(name = "packageTransferDetailDTO", value = "实体列表") @RequestBody List<PackageTransferDetailDTO> packageTransferDetailDTOList) {
//        packageTransferDetailService.updateBatch(convert2PoList(packageTransferDetailDTOList));
//        return JsonResponseUtil.succ("success");
//    }
}
