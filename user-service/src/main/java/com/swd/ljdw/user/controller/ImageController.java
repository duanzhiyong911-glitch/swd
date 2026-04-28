package com.swd.ljdw.user.controller;


import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.ResponseCode;
import com.swd.ljdw.commons.enums.AbbreviatedErrorType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.pojo.Image;
import com.swd.ljdw.user.entity.pojo.UserImage;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.minio.MinIoCommon;
import com.swd.ljdw.user.service.ImageService;
import com.swd.ljdw.user.service.UserImageService;
import com.swd.ljdw.user.service.UserService;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.user.util.OutputUtil;
import com.swd.ljdw.user.util.ResponseUtil;
import io.swagger.annotations.*;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户头像
 * 
 * @author Leon 2017年2月24日 下午5:51:05
 */
@Api(tags = "用户头像")
@RestController
@RequestMapping("/image")
public class ImageController extends AbstractController{
	@Autowired
	private ImageService imageService;
	@Autowired
	private UserImageService userImageService;
	@Autowired
	private UserService userService;

	/* 上传头像 */
	@ApiOperation(value = "上传头像", notes = "上传头像并返回上传文件的ID")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "file", value = "上传的文件", dataType = "MultipartFile", required = true, paramType = "form", dataTypeClass = MultipartFile.class),
			@ApiImplicitParam(name = "guess", value = "猜测文件类型", dataType = "String", paramType = "query", dataTypeClass = String.class)
	})
	@RequestMapping(value = "/upload",method = {RequestMethod.GET, RequestMethod.POST})
	public void upload(HttpServletRequest request, HttpServletResponse response,
					   @RequestParam("file") MultipartFile file, String guess) throws IOException {
		Map<String, Object> map = new HashMap<>();
		TokenUser userToken = getTokenUser();
		if (file.isEmpty()) {
			throw new BaseException(AbbreviatedErrorType.UPLOAD_FILE_ERROR);
		}

		MinIoCommon.checkImageFileIllage(file, 1, "M",userToken.getLang());
		//体验用户不能修改头像
//		if (userToken.getUserId() == 1036L) {
//		userService.demoCheck(userToken);
//		if(DemoUserConstant.getUserId().equals(userToken.getUserId())){
//			//back_door
//			if (!"saiuna".equals(guess)) {
//				throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
//			}
//		}
		/* 图片类型 */
		String imageType = "image/"+ FilenameUtils.getExtension(file.getOriginalFilename());
		String imageId = imageService.addAndBound(FkIdType.fromUserType(userToken.getUserType()), userToken.getUserId(), imageType, file);
		map.put(ResponseCode.DATA, imageId);
		map.put(ResponseCode.RET, ResponseCode.SUCC);
		OutputUtil.renderText(request, response, map);
	}

	/**
	 * 上传头像接口
	 *
	 * @see com.swd.ljdw.user.controller.fleet.FleetImageController#uploadAvatar(MultipartFile)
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


	/* 加载图片 */
	@ApiOperation("加载图片")
	@ApiImplicitParam(name = "imageId", value = "图片id", dataType = "String", dataTypeClass = String.class)
	@RequestMapping(value = "/getImage", method = {RequestMethod.GET, RequestMethod.POST})
	public void getImage(String imageId, HttpServletResponse response, HttpSession session) throws IOException {
		/* 获取头像 */
		if (imageId != null && !"".equals(imageId)) {
			Image image = imageService.getByImageId(imageId);
			if (image != null && image.getImageContent().length > 0) {
				response.setContentType(image.getImageType());
				OutputStream out = response.getOutputStream();
				try {
					out.write(image.getImageContent());
				} catch (Exception e) {
					e.getMessage();
				} finally {
					out.flush();
					out.close();
//					image = null;
				}
			} else {
				ResponseUtil.print(response, "{\"ret\":0,\"code\":\"-10022\",\"msg\":\"图片id不能为空\"}");
			}
		} else {
			ResponseUtil.print(response, "{\"ret\":0,\"code\":\"-10021\",\"msg\":\"图片id不能为空\"}");
		}
	}

	/* 获取图片信息 */
	@ApiOperation(value = "获取用户头像信息", notes = "获取用户头像信息")
	@RequestMapping(value = "/getImageInfo",method = {RequestMethod.GET, RequestMethod.POST})
	public JsonResult getImageInfo() {
		TokenUser userToken = getTokenUser();

		UserImage userImage = userImageService.getByTypeAndId(FkIdType.fromUserType(userToken.getUserType()), userToken.getUserId());

		return JsonResponseUtil.succ(userImage);
	}

}