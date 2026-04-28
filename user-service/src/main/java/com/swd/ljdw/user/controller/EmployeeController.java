package com.swd.ljdw.user.controller;

import cn.hutool.core.stream.CollectorUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.base.core.annotation.InvalidateToken;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.convertor.EmployeeConvertor;
import com.swd.ljdw.user.entity.dto.req.employee.*;
import com.swd.ljdw.user.entity.dto.res.GetEmployeeByEntDto;
import com.swd.ljdw.user.entity.dto.res.employee.EmployeeBriefResDto;
import com.swd.ljdw.user.entity.dto.res.employee.EmployeeInfoResDto;
import com.swd.ljdw.user.service.EmployeeService;
import com.swd.ljdw.user.service.LanguageTransService;
import com.swd.ljdw.user.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author LSY
 * @since 2023/12/1
 */
@Slf4j
@Api("成员管理")
@RestController
@RequestMapping("/employee")
public class EmployeeController extends AbstractController {
    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private LanguageTransService languageTransService;

    @ApiOperation("创建成员")
    @OperationLog(module = BusinessType.MEMBER_MANAGEMENT, action = OperationType.INSERT)
    @PostMapping("/create")
    public JsonResult<Void> create(@RequestBody CreateReqDto reqDto) {
        TokenUser user = getTokenUser();
        employeeService.create(user, reqDto);
        return JsonResponseUtil.succ();
    }

    @InvalidateToken(isEmployee = true)
    @ApiOperation("删除成员")
    @OperationLog(module = BusinessType.MEMBER_MANAGEMENT, action = OperationType.DELETE)
    @PostMapping("/delete")
    public JsonResult delete(@RequestBody DeleteReqDto reqDto) {
        Assert.notNull(reqDto.getEmployeeId(), DetailedErrorType.PARAM_IS_NULL);
        employeeService.delete(getTokenUser(), reqDto.getEmployeeId());
        return JsonResponseUtil.succ(reqDto.getEmployeeId());
    }

    @ApiOperation("查询部门成员(分页)")
    @PostMapping("/getByDepartmentPage")
    public JsonResult<List<EmployeeBriefResDto>> getByDepartmentPage(@RequestBody GetByDepartmentPageReqDto reqDto) {
        TokenUser user = getTokenUser();
        Assert.notNull(reqDto.getDeptId(), DetailedErrorType.PARAM_IS_NULL);
        IPage<EmployeeBriefResDto> page = employeeService.getByDepartmentPage(user, reqDto);
        List<EmployeeBriefResDto> records = page.getRecords();

        Map<Integer, String> translateMap;
        List<Integer> transcodes = records.stream()
                .map(EmployeeBriefResDto::getRoleNameTranscode)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(transcodes)) {
            translateMap = languageTransService.translate(TranslationTypeEnum.OTHER.getType(), transcodes, user.getLang());

            records.forEach(item -> Optional.ofNullable(item.getRoleNameTranscode())
                    .map(translateMap::get)
                    .filter(StringUtil::isNotBlank)
                    .ifPresent(item::setRoleName));
        }


        return JsonResponseUtil.succ(records, (int) page.getTotal(), (int) page.getCurrent(), (int) page.getSize());
    }

    @ApiOperation("成员详情")
    @ApiImplicitParam(name = "employeeId", value = "指定成员id")
    @GetMapping("/get")
    public JsonResult<EmployeeInfoResDto> get(@RequestParam("employeeId") Long employeeId) {
        TokenUser tokenUser = getTokenUser();
        return JsonResponseUtil.succ(employeeService.get(tokenUser, employeeId));
    }

    @ApiOperation("部门成员导出")
    @ApiImplicitParam(name = "deptId", value = "部门id")
    @GetMapping("/exportDepartmentEmployee")
    @CommonRepeatRequestChecker
    public void exportDepartmentEmployee(@RequestParam("deptId") Long deptId, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        Assert.notNull(deptId, DetailedErrorType.PARAM_IS_NULL);
        employeeService.exportDepartmentEmployee(user, deptId, response);
    }

    @ApiOperation("更新成员信息")
    @OperationLog(module = BusinessType.MEMBER_MANAGEMENT, action = OperationType.UPDATE)
    @PostMapping("/update")
    public JsonResult<Void> update(@RequestBody UpdateReqDto reqDto) {
        Assert.notNull(reqDto.getEmployeeId(), DetailedErrorType.PARAM_IS_NULL);
        TokenUser user = getTokenUser();
        employeeService.update(user, reqDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("调整成员所在部门")
    @OperationLog(module = BusinessType.MEMBER_MANAGEMENT, action = OperationType.UPDATE)
    @PostMapping("/transfer")
    public JsonResult<Void> transfer(@RequestBody TransferReqDto reqDto) {
        Assert.notEmptyCollect(reqDto.getEmployeeIdList(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getDeptId(), DetailedErrorType.PARAM_IS_NULL);
        TokenUser user = getTokenUser();
        employeeService.transfer(user, reqDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("成员移出部门")
    @PostMapping("/quit")
    public JsonResult<Void> quit(@RequestBody QuitReqDto reqDto) {
        employeeService.quit(reqDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("成员加入部门")
    @PostMapping("/join")
    public JsonResult<Void> join(@RequestBody JoinReqDto reqDto) {
        employeeService.join(reqDto);
        return JsonResponseUtil.succ();
    }

    @InvalidateToken(isEmployee = true)
    @OperationLog(module = BusinessType.MEMBER_MANAGEMENT, action = OperationType.UPDATE)
    @ApiOperation("重置密码")
    @PostMapping( "/resetPsw")
    public JsonResult resetPsw(@RequestBody ResetPswReqDto reqDto) {
        TokenUser user = getTokenUser();
        Long employeeId = Objects.nonNull(reqDto.getEmployeeId()) ? reqDto.getEmployeeId() : user.getUserId();
        String psw = employeeService.resetPsw(user, employeeId);
        return JsonResponseUtil.succ(new LinkedHashMap<String, Object>() {{
            put("psw", psw);
            put("employeeId", employeeId);
        }});
    }

    @InvalidateToken(isEmployee = true)
    @OperationLog(module = BusinessType.MEMBER_MANAGEMENT, action = OperationType.UPDATE)
    @ApiOperation("更新密码")
    @PostMapping( "/updatePsw")
    public JsonResult updatePsw(@RequestBody UpdatePswReqDto reqDto) {
        TokenUser user = getTokenUser();
        Long employeeId = reqDto.getEmployeeId();
        String password = reqDto.getPassword();
        Assert.hasLength(password, DetailedErrorType.PARAM_IS_NULL);
        employeeService.updatePsw(user, employeeId, password);
        return JsonResponseUtil.succ(reqDto.getEmployeeId());
    }

    @ApiOperation("企业成员列表")
    @GetMapping("/getEmployeeByEnt")
    public JsonResult<List<GetEmployeeByEntDto>> getEmployeeByEnt(@RequestParam(value = "queryStr", required = false) String queryStr) {
        List<EmployeeBriefResDto> employeeList = employeeService.getEmployeeList(getTokenUser(), queryStr);
        return JsonResponseUtil.succ(EmployeeConvertor.INSTANCE.employeeBriefResDtoListToGetEmployeeByEntDtoList(employeeList));
    }
}
