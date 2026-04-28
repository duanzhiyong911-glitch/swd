package com.swd.ljdw.user.controller.fleet;

import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.controller.AbstractController;
import com.swd.ljdw.user.minio.MinIoCommon;
import com.swd.ljdw.user.service.UserService;
import com.swd.ljdw.base.core.util.Assert;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author LSY
 * @since 2024/7/11
 */
@Api(tags = "用户头像")
@RestController
@RequestMapping("/fleet/image")
public class FleetImageController extends AbstractController {
    @Autowired
    private UserService userService;

    /**
     * 上传头像接口
     *
     * @see com.swd.ljdw.user.controller.ImageController#uploadAvatar(MultipartFile)
     *
     * @param file 头像
     * @return 头像url
     */
    @ApiOperation("上传头像接口")
    @ApiResponse(responseCode = "200",
            description = "data中的是头像url",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
    )
    @PostMapping(value = "/uploadAvatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public JsonResult<String> uploadAvatar(@RequestPart("file") MultipartFile file) {
        Assert.notNull(file, DetailedErrorType.PARAM_IS_NULL);
        TokenUser user = getTokenUser();
        MinIoCommon.checkImageFileIllage(file, 5, "M", user.getLang());
        return JsonResponseUtil.succ(userService.uploadAvatar(user, file));
    }
}
