package com.swd.ljdw.function.pack.controller.pack;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RoleConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.controller.AbstractController;
import com.swd.ljdw.function.pack.service.PackageGiftService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;

/**
 * @author zcone
 */
@Api(tags = "套餐赠送")
@RestController
// todo 原接口和其他业务耦合在一块，微服务拆分出来，接口路径看是否更正
@RequestMapping("/toClient/car")
public class PackageGiftController extends AbstractController {

    @Autowired
    private PackageGiftService packageGiftService;

    @Value("${client.specialUserId}")
    private Long specialUserId;

    /**
     * 管理员人工设置C端设备套餐
     * 注：不生成订单，不产生分账
     *
     * @param file          imei文件
     * @param packId        套餐id
     * @param uploadType    上传方式 1.手动输入 2.表格上传
     * @param imeis         imei数组
     */
    @ApiOperation("套餐修改")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "file", value = "imei文件", dataType = "MultipartFile"),
            @ApiImplicitParam(name = "packId", value = "套餐id", dataType = "Long"),
            @ApiImplicitParam(name = "uploadType",value = "上传方式 1.手动输入 2.表格上传"),
            @ApiImplicitParam(name = "imeis",value = "imei数组")
    })

    @PostMapping("/settingPackage")
    public JsonResult settingPackage(MultipartFile file,
                                     Long packId,
                                     Integer uploadType,
                                     String[] imeis,
                                     HttpServletResponse response) {
        TokenUser userToken = getTokenUser();
        if (!RoleConstant.ADMIN_ROLE_ID.equals(userToken.getRoleId()) && !specialUserId.equals(userToken.getUserId())) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        packageGiftService.settingPackage(userToken, file, packId, uploadType, imeis, response);
        return JsonResponseUtil.succ();
    }

}
