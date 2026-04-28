package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.function.pack.entity.dto.version.VersionQueryDTO;
import com.swd.ljdw.function.pack.entity.dto.version.VersionSaveDTO;
import com.swd.ljdw.function.pack.entity.dto.version.VersionUpdateDTO;
import com.swd.ljdw.function.pack.entity.dto.version.VersionUpdateStatusDTO;
import com.swd.ljdw.function.pack.entity.po.Version;
import com.swd.ljdw.function.pack.entity.vo.version.VersionOverviewVO;
import com.swd.ljdw.function.pack.entity.vo.version.VersionVO;

import java.util.List;

/**
 * @author zcone
 */
public interface VersionService extends IService<Version> {

    /**
     * 新增版本
     *
     * @param versionSaveDTO 新增对象
     */
    void save(VersionSaveDTO versionSaveDTO);

    /**
     * 更新版本
     *
     * @param versionUpdateDTO 修改对象
     */
    void update(VersionUpdateDTO versionUpdateDTO);

    /**
     * 通过主键删除
     *
     * @param versionId 主键
     */
    void deleteById(Long versionId);

    /**
     * 通过ID查询版本
     *
     * @param versionId 主键
     * @return 返参对象
     */
    VersionVO queryById(Long versionId);

    /**
     * 分页查询版本列表
     *
     * @param versionQueryDTO 查询对象
     * @return 返参对象Page
     */
    Page<VersionVO> getList(VersionQueryDTO versionQueryDTO);

    /**
     * 版本状态上下架
     *
     * @param versionUpdateStatusDTO 修改对象
     */
    void updateOnSale(VersionUpdateStatusDTO versionUpdateStatusDTO);

    /**
     * 版本排序变更
     */
    void updateSort(List<VersionUpdateStatusDTO> dtoList);

    /**
     * 版本概览
     */
    VersionOverviewVO versionOverview(TokenUser tokenUser);

    Page<VersionVO> getOnSaleList(VersionQueryDTO versionQueryDTO, TokenUser tokenUser);

    VersionVO getVersionByImei(String imei, TokenUser tokenUser);

    VersionVO getVersionByImeis(List<String> imeis, TokenUser tokenUser);

    Version getOnSaleFreeVersion();

    List<Long> getVersionIdListByFunctionId(Long functionId);
}