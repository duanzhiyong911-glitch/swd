//package com.swd.ljdw.general.controller.api;
//
//
//import com.google.api.client.util.Lists;
//import com.swd.ljdw.api.pojo.device.CarStatusDto;
//import com.swd.ljdw.base.core.exception.BaseException;
//import com.swd.ljdw.base.core.util.Assert;
//import com.swd.ljdw.commons.constant.MapConstant;
//import com.swd.ljdw.commons.enums.ErrorTranslateCode;
//import com.swd.ljdw.commons.pojo.TokenUser;
//import com.swd.ljdw.commons.result.JsonResult;
//import com.swd.ljdw.commons.util.JsonResponseUtil;
//import com.swd.ljdw.general.controller.AbstractController;
//import com.swd.ljdw.general.entity.dto.mid.CarDto;
//import com.swd.ljdw.general.entity.pojo.CarStatus;
//import com.swd.ljdw.general.feign.CarService;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiImplicitParam;
//import io.swagger.annotations.ApiImplicitParams;
//import io.swagger.annotations.ApiOperation;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.collections.CollectionUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestMethod;
//import org.springframework.web.bind.annotation.RestController;
//
//import java.util.ArrayList;
//import java.util.List;
//
//@Slf4j
//@Api(tags = "车辆管理")
//@RestController
//@RequestMapping("/api/car")
//public class ApiCarService extends AbstractController {
//
//    @Autowired
//    private CarService carService;
//
//
//}
