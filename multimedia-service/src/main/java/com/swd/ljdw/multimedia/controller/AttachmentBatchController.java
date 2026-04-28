package com.swd.ljdw.multimedia.controller;

import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.multimedia.RemoteAttachmentService;
import com.swd.ljdw.api.pojo.multimedia.RemoteAttachmentDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteAttachmentReqDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteAttachmentResDto;
import com.swd.ljdw.commons.constant.AttachmentConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.multimedia.convertor.AttachmentConvertor;
import com.swd.ljdw.multimedia.entity.dto.AttachmentBatchDto;
import com.swd.ljdw.multimedia.entity.dto.res.AttachmentBatchResDto;
import com.swd.ljdw.multimedia.entity.po.AttachmentPo;
import com.swd.ljdw.multimedia.service.AttachmentBatchService;
import com.swd.ljdw.multimedia.service.RedisService;
import com.swd.ljdw.multimedia.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 附件批次
 *
 * @author ljy
 */
@RestController
@RequestMapping(RemoteAttachmentService.PATH)
@Api(tags = "附件批次")
public class AttachmentBatchController extends AbstractController implements RemoteAttachmentService {
    @Autowired
    private AttachmentBatchService attachmentBatchService;
    @Autowired
    private RedisService redisService;

    @ApiOperation("查询附件批次信息(时效性)")
    @PostMapping("/selectByTemporaryId")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "temporaryId", value = "附件临时Id", required = true),
    })
    public JsonResult<AttachmentBatchResDto> selectByTemporaryId(String temporaryId) {
        String attachmentBatchId = redisService.get(AttachmentConstant.ATTACHMENT_BATCH_KEY + temporaryId);
        AttachmentBatchDto attachmentBatchVo = attachmentBatchService.selectById(attachmentBatchId);
        if (!ObjectUtils.isEmpty(attachmentBatchVo)) {
            //过滤bin文件
            filterBinFile(attachmentBatchVo);
            return JsonResponseUtil.succ(attachmentBatchVo);
        }
        return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
    }


    @ApiOperation("查询附件批次信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "attachmentBatchId", value = "附件批次Id", required = true)
    })
    @PostMapping("/selectById")
    public JsonResult<AttachmentBatchDto> selectById(String attachmentBatchId) {
        AttachmentBatchDto attachmentBatchVo = attachmentBatchService.selectById(attachmentBatchId);
        if(!ObjectUtils.isEmpty(attachmentBatchVo)){
            //过滤bin文件
            filterBinFile(attachmentBatchVo);
        }
        return JsonResponseUtil.succ(attachmentBatchVo);
    }

    //过滤bin文件
    private void filterBinFile(AttachmentBatchDto attachmentBatchVo) {
        List<AttachmentPo> attachmentList = attachmentBatchVo.getAttachmentList();
        if(!ObjectUtils.isEmpty(attachmentList)){
            for (int i = 0; i < attachmentList.size(); i++) {
                AttachmentPo attachment = attachmentBatchVo.getAttachmentList().get(i);
                if(StringUtil.isNotEmpty(attachment.getUrl()) && attachment.getUrl().toLowerCase().endsWith(AttachmentConstant.FORMAT_BIN)){
                    attachmentBatchVo.getAttachmentList().remove(i);
                    i--;
                }
            }
        }
    }

    @Override
    public JsonResult<RemoteAttachmentResDto> getByAttachBatchId(RemoteAttachmentReqDto remoteAttachmentReqDto) {
        System.err.println("getByAttachBatchId 进来了");
        List<AttachmentPo> attachmentPos = attachmentBatchService.getByAttachBatchId(remoteAttachmentReqDto.getAttachmentBatchId());
        RemoteAttachmentResDto remoteAttachmentResDto = new RemoteAttachmentResDto();
        List<RemoteAttachmentDto> attachmentDtoList = Lists.newArrayList();
        for (AttachmentPo attachmentPo : attachmentPos) {
            RemoteAttachmentDto remoteAttachmentDto = AttachmentConvertor.INSTANCE.remoteDtoToDto(attachmentPo);
            attachmentDtoList.add(remoteAttachmentDto);
        }
        remoteAttachmentResDto.setRemoteAttachmentDto(attachmentDtoList);
        return JsonResponseUtil.succ(remoteAttachmentResDto);
    }

    @Override
    public JsonResult<RemoteAttachmentResDto> getByAttachBatchIds(RemoteAttachmentReqDto remoteAttachmentReqDto) {
        List<AttachmentPo> attachmentPos = attachmentBatchService.listByAttachBatchIds(remoteAttachmentReqDto.getAttachmentBatchIds());
        List<RemoteAttachmentDto> remoteAttachmentDtos = attachmentPos.stream()
                .map(AttachmentConvertor.INSTANCE::remoteDtoToDto)
                .collect(Collectors.toList());
        RemoteAttachmentResDto remoteAttachmentResDto = new RemoteAttachmentResDto();
        remoteAttachmentResDto.setRemoteAttachmentDto(remoteAttachmentDtos);
        return JsonResponseUtil.succ(remoteAttachmentResDto);
    }

}
