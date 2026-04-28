package com.swd.ljdw.user.controller;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.user.convertor.SearchConvertor;
import com.swd.ljdw.user.entity.dto.res.GetDepartmentResDto;
import com.swd.ljdw.user.entity.dto.res.GetDeptOrEmployeeResDto;
import com.swd.ljdw.user.entity.dto.res.GetEnterpriseOrAdminResDto;
import com.swd.ljdw.user.entity.dto.res.QueryByUserNameOrNameResDto;
import com.swd.ljdw.user.service.SearchService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2024/2/20
 */
@Slf4j
@Api("查询")
@RestController
@RequestMapping("/search")
public class SearchController extends AbstractController {
    @Autowired
    private SearchService searchService;

    @ApiOperation("查询部门或成员")
    @ApiImplicitParam(name = "queryStr", value = "查询字符串")
    @GetMapping("/getDeptOrEmployee")
    public JsonResult<GetDeptOrEmployeeResDto> getDeptOrEmployee(@RequestParam("queryStr") String queryStr) {
        Assert.hasLength(queryStr, DetailedErrorType.PARAM_IS_NULL);
        return JsonResponseUtil.succ(searchService.getDeptOrEmployee(getTokenUser(), queryStr));
    }

    @ApiOperation("查询企业或企业管理员")
    @ApiImplicitParam(name = "queryStr", value = "查询字符串", required = false)
    @GetMapping("/getEnterpriseOrAdmin")
    public JsonResult<List<GetEnterpriseOrAdminResDto>> getEnterpriseOrAdmin(@RequestParam(value = "queryStr", required = false) String queryStr, @RequestParam(value = "subFlag" , required = false) Boolean subFlag) {
        TokenUser tokenUser = getTokenUser();
        Integer clientType = tokenUser.getClientType();
        Long entIdByUser = tokenUser.getEntId();
        if (Objects.isNull(subFlag)) {
            subFlag = true;
        }
        if (Objects.isNull(entIdByUser)) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        List<GetEnterpriseOrAdminResDto> resDtos =new ArrayList<>();
        if (clientType==1){
            //pc端做30限制
            resDtos = searchService.getEnterpriseOrAdmin(tokenUser, queryStr, subFlag, 30);
        }else {
            resDtos = searchService.getEnterpriseOrAdmin(tokenUser, queryStr, subFlag, null);
        }
        return JsonResponseUtil.succ(resDtos);
    }

    @ApiOperation("查询部门")
    @ApiImplicitParam(name = "queryStr", value = "查询字符串", required = false)
    @GetMapping("/getDepartment")
    public JsonResult<List<GetDepartmentResDto>> getDepartment(@RequestParam(value = "queryStr", required = false) String queryStr) {
        TokenUser tokenUser = getTokenUser();
        return JsonResponseUtil.succ(searchService.getDepartment(tokenUser, queryStr));
    }

    /**
     * 根据用户名或者登录名查询
     *
     * @see com.swd.ljdw.user.controller.fleet.FleetSearchController#queryByName(String)
     * @param condition
     * @return
     */
    @ApiOperation(value = "根据组织部门名或者登录名查询", notes = "根据组织部门名或者登录名查询列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "condition", value = "查询条件", required = false, dataType = "String", paramType = "query", dataTypeClass = String.class)
    })
    @RequestMapping(value = "/queryByName",method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<QueryByUserNameOrNameResDto>> queryByName(@RequestParam(value = "condition", required = false) String condition, @RequestParam(value = "subFlag" , required = false) Boolean subFlag) {
        Integer entType = getTokenUser().getEntType();
        Long entId = getTokenUser().getEntId();
        if (Objects.isNull(subFlag)) {
            subFlag = true;
        }
        if (UserUtils.isOrganization(entType)) {
            JsonResult<List<GetEnterpriseOrAdminResDto>> jsonResult = getEnterpriseOrAdmin(condition, subFlag);
            List<GetEnterpriseOrAdminResDto> data = jsonResult.getData();
            List<GetEnterpriseOrAdminResDto> filteredData = null;
            if (data!=null){
                //0428修改逻辑，剔除当前用户
                filteredData = data.stream()
                        .filter(dto -> !Objects.equals(dto.getEntId(), entId))
                        .collect(Collectors.toList());
                jsonResult.setData(filteredData);
            }
            return JsonResponseUtil.of(jsonResult, SearchConvertor.INSTANCE::getEnterpriseOrAdminResDtoListToQueryByUserNameOrNameResDtoList);
        } else {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }
}
