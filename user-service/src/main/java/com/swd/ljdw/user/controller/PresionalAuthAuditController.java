package com.swd.ljdw.web.controller.appToClient.profit;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.controller.AbstractController;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.profit.ServiceProviderDTO;
import com.swd.ljdw.user.entity.pojo.withdraw.PresionalAuthAudit.PresionalAuthAudit;
import com.swd.ljdw.user.entity.pojo.withdraw.PresionalAuthAudit.PresionalAuthAuditEditReq;
import com.swd.ljdw.user.entity.pojo.withdraw.PresionalAuthAudit.PresionalAuthAuditReq;
import com.swd.ljdw.user.entity.pojo.withdraw.PresionalAuthAudit.PresionalAuthAuditVO;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.service.IPresionalAuthAuditService;
import com.swd.ljdw.user.service.IServiceProviderService;
import com.swd.ljdw.user.service.ImageCommonService;
import com.swd.ljdw.user.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/**
* @Description: 个人实名审核
* @Author: ZhangQin
* @Date:   2023-10-10
* @Version: V1.0
*/
@Api(tags="个人实名审核")
@RestController
@RequestMapping("/presionalAuthAudit")
@Slf4j
public class PresionalAuthAuditController extends AbstractController {
   @Autowired
   private IPresionalAuthAuditService presionalAuthAuditService;

   @Autowired
   private UserService userService;

   @Autowired
   private ImageCommonService imageCommonService;

   @Autowired
   private IServiceProviderService iServiceProviderService;

   /**
    * 分页列表查询
    *
    * @param req
    * @return
    */
   @ApiOperation(value="个人实名审核-分页列表查询", notes="个人实名审核-分页列表查询")
   @ApiParam(value = "PresionalAuthAuditReq", name = "个人实名审核分页查询请求参数")
   @GetMapping(value = "/selectPage")
   public JsonResult<List<PresionalAuthAuditVO>> selectPage(PresionalAuthAuditReq req) {
       User tokenUser = getUser();
       Long userId = tokenUser.getUserId();
       // 查询当前登录用户的服务商id
       ServiceProviderDTO serviceProviderDTO = iServiceProviderService.selectByBisUserIdEnable(userId);
       // 查询当前登录用户的下一级服务商
       List<ServiceProviderDTO> dtoList = iServiceProviderService.selectByParentId(serviceProviderDTO.getId());
       // 提取服务商id
       List<Long> idList = CollStreamUtil.toList(dtoList, ServiceProviderDTO::getId);
       // 加上自己的服务商id
       idList.add(serviceProviderDTO.getId());
       // 构造查询条件
       LambdaQueryWrapper<PresionalAuthAudit> queryWrapper = new LambdaQueryWrapper<>();
       queryWrapper
               .in(PresionalAuthAudit::getServiceProviderId, idList)
               .eq(null != req.getStatus(),
                       PresionalAuthAudit::getStatus, req.getStatus())
               .eq(null != req.getApplyUserId(),
                       PresionalAuthAudit::getApplyUserId, req.getApplyUserId())
               .eq(CharSequenceUtil.isNotBlank(req.getAuditNumber()),
                       PresionalAuthAudit::getAuditNumber, req.getAuditNumber())
               .between(PresionalAuthAudit::getCreateTime, req.getStartTime(), req.getEndTime())
               .eq(PresionalAuthAudit::getDeleted, 0)
               .orderByDesc(PresionalAuthAudit::getCreateTime);
       // 构造分页
       Page<PresionalAuthAudit> page = new Page<>(req.getPageIndex(), req.getPageSize());
       // 分页查询
       IPage<PresionalAuthAudit> pageList = presionalAuthAuditService.page(page, queryWrapper);
       // 获取数据
       List<PresionalAuthAudit> records = pageList.getRecords();
       // 数据转VO列表
       List<PresionalAuthAuditVO> vos = convert2VOList(records);
       // 设置总数
       JsonResult<List<PresionalAuthAuditVO>> result = JsonResponseUtil.succ(vos);
       result.setTotal((int)pageList.getTotal());
       return result;
   }

