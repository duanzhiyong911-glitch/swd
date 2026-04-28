package com.swd.ljdw.user.controller;

import com.swd.ljdw.api.feign.user.RemotePunchTimeRuleService;
import com.swd.ljdw.api.pojo.user.punchtimerule.RemotePunchTimeRuleVo;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.convertor.PunchTimeRuleConvertor;
import com.swd.ljdw.user.entity.dto.PunchTimeRuleDelReqDto;
import com.swd.ljdw.user.entity.pojo.PunchTimeRule;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.service.PunchTimeRuleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 *
 * @author saiuna
 * @date 2021-04-01 14:51:46
 */
@Api(tags = "打卡时间规则")
@RestController
@RequestMapping(RemotePunchTimeRuleService.PATH)
public class PunchTimeRuleController extends AbstractController implements RemotePunchTimeRuleService {
    @Autowired
    private PunchTimeRuleService punchTimeRuleService;

    /**
     * 列表
     * @author saiuna
     * @date 2021-04-01 14:51:46
     */
    @ApiOperation(value = "查询打卡规则列表")
    @ApiImplicitParam(name = "params", value = "map参数", dataType = "PunchTimeRule", dataTypeClass = PunchTimeRule.class)
    @GetMapping("/list")
//   @RequiresPermissions("punchtimerule:list")
    public JsonResult list(PunchTimeRule punchTimeRule){
        User user = getUser();
        String lang = user.getLang();
        if (punchTimeRule == null) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }

        Integer count = punchTimeRuleService.getListCount(punchTimeRule);
        if (count == 0) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
       List<PunchTimeRule> list = punchTimeRuleService.getList(punchTimeRule);
        return JsonResponseUtil.succ(list);
    }


    /**
     * 信息
     * @author saiuna
     * @date 2021-04-01 14:51:46
     */
    @ApiOperation(value = "获取打卡时间规则详情")
    @ApiImplicitParam(name = "ruleId", value = "规则ID", dataType = "Long", dataTypeClass = Long.class)
    @GetMapping("/info")
//   @RequiresPermissions("punchtimerule:info")
    public JsonResult info(@RequestParam("ruleId") Long ruleId){
		PunchTimeRule entity = punchTimeRuleService.selectById(ruleId);

        return JsonResponseUtil.succ(entity);
    }

    /**
     * 保存
     * @author saiuna
     * @date 2021-04-01 14:51:46
     */
    @ApiOperation(value = "保存")
    @ApiImplicitParam(name = "punchTimeRule", value = "打卡时间规则", dataType = "PunchTimeRule", dataTypeClass = PunchTimeRule.class)
    @PostMapping("/save")
//    @RequiresPermissions("punchtimerule:save")
    public JsonResult save(@RequestBody PunchTimeRule punchTimeRule){
		punchTimeRuleService.insert(punchTimeRule);

        return JsonResponseUtil.succ();
    }

    /**
     * 修改
     * @author saiuna
     * @date 2021-04-01 14:51:46
     */
    @ApiOperation(value = "修改")
    @ApiImplicitParam(name = "punchTimeRule", value = "打卡时间规则", dataType = "PunchTimeRule", dataTypeClass = PunchTimeRule.class)
    @PutMapping("/update")
//   @RequiresPermissions("punchtimerule:update")
    public JsonResult update(@RequestBody PunchTimeRule punchTimeRule){
		punchTimeRuleService.update(punchTimeRule);

        return JsonResponseUtil.succ();
    }

    /**
     * 删除
     * @author saiuna
     * @date 2021-04-01 14:51:46
     */
    @ApiOperation(value = "删除")
    @ApiImplicitParam(name = "ruleIds", value = "规则ID组", dataType = "PunchTimeRuleDelReqDto", dataTypeClass = PunchTimeRuleDelReqDto.class)
    @DeleteMapping("/delete")
//   @RequiresPermissions("punchtimerule:delete")
    public JsonResult delete(@RequestBody PunchTimeRuleDelReqDto dto){
		punchTimeRuleService.removeByIds(Arrays.asList(dto.getRuleIds()));

        return JsonResponseUtil.succ();
    }

    @Override
    @GetMapping("/getByImei")
    public JsonResult<List<RemotePunchTimeRuleVo>> getByImei(String imei) {
        List<PunchTimeRule> punchTimeRuleList = punchTimeRuleService.getByImei(imei);
        return JsonResponseUtil.succ(PunchTimeRuleConvertor.INSTANCE.poListToRemoteVoList(punchTimeRuleList));
    }

}
