package com.swd.ljdw.function.pack.controller.activity.common;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.controller.AbstractController;
import com.swd.ljdw.function.pack.entity.pojo.activity.dto.NoLongerPopupDTO;
import com.swd.ljdw.function.pack.entity.pojo.activity.vo.GetActivityPopupVO;
import com.swd.ljdw.function.pack.entity.pojo.activity.vo.ListLabelVO;
import com.swd.ljdw.function.pack.entity.pojo.activity.vo.MenuButtonIconVO;
import com.swd.ljdw.function.pack.entity.pojo.user.ToClientUser;
import com.swd.ljdw.function.pack.service.ClientWarmUpService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * @author yanzu
 * @description 活动预热
 * @create 2023-10-13 09:26
 **/
@Api(tags = "App-活动预热")
@RestController
@RequestMapping("/activity/common")
public class ActivityCommonController extends AbstractController {

    @Autowired
    private ClientWarmUpService clientWarmUpService;

    @ApiOperation("开始活动")
    @PostMapping(value = "/startActivity",produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult startActivity() {
        ToClientUser user = getToClientUser();
        clientWarmUpService.startActivity(user);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("活动弹窗")
    @GetMapping(value = "/getActivityPopup",produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<GetActivityPopupVO> getActivityPopup() {
        ToClientUser user = getToClientUser();
        GetActivityPopupVO vo = clientWarmUpService.getActivityPopup(user);
        return JsonResponseUtil.succ(vo);
    }

    @ApiOperation("活动弹窗不再弹出")
    @PostMapping(value = "/noLongerPopup",produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult noLongerPopup(@RequestBody NoLongerPopupDTO noLongerPopupDTO) {
        ToClientUser user = getToClientUser();
        if (Objects.isNull(noLongerPopupDTO)){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        Integer popupId = noLongerPopupDTO.getPopupId();
        clientWarmUpService.noLongerPopup(user,popupId);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("获取首页菜单图标")
    @GetMapping(value = "/getMenuButtonIcon",produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<MenuButtonIconVO>> getMenuButtonIcon() {
        ToClientUser toClientUser = getToClientUser();
        return JsonResponseUtil.succ(clientWarmUpService.getMenuButtonIcon(toClientUser));
    }


    @ApiOperation("获取列表标签")
    @GetMapping(value = "/getListLabel",produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<ListLabelVO>> getListLabel() {
        ToClientUser toClientUser = getToClientUser();
        return JsonResponseUtil.succ(clientWarmUpService.getListLabel(toClientUser));
    }

    @ApiOperation("活动倒计时")
    @GetMapping(value = "/countdown",produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<Long> countdown() {
        return JsonResponseUtil.succ(clientWarmUpService.countdown());
    }

}
