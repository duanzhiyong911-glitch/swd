package com.swd.ljdw.general.controller.api;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.config.properties.QimenProperty;
import com.swd.ljdw.general.controller.AbstractController;
import com.swd.ljdw.general.entity.api.qimen.CheckResult;
import com.swd.ljdw.general.entity.api.qimen.ImeiTrail;
import com.swd.ljdw.general.entity.api.qimen.ImeiTrailReq;
import com.swd.ljdw.general.entity.api.qimen.ImeiTrailResp;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.feign.PositionService;
import com.swd.ljdw.general.service.AuthService;
import com.swd.ljdw.general.service.UserService;
import com.swd.ljdw.general.util.qimen.SpiUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Api(tags = "奇门")
@Slf4j
@RestController
@RequestMapping("/api")
public class QiMenController extends AbstractController {
    @Autowired
    private PositionService positionService;
    @Autowired
    private CarService carService;
    @Autowired
    private RemoteEnterpriseService enterpriseService;
    @Autowired
    private AuthService authService;
    @Autowired
    private QimenProperty qimenProperty;


    /* 查询轨迹，UTC时间 */
    //专门给第三方做的
    @ApiOperation(value = "查询轨迹，UTC时间", notes = "专门给第三方做的")
    @ApiImplicitParam(name = "imeiTrailReq", value = "IMEI轨迹请求体")
    @RequestMapping(value = "/position/batchQueryPosition", method = {RequestMethod.GET, RequestMethod.POST})
    public ImeiTrailResp batchQueryPosition(ImeiTrailReq imeiTrailReq, HttpServletRequest request) {
        log.info("奇门调用api接口batchQueryPosition，入参={}", JSONObject.toJSONString(imeiTrailReq));

        ImeiTrailResp resp = new ImeiTrailResp();
        resp.setSuccess(true);
        try {
            //验签校验
            CheckResult checkResult = SpiUtils.checkSign(request, qimenProperty.getAppKeySecret());
            log.info("checkResult={}", JSONObject.toJSONString(checkResult));
            if (!checkResult.isSuccess()) {
                resp.setSuccess(false);
                resp.setErrMsg("验签不通过");
                resp.setFlag("failure");
                resp.setSub_code("sign-check-failure");
                resp.setSub_message("Illegal request");
                return resp;
            }


            List<String> imelList = JSON.parseArray(imeiTrailReq.getImeis(), String.class);
            //入参校验
            if (CollectionUtils.isEmpty(imelList)) {
                resp.setSuccess(false);
                resp.setErrMsg("IMEI列表不能为空");
                return resp;
            }

            if (imelList.size() > 100) {
                resp.setSuccess(false);
                resp.setErrMsg("IMEI列表每批数量不能超过100");
                return resp;
            }

            long diffHours = DateTimeUtil.getHours(imeiTrailReq.getStart_time(),imeiTrailReq.getEnd_time());
            if (diffHours < 0 || diffHours > 24) {
                resp.setSuccess(false);
                resp.setErrMsg("时间跨度不能超过1天");
                return resp;
            }


            //固定用户id，只能获取该用户下的位置轨迹
            Long entId = qimenProperty.getEntIdAlibaba();
            if (entId == 0L) {
                resp.setSuccess(false);
                resp.setErrMsg("用户不存在，不允许访问");
                return resp;
            }
            
            RemoteEnterprise enterprise = enterpriseService.getEnterpriseByEntId(entId).getData();
            if (enterprise == null) {
                resp.setSuccess(false);
                resp.setErrMsg("用户不存在，不允许访问");
                return resp;
            }
            List<CarDto> carList = carService.getByImeis(imelList);
            if (CollectionUtils.isEmpty(carList)) {
                resp.setSuccess(false);
                resp.setErrMsg("IMEI设备找不到");
                return resp;
            }

            Set<String> validImeiSet = new HashSet<>();
            for (CarDto car : carList) {
                if (authService.checkDeviceAuth(enterprise, car)) {
                    validImeiSet.add(car.getImei());
                }
            }

            List<ImeiTrail> imeiTrailList = positionService.batchGetImeiTrail(validImeiSet, DateTimeUtil.dateTimeStringToUTC(imeiTrailReq.getStart_time()), DateTimeUtil.dateTimeStringToUTC(imeiTrailReq.getEnd_time()), MapConstant.MAP_GOOGLE, Boolean.FALSE);
            resp.setSuccess(true);
            resp.setTotal(imeiTrailList.size());
            resp.setData(imeiTrailList);

            log.info("奇门调用api接口batchQueryPosition成功，返回结果={}", JSONObject.toJSONString(resp));
            return resp;
        } catch (Exception e) {
            log.error("奇门调用api接口batchQueryPosition出错，入参={}", JSONObject.toJSONString(imeiTrailReq), e);
            resp.setSuccess(false);
            resp.setErrMsg("调用出错，请联系管理员");
            return resp;
        }

    }
}
