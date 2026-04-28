package com.swd.ljdw.function.pack.mapper.core;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackage;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.ClientCustomPackageDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.ClientPackageListDto;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PackageListConditionDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.ClientCustomPackageListVO;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.PackageVO;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.PackageFunctionRuleVO;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.ClientPackageListVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * C端-自定义套餐表 Mapper 接口
 * </p>
 *
 * @author ch
 * @since 2023-04-04
 */
@Mapper
public interface ClientPackageMapper extends BaseMapper<ClientPackage> {

    /**
     * 通过套餐id查询套餐及增值规则信息
     * @param packId
     * @return
     */
    PackageVO selectCustomPackageAndFunctionRuleByPackId(Long packId);

    /**
     * 查询套餐信息
     * @param customPackage
     * @return
     */
    List<PackageVO> selectCustomPackageAndFunctionRuleByCondition(ClientCustomPackageDTO customPackage);

    /**
     * 通过服务商id查询套餐列表
     * @param serviceProviderId
     * @param packageListConditionDTO
     * @return
     */
    List<ClientCustomPackageListVO> selectCustomPackagesListByServiceProviderId(@Param("serviceProviderId") Long serviceProviderId,
                                                                                @Param("packageListConditionDTO") PackageListConditionDTO packageListConditionDTO);

    /**
     * 通过服务商id统计套餐
     * @param serviceProviderId
     * @param packageListConditionDTO
     * @return
     */
    Long selectCustomPackagesCountByServiceProviderId(@Param("serviceProviderId") Long serviceProviderId,
                                                      @Param("packageListConditionDTO") PackageListConditionDTO packageListConditionDTO);

    /**
     * app端-通过服务商id获取套餐列表
     * @param clientPackageListDto 套餐列表dto
     * @return ClientPackageListVo
     */
    List<ClientPackageListVo> getPackageListByServiceProviderId(ClientPackageListDto clientPackageListDto);

    /**
     * app端-通过套餐id获取功能规则
     * @param packId 套餐id
     * @return ClientFunctionRuleVO
     */
    List<PackageFunctionRuleVO> getFunctionRuleByPackId(@Param("packId") Long packId);

    /**
     * 根据条件查询服务商相关套餐数据
     * @param packName
     * @param serviceProviderId
     * @return
     */
    List<ClientPackage> selectCustomPackageByConditions(@Param("packName")String packName,
                                                        @Param("serviceProviderId")Long serviceProviderId,
                                                        @Param("onSale")Integer onSale,
                                                        @Param("packType")Integer packType);
}


