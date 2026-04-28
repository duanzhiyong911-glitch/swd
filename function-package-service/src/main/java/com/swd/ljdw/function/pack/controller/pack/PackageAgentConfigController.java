package com.swd.ljdw.function.pack.controller.pack;

import com.swd.ljdw.function.pack.controller.AbstractController;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackageAgentConfig;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.ClientAgentConfigCreateDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PackageAgentConfigDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.ClientAgentConfigUpdateDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.ClientPackageAgentListVO;
import com.swd.ljdw.function.pack.service.ClientPackageAgentConfigService;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.result.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * <p>
 * C端-代理配置表; 前端控制器
 * </p>
 *
 * @author ch
 * @since 2023-04-04
 */
@Api(tags = "C端APP-套餐代理")
@RestController
@RequestMapping("/packageAgent")
public class PackageAgentConfigController extends AbstractController {

    @Autowired
    private ClientPackageAgentConfigService clientPackageAgentConfigServiceImpl;

    @ApiOperation("代理新增")
    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult create(@RequestBody ClientAgentConfigCreateDTO clientAgentConfig) {
        return clientPackageAgentConfigServiceImpl.create(clientAgentConfig);
    }

    @ApiOperation("代理编辑")
    @PostMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult update(@RequestBody ClientAgentConfigUpdateDTO clientAgentConfigUpdateDTO) {
        ClientPackageAgentConfig clientPackageAgentConfig = new ClientPackageAgentConfig();
        BeanUtils.copyProperties(clientAgentConfigUpdateDTO, clientPackageAgentConfig);
        return clientPackageAgentConfigServiceImpl.updateConfigAgentCondition(clientPackageAgentConfig);
    }


    @ApiOperation("代理删除")
    @PostMapping(value = "/delete", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult delete(@RequestBody ClientPackageAgentConfig clientPackageAgentConfig) {
        return JsonResponseUtil.succ(clientPackageAgentConfigServiceImpl.deleteAgentConfigById(clientPackageAgentConfig.getAgentConfigId()));
    }

    @ApiOperation("代理查询")
    @PostMapping(value = "/select", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<ClientPackageAgentListVO>> select(@RequestBody PackageAgentConfigDTO agentConfigDTO) {
        JsonResult<List<ClientPackageAgentListVO>> listJsonResult = clientPackageAgentConfigServiceImpl.selectAgentConfigListVo(agentConfigDTO);
        return listJsonResult;
    }

    @ApiOperation("代理导出")
    @PostMapping(value = "/export", produces = MediaType.APPLICATION_JSON_VALUE)
    public void export(@RequestBody PackageAgentConfigDTO agentConfigDTO, HttpServletResponse response) {
        clientPackageAgentConfigServiceImpl.export(agentConfigDTO, response);
    }

}
