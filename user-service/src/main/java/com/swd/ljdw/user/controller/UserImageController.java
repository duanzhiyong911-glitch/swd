package com.swd.ljdw.user.controller;

import com.swd.ljdw.api.feign.user.RemoteUserImageService;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.pojo.UserImage;
import com.swd.ljdw.user.service.UserImageService;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author zcone
 */
@Api(tags = "用户头像")
@RestController
@RequestMapping(RemoteUserImageService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class UserImageController extends AbstractController implements RemoteUserImageService {

    @Autowired
    private UserImageService userImageService;

    @Override
    @GetMapping("/getUserImageId")
    public JsonResult<String> getUserImageId(@RequestParam("userType") Integer userType, @RequestParam("userId") Long userId) {
        UserImage userImage = userImageService.getByTypeAndId(userType, userId);
        return JsonResponseUtil.succ(userImage.getImageId());
    }

    @Override
    @GetMapping("/getUserImageIdRandom")
    public JsonResult<List<String>> getUserImageIdRandom(@RequestParam("limitSize") Integer limitSize) {
        List<String> imageIds = userImageService.getUserImageIdRandom(limitSize);
        return JsonResponseUtil.succ(imageIds);
    }

}
