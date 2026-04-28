package com.swd.ljdw.function.pack.controller.phone;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RoleConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.controller.AbstractController;
import com.swd.ljdw.function.pack.entity.pojo.phone.vo.PhoneAvailableFunc;
import com.swd.ljdw.function.pack.service.UploadPositionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 *@author yanzu
 *@version 1.4.0
 *@since 2023-06-26 17:09:18
 **/
@Api(tags = "C端APP-手机设备功能")
@RestController
@RequestMapping("/phone/position")
public class UploadPositionController extends AbstractController {

    @Autowired
    private UploadPositionService uploadPositionService;

    @Value("${client.specialUserId}")
    private Long specialUserId;

    @ApiOperation("用户手机用户可用功能")
    @GetMapping("/getPhoneAvailableFunc")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(required = true, name = "userId", value = "用户id", dataType = "Long")
    })
    public JsonResult<PhoneAvailableFunc> getPhoneAvailableFunc(@RequestParam Long userId){
        PhoneAvailableFunc availableFunc = uploadPositionService.getPhoneAvailableFunc(userId);
        return JsonResponseUtil.succ(availableFunc);
    }

    @ApiOperation("手机套餐修改")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "file", value = "imei文件", dataType = "MultipartFile"),
            @ApiImplicitParam(name = "packId", value = "套餐id", dataType = "Long"),
            @ApiImplicitParam(name = "uploadType",value = "上传方式 1.手动输入 2.表格上传"),
            @ApiImplicitParam(name = "phones",value = "手机号数组")
    })

    @PostMapping("/settingPhonePackage")
    public JsonResult<Map<String, List<String>>> settingPackage(MultipartFile file,
                                     Long packId,
                                     Integer uploadType,
                                     String[] phones) {
        TokenUser userToken = getTokenUser();
        if (!RoleConstant.ADMIN_ROLE_ID.equals(userToken.getRoleId()) && !specialUserId.equals(userToken.getUserId())) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        Map<String, List<String>> stringListMap = uploadPositionService.settingPackage(userToken, file, packId, uploadType, phones);
        return JsonResponseUtil.succ(stringListMap);
    }


}
