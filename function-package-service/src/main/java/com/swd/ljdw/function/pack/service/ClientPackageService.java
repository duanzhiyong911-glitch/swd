package com.swd.ljdw.function.pack.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackage;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.*;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.*;
import com.swd.ljdw.function.pack.entity.pojo.user.ToClientUser;
import com.swd.ljdw.commons.result.JsonResult;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * <p>
 * C端-自定义套餐表 服务类
 * </p>
 *
 * @author ch
 * @since 2023-04-04
 */
public interface ClientPackageService extends IService<ClientPackage> {

    /**
     * 套餐创建
     *
     * @param packageEntityDTO
     * @return
     */
    JsonResult create(ClientCustomPackageDTO packageEntityDTO);

    /**
     * 套餐列表查询
     *
     * @param packageListConditionDTO
     * @return
     */
    JsonResult<List<ClientCustomPackageListVO>> select(PackageListConditionDTO packageListConditionDTO);

    /**
     * 根据条件查询服务商相关套餐数据
     * @param packName
     * @param serviceProviderId
     * @return
     */
    List<ClientPackage> selectCustomPackageByConditions(String packName, Long serviceProviderId, Integer onSale, Integer packType);

    /**
     * 根据id删除套餐
     *
     * @param packId
     * @return
     */
    int deleteCustomPackageById(Long packId);

    /**
     * 条件修改套餐
     * @param customPackageDTO
     * @return
     */
    int updateCustomPackageCondition(ClientCustomPackageDTO customPackageDTO);



    /**
     * 套餐详情
     * @param packId
     * @return
     */
    PackageVO detail(Long packId);

    /**
     * 根据套餐id更新上下架状态
     * @param packId
     * @param onSale
     * @return
     */
    int updateStatus(Long packId,Integer onSale);

    /**
     * 套餐查询
     * @param customPackage
     * @return
     */
    JsonResult<List<CustomPackageListVO>> selectCustomPackageList(ClientCustomPackageListDTO customPackage);


    /**
     * 导出套餐
     * @param clientCustomPackage
     * @param response
     */
    void exportPackage(ClientCustomPackageExportDTO clientCustomPackage, HttpServletResponse response);


    /**
     * 导出套餐列表
     * @param packageListConditionDTO
     * @param response
     */
    void exportPackageList(PackageListConditionDTO packageListConditionDTO, HttpServletResponse response);



    /**
     * app端-获取套餐列表
     *
     * @param clientPackageListDto 套餐列表dto
     * @param clientUser
     * @return ClientPackageListVo
     */
    List<ClientPackageListVo> getPackageList(ToClientUser toClientUser, ClientPackageListDto clientPackageListDto, ToClientUser clientUser);

    /**
     * app端-获取套餐列表-国际版
     *
     * @param clientPackageListDto 套餐列表dto
     * @param clientUser
     * @return ClientPackageListVo
     */
    List<ClientPackageListVo> getAbroadPackageList(ToClientUser toClientUser, ClientPackageListDto clientPackageListDto);

    /**
     * app端-通过套餐id获取功能规则
     * @param packId 套餐id
     * @return ClientFunctionRuleVO
     */
    List<PackageFunctionRuleVO> getFunctionRuleByPackId(Long packId);

    /**
     * app端-通过服务商id获取套餐列表
     * @param clientUser
     * @return ClientCustomPackageListVO
     */
    JsonResult<List<ClientCustomPackageListVO>> getAllPackageListV2(ToClientUser clientUser, ClientPackageListDto clientPackageListDto);

    ClientPurchasedVo getPurchasedInfo(Long carId);

    ClientPackagePaymentDetailVo getPackagePaymentDetail(ClientPackagePaymentDetailDTO clientPackagePaymentDetailDTO);

    ClientPackageChargeVo calculateFees(ClientPackageChargeDTO clientPackageChargeDTO);

    VaildPackageVo validPackage(String imei);
}
