package com.swd.ljdw.multimedia.controller;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.multimedia.entity.dto.req.MediaCallbackReqDto;
import com.swd.ljdw.multimedia.entity.dto.res.MediaBaseResDto;
import com.swd.ljdw.multimedia.service.MediaCallbackService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/mediaCallback")
@Api(tags = "流媒体服务器回调接口")
@Slf4j
public class MediaCallbackController {



    @Autowired
    private MediaCallbackService mediaCallbackService;

    @ApiOperation("设备推流回调接口")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "mediaCallbackReqVO",value = "数据报文",required = true,example = "1"),
    })
    @PostMapping("/streamServerCallBack")
    public MediaBaseResDto streamServerCallBack(@RequestBody MediaCallbackReqDto mediaCallbackReqDto) {
        log.info("streamServerCallBack mediaCallbackReqDto:{}", JSON.toJSONString(mediaCallbackReqDto));
        return mediaCallbackService.streamServerCallback(mediaCallbackReqDto);

    }

}
