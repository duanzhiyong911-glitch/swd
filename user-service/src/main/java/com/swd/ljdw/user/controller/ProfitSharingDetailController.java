package com.swd.ljdw.user.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.profit.OrderSumAmountVO;
import com.swd.ljdw.user.entity.pojo.profit.ProfitSharingDetailDTO;
import com.swd.ljdw.user.entity.pojo.profit.ProfitSharingDetailVO;
import com.swd.ljdw.user.entity.pojo.profit.ServiceProviderDTO;
import com.swd.ljdw.user.service.EnterpriseService;
import com.swd.ljdw.user.service.IProfitSharingDetailService;
import com.swd.ljdw.user.service.IServiceProviderService;
import com.swd.ljdw.user.util.*;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.*;

/**
 * 分账详单接口
 *
 * @author : LiuYadai
 * @version 1.0
 * @since 2023年1月30日11:41:08
 */
@Api(tags = "C端APP-分账详单")
@RestController
@RequestMapping("toClient/profitSharingDetail")
public class ProfitSharingDetailController extends AbstractController {

    @Autowired
    private IProfitSharingDetailService profitSharingDetailService;

//    @Autowired
//    private IServiceProviderService serviceProviderService;
    @Autowired
    private EnterpriseService enterpriseService;

//    @Autowired
//    private ToClientPayService payService;
//
//    @ApiOperation("分账测试")
//    @PostMapping("profit")
//    public JsonResult<String> profit( @RequestBody OrderProfitDTO dto) {
//        payService.profit(dto);
//        return JsonResponseUtil.succ("success");
//    }
    /**
     * 将DTO转换成PO
     *
     * @param profitSharingDetailDTO DTO实体
     * @return DTO
     */
    private ProfitSharingDetailVO convert2VO(ProfitSharingDetailDTO profitSharingDetailDTO) {
        if (ObjectUtil.isEmpty(profitSharingDetailDTO)) {
            return null;
        }
        String currency = profitSharingDetailDTO.getCurrency();
        ProfitSharingDetailVO vo = new ProfitSharingDetailVO();
        BeanUtil.copyPropertiesIgnoreNull(profitSharingDetailDTO, vo);
        vo.setAmount(SplicingUtils.splicingMoneySymbol(profitSharingDetailDTO.getAmount(), currency));
        vo.setTotalAmount(SplicingUtils.splicingMoneySymbol(profitSharingDetailDTO.getTotalAmount(), currency));
        vo.setProportion(SplicingUtils.splicingPercentSign(profitSharingDetailDTO.getProportion()));
        vo.setCreateTime(DateTimeUtil.DateTimeToString(profitSharingDetailDTO.getCreateTime()));
        vo.setUpdateTime(DateTimeUtil.DateTimeToString(profitSharingDetailDTO.getUpdateTime()));
        return vo;
    }

    /**
     * 将DTO列表转换成VO列表
     *
     * @param profitSharingDetailDTOList DTO实体列表
     * @return List
     */
    private List<ProfitSharingDetailVO> convert2VOList(List<ProfitSharingDetailDTO> profitSharingDetailDTOList) {
        if (CollUtil.isEmpty(profitSharingDetailDTOList)) {
            return Collections.emptyList();
        }
        List<ProfitSharingDetailVO> results = new ArrayList<>();
        int no = 1;
        for (ProfitSharingDetailDTO dto : profitSharingDetailDTOList) {
            ProfitSharingDetailVO vo = this.convert2VO(dto);
            if(vo!=null){
                vo.setNo(no);
                results.add(vo);
                no++;
            }
        }
        return results;
    }

