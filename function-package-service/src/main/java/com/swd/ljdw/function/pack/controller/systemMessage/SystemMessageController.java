package com.swd.ljdw.function.pack.controller.systemMessage;

import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.api.feign.function.pack.RemoteClientSystemMessageService;
import com.swd.ljdw.api.pojo.function.pack.RemoteSystemMessageDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.controller.AbstractController;
import com.swd.ljdw.function.pack.entity.pojo.SystemMessage.SystemMessage;
import com.swd.ljdw.function.pack.entity.pojo.SystemMessage.SystemMessageBatchUpdate;
import com.swd.ljdw.function.pack.entity.pojo.SystemMessage.SystemMessageDTO;
import com.swd.ljdw.function.pack.entity.pojo.SystemMessage.SystemMessageVo;
import com.swd.ljdw.function.pack.entity.pojo.user.ToClientUser;
import com.swd.ljdw.function.pack.service.ClientSystemMessageService;
import com.swd.ljdw.function.pack.util.BeanUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Api(tags = "C端APP-国际版-系统消息")
@RestController
@RequestMapping(RemoteClientSystemMessageService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class SystemMessageController extends AbstractController implements RemoteClientSystemMessageService {

    @Autowired
    ClientSystemMessageService clientSystemMessageService;

    @ApiOperation("查询系统消息列表（逻辑分页）")
    @GetMapping(value = "/abroad/getList", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<SystemMessageVo>> getList(SystemMessageDTO systemMessageDTO) {
        ToClientUser toClientUser = getToClientUser();
        systemMessageDTO.setToClientUser(toClientUser);
        List<SystemMessageVo> systemMessageVos = clientSystemMessageService.getList(systemMessageDTO);
        if (systemMessageVos == null || systemMessageVos.size() == 0){
            return JsonResponseUtil.succ();
        }
        return JsonResponseUtil.succ(systemMessageVos);
    }

    @ApiOperation("系统消息批量已读")
    @PostMapping(value = "/abroad/batchRead", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult batchRead(@RequestBody SystemMessageBatchUpdate messageBatchUpdate) throws Exception {
        clientSystemMessageService.batchRead(messageBatchUpdate.getIds());
        return JsonResponseUtil.succ();
    }

    @ApiOperation("系统消息全部已读")
    @PostMapping(value = "/abroad/readAll", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult allRead() throws Exception {
        ToClientUser toClientUser = getToClientUser();
        clientSystemMessageService.allRead(toClientUser.getUserId());
        return JsonResponseUtil.succ();
    }

    @ApiOperation("系统消息批量删除")
    @PostMapping(value = "/abroad/batchDelete", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult batchDelete(@RequestBody SystemMessageBatchUpdate messageBatchUpdate) throws Exception {
        clientSystemMessageService.batchDelete(messageBatchUpdate.getIds());
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping("/batchInsert")
    public JsonResult<Integer> batchInsert(@RequestBody List<RemoteSystemMessageDto> dtoList) {
        List<SystemMessage> systemMessages = BeanUtil.copyToList(dtoList, SystemMessage.class);
        if (CollUtil.isEmpty(systemMessages)) {
            return JsonResponseUtil.fail();
        }
        return JsonResponseUtil.succ(clientSystemMessageService.batchInsert(systemMessages));
    }
}