   /**
    *  编辑
    * @param req 个人实名审核编辑请求参数
    * @return
    */
   @ApiOperation(value="审核", notes="审核")
   @PostMapping(value = "/update")
   @Transactional(rollbackFor = Exception.class)
   public JsonResult<String> update(@RequestBody PresionalAuthAuditEditReq req) {
       Long id = req.getId();
       Integer auditResult = req.getAuditResult();
       // 主键id和审核结果不能为空
       if (null == id || null == auditResult){
           throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
       }
       int update = presionalAuthAuditService.update(req);
       if (update > 0){
           return JsonResponseUtil.succ("success");
       }else{
           return JsonResponseUtil.fail(SourceErrorType.SERVICE);
       }
   }

    /**
     *  该接口根据服务商id查询审核表最新的一条记录，返回审核状态
     * @return
     */
    @ApiOperation(value="检查", notes="检查")
    @ApiImplicitParam(name = "serviceProviderId", value = "服务商id", required = true)
    @GetMapping(value = "/check")
    public JsonResult<Integer> check(Long serviceProviderId) {
        LambdaQueryWrapper<PresionalAuthAudit> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PresionalAuthAudit::getServiceProviderId, serviceProviderId)
                .eq(PresionalAuthAudit::getDeleted, 0)
                .orderByDesc(PresionalAuthAudit::getCreateTime)
                .last("limit 1");
        List<PresionalAuthAudit> data = presionalAuthAuditService.list(queryWrapper);
        if (CollUtil.isEmpty(data)){
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        return JsonResponseUtil.succ(data.get(0).getStatus());
    }

    /**
     * 转换VO列表
     * @param list
     */
   public List<PresionalAuthAuditVO> convert2VOList(List<PresionalAuthAudit> list){
       List<PresionalAuthAuditVO> voList = BeanUtil.copyToList(list, PresionalAuthAuditVO.class);
       if (CollUtil.isEmpty(voList)){
           return Collections.emptyList();
       }
       HashMap<Long, String> nameMap = new HashMap<>(3);
       HashMap<Integer, String> statusMap = new HashMap<>(3);
       HashMap<Integer, String> auditResultMap = new HashMap<>(2);
       // Mapping for "status"
       statusMap.put(0, "审核中");
       statusMap.put(1, "审核通过");
       statusMap.put(2, "审核不通过");
       // Mapping for "auditResult"
       auditResultMap.put(0, "同意");
       auditResultMap.put(1, "不同意");
       for (PresionalAuthAuditVO vo : voList) {
           // 填充身份证链接
           if (CharSequenceUtil.isNotEmpty(vo.getIdcardFrontUrl())){
               String url = imageCommonService.getUrl(vo.getIdcardFrontUrl());
               vo.setIdcardFrontFullUrl(url);
           }
           if (CharSequenceUtil.isNotEmpty(vo.getIdcardBackUrl())){
               String url = imageCommonService.getUrl(vo.getIdcardBackUrl());
               vo.setIdcardBackFullUrl(url);
           }
           // 申请人名称
           String applyUserName = nameMap.computeIfAbsent(vo.getApplyUserId(), userId -> {
               User applyUser = userService.getByUserId(userId);
               return applyUser.getName() + "(" + applyUser.getUserName() + ")";
           });
           vo.setApplyUserName(applyUserName);
           // 审核人名称
           String auditUserName = nameMap.computeIfAbsent(vo.getAuditUserId(), userId -> {
               User auditUser = userService.getByUserId(userId);
               return auditUser.getName() + "(" + auditUser.getUserName() + ")";
           });
           vo.setAuditUserName(auditUserName);
           vo.setStatusStr(statusMap.get(vo.getStatus()));
           vo.setAuditResultStr(auditResultMap.get(vo.getAuditResult()));
       }
       return voList;
   }

}