    /**
     * 分页查询
     *
     * @param pageNo   页码
     * @param pageSize 行数
     * @return result 结果对象
     */
    @ApiImplicitParams(value = {@ApiImplicitParam(name = "pageNo", value = "页码", dataType = "int", dataTypeClass = Integer.class, example = "1", required = true),
            @ApiImplicitParam(name = "pageSize", value = "行数", dataType = "int", dataTypeClass = Integer.class, example = "10"),
            @ApiImplicitParam(name = "profitSharingId", value = "分账单号", dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "orderId", value = "充值单号", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "beginTime", value = "开始时间", dataType = "Date", dataTypeClass = Date.class),
            @ApiImplicitParam(name = "endTime", value = "结束时间", dataType = "Date", dataTypeClass = Date.class),
            @ApiImplicitParam(name = "imei", value = "设备号", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "serviceProviderId", value = "设备服务商id", dataType = "long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "currency", value = "币种", dataType = "String", dataTypeClass = String.class)
    })
    @ApiOperation("分页查询")
    @GetMapping("selectPage")
    public JsonResult<PageVO<ProfitSharingDetailVO>> selectPage(@RequestParam int pageNo, @RequestParam int pageSize,
                                                                @RequestParam(required = false) Long profitSharingId,
                                                                @RequestParam(required = false) String orderId,
                                                                @RequestParam(required = false) Date beginTime,
                                                                @RequestParam(required = false) Date endTime,
                                                                @RequestParam(required = false) String imei,
                                                                @RequestParam(required = false) Long serviceProviderId,
                                                                @RequestParam(required = false) String currency) {
        // 为pageNo和pageSize设置默认值
        pageNo = pageNo <= 0 ? 1 : pageNo;
        pageSize = pageSize <= 0 ? 15 : pageSize;
        int offset = (pageNo - 1) * pageSize;
        // 获取当前登录企业（服务商）信息
        TokenUser user = getTokenUser();
        Enterprise enterprise = enterpriseService.getEnterpriseByEntId(user.getEntId());
        if (Objects.isNull(enterprise)) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 初始化返回的pageVO
        PageVO<ProfitSharingDetailVO> pageVO = new PageVO<>();
        // 根据入参查询分账详情
        PageVO<ProfitSharingDetailDTO> pageDTO = profitSharingDetailService.selectPage(offset, pageSize, enterprise.getEntId(), profitSharingId, orderId, imei, beginTime, endTime, serviceProviderId, currency);
        pageVO.setTotal(pageDTO.getTotal());
        pageVO.setData(convert2VOList(pageDTO.getData()));
        return JsonResponseUtil.succ(pageVO);
    }

    @ApiOperation("分账总额")
    @GetMapping("selectTotalAmount")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "profitSharingId", value = "分账单号", dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "orderId", value = "充值单号", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "beginTime", value = "开始时间", dataType = "Date", dataTypeClass = Date.class),
            @ApiImplicitParam(name = "endTime", value = "结束时间", dataType = "Date", dataTypeClass = Date.class),
            @ApiImplicitParam(name = "imei", value = "设备号", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "serviceProviderId", value = "设备服务商id", dataType = "long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "currency", value = "币种", dataType = "String", dataTypeClass = String.class)
    })
    public JsonResult<List<OrderSumAmountVO>> selectTotalAmount(@RequestParam(required = false) Long profitSharingId,
                                                                @RequestParam(required = false) String orderId,
                                                                @RequestParam(required = false) Date beginTime,
                                                                @RequestParam(required = false) Date endTime,
                                                                @RequestParam(required = false) String imei,
                                                                @RequestParam(required = false) Long serviceProviderId,
                                                                @RequestParam(required = false) String currency) {
        // 获取当前登录企业（服务商）信息
        TokenUser user = getTokenUser();
        Enterprise enterprise = enterpriseService.getEnterpriseByEntId(user.getEntId());
        if (Objects.isNull(enterprise)) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        List<OrderSumAmountVO> orderSumAmountVOList = profitSharingDetailService.sumProfitSharingDetailAmount(enterprise.getEntId(), profitSharingId, orderId, imei, beginTime, endTime, serviceProviderId, currency);
        return JsonResponseUtil.succ(orderSumAmountVOList);
    }

    @ApiOperation("导出")
    @GetMapping("explore")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "profitSharingId", value = "分账单号", dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "orderId", value = "充值单号", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "beginTime", value = "开始时间", dataType = "Date", dataTypeClass = Date.class),
            @ApiImplicitParam(name = "endTime", value = "结束时间", dataType = "Date", dataTypeClass = Date.class),
            @ApiImplicitParam(name = "imei", value = "设备号", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "serviceProviderId", value = "设备服务商id", dataType = "long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "currency", value = "币种", dataType = "String", dataTypeClass = String.class)
    })
    public void explore(HttpServletResponse response,
                        @RequestParam(required = false) Long profitSharingId,
                        @RequestParam(required = false) String orderId,
                        @RequestParam(required = false) Date beginTime,
                        @RequestParam(required = false) Date endTime,
                        @RequestParam(required = false) String imei,
                        @RequestParam(required = false) Long serviceProviderId,
                        @RequestParam(required = false) String currency) {
        TokenUser user = getTokenUser();
        Enterprise enterprise = enterpriseService.getEnterpriseByEntId(user.getEntId());
        if (Objects.isNull(enterprise)) {
            return;
        }
        /*导出标题,国际化*/
        List<String[]> result=new ArrayList<>();
        String lang=user.getLang().toUpperCase();
        if (lang.contains("CN")) {
            String[] titles = {"序号", "分账单号", "分账金额", "充值单号", "设备服务商", "设备号", "充值总额", "分账比例", "时间"};
            result.add(titles);
        } else if (lang.contains("HK") || lang.contains("TW")) {
            String[] titles = {"序號", "分賬單號", "分賬金額", "充值單號", "設備服務商", "設備號", "充值總額", "分賬比例", "時間"};
            result.add(titles);
        } else {
            String[] titles = {"NO", "sub-bill number", "sub-bill amount", "recharge order number", "device service provider", "imei", "Total recharge", "account sharing ratio", "time"};
            result.add(titles);
        }
        List<ProfitSharingDetailDTO> list = profitSharingDetailService.selectList(enterprise.getEntId(), profitSharingId, orderId, beginTime, endTime, imei, serviceProviderId, currency);
        if (list != null && !list.isEmpty()) {
            List<ProfitSharingDetailVO> profitSharingDetailVOList = convert2VOList(list);
            for (ProfitSharingDetailVO vo : profitSharingDetailVOList) {
                String[] item = {
                        String.valueOf(vo.getNo())
                        ,String.valueOf(vo.getId())
                        ,vo.getAmount()
                        ,String.valueOf(vo.getOrderId())
                        ,vo.getEntName()
                        ,vo.getImei()
                        ,vo.getTotalAmount()
                        ,vo.getProportion()
                        ,vo.getCreateTime()
                };
                result.add(item);
            }
        }
        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

}
