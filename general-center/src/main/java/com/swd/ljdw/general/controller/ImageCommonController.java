package com.swd.ljdw.general.controller;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.ResponseCode;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.entity.dto.ImageCommonUploadVO;
import com.swd.ljdw.general.entity.po.Image;
import com.swd.ljdw.general.oss.AliOSSUtil;
import com.swd.ljdw.general.service.ImageCommonService;
import com.swd.ljdw.general.util.OutputUtil;
import com.swd.ljdw.general.util.ResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * 图片公共处理控制层
 */
@Api(tags = "图片公共处理控制层")
@RestController
@RequestMapping("/imageCommon")
public class ImageCommonController {

    @Autowired
    private ImageCommonService imageCommonService;

    /**
     * 上传图片到阿里云OSS
     * @param file 图片文件
     * @param isPrivate 是否设置成隐私类型
     * @return
     */
    @ApiOperation("上传图片到阿里云OSS")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "file", value = "图片文件"),
            @ApiImplicitParam(name = "isPrivate", value = "是否设置成隐私类型（0.否 1.是），默认否", type = "java.lang.Integer")
    })
    @PostMapping("/upload")
    public void upload(HttpServletRequest request, HttpServletResponse response,
                       @RequestParam("file") MultipartFile file,
                       @RequestParam(value = "isPrivate",required = false) Integer isPrivate){
        Map<String, Object> map = new HashMap<>();
        if(null == file){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if (null == isPrivate){
            isPrivate = 0;
        }
        // 上传图片
        String imagePath = imageCommonService.upload(file, isPrivate);
        // 使用图片路径获取链接
        String url = imageCommonService.getUrl(imagePath);
        // 从图片路径提取文件名称
        String fileName = AliOSSUtil.extractFileName(imagePath);
        ImageCommonUploadVO imageCommonUploadVO = new ImageCommonUploadVO(imagePath, url, fileName);
        map.put(ResponseCode.DATA, imageCommonUploadVO);
        map.put(ResponseCode.RET, ResponseCode.SUCC);
        OutputUtil.renderText(request, response, map);
    }

    /**
     * 获取图片链接，隐私图片临时链接5分钟失效
     * @param imagePath
     * @param expirationTime 失效时间（隐私图片要传，默认单位秒）
     * @return
     */
    @ApiOperation("获取图片链接，隐私图片临时链接8小时失效")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "imagePath", value = "图片路径"),
//            @ApiImplicitParam(name = "expirationTime", value = "失效时间（隐私图片要传，默认单位：小时）", required = true)
    })
    @PostMapping("/getUrl")
    public JsonResult<String> getUrl(String imagePath) {
        // 使用图片路径获取链接
        String url = imageCommonService.getUrl(imagePath);
        return JsonResponseUtil.succ(url);
    }

    /**
     * 获取图片权限
     * @param imagePath 图片路径
     * @return
     */
    @ApiOperation("获取图片权限")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "imagePath", value = "图片路径")
    })
    @PostMapping("/getPermission")
    public JsonResult<String> getPermission(String imagePath){
        String objectPermission = AliOSSUtil.getObjectPermission(imagePath);
        return JsonResponseUtil.succ(objectPermission);
    }

    /**
     * 图片是否存在,存在就下载图片
     * @param imagePath
     * @param response
     * @throws Exception
     */
    @ApiOperation("图片是否存在,存在就下载图片。用form-data方式传参，params方式会有特殊字符转义问题")
    @ApiImplicitParam(name = "imagePath", value = "图片路径")
    @PostMapping("/downloadImage")
    public void downloadImage(String imagePath,  HttpServletResponse response) throws Exception {
        if (null == imagePath) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        boolean fileExist = AliOSSUtil.isFileExist(imagePath);
        if(!fileExist){
            ResponseUtil.print(response, "图片不存在");
            return;
        }
        byte[] bytes = AliOSSUtil.downloadFileToByte(imagePath);
        Image image = new Image();
        image.setImageContent(bytes);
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
    }

    /**
     * 删除图片
     * @param imagePath 图片路径
     * @return
     */
    @ApiOperation("删除图片")
    @ApiImplicitParam(name = "imagePath", value = "图片路径")
    @PostMapping("/delImage")
    public String delImage(String imagePath){
        boolean fileExist = AliOSSUtil.isFileExist(imagePath);
        if (fileExist){
            AliOSSUtil.deleteFile(imagePath);
            return "已删除";
        }
        return "文件不存在";
    }
}
