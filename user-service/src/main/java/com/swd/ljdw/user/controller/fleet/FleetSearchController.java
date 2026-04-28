package com.swd.ljdw.user.controller.fleet;

import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.user.controller.AbstractController;
import com.swd.ljdw.user.controller.SearchController;
import com.swd.ljdw.user.convertor.SearchConvertor;
import com.swd.ljdw.user.entity.dto.res.GetEnterpriseOrAdminResDto;
import com.swd.ljdw.user.entity.dto.res.QueryByUserNameOrNameResDto;
import com.swd.ljdw.base.core.exception.BaseException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author LSY
 * @since 2024/7/3
 */
@Api(tags = "车队1.0 用户")
@RestController
@RequestMapping("/fleet/search/")
public class FleetSearchController extends AbstractController {
    @Autowired
    private SearchController searchController;

    /**
     * 根据用户名或者登录名查询
     *
     * @see SearchController#queryByName(String)
     * @param condition
     * @return
     */
    @ApiOperation(value = "根据部门名查询", notes = "根据部门名查询列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "condition", value = "查询条件", required = false, dataType = "String", paramType = "query", dataTypeClass = String.class)
    })
    @RequestMapping(value = "/queryByName",method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<QueryByUserNameOrNameResDto>> queryByName(@RequestParam(value = "condition", required = false) String condition) {
        Integer entType = getTokenUser().getEntType();
        if (UserUtils.isOrganization(entType)) {
            JsonResult<List<GetEnterpriseOrAdminResDto>> jsonResult = searchController.getEnterpriseOrAdmin(condition, true);
            return JsonResponseUtil.of(jsonResult, SearchConvertor.INSTANCE::getEnterpriseOrAdminResDtoListToQueryByUserNameOrNameResDtoList);
        } else {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }
}
