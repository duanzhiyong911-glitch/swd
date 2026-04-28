package com.swd.ljdw.user.controller;

import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.pojo.profit.PersonalAccountExtDTO;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.service.IPersonalAccountExtService;
import com.swd.ljdw.user.service.ImageCommonService;
import com.swd.ljdw.base.core.util.Assert;
import io.swagger.annotations.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 账号信息扩展个人账号 接口
 *
 * @author : icxx
 * @version 1.0
 * @since 2023-07-20
 */
@Api(tags = "账号信息扩展个人账号")
@RestController
@RequestMapping("/personalAccountExt")
@RequiredArgsConstructor
public class PersonalAccountExtController extends AbstractController {

    private final IPersonalAccountExtService personalAccountExtService;

    @Autowired
    private ImageCommonService imageCommonService;

    /**
     * 根据主键查询
     *
     * @param id 主键id
     * @return result 结果对象
     */
    @ApiImplicitParams(value = {@ApiImplicitParam(name = "id", value = "主键id", dataType = "java.lang.String")})
    @ApiOperation("根据主键id查询变更记录")
    @GetMapping("getById")
    public JsonResult<PersonalAccountExtDTO> getById(@RequestParam String id) {
        PersonalAccountExtDTO personalAccountExtDTO = personalAccountExtService.selectById(id);
        if (null == personalAccountExtDTO){
            return JsonResponseUtil.succ(null);
        }
        // 身份证正面路径
        String idcardFrontUrl = personalAccountExtDTO.getIdcardFrontUrl();
        // 身份证背面路径
        String idcardBackUrl = personalAccountExtDTO.getIdcardBackUrl();
        if (idcardFrontUrl != null && !idcardFrontUrl.isEmpty()) {
            personalAccountExtDTO.setIdcardFrontFullUrl(imageCommonService.getUrl(idcardFrontUrl));
        }
        if (idcardBackUrl != null && !idcardBackUrl.isEmpty()) {
            personalAccountExtDTO.setIdcardBackFullUrl(imageCommonService.getUrl(idcardBackUrl));
        }
        return JsonResponseUtil.succ(personalAccountExtDTO);
    }

    /**
     * 根据服务商id查询
     * @param serviceProviderId 服务商id
     * @return
     */
    @ApiImplicitParams(value = {@ApiImplicitParam(name = "serviceProviderId", value = "服务商ID", dataType = "java.lang.Long")})
    @ApiOperation("根据服务商id查询")
    @GetMapping("getByServiceProviderId")
    public JsonResult<PersonalAccountExtDTO> selectByServiceProviderId(@RequestParam Long serviceProviderId) {
        if(null == serviceProviderId){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        PersonalAccountExtDTO personalAccountExtDTO = personalAccountExtService.selectByServiceProviderId(serviceProviderId);
        // 身份证正面路径
        String idcardFrontUrl = personalAccountExtDTO.getIdcardFrontUrl();
        // 身份证背面路径
        String idcardBackUrl = personalAccountExtDTO.getIdcardBackUrl();
        if (idcardFrontUrl != null && !idcardFrontUrl.isEmpty()) {
            personalAccountExtDTO.setIdcardFrontFullUrl(imageCommonService.getUrl(idcardFrontUrl));
        }
        if (idcardBackUrl != null && !idcardBackUrl.isEmpty()) {
            personalAccountExtDTO.setIdcardBackFullUrl(imageCommonService.getUrl(idcardBackUrl));
        }
        return JsonResponseUtil.succ(personalAccountExtDTO);
    }


    /**
     * 新增或修改记录
     *
     * @param personalAccountExtDTO 实体DTO
     * @return result 结果对象
     */
    @ApiOperation("新增或修改记录")
    @ApiParam(name = "personalAccountExtDTO", value = "账号信息扩展个人账号")
    @PostMapping("insertOrUpdate")
    public JsonResult<String> insertOrUpdate(@RequestBody PersonalAccountExtDTO personalAccountExtDTO) {
        Assert.notNull(personalAccountExtDTO.getServiceProviderId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(personalAccountExtDTO.getReceiver(),DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(personalAccountExtDTO.getIdcardNumber(),DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(personalAccountExtDTO.getFinancialAccountDTOList(),DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(personalAccountExtDTO.getUuid(),DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(personalAccountExtDTO.getPhone(),DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(personalAccountExtDTO.getVerificationCode(),DetailedErrorType.PARAM_IS_NULL);
        // 获取b端用户id
        Long userId = getUserId();
        personalAccountExtDTO.setBisUserId(userId);
        personalAccountExtService.insertOrUpdate(personalAccountExtDTO);
        if(null == personalAccountExtDTO.getId()){
            return JsonResponseUtil.succ("新增成功");
        }else {
            return JsonResponseUtil.succ("修改成功");
        }
    }

//    /**
//     * 修改记录
//     *
//     * @param personalAccountExtDTO 实体DTO
//     * @return result 结果对象
//     */
//    @ApiOperation("修改记录")
//    @ApiParam(name = "personalAccountExtDTO", value = "实体VO")
//    @PostMapping("update")
//    public JsonResult<String> update(@RequestBody PersonalAccountExtDTO personalAccountExtDTO) {
//        Assert.notNull(personalAccountExtDTO.getId(), DetailedErrorType.PARAM_IS_NULL);
//        Assert.notNull(personalAccountExtDTO.getServiceProviderId(), DetailedErrorType.PARAM_IS_NULL);
//        Assert.notNull(personalAccountExtDTO.getBisUserId(),DetailedErrorType.PARAM_IS_NULL);
//        Assert.notNull(personalAccountExtDTO.getReceiver(),DetailedErrorType.PARAM_IS_NULL);
//        Assert.notNull(personalAccountExtDTO.getIdcardNumber(),UserErrorType.IDCARD_NUMBER_EMPTY);
//        Assert.notNull(personalAccountExtDTO.getPersionalFinancialAccountDTO(),DetailedErrorType.PARAM_IS_NULL);
//        personalAccountExtService.update(personalAccountExtDTO);
//        return JsonResponseUtil.succ("更新成功");
//    }

}
