package com.swd.ljdw.user.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.user.entity.dto.SaasProfitSharingDetailQueryDTO;
import com.swd.ljdw.user.entity.po.SaasProfitSharingDetail;
import com.swd.ljdw.user.entity.vo.SaasProfitCalcAmountAndOrderIdVO;
import com.swd.ljdw.user.entity.vo.SaasProfitSharingDetailListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface SaasProfitSharingDetailMapper extends BaseMapper<SaasProfitSharingDetail> {

    /**
     * 分账详单列表查询
     * @param queryDTO 查询dto
     * @return SaasProfitSharingDetailVO
     */
    List<SaasProfitSharingDetailListVO> getList(@Param("queryDTO") SaasProfitSharingDetailQueryDTO queryDTO);

    /**
     * 分账详单列表查询（不包含订单详情信息（t_saas_order））
     *
     * @param page        分页
     * @param queryDTO    查询参数dto
     * @param orderIdList
     * @return 分账详单信息的分页数据
     */
    Page<SaasProfitSharingDetailListVO> getProfitSharingDetailList(@Param("page") IPage<SaasProfitSharingDetailListVO> page, @Param("queryDTO") SaasProfitSharingDetailQueryDTO queryDTO, @Param("orderIdList") List<Long> orderIdList);

    /**
     * 分账详单合计总额（尚未关联订单表(t_saas_order)过滤，需要在service层处理）
     *
     * @param queryDTO    查询dto
     * @param orderIdList
     * @return SaasProfitCalcAmountAndOrderIdVO
     */
    List<SaasProfitCalcAmountAndOrderIdVO> getCalcAmountTmp(@Param("queryDTO") SaasProfitSharingDetailQueryDTO queryDTO, @Param("orderIdList") List<Long> orderIdList);

}
