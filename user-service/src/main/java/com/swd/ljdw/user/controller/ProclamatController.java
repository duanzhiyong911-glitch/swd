package com.swd.ljdw.user.controller;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.CommonUtil;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.convertor.EnterpriseConvertor;
import com.swd.ljdw.user.entity.dto.ProclamatUpdateReqDto;
import com.swd.ljdw.user.entity.dto.req.ProclamationDeleteReq;
import com.swd.ljdw.user.entity.dto.req.ProclamationReadReq;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.pojo.Proclamat;
import com.swd.ljdw.user.entity.pojo.ProclamatRead;
import com.swd.ljdw.user.entity.pojo.ProclamatRecipients;
import com.swd.ljdw.user.entity.pojo.query.ProclamatReq;
import com.swd.ljdw.user.entity.vo.EnterpriseVo;
import com.swd.ljdw.user.enums.NotificationScopeEnum;
import com.swd.ljdw.user.service.EnterpriseService;
import com.swd.ljdw.user.service.ProclamatReadService;
import com.swd.ljdw.user.service.ProclamatRecipientsService;
import com.swd.ljdw.user.service.ProclamatService;
import com.swd.ljdw.user.util.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 公告管理
 *
 * @author saiuna
 * @date 2020-12-18 15:19:19
 */

@Api(tags = "公告管理")
@RestController
@RequestMapping("/proclamat")
@RefreshScope
public class ProclamatController extends AbstractController {
    @Autowired
    private ProclamatService proclamatService;

    @Autowired
    private ProclamatReadService proclamatReadService;

    @Autowired
    private ProclamatRecipientsService proclamatRecipientsService;

    @Autowired
    private EnterpriseService enterpriseService;

    @Value("${proclamation.blacklistedUsers:#{null}}")
    private List<Long> blacklistedUsers;

    /**
     * 列表
     *
     * @author saiuna
     * @date 2020-12-18 15:19:19
     */
    @ApiOperation("公告列表")
    @GetMapping("/manager/list")
   // @RequiresPermissions("proclamat:manager:list")
    public JsonResult<List<Proclamat>> list(ProclamatReq req) {
        Map<String, Object> map = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);
        map.put("deleted", Boolean.FALSE);
        Integer count = proclamatService.getListCount(map);
        List<Proclamat> list = new ArrayList<>(count + 1);
        if (count > 0) {
            list = proclamatService.getList(map);
        }
        return JsonResponseUtil.succ(list, count, req);
    }

    /**
     * 系统公告弹窗
     *
     * @param req
     * @return
     */
    @ApiOperation("系统公告弹窗")
    @GetMapping("/popUp")
    public JsonResult<Proclamat> popUp(ProclamatReq req) {
        TokenUser user = getTokenUser();
        Assert.notNull(req.getPlatform(), DetailedErrorType.PARAM_IS_NULL);
        Assert.isNotBank(req.getEffectiveTime(), DetailedErrorType.PARAM_IS_NULL);
        if (isBlacklistedUser(user)) {
            return JsonResponseUtil.succ();
        }
        Proclamat proclamat = proclamatService.popUp(req, user);
        return JsonResponseUtil.succ(proclamat);
    }


    /**
     * 信息
     *
     * @author saiuna
     * @date 2020-12-18 15:19:19
     */
    @ApiOperation(value = "信息")
    @ApiImplicitParam(name = "proclamatId", value = "公告ID", dataType = "Long", dataTypeClass = Long.class)
    @GetMapping("/info")
//    @RequiresPermissions("proclamat:info")
    public JsonResult<Proclamat> info(@RequestParam("proclamatId") Long proclamatId) {
        return JsonResponseUtil.succ(proclamatService.selectById(proclamatId));
    }

    /**
     * 保存
     *
     * @author saiuna
     * @date 2020-12-18 15:19:19
     */
    @ApiOperation(value = "保存")
    @ApiImplicitParam(name = "proclamat", value = "公告参数", dataType = "Proclamat", dataTypeClass = Proclamat.class)
    @PostMapping("/save")
//    @RequiresPermissions("proclamat:manager:save")
    public JsonResult save(@RequestBody Proclamat proclamat) {
        proclamatService.insert(proclamat);
        return JsonResponseUtil.succ();
    }

    /**
     * 修改
     *
     * @author saiuna
     * @date 2020-12-18 15:19:19
     */
    @ApiOperation(value = "修改")
    @ApiImplicitParam(name = "proclamat", value = "公告参数", dataType = "Proclamat", dataTypeClass = Proclamat.class)
    @PostMapping("/update")
//    @RequiresPermissions("proclamat:manager:update")
    public JsonResult update(@RequestBody Proclamat proclamat) {
        proclamatService.update(proclamat);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "发布公告")
    @PostMapping("/publish")
    public JsonResult<Void> publish(@RequestBody Proclamat proclamat) {
        proclamatService.publish(proclamat.getProclamatId());
        return JsonResponseUtil.succ();
    }

    /**
     * 删除
     *
     * @author saiuna
     * @date 2020-12-18 15:19:19
     */
    @ApiOperation(value = "删除公告")
    @ApiImplicitParam(name = "proclamatIds", value = "公告ID数组", dataType = "Long[]", dataTypeClass = Long[].class)
    @DeleteMapping("/delete")
//    @RequiresPermissions("proclamat:manager:delete")
    public JsonResult delete(@RequestBody Long[] proclamatIds) {
        if (proclamatIds == null || proclamatIds.length == 0) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        proclamatService.deleteByIds(proclamatIds);
        return JsonResponseUtil.succ();
    }

    /**
     *
     * @author: 20438
     * @date: 2025/9/29 17:39
     */
    @ApiOperation(value = "获取系统指定用户公告用户")
    @ApiImplicitParam(name = "proclamatId", value = "公告ID", dataType = "Long", dataTypeClass = Long.class)
    @GetMapping("/getProclamationRecipient")
    public JsonResult<List<EnterpriseVo>> getProclamationRecipient(@RequestParam("proclamatId") Long proclamatId) {
        List<ProclamatRecipients> proclamationRecipients = proclamatRecipientsService.selectByProclamationId(proclamatId);
        if (CollectionUtils.isEmpty(proclamationRecipients)) {
            return JsonResponseUtil.succ(new ArrayList<>());
        }
        List<Long> endIdList = proclamationRecipients.stream().map(ProclamatRecipients::getRecipientId).collect(Collectors.toList());
        return JsonResponseUtil.succ(EnterpriseConvertor.INSTANCE.toEnterpriseVoList(enterpriseService.getEnterpriseList(endIdList)));
    }

    @ApiOperation(value = "获取指定用户上传excel模板")
    @GetMapping("/getRecipientInfoExcelUrl")
    public JsonResult<String> getRecipientInfoExcelUrl() {
        TokenUser tokenUser = getTokenUser();
        String url = proclamatService.getRecipientInfoExcelUrl(tokenUser);
        return JsonResponseUtil.succ(url);
    }

    /**
     * @author: 20438
     * @date: 2025/9/29 17:39
     */
    @ApiOperation(value = "上传接口")
    @ApiImplicitParam(name = "file", value = "表单数据", dataType = "MultipartFile")
    @RequestMapping(value = "/recipientUpload", method = {RequestMethod.POST, RequestMethod.GET})
    public JsonResult<List<EnterpriseVo>> recipientUpload(MultipartFile file) {
        if (!ExcelUtil.isExcelFile(Objects.requireNonNull(file.getOriginalFilename()))) {
            throw new BaseException(DetailedErrorType.FILE_TYPE_NOT_SUPPORT);
        }
        List<String> employeeStrList;
        if (file.getOriginalFilename().endsWith(".csv")) {
            employeeStrList = CVSUtil.readCVS(file);
        } else {
            employeeStrList = ExcelUtil.readExcel(file);
        }
        if (CollectionUtils.isEmpty(employeeStrList)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if(employeeStrList.size() > 2000){
            throw new BaseException(ErrorTranslateCode.IMPORT_LIMIT_2000);
        }
        return JsonResponseUtil.succ(proclamatService.getRecipient(employeeStrList));
    }

    /**---------------------------------------------------------公告-用户---------------------------------------------------*/

    /**
     * 列表
     *
     * @author saiuna
     * @date 2020-12-18 15:19:19
     */
    @ApiOperation(value = "列表")
    @ApiImplicitParam(name = "req", value = "公告请求", dataType = "ProclamatReq", dataTypeClass = ProclamatReq.class)
    @GetMapping("/user/list")
    public JsonResult<List<Proclamat>> getByUserList(ProclamatReq req) {
        // platform=1&pageIndex=1&pageSize=20&startTime=&endTime=
        TokenUser user = getTokenUser();
        Assert.notNull(req.getPlatform(), DetailedErrorType.PARAM_IS_NULL, user.getLang());
        if (isBlacklistedUser(user)) {
            return JsonResponseUtil.succ(Collections.emptyList(), 0, req);
        }

        Map<String, Object> params = new HashMap<>();
        params.put("platform", req.getPlatform());
        params.put("publishFlag", YesOrNoConstant.YES);
        params.put("deleted", YesOrNoConstant.NO);
        if (StringUtils.isNotBlank(req.getStartTime())){
            params.put("startTime", req.getStartTime());
        }
        if (StringUtils.isNotBlank(req.getEndTime())){
            params.put("endTime", req.getEndTime());
        }
        Integer count = proclamatService.getListCount(params);
        if (count == 0) {
            return JsonResponseUtil.succ(Collections.emptyList(), count, req);
        }
        int totalCount = count;
        List<Proclamat> resultList = new ArrayList<>();

        Map<String, Object> readParams = new HashMap<>();
        readParams.put("fkId", user.getUserId());
        readParams.put("fkIdType", FkIdType.fromUserType(user.getUserType()));

        // 不带已读/未读筛选条件时，可按sql分页查询
        if (Objects.isNull(req.getReadFlag())) {
            params.put("offset", req.getOffset());
            params.put("pageSize", req.getPageSize());
            List<Proclamat> list = proclamatService.getList(params);
            List<Long> proclamatIds = list.stream().map(Proclamat::getProclamatId).collect(Collectors.toList());
            readParams.put("proclamatIds", proclamatIds);
            List<ProclamatRead> readList = proclamatReadService.getList(readParams);

            // 已读
            List<Long> readProclamatIds = new ArrayList<>();
            // 已删除
            List<Long> deleteProclamatIds = new ArrayList<>();

            for (ProclamatRead item : readList) {
                Long proclamatId = item.getProclamatId();

                if (Boolean.TRUE.equals(item.getReadFlag())) {
                    readProclamatIds.add(proclamatId);
                }

                if (Boolean.TRUE.equals(item.getDisabled())) {
                    deleteProclamatIds.add(proclamatId);
                }
            }

            List<Long> proclamationIdList = proclamatRecipientsService.selectByProclamationIdsAndEntId(proclamatIds, user.getEntId());
            int listCount = 0;
            for (Proclamat proclamat : list) {
                Long proclamatId = proclamat.getProclamatId();
                if (deleteProclamatIds.contains(proclamatId)) {
                    continue;
                }
                //指定用户公告配置表没有则不展示
                if (proclamat.getNotificationScope().equals(NotificationScopeEnum.SPECIFIED_USERS.getType())
                        && (CollectionUtils.isEmpty(proclamationIdList) || !proclamationIdList.contains(proclamatId))) {
                    continue;
                }
                Boolean isRead = readProclamatIds.contains(proclamatId) ? Boolean.TRUE : Boolean.FALSE;
                proclamat.setReadFlag(isRead);
                resultList.add(proclamat);
                listCount++;
            }
            resultList = ListUtils.getPage(resultList, req.getPageIndex(), req.getPageSize());
            totalCount = listCount;
        } else {
            // 带已读/未读筛选条件时，按逻辑分页查询
            List<Proclamat> list = proclamatService.getList(params);
            List<Long> proclamatIds = list.stream().map(Proclamat::getProclamatId).collect(Collectors.toList());
            readParams.put("proclamatIds", proclamatIds);
            List<ProclamatRead> readList = proclamatReadService.getList(readParams);

            // 已读
            List<Long> readProclamatIds = new ArrayList<>();
            // 已删除
            List<Long> deleteProclamatIds = new ArrayList<>();

            for (ProclamatRead item : readList) {
                Long proclamatId = item.getProclamatId();

                if (Boolean.TRUE.equals(item.getReadFlag())) {
                    readProclamatIds.add(proclamatId);
                }

                if (Boolean.TRUE.equals(item.getDisabled())) {
                    deleteProclamatIds.add(proclamatId);
                }
            }

            List<Long> proclamationIdList = proclamatRecipientsService.selectByProclamationIdsAndEntId(proclamatIds, user.getEntId());
            int listCount = 0;
            for (Proclamat proclamat : list) {
                Long proclamatId = proclamat.getProclamatId();
                if (deleteProclamatIds.contains(proclamatId)) {
                    continue;
                }
                //指定用户公告配置表没有则不展示
                if (proclamat.getNotificationScope().equals(NotificationScopeEnum.SPECIFIED_USERS.getType())
                        && (CollectionUtils.isEmpty(proclamationIdList) || !proclamationIdList.contains(proclamatId))) {
                    continue;
                }
                Boolean isRead = readProclamatIds.contains(proclamatId) ? Boolean.TRUE : Boolean.FALSE;
                proclamat.setReadFlag(isRead);
                if (req.getReadFlag()) {
                    if (readProclamatIds.contains(proclamatId)) {
                        resultList.add(proclamat);
                        listCount++;
                    }
                } else {
                    if (!readProclamatIds.contains(proclamatId)) {
                        resultList.add(proclamat);
                        listCount++;
                    }
                }
            }
            resultList = ListUtils.getPage(resultList, req.getPageIndex(), req.getPageSize());
            totalCount = listCount;
        }
        return JsonResponseUtil.succ(resultList, totalCount, req);
    }

    /**
     * 获取未读数量
     * @return
     */
    @ApiOperation(value = "获取未读数量")
    @GetMapping("/user/unReadCount")
    public JsonResult<Integer> getUnReadCount() {
        TokenUser user = getTokenUser();
        if (isBlacklistedUser(user)) {
            return JsonResponseUtil.succ(0);
        }
        ProclamatReq proclamatReq = new ProclamatReq();
        proclamatReq.setPlatform(1);
        proclamatReq.setReadFlag(Boolean.FALSE);
        return JsonResponseUtil.succ(this.getByUserList(proclamatReq).getTotal());
    }

    /**
     * 判断用户是否在黑名单中
     * @param user
     * @return
     */
    private boolean isBlacklistedUser(TokenUser user) {
        Long entId = user.getEntId();
        Enterprise enterprise = enterpriseService.getEnterpriseByEntId(entId);
        String[] parentEntIds = enterprise.getParentLink().split("\\.");

        if (blacklistedUsers != null) {
            for (String parentEntId : parentEntIds) {
                if (blacklistedUsers.contains(Long.valueOf(parentEntId))) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 批量已读
     * @author saiuna
     * @date 2020-12-18 15:19:19
     */
    @ApiOperation(value = "批量已读")
    @ApiImplicitParam(name = "proclamatIds", value = "公告ID数组", dataType = "ProclamatUpdateReqDto", dataTypeClass = ProclamatUpdateReqDto.class)
    @PostMapping("/update/read")
//    @RequiresPermissions("proclamatread:update")
    public JsonResult<Void> updateBatchRead(@RequestBody ProclamatUpdateReqDto readReq, HttpServletRequest request){
        TokenUser user = getTokenUser();
        String proclamatIds = readReq.getProclamatIds();
        if (StringUtil.isBlank(proclamatIds)) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        List<Long> proclamatIdList = ListUtils.getNonRepeatLongList(readReq.getProclamatIds());
        String clientType = CommonUtil.getHeader(request, CommonUtil.CLIENT_TYPE);
        String appVersion = CommonUtil.getHeader(request, CommonUtil.APP_VERSION);
        proclamatReadService.updateBatchRead(user, proclamatIdList, clientType, appVersion);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "全部已读")
    @PostMapping("/update/readAll")
    public JsonResult<Void> updateReadAll(@RequestBody ProclamationReadReq readReq) {
        TokenUser user = getTokenUser();
        Assert.notNull(readReq.getPlatform(), DetailedErrorType.PARAM_IS_NULL);
        proclamatReadService.updateReadAll(user, readReq);
        return JsonResponseUtil.succ();
    }


    /**
     * 删除公告消息
     *
     * @author saiuna
     * @date 2020-12-18 15:19:19
     */
    @ApiOperation(value = "删除公告消息")
    @ApiImplicitParam(name = "proclamatIds", value = "公告ID数组")
    @PostMapping("/user/delete")
    public JsonResult deleteUserMsg(@RequestBody ProclamationDeleteReq deleteReq) {
        TokenUser user = getTokenUser();
        List<Long> proclamatIds = ListUtils.getNonRepeatLongList(deleteReq.getProclamatIds());
        proclamatReadService.deleteUserMsg(user, proclamatIds);
        return JsonResponseUtil.succ();
    }

    /**
     *
     * @author: 20438
     * @date: 2025/9/29 17:39
     */
    @ApiOperation(value = "弹窗不再提示")
    @ApiImplicitParam(name = "proclamatId", value = "公告ID", dataType = "Long", dataTypeClass = Long.class)
    @GetMapping("/user/notRemind")
    public JsonResult<Void> notRemind(@RequestParam("proclamatId") Long proclamatId) {
        TokenUser user = getTokenUser();
        proclamatReadService.cancelRemind(user, proclamatId);
        return JsonResponseUtil.succ();
    }


}
