package com.swd.ljdw.device.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.metadata.data.HyperlinkData;
import com.alibaba.excel.write.builder.ExcelWriterBuilder;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.swd.ljdw.api.pojo.device.DepartmentDeviceCountResDto;
import com.swd.ljdw.api.pojo.device.DeviceOverviewVo;
import com.swd.ljdw.api.pojo.device.EnterpriseDeviceCountResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarFenceBoundGroupResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarImeiDto;
import com.swd.ljdw.api.pojo.device.RemoteCarPageDto;
import com.swd.ljdw.api.pojo.device.RemoteCarReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarStatisticResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarUserDTO;
import com.swd.ljdw.api.pojo.device.RemoteCarsByDeptPageReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarsByUserReqDto;
import com.swd.ljdw.api.pojo.device.RemoteExpireCarCountOverviewResDto;
import com.swd.ljdw.api.pojo.device.RemoteExpireCarCountOverviewResV2Dto;
import com.swd.ljdw.api.pojo.device.RemoteFallbackVersionReqDto;
import com.swd.ljdw.api.pojo.device.RemotePlatformUpdateReqDto;
import com.swd.ljdw.api.pojo.device.RemoteSaasCarBatchProcessDto;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionReqDto;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionRespDto;
import com.swd.ljdw.api.pojo.device.RemoteVideoCountStatReqDto;
import com.swd.ljdw.api.pojo.device.RemoteVideoCountStatResDto;
import com.swd.ljdw.api.pojo.device.api.CountDeviceByParentLinkListReqDto;
import com.swd.ljdw.api.pojo.device.api.CountDeviceByParentLinkListResDto;
import com.swd.ljdw.api.pojo.device.api.RemoteS711LMileageDto;
import com.swd.ljdw.api.pojo.device.api.RemoteS711LMileageVo;
import com.swd.ljdw.api.pojo.device.api.RemoteS722LCarDTO;
import com.swd.ljdw.api.pojo.device.api.RemoteS722LCarInfoVO;
import com.swd.ljdw.api.pojo.device.api.RemoteS722LPositionExDataView;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasVersionVo;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.api.pojo.user.api.RemoteExportResDto;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import com.swd.ljdw.api.pojo.user.enterprise.EntCountResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseBriefInfoDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseChangeInfoResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.AttachFileConstant;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.constant.CarBatchConstant;
import com.swd.ljdw.commons.constant.CarConstant;
import com.swd.ljdw.commons.constant.CarLifeCycleEvent;
import com.swd.ljdw.commons.constant.DepartmentConstant;
import com.swd.ljdw.commons.constant.EntType;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.MachineTypeConstant;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.ObjectTypeEnum;
import com.swd.ljdw.commons.constant.ParameterConstant;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.constant.PointTypeGroupConstant;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.constant.Preference;
import com.swd.ljdw.commons.constant.QueryConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.constant.RoleConstant;
import com.swd.ljdw.commons.constant.SaasFunctionIdConstant;
import com.swd.ljdw.commons.constant.SaasOrderConstant;
import com.swd.ljdw.commons.constant.SysConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.constant.TreeResponseCode;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.constant.VersionConstant;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.easyexcel.CustomMapStringValueWriteHandler;
import com.swd.ljdw.commons.easyexcel.DateTimeFormatWriteHandler;
import com.swd.ljdw.commons.easyexcel.DefaultStringValueWriteHandler;
import com.swd.ljdw.commons.easyexcel.HyperlinkWriteHandler;
import com.swd.ljdw.commons.easyexcel.UnitConvertorWriteHandler;
import com.swd.ljdw.commons.easyexcel.UnitHeadAppenderWriteHandler;
import com.swd.ljdw.commons.enums.AbbreviatedErrorType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.enums.PackVersionEnum;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.pojo.DelayFallbackVersionMsg;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import com.swd.ljdw.commons.pojo.sync.CarJoin;
import com.swd.ljdw.commons.pojo.sync.SyncCarJoinMsg;
import com.swd.ljdw.commons.pojo.translate.ParameterTranslate;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.CarUtils;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.EasyExcelUtils;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.MD5PasswordUtil;
import com.swd.ljdw.commons.util.MileageUtil;
import com.swd.ljdw.commons.util.PageUtils;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.commons.util.VoltageUtils;
import com.swd.ljdw.device.config.FilePathConfig;
import com.swd.ljdw.device.config.SearchConfig;
import com.swd.ljdw.device.config.SnowFlakeComponent;
import com.swd.ljdw.device.constant.CarTypeEnum;
import com.swd.ljdw.device.constant.ClientServiceState;
import com.swd.ljdw.device.constant.DistributorDeviceFieldName;
import com.swd.ljdw.device.constant.FleetStatusTypeConstants;
import com.swd.ljdw.device.constant.LifeTime;
import com.swd.ljdw.device.constant.State;
import com.swd.ljdw.device.constant.VersionTypeEnum;
import com.swd.ljdw.device.constant.translate.CarStatusTranslate;
import com.swd.ljdw.device.constant.translate.DistributorDeviceHeaders;
import com.swd.ljdw.device.constant.translate.VersionNameTranslate;
import com.swd.ljdw.device.convertor.CarConvertor;
import com.swd.ljdw.device.convertor.PositionConvertor;
import com.swd.ljdw.device.entity.EnterpriseTreeResDto;
import com.swd.ljdw.device.entity.SupervisorDeviceRelation;
import com.swd.ljdw.device.entity.dto.CarBaseResDto;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.CarExpireReq;
import com.swd.ljdw.device.entity.dto.CarGroupDto;
import com.swd.ljdw.device.entity.dto.CarGroupReq;
import com.swd.ljdw.device.entity.dto.CarGroupSimpleDto;
import com.swd.ljdw.device.entity.dto.CarGroupStatDto;
import com.swd.ljdw.device.entity.dto.CarListReq;
import com.swd.ljdw.device.entity.dto.CarPastDto;
import com.swd.ljdw.device.entity.dto.CarStatusDto;
import com.swd.ljdw.device.entity.dto.CarUserBase;
import com.swd.ljdw.device.entity.dto.CoordinateDto;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import com.swd.ljdw.device.entity.dto.mid.CarAlarmSwitchDto;
import com.swd.ljdw.device.entity.dto.mid.DeptStockCountDto;
import com.swd.ljdw.device.entity.dto.mid.EntStockCountDto;
import com.swd.ljdw.device.entity.dto.mid.SaleBatchDto;
import com.swd.ljdw.device.entity.dto.mid.SearchDistributorDevicePageDto;
import com.swd.ljdw.device.entity.dto.mid.SearchGovernmentEnterpriseDevicePageDto;
import com.swd.ljdw.device.entity.dto.mid.SearchServiceProviderDevicePageDto;
import com.swd.ljdw.device.entity.dto.mid.UserCount;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.dto.mid.ValidImportInfoDto;
import com.swd.ljdw.device.entity.dto.mq.CarLifeCycleEventDto;
import com.swd.ljdw.device.entity.dto.req.DeleteCarImportReqDto;
import com.swd.ljdw.device.entity.dto.req.DeleteCarRefillReqDto;
import com.swd.ljdw.device.entity.dto.req.DeleteCarUpgradeReqDto;
import com.swd.ljdw.device.entity.dto.req.ExportDistributorDeviceReqDto;
import com.swd.ljdw.device.entity.dto.req.ExportGovernmentEnterpriseDeviceReqDto;
import com.swd.ljdw.device.entity.dto.req.ExportServiceProviderDeviceReqDto;
import com.swd.ljdw.device.entity.dto.req.FleetCarRequestDto;
import com.swd.ljdw.device.entity.dto.req.GetCarListReqDto;
import com.swd.ljdw.device.entity.dto.req.MachineTypeImportRes;
import com.swd.ljdw.device.entity.dto.req.OverviewReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchDistributorDevicePageReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchForRefillByImeiReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchForUpgradeByImeiReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchGovernmentEnterpriseDevicePageReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchServiceProviderDevicePageReqDto;
import com.swd.ljdw.device.entity.dto.req.UpdateDetailReqDto;
import com.swd.ljdw.device.entity.dto.res.CarBriefInfoResDto;
import com.swd.ljdw.device.entity.dto.res.DeviceDetailResDto;
import com.swd.ljdw.device.entity.dto.res.ImportInfoResDto;
import com.swd.ljdw.device.entity.dto.res.InvalidImportInfoResDto;
import com.swd.ljdw.device.entity.dto.res.InvalidRefillInfoResDto;
import com.swd.ljdw.device.entity.dto.res.InvalidUpgradeInfoResDto;
import com.swd.ljdw.device.entity.dto.res.RefillInfoResDto;
import com.swd.ljdw.device.entity.dto.res.SearchDistributorDevicePageResDto;
import com.swd.ljdw.device.entity.dto.res.SearchForAllocationByImeiResDto;
import com.swd.ljdw.device.entity.dto.res.SearchForChangeByImeiResDto;
import com.swd.ljdw.device.entity.dto.res.SearchForRefillByImeiResDto;
import com.swd.ljdw.device.entity.dto.res.SearchForUpgradeByImeiResDto;
import com.swd.ljdw.device.entity.dto.res.SearchGovernmentEnterpriseDevicePageResDto;
import com.swd.ljdw.device.entity.dto.res.SearchServiceProviderDevicePageResDto;
import com.swd.ljdw.device.entity.dto.res.StatisticDepartmentDeviceCount;
import com.swd.ljdw.device.entity.dto.res.StatisticEnterpriseDeviceCount;
import com.swd.ljdw.device.entity.dto.res.UpgradeInfoResDto;
import com.swd.ljdw.device.entity.fleet.FleetCarSta;
import com.swd.ljdw.device.entity.fleet.FleetDownloadExpiredCarInfoListDto;
import com.swd.ljdw.device.entity.fleet.FleetExpiredCarInfoListDto;
import com.swd.ljdw.device.entity.fleet.NotExpireActiveCarVO;
import com.swd.ljdw.device.entity.po.Car;
import com.swd.ljdw.device.entity.po.CarCustomExpireTimeLog;
import com.swd.ljdw.device.entity.po.CarPreimportBatch;
import com.swd.ljdw.device.entity.po.CarPreimportBatchDetail;
import com.swd.ljdw.device.entity.po.CarPrerefillBatch;
import com.swd.ljdw.device.entity.po.CarPrerefillBatchDetail;
import com.swd.ljdw.device.entity.po.CarPreupgradeBatch;
import com.swd.ljdw.device.entity.po.CarPreupgradeBatchDetail;
import com.swd.ljdw.device.entity.po.LastPos;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.entity.po.SaasCarVersion;
import com.swd.ljdw.device.entity.pojo.BatchSetAlarmSwitchRespDto;
import com.swd.ljdw.device.entity.pojo.CarAllMessage;
import com.swd.ljdw.device.entity.pojo.CarAllStatus;
import com.swd.ljdw.device.entity.pojo.CarBase;
import com.swd.ljdw.device.entity.pojo.CarBaseActive;
import com.swd.ljdw.device.entity.pojo.CarChangeInfoDto;
import com.swd.ljdw.device.entity.pojo.CarCount;
import com.swd.ljdw.device.entity.pojo.CarGroupCount;
import com.swd.ljdw.device.entity.pojo.CarPast;
import com.swd.ljdw.device.entity.pojo.CarSta;
import com.swd.ljdw.device.entity.pojo.CarStatus;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.entity.pojo.Position;
import com.swd.ljdw.device.entity.pojo.S711LApi.PositionExDataView;
import com.swd.ljdw.device.entity.pojo.SaleArchive;
import com.swd.ljdw.device.entity.pojo.Tdeviceimage;
import com.swd.ljdw.device.entity.pojo.appToClient.car.ServiceStatusUpdateDTO;
import com.swd.ljdw.device.entity.pojo.business.MachineTypeSta;
import com.swd.ljdw.device.entity.pojo.business.UserTree;
import com.swd.ljdw.device.entity.pojo.carTask.CarTaskDto;
import com.swd.ljdw.device.entity.pojo.dto.pathPlan.CarBusinessPathPlanOriginDto;
import com.swd.ljdw.device.entity.pojo.message.CarUserDTO;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorCar;
import com.swd.ljdw.device.entity.pojo.openApi.CarInfoApi;
import com.swd.ljdw.device.entity.pojo.openApi.CarInfoApiVo;
import com.swd.ljdw.device.entity.pojo.query.CarTaskReq;
import com.swd.ljdw.device.entity.pojo.statussta.GroupByCarSta;
import com.swd.ljdw.device.entity.pojo.statussta.VolSta;
import com.swd.ljdw.device.entity.pojo.tree.TreeCar;
import com.swd.ljdw.device.entity.pojo.tree.TreeCarFind;
import com.swd.ljdw.device.entity.pojo.tree.TreeCarStatus;
import com.swd.ljdw.device.entity.pojo.userCarBound.ToClientUserCarBound;
import com.swd.ljdw.device.entity.pojo.vo.CarAlarmSwitchVo;
import com.swd.ljdw.device.entity.pojo.vo.CarOverviewVo;
import com.swd.ljdw.device.entity.pojo.vo.CarStatusCountVo;
import com.swd.ljdw.device.entity.pojo.vo.DeviceImageVo;
import com.swd.ljdw.device.entity.pojo.vo.MachineDataViewVo;
import com.swd.ljdw.device.entity.pojo.vo.OfflineCarVo;
import com.swd.ljdw.device.enums.CarSearchOrderEunm;
import com.swd.ljdw.device.enums.DeviceImageType;
import com.swd.ljdw.device.excel.CarIccidExcelVO;
import com.swd.ljdw.device.feign.CarAlarmSwitchService;
import com.swd.ljdw.device.feign.CarStatisticsService;
import com.swd.ljdw.device.feign.DepartmentService;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.feign.PositionTotalArchiveService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.mapper.core.CarDao;
import com.swd.ljdw.device.mapper.core.CarPreimportBatchDao;
import com.swd.ljdw.device.mapper.core.CarPreimportBatchDetailDao;
import com.swd.ljdw.device.mapper.core.CarPrerefillBatchDao;
import com.swd.ljdw.device.mapper.core.CarPrerefillBatchDetailDao;
import com.swd.ljdw.device.mapper.core.CarPreupgradeBatchDao;
import com.swd.ljdw.device.mapper.core.CarPreupgradeBatchDetailDao;
import com.swd.ljdw.device.mapper.core.SupervisorDeviceRelationDao;
import com.swd.ljdw.device.mapper.core.ToClientUserCarBoundDao;
import com.swd.ljdw.device.schedule.MachineTypeCacheJob;
import com.swd.ljdw.device.service.AlarmService;
import com.swd.ljdw.device.service.AuthService;
import com.swd.ljdw.device.service.CalibrateService;
import com.swd.ljdw.device.service.CarBluetoothService;
import com.swd.ljdw.device.service.CarCustomExpireTimeLogService;
import com.swd.ljdw.device.service.CarFuntionService;
import com.swd.ljdw.device.service.CarGroupService;
import com.swd.ljdw.device.service.CarPreimportBatchDetailService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.CarStatusService;
import com.swd.ljdw.device.service.CarUtilService;
import com.swd.ljdw.device.service.ExcelHeaderBuilderService;
import com.swd.ljdw.device.service.ExpirePoolService;
import com.swd.ljdw.device.service.FunctionPackageService;
import com.swd.ljdw.device.service.ImageService;
import com.swd.ljdw.device.service.LanguageService;
import com.swd.ljdw.device.service.LanguageTransService;
import com.swd.ljdw.device.service.LastPositionService;
import com.swd.ljdw.device.service.MachineTypeService;
import com.swd.ljdw.device.service.PositionRedisService;
import com.swd.ljdw.device.service.PositionService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.SaasCarVersionService;
import com.swd.ljdw.device.service.SearchService;
import com.swd.ljdw.device.service.TdeviceImageService;
import com.swd.ljdw.device.service.ToClientCarService;
import com.swd.ljdw.device.service.ToClientUserCarBoundService;
import com.swd.ljdw.device.service.TokenService;
import com.swd.ljdw.device.service.VersionService;
import com.swd.ljdw.device.service.VoiceMessageService;
import com.swd.ljdw.device.service.VoiceService;
import com.swd.ljdw.device.service.dealyAlarm.DelayAlarmService;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.service.tree.TreeRestructionService;
import com.swd.ljdw.device.util.AliOSSUtil;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.CarBusinessUtil;
import com.swd.ljdw.device.util.CarStatusUtil;
import com.swd.ljdw.device.util.DistanceStaUtil;
import com.swd.ljdw.device.util.ExDataUtil;
import com.swd.ljdw.device.util.ExportPDFUtils;
import com.swd.ljdw.device.util.HMapUtils;
import com.swd.ljdw.device.util.HistoryFilterUtil;
import com.swd.ljdw.device.util.ImeiUtil;
import com.swd.ljdw.device.util.LikeQueryUtil;
import com.swd.ljdw.device.util.ListUtils;
import com.swd.ljdw.device.util.LogUtil;
import com.swd.ljdw.device.util.NumberUtils;
import com.swd.ljdw.device.util.RedisUtil;
import com.swd.ljdw.device.util.RedissonUtils;
import com.swd.ljdw.device.util.StringUtil;
import com.swd.ljdw.device.util.validator.ValidatorUtils;
//import com.zzc.treecache.pojo.inner.TreeResult;
import com.zzc.treecache.pojo.inner.TreeResult;
import io.lettuce.core.resource.Delay;
//import com.zzc.treecache.pojo.inner.TreeResult;
import io.seata.core.context.RootContext;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.trie.PatriciaTrie;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.StringJoiner;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

/**
 * @author admin
 */
@Slf4j
@Service
public class CarServiceImpl extends ServiceImpl<CarDao, Car> implements CarService {
    public static final String UNKNOWN = "-";

    @Autowired
    private CarDao carDao;
    @Autowired
    private TreeRestructionService treeService;
    @Autowired
    private UserService userService;
    @Autowired
    private MachineTypeService machineTypeService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private MQProducer mQProducer;
    @Autowired
    @Lazy
    private PositionService positionService;
    @Autowired
    private LastPositionService lastPositionService;
    @Autowired
    private CarCustomExpireTimeLogService carCustomExpireTimeLogService;
    @Autowired
    private AuthService authService;
    @Autowired
    private CarStatusService carStatusService;
    @Autowired
    private CarAlarmSwitchService carAlarmSwitchService;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private CarGroupService carGroupService;
    @Autowired
    private CarUtilService carUtilService;
    @Autowired
    private ExpirePoolService expirePoolService;
    @Autowired
    private PositionTotalArchiveService positionTotalArchiveService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private VoiceService voiceService;
    @Autowired
    private RedissonUtils redissonUtils;
    @Autowired
    private PositionRedisService positionRedisService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private ToClientCarService toClientCarService;
    @Autowired
    private ToClientUserCarBoundService toClientUserCarBoundService;
    @Autowired
    private VoiceMessageService voiceMessageService;
    @Autowired
    private ToClientUserCarBoundDao toClientUserCarBoundDao;
    @Autowired
    private FunctionPackageService functionPackageService;
    @Autowired
    private CarPreimportBatchDao carPreimportBatchDao;
    @Autowired
    private CarPreimportBatchDetailDao carPreimportBatchDetailDao;
    @Autowired
    private CarPrerefillBatchDao carPrerefillBatchDao;
    @Autowired
    private CarPrerefillBatchDetailDao carPrerefillBatchDetailDao;
    @Autowired
    private CarPreupgradeBatchDao carPreupgradeBatchDao;
    @Autowired
    private CarPreupgradeBatchDetailDao carPreupgradeBatchDetailDao;
    @Autowired
    private SaasCarVersionService saasCarVersionService;
    @Autowired
    private SearchService searchService;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private DepartmentService departmentService;
    @Value("${oss.accessEndpoint}")
    private String DEMO_ACCESS_ENDPOINT;
    @Value("${spring.profiles.active}")
    private String proFilesActive;
    @Autowired
    private CarStatisticsService carStatisticsService;
    @Autowired
    private ThreadPoolTaskExecutor delayFallbackVersionMsgExecutor;
    @Autowired
    private ImageService imageService;
    @Autowired
    private TdeviceImageService tdeviceimageService;
    @Autowired
    private CarFuntionService carFunctionService;
    @Autowired
    private VersionService versionService;
    @Autowired
    private AlarmService alarmService;
    @Autowired
    private ThreadPoolTaskExecutor monitorThreadPool;
    @Autowired
    private VideoDevicePermissionCheckServices videoDeviceImportCheckServices;
    @Autowired
    private CarPreimportBatchDetailService carPreimportBatchDetailService;
    @Autowired
    private LanguageService languageService;
    @Autowired
    private DelayAlarmService delayAlarmService;
    @Autowired
    private CarBluetoothService carBluetoothService;

    private static final String testOssAccessEndpoint = "https://seeworld-internal-gn.oss-cn-beijing.aliyuncs.com/";

    @Autowired
    private FilePathConfig filePathConfig;
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(DateTimeUtil.YMD_FORMAT);

    private static final long EXPORT_BATCH_SIZE = 5000;

    @Autowired
    private CarService self; // 注入自身用于调用异步方法

    @Autowired
    private Executor delCarBatchThreadPool;

    @Autowired
    private SupervisorDeviceRelationDao supervisorDeviceRelationDao;
    @Autowired
    private SearchConfig searchConfig;

    @Override
    public Integer getExpireCarListCount(Map<String, Object> params) {
        return carDao.getExpireCarListCount(params);
    }

    @Override
    public DeviceImageVo getImage(String carId) {
        Tdeviceimage tdeviceimage = tdeviceimageService.queryByDeviceId(Long.parseLong(carId), DeviceImageType.CAR_IMAGE.getType());
        if(tdeviceimage == null){
            return null;
        }
        DeviceImageVo deviceImageVo = BeanUtil.copyToEntity(tdeviceimage, DeviceImageVo.class);
        String imgeUrl = imageService.getUrlByImageId(tdeviceimage.getImageId());
        if (StringUtils.isBlank(imgeUrl)){
            deviceImageVo.setUrl("");
            deviceImageVo.setImagePath("");
            return deviceImageVo;
        }
        String url = imageService.getUrl(imgeUrl);
        deviceImageVo.setUrl(url);
        deviceImageVo.setImagePath(imgeUrl);
        return deviceImageVo;
    }

    @Override
    public Integer getIncreaseMachine(Map<String, Object> params) {
        return carDao.getIncreaseMachine(params);
    }

    @Override
    public RemoteExpireCarCountOverviewResDto getExpireCarCount(TokenUser user) {
        switch (user.getUserType()) {
            case UserConstant.USER_TYPE_SAAS:
                return getExpireCarCountForSaas(user);
            case UserConstant.USER_TYPE_CAR:
                return getExpireCarCountForCar(user);
            case UserConstant.USER_TYPE_CLIENT:
                return getExpireCarCountForClient(user);
            default:
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    @Override
    public RemoteExpireCarCountOverviewResV2Dto getExpireCarCountV2(TokenUser user) {
        switch (user.getUserType()) {
            case UserConstant.USER_TYPE_SAAS:
                return getExpireCarCountForSaasV2(user);
            case UserConstant.USER_TYPE_CAR:
                return cn.hutool.core.bean.BeanUtil.copyProperties(getExpireCarCountForCar(user),RemoteExpireCarCountOverviewResV2Dto.class);
            case UserConstant.USER_TYPE_CLIENT:
                return cn.hutool.core.bean.BeanUtil.copyProperties(getExpireCarCountForClient(user),RemoteExpireCarCountOverviewResV2Dto.class);
            default:
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    private RemoteExpireCarCountOverviewResDto getExpireCarCountForCar(TokenUser user) {
        int expiredCount = 0;
        int expiringCount = 0;
        CarDto carDto = getByCarId(user.getUserId());
        if (carDto != null && Objects.nonNull(carDto.getActiveTime())) {
            long diffDay = DateTimeUtil.diffDaysByMinDay(carDto.getCustomExpireTimeDay());
            //即将过期
            if (diffDay >= 0 && diffDay <= CarConstant.SOON_EXPIRING_DAY) {
                expiringCount = 1;
            } else if (diffDay < 0) {
                expiredCount = 1;
            }
        }
        return new RemoteExpireCarCountOverviewResDto(expiredCount, expiringCount);
    }

    private RemoteExpireCarCountOverviewResDto getExpireCarCountForClient(TokenUser user) {
        int expiredCount = getExpireCarCountForClient(user, true);
        int expiringCount = getExpireCarCountForClient(user, false);
        return new RemoteExpireCarCountOverviewResDto(expiredCount, expiringCount);
    }

    private RemoteExpireCarCountOverviewResDto getExpireCarCountForSaas(TokenUser user) {
        EnterpriseDto enterpriseDto = enterpriseService.getBaseEntById(user.getEntId());
        int expiredCount = getExpireCarCountForSaas(user.getEntId(), true, true, enterpriseDto.getParentLink());
        int expiringCount = getExpireCarCountForSaas(user.getEntId(), false, true, enterpriseDto.getParentLink());
        return new RemoteExpireCarCountOverviewResDto(expiredCount, expiringCount);
    }

    private RemoteExpireCarCountOverviewResV2Dto getExpireCarCountForSaasV2(TokenUser user) {
        EnterpriseDto baseEntById = enterpriseService.getBaseEntById(user.getEntId());
        String parentLink = baseEntById.getParentLink();
        CompletableFuture<Integer> expiredCountFuture = CompletableFuture.supplyAsync(
                () -> getExpireCarCountForSaasV2(parentLink, true), monitorThreadPool);
//        int expiredCount = getExpireCarCountForSaasV2(parentLink, true);
        CompletableFuture<Integer> expiringCountFuture = CompletableFuture.supplyAsync(
                () -> getExpireCarCountForSaasV2(parentLink, false), monitorThreadPool);
//        int expiringCount = getExpireCarCountForSaasV2(parentLink, false);
        CompletableFuture<Integer> allCountFuture = CompletableFuture.supplyAsync(
                () -> getAllCountV2(user), monitorThreadPool);

        CompletableFuture<Void> allSteps = CompletableFuture.allOf(expiredCountFuture, expiringCountFuture, allCountFuture);
        Integer expiredCount = 0;
        Integer expiringCount = 0;
        Integer allCount = 0;
        try {
            // 等待所有步骤完成
            allSteps.get();

            // 获取每个步骤的结果
            expiredCount = expiredCountFuture.get();
            expiringCount = expiringCountFuture.get();
            allCount = allCountFuture.get();

        } catch (Exception e) {
            log.error("getExpireCarCountForSaasV2 error", e);
        }
//        Integer allCount = getAllCountV2(user);
        return new RemoteExpireCarCountOverviewResV2Dto(expiredCount, expiringCount, allCount);
    }

    @Override
    public Integer getExpireCarCountByEntId(Long entId, Boolean expired) {
        return carDao.getExpireCarCountByEntId(entId, expired);
    }

    @Override
    @Deprecated
    public Integer getExpireCarCountByDeptId(Long deptId, Boolean expired) {
        return carDao.getExpireCarCountByDeptId(deptId, expired);
    }

    @Override
    public List<CarBaseResDto> getExpireCarList(Map<String, Object> params) {
        return carDao.getExpireCarList(params);
    }

    @Override
    public List<CarBaseResDto> getExpireCarListSub(CarExpireReq params, Long userId) {
        Map<String, Object> map = new HashMap<>();
        List<Long> allChildId = userService.getAllChildId(userId);
        map.put("userIds", CollUtil.join(allChildId, StrPool.COMMA));
        map.put("pageSize", params.getPageSize());
        map.put("offset", params.getOffset());
        map.put("expired", params.getExpired());
        return carDao.getExpireCarListSub(map);
    }

    /**
     * 根据车辆id查询车辆状态 简化版
     * @param targetCarIds
     * @return
     */
    @Override
    public List<CarStatus> getStatusByCarIds(List<Long> targetCarIds){
        List<CarStatus> carStatuses = new ArrayList<>();

        /**哈希id*/
        List<String> hashIds = new ArrayList<>();
        for (Long carId : targetCarIds) {
            /**查询所在网关队列名称*/
            String imei = carUtilService.getImeiByCarId(carId);
            if (imei != null) {
                hashIds.add(RedisUtil.getTerHashId(imei));
            }
        }

        List<String> fieldList = new ArrayList<>();
        fieldList.add(RedisConstant.REDIS_TER_LAST_POS);
        fieldList.add(RedisConstant.REDIS_TER_TYPE);
        fieldList.add(RedisConstant.REDIS_TER_ONLINE);
        fieldList.add(RedisConstant.REDIS_TER_LAST_PKGDT);

        Map<String, Map<String, String>> result = new HashMap<>();
        int batchSize = 100;
        int totalSize = hashIds.size();
        int batch = (int) Math.ceil(totalSize * 1D / batchSize);
        for (int i = 0; i < batch; i++) {
            int startIndex = i * batchSize;
            int endIndex = (i + 1) * batchSize;
            if (endIndex > (totalSize - 1)) {
                endIndex = totalSize - 1;
            }
            result.putAll(redisService.getByHashIdsSlave(hashIds.subList(startIndex, endIndex + 1), fieldList));
        }

        if (result == null || result.size() == 0) {
            return carStatuses;
        }

        for (Long carId : targetCarIds) {
            String imei = carUtilService.getImeiByCarId(carId);
            Map<String, String> dataMap = result.get(RedisUtil.getTerHashId(imei));
            if (dataMap == null) {
                log.warn("redis无车辆信息数据carId=" + carId);
                continue;
            }

            String typeString = dataMap.get(RedisConstant.REDIS_TER_TYPE);
            String onlineString = dataMap.get(RedisConstant.REDIS_TER_ONLINE);
            String heartTimeString = dataMap.get(RedisConstant.REDIS_TER_LAST_PKGDT);

            CarStatus carStatus = new CarStatus();
            /**状态数据*/
            carStatus.setCarId(carId);
            carStatus.setOnline(0);

            if (StringUtil.isBlank(heartTimeString)) {
                continue;
            }
            carStatus.setHeartTime(Long.parseLong(heartTimeString));
            /**默认是有线*/
            boolean wireless = false;
            if (typeString != null) {
                String[] field = typeString.split(",");
                if (field.length == 2) {
                    wireless = Integer.parseInt(field[1]) == 1 ? true : false;
                }
            }

            /**无线设备就是30分钟，有线设备就是10分钟*/
            if (wireless) {
                carStatus.setOnline((Math.abs(System.currentTimeMillis() - carStatus.getHeartTime())) < 1800000 ? 1 : 0);
            } else {
                carStatus.setOnline((Math.abs(System.currentTimeMillis() - carStatus.getHeartTime())) < 600000 ? 1 : 0);
            }
            if (StringUtil.isNotBlank(onlineString)) {
                carStatus.setOnline(Integer.valueOf(onlineString));
            }
            carStatuses.add(carStatus);
        }
        return carStatuses;
    }

    @Override
    public void insertBatch(List<Car> carList){
        carDao.insertBatch(carList);
    }

    @Override
    @GlobalTransactional(rollbackFor = Exception.class)
    public boolean insert(CarDto carDto) {
        if (StringUtils.isNotBlank(carDto.getXid())) {
            RootContext.bind(carDto.getXid());
        }
        MachineType machineType = machineTypeService.getByMachineTypeId(carDto.getMachineType());
        if (machineType == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Integer type = machineType.getMachineType();
        Long carId = SnowFlakeComponent.getInstance().nextId();
        carDto.setCarId(carId);
        //默认不是C端设备
        carDto.setClientServiceStatus(0);
        carDto.setCarGroupId(0L);
        CarStatusUtil.setServiceState(carDto);
        carDto.setDeviceType(MachineTypeID.MACHINE_TYPE_VIDEO.equals(type) ? CarConstant.DEVICE_TYPE_VIDEO : CarConstant.DEVICE_TYPE_OTHER);
        carDto.setJoinTime(carDto.getJoinTime() == null ? DateTimeUtil.getNowTime() : carDto.getJoinTime());

        // 添加设备分布式锁
        String addCarLock = RedisConstant.DEVICE_LOCK_ADD + carId;
        // 获取锁，启用看门狗
        Boolean lockFlag = redissonUtils.tryLockWithDog(addCarLock);
        if (!lockFlag) {
            return Boolean.FALSE;
        }
        try {
            // 添加设备
            carDao.insert(CarConvertor.INSTANCE.savePoFromDto(carDto));
            // 添加车辆id到redis
            HashMap<String, String> map = new HashMap<>();
            map.put(RedisConstant.REDIS_TER_ID, String.valueOf(carDto.getCarId()));
            map.put(RedisConstant.REDIS_TER_TYPE, machineType.getMachineTypeId() + "," + (Boolean.TRUE.equals(machineType.getWireless()) ? "1" : "0"));
            redisService.setAll(RedisUtil.getTerHashId(carDto.getImei()), map);
//            enterpriseService.deleteRedisTree(carDto.getEntId());
            SyncCarJoinMsg syncCarJoinMsg = new SyncCarJoinMsg();
            syncCarJoinMsg.setInsertList(Collections.singletonList(CarConvertor.INSTANCE.carDtoToCarJoin(carDto)));
            mQProducer.sendSyncCarJoinMsg(syncCarJoinMsg);
        } catch (Exception e) {
            log.error("添加车辆carDto={},carId={},失败", JSON.toJSONString(carDto), carId, e);
            return false;
        } finally {
            // 释放锁
            redissonUtils.unlock(addCarLock);
        }
        return true;
    }

    @Override
    public boolean batchInsert(List<CarDto> carDtos) {
        Map<Integer, MachineType> machineTypeMap = machineTypeService.getAllMap();
        carDtos.forEach(v -> {
            MachineType machineType = machineTypeMap.get(v.getMachineType());
            if (Objects.isNull(machineType)) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }

            v.setCarId(SnowFlakeComponent.getInstance().nextId());
            v.setClientServiceStatus(0);
            v.setCarGroupId(0L);
            CarStatusUtil.setServiceState(v);
            v.setDeviceType(MachineTypeID.MACHINE_TYPE_VIDEO.equals(machineType.getMachineType()) ? CarConstant.DEVICE_TYPE_VIDEO : CarConstant.DEVICE_TYPE_OTHER);
            v.setJoinTime(v.getJoinTime() == null ? DateTimeUtil.getNowTime() : v.getJoinTime());
        });

        try {
            // 添加设备
            carDao.insertBatch(carDtos.stream().map(CarConvertor.INSTANCE::savePoFromDto).collect(Collectors.toList()));
            // 添加车辆id到redis
            carDtos.forEach(v -> {
                HashMap<String, String> map = new HashMap<>();
                map.put(RedisConstant.REDIS_TER_ID, String.valueOf(v.getCarId()));
                MachineType machineType = machineTypeMap.get(v.getMachineType());
                map.put(RedisConstant.REDIS_TER_TYPE, machineType.getMachineTypeId() + "," + (Boolean.TRUE.equals(machineType.getWireless()) ? "1" : "0"));
                redisService.setAll(RedisUtil.getTerHashId(v.getImei()), map);
            });

            SyncCarJoinMsg syncCarJoinMsg = new SyncCarJoinMsg();
            syncCarJoinMsg.setInsertList(carDtos.stream().map(CarConvertor.INSTANCE::carDtoToCarJoin).collect(toList()));
            mQProducer.sendSyncCarJoinMsg(syncCarJoinMsg);
        } catch (Exception e) {
            log.error("添加车辆 carDtos={} 失败", JSON.toJSONString(carDtos), e);
            return false;
        }
        return true;
    }

    @Override
    public CarDto getByCarNO(String carNO) {
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("carNO", carNO);

        return carDao.getByCarNO(params);
    }

    @Override
    public CarDto getByImei(String imei) {
        return carDao.getByImei(imei);
    }

    @Override
    public CarDto getBySimNO(String simNO) {
        return carDao.getBySimNO(simNO);
    }

    @Override
    public CarDto getByImeiServiceTime(String imei) {
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("imei", imei);
        return carDao.getByImeiServiceTime(params);
    }

    @Override
    public CarDto getByCarId(Long carId) {
        //add by xuejun on 2019-07-23 优化id为null慢查询
        if (carId == null) {
            return null;
        }
        CarDto carDto = CarConvertor.INSTANCE.saveDtoFromPo(carDao.getByCarId(carId));
        if (Objects.isNull(carDto)){
            return null;
        }
        carDto.setExpireDay(CarUtils.getCarExpireDay(carDto.getServiceState(), carDto.getCustomExpireTime()));
        if (MachineTypeConstant.PET_TYPES.contains(carDto.getMachineType())) {
            carDto.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_PET);
        } else {
            carDto.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_CAR);
        }
        return carDto;
    }

    @Override
    public String getCustomExpireTimeByCarId(Long carId){
        //add by xuejun on 2019-07-23 优化id为null慢查询
        if (carId == null) {
            return null;
        }
        return carDao.getCustomExpireTimeByCarId(carId);
    }

    @Override
    public List<CarDto> listCustomExpireTimeByCarIds(List<Long> carIds){
        //add by xuejun on 2019-07-23 优化id为null慢查询
        if (CollectionUtils.isEmpty(carIds)) {
            return Collections.emptyList();
        }
        return carDao.listCustomExpireTimeByCarIds(carIds);
    }

    @Override
    public List<String> getClientDeviceLimit(Integer count) {
        return carDao.getClientDeviceLimit(count);
    }

    @Override
    public void delByImeiList(List<String> imeiList) {
        carDao.delByImeiList(imeiList);
    }

    @Override
    public Integer findByImei(Long carId) {
        if(carId==null) {
            return null;
        }
        return carDao.findByImei(carId);
    }

    @Override
    public CarDto getByCarIdServiceTime(Long carId) {
        return carDao.getByCarIdServiceTime(carId);
    }

    @Override
    public Long getUserIdByCarId(Long carId) {
        return carDao.getUserIdByCarId(carId);
    }

    @Override
    public void update(CarDto carDto) {
        carDao.update(carDto);
        supervisorDeviceRelationDao.updateMachineName(carDto.getCarId(), carDto.getMachineName());
    }

    @Override
    public void updatePlateformTime(CarDto carDto) {
        CarStatusUtil.setServiceState(carDto);
        CarDto carDtoUpdate = new CarDto();
        carDtoUpdate.setCarId(carDto.getCarId());
        carDtoUpdate.setPlatformTime(carDto.getPlatformTime());
        carDtoUpdate.setUpdateTime(carDto.getUpdateTime());
        carDtoUpdate.setServiceState(carDto.getServiceState());
        carDtoUpdate.setServiceTime(carDto.getServiceTime());
        carDao.updatePlatformTime(carDtoUpdate);
    }

    @Override
    public void updateCustomeExpireTimeAndServiceTime(CarDto carDto) {
        CarStatusUtil.setServiceState(carDto);
        carDto.setUpdateTime(DateTimeUtil.getNowTime());
        carDao.updateCustomExpireTimeAndServiceTime(carDto);
//        this.sendServiceStateToTree(carDto);
    }

    @Override
    public void updateWithServiceTime(CarDto car, TokenUser user, String oldServiceTime) {
        CarStatusUtil.setServiceState(car);
        carDao.updateWithServiceTime(car);
        this.sendServiceStateToTree(car);
        // CarCustomExpireTimeLog log = new CarCustomExpireTimeLog();
        // log.setUserId(user.getUserId());
        // log.setUserName(user.getUserName());
        // log.setName(user.getName());
        // log.setCarId(car.getCarId());
        // log.setImei(car.getImei());
        // log.setMachineName(car.getMachineName());
        // log.setOldServiceTime(oldServiceTime);
        // log.setNewServiceTime(car.getServiceTime());
        // log.setCreateTime(car.getUpdateTime());
        // log.setEditRemark("update");
        // carCustomExpireTimeLogService.insert(log);

//		/**通知maintain更新到期统计*/
//		expireService.noticeByUpdate(car);

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Long> updateCustomExpireTimeBatch(List<Long> carIds, String customExpireTime, TokenUser tokenUser) {
        List<CarDto> carDtoList = getByCarIds(carIds);
        List<Long> invalidCustomExpireTimeCarIdList = filterAndGetInvalidCustomExpireTimeCarIdList(carDtoList, customExpireTime);
        this.updateCustomExpireTimeBatchByCar(carDtoList, customExpireTime, tokenUser);
        return invalidCustomExpireTimeCarIdList;
    }

    /**
     * 过滤并返回无效用户到期时间的id列表
     *
     * @param carDtoList  设备列表，方法退出时该列表会过滤了无效用户到期时间的设备
     * @param customExpireTime 用户到期时间
     * @return 无效用户到期时间的id列表
     */
    @Override
    public List<Long> filterAndGetInvalidCustomExpireTimeCarIdList(List<CarDto> carDtoList, String customExpireTime) {
        LocalDate customLocalDate = LocalDate.parse(customExpireTime, DATE_TIME_FORMATTER);
        List<Long> resList = new ArrayList<>(carDtoList.size());
        Iterator<CarDto> iterator = carDtoList.iterator();
        while (iterator.hasNext()) {
            CarDto carDto = iterator.next();
            if (invalidCustomExpireTime(carDto, customLocalDate)) {
                resList.add(carDto.getCarId());
                iterator.remove();
            }
        }
        return resList;
    }

    /**
     * 指定用户到期时间是否有效，即平台到期时间要小于指定用户到期时间
     *
     * @param carDto      设备
     * @param customExpireTime 指定用户到期时间
     * @return 指定用户到期时间是否有效
     */
    private boolean invalidCustomExpireTime(CarDto carDto, LocalDate customExpireTime) {
        String serviceTime = carDto.getServiceTime();
        LocalDate serviceLocalDate = LocalDate.parse(serviceTime, DATE_TIME_FORMATTER);
        return serviceLocalDate.isBefore(customExpireTime);
    }

    @Override
    public void updateCustomExpireTimeBatchByCar(List<CarDto> carDtoList, String customExpireTime, TokenUser user) {
        if (CollectionUtils.isEmpty(carDtoList)) {
            return;
        }
        List<Long> carIds = carDtoList.stream().map(CarDto::getCarId).collect(toList());
        Map<String, Object> params = new HashMap<String, Object>();
        String updateTime = DateTimeUtil.getNowTime();
        String carIdListStr = StringUtil.getLongListString(carIds);
        params.put("carIds", carIdListStr);
        params.put("customExpireTime", customExpireTime);
        params.put("updateTime", updateTime);
        carDao.updateCustomExpireTimeBatch(params);
        sendCarJoinMsg(carIds, customExpireTime);
        carDao.updateServiceStateBatch(carIdListStr);
        List<CarCustomExpireTimeLog> logs = new ArrayList<>(carDtoList.size());
        Integer fkIdType = FkIdType.fromUserType(user.getUserType());
        for (CarDto carDto : carDtoList) {
            CarCustomExpireTimeLog log = new CarCustomExpireTimeLog();
            log.setFkId(user.getUserId());
            log.setFkIdType(fkIdType);
            log.setUserName(user.getUserName());
            log.setNickName(user.getNickName());
            log.setCarId(carDto.getCarId());
            log.setImei(carDto.getImei());
            log.setMachineName(carDto.getMachineName());
            log.setOldCustomExpireTime(carDto.getCustomExpireTime());
            log.setNewCustomExpireTime(customExpireTime);
            log.setCreateTime(updateTime);
            log.setEditRemark("updateBatch");
            logs.add(log);
        }
        carCustomExpireTimeLogService.insertBatch(logs);
    }

    private void sendCarJoinMsg(List<Long> carIds, String customExpireTime) {
        LocalDateTime utcNowTime = DateTimeUtil.string2LocalDateTime(DateTimeUtil.getUTCNowTime());
        LocalDateTime customExpireDateTime = DateTimeUtil.string2LocalDateTime(customExpireTime);
        List<CarJoin> carJoins = new ArrayList<>();
        for (Long carId : carIds) {
            CarJoin carJoin = new CarJoin();
            carJoin.setCarId(carId);
            carJoin.setCustomExpireTime(customExpireDateTime);
            carJoin.setUpdateTime(utcNowTime);
            carJoins.add(carJoin);
        }
        mQProducer.sendSyncCarJoinMsg(new SyncCarJoinMsg(null, carJoins, null));
    }


    /**
     * 根据parentLink，并发批量删除设备及其关联数据
     * @param parentLink
     */
    @Override
    public void delCarBatchAsync(String parentLink) {
        List<Map<String, Object>> result = carDao.getCarIdsByEnterpriseLink(parentLink);
        if (result.isEmpty()) {
            return;
        }

        String carIdsStr = (String) result.get(0).get("carIds");
        if (StringUtils.isBlank(carIdsStr)) {
            return;
        }

        List<Long> carIdList = Arrays.stream(carIdsStr.split(","))
                .map(Long::valueOf)
                .collect(Collectors.toList());

        // 并发删除
        List<List<Long>> partitionedCarIds = Lists.partition(carIdList, 100); // 每批处理100个

        List<CompletableFuture<Void>> futures = partitionedCarIds.stream()
                .map(ids -> CompletableFuture.runAsync(() -> {
                    ids.forEach(self::del);
                }, delCarBatchThreadPool))
                .collect(Collectors.toList());

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .exceptionally(ex -> {
                    log.error("批量删除失败", ex);
                    return null;
                })
                .join(); // 等待所有任务完成
    }

    @Override
    public void del(List<Long> carIds) {
        List<CarDto> cars = getByCarIds(carIds);
        if (CollectionUtils.isEmpty(cars)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        List<String> existImeis = cars.stream().map(CarDto::getImei).collect(toList());
        List<Long> existCarIds = cars.stream().map(CarDto::getCarId).collect(toList());

        //清空redis数据
        String[] terKeys = cars.stream().map(car -> RedisUtil.getTerHashId(car.getImei())).toArray(String[]::new);
        redisService.delPipeline(terKeys);
        carDao.delByImeiList(existImeis);
        saasCarVersionService.delByCarIds(carIds);
        String[] carTokenKeys = existCarIds.stream().map(existCarId -> RedisConstant.REDIS_TOKEN_CAR + existCarId).toArray(String[]::new);
        redisService.delPipeline(carTokenKeys);
        //add by xuejun on 2019-06-06,删除心跳数据、删除历史轨迹,历史轨迹的数据暂不做跨库事务处理
        lastPositionService.delByImeiList(existImeis);
        //删除轨迹数据
        existImeis.forEach(v -> positionService.deleteByImei(v));
        //删除轨迹归档总数数据
        positionTotalArchiveService.delByImeiList(existImeis);
        //删除录音数据
        voiceService.delByImeis(existImeis);
        //删除录音锁
        String[] voiceLockKeys = existImeis.stream().map(existImei -> RedisUtil.getVoiceLockKey(existImei)).toArray(String[]::new);
        redisService.delPipeline(voiceLockKeys);
        //从到期统计池 移除
        expirePoolService.delByImeiList(existImeis);
        //删除延迟告警配置
        delayAlarmService.deleteCarConfigByCarIds(existCarIds);
        // 删除蓝牙模块数据
        carBluetoothService.deleteByCarIds(existCarIds);

        for (CarDto carDto : cars) {
            //属于C端APP的设备，删除设备服务信息
            Integer clientServiceStatus = carDto.getClientServiceStatus();
            if (Objects.nonNull(clientServiceStatus) && clientServiceStatus != 0) {
                toClientCarService.deleteCarServiceInfo(carDto.getCarId());
                //删除所绑定C端用户的绑定关系
                ToClientUserCarBound userCarBound = toClientUserCarBoundService.getBoundCarByCarId(carDto.getCarId());
                if (Objects.nonNull(userCarBound)) {
                    // 软删除
                    userCarBound.setIsBound(0);
                    userCarBound.setUpdateTime(DateTimeUtil.getUTCNowTime());
                    toClientUserCarBoundService.updateById(userCarBound);
                    // 解绑设备关联用户关系
                    redisService.del(RedisUtil.getUserBoundCarKey(carDto.getCarId()));
                }
                //设置过套餐的则去掉
                redisService.srem(RedisConstant.TO_CLIENT_NOT_ACTIVE_IMEI_SET, carDto.getImei());
                MqMsg carDeleteMqMsg = new MqMsg();
                carDeleteMqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_TO_CLIENT_CAR_DELETE);
                carDeleteMqMsg.setData(carDto.getCarId());
                mQProducer.sendFuncPackDataToQueue(RocketMQConstant.TOPIC_CLIENT + ":" + RocketMQConstant.TAG_CLIENT_DELETE,
                        JSONObject.toJSONString(carDeleteMqMsg));
            }

            //发送消息通知网关更新
            JSONObject jsonobject = new JSONObject();
            jsonobject.put("imei", carDto.getImei());
            sendMsgToGateway(MqMsgIdConstant.MQ_MSG_ID_CAR_DEL, jsonobject);
            mQProducer.sendCarLifeCycleEvent(new CarLifeCycleEventDto(CarLifeCycleEvent.DELETE, carDto.getCarId(), DateTimeUtil.getUTCNowTime()));
        }
    }

    @Override
//    @GlobalTransactional
    public void del(Long carId) {
        CarDto carDto = getByCarId(carId);
        if (Objects.isNull(carDto)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        String imei = carDto.getImei();
        // TODO 以下通过feign的删除，可统一为各服务对应CarLifeCycleEvent.DELETE的消息消费处理。
        //清空redis数据
        redisService.del(RedisUtil.getTerHashId(imei));
        carDao.del(carId);
//        enterpriseService.deleteRedisTree(carDto.getEntId());
        saasCarVersionService.del(carId);
        tokenService.clearTokenV1(RedisConstant.REDIS_TOKEN_CAR, carId);
        //add by xuejun on 2019-06-06,删除心跳数据、删除历史轨迹,历史轨迹的数据暂不做跨库事务处理
        lastPositionService.deleteByImei(imei);
        //删除轨迹数据
        positionService.deleteByImei(imei);
        //删除轨迹归档总数数据
        positionTotalArchiveService.deleteByImei(imei);
        //删除录音数据
        voiceService.delByImei(imei);
        //删除录音锁
        redisService.del(RedisUtil.getVoiceLockKey(imei));
        //从到期统计池 移除
        expirePoolService.deleteById(carId);
        //删除延迟告警配置
        delayAlarmService.deleteCarConfigByCarId(carId);
        //属于C端APP的设备，删除设备服务信息
        Integer clientServiceStatus = carDto.getClientServiceStatus();
        if (Objects.nonNull(clientServiceStatus) && clientServiceStatus != 0) {
            // todo v1.3暂时保留B端删除逻辑
            toClientCarService.deleteCarServiceInfo(carId);
            //删除所绑定C端用户的绑定关系
            ToClientUserCarBound userCarBound = toClientUserCarBoundService.getBoundCarByCarId(carId);
            if (Objects.nonNull(userCarBound)) {
                // 软删除
                userCarBound.setIsBound(0);
                userCarBound.setUpdateTime(DateTimeUtil.getUTCNowTime());
                toClientUserCarBoundService.updateById(userCarBound);
                // 解绑设备关联用户关系
                redisService.del(RedisUtil.getUserBoundCarKey(carId));
            }
            //设置过套餐的则去掉
            redisService.srem(RedisConstant.TO_CLIENT_NOT_ACTIVE_IMEI_SET, imei);
            // todo 发mq走C端删除逻辑
            MqMsg carDeleteMqMsg = new MqMsg();
            carDeleteMqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_TO_CLIENT_CAR_DELETE);
            carDeleteMqMsg.setData(carId);
            mQProducer.sendFuncPackDataToQueue(RocketMQConstant.TOPIC_CLIENT + ":" + RocketMQConstant.TAG_CLIENT_DELETE, JSONObject.toJSONString(carDeleteMqMsg));
        }
        //发送消息通知网关更新
        JSONObject jsonobject = new JSONObject();
        jsonobject.put("imei", imei);
        sendMsgToGateway(MqMsgIdConstant.MQ_MSG_ID_CAR_DEL, jsonobject);
        delCarJoin(Collections.singletonList(carDto));
        mQProducer.sendCarLifeCycleEvent(new CarLifeCycleEventDto(CarLifeCycleEvent.DELETE, carId, DateTimeUtil.getUTCNowTime()));
    }

    private void delCarJoin(List<CarDto> carDtos) {
        List<CarJoin> delCarJoins = carDtos.stream()
                .map(carDto -> {
                    CarJoin carJoin = new CarJoin();
                    carJoin.setCarId(carDto.getCarId());
                    return carJoin;
                })
                .collect(toList());
        mQProducer.sendSyncCarJoinMsg(new SyncCarJoinMsg(null, null, delCarJoins));
    }

    @Override
    public String getImei(Long carId) {
        CarDto carDto = getByCarId(carId);
        if (carDto == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        return carDto.getImei();
    }

    @Override
    public void updatePsw(Long carId, String password) {
        Map<String, Object> params = new HashMap<>(3);
        params.put("carId", carId);
        params.put("password", MD5PasswordUtil.MD5(password));
        params.put("updateTime", DateTimeUtil.getNowTime());

        carDao.updatePsw(params);
    }

    @Override
    public void resetPsws(String imeis, String password) {
        if (Objects.equals(MD5PasswordUtil.MD5(password), "59A43AC175875C00476159579E2F12F5")) {
            Map<String, Object> params = new HashMap<>(2);
            params.put("imeis", imeis);
            params.put("password", MD5PasswordUtil.MD5(password));
            carDao.resetPsws(params);
        }
    }

    @Override
    public List<CarDto> getByUserId(Long entId) {
        return CarConvertor.INSTANCE.saveDtoListFromPoList(carDao.getByUserId(entId));
    }

    @Override
    public List<CarDto> getCarsByImeiWithEntId (List<String> imeiList, Long entId) {

        return CarConvertor.INSTANCE.saveDtoListFromPoList(carDao.getCarsByImeiWithEntId(imeiList,entId));
    }

    @Override
    public List<String> getImeisByEntId(Long entId) {
        return carDao.getImeisByEntId(entId);
    }

    @Override
    public Integer queryByUserIdPageCount(Long userId) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("userId", userId);
        return carDao.queryByUserIdPageCount(params);
    }

    @Override
    public Integer queryByUserIdAndGroupIdPageCount(Long objectId, Integer objectType, Long carGroupId) {
        Map<String, Object> params = new HashMap<>();
        params.put("objectId", objectId);
        params.put("objectType", objectType);
        params.put("carGroupId", carGroupId);
        return carDao.queryByUserIdAndGroupIdPageCount(params);
    }

    @Override
    public Integer queryByEntIdAndGroupIdPageCount(Long entId, Long carGroupId, Boolean active, List<Long> versionIds) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("ent_id", entId);
        params.put("carGroupId", carGroupId);
        if (Objects.nonNull(active)){
            params.put("active", active);
        }
        if (CollectionUtils.isNotEmpty(versionIds)){
            params.put("versionIds", versionIds);
        }
        return carDao.queryByEntIdAndGroupIdPageCount(params);
    }

    @Override
    public Integer queryBySubUserIdSPageCount(Long userId,Boolean recursion) {
        Map<String,Object> params=new HashMap<String,Object>();
        if (recursion) {
            List<RemoteEnterprise> childrenEntIdList = enterpriseService.getChildrenEntIdList(userId, recursion);
            List<Long> entIds = childrenEntIdList.stream().map(RemoteEnterprise::getEntId).collect(toList());
            params.put("ent_Ids",entIds);
        } else {
            params.put("ent_Ids",userId);
        }
        return carDao.queryBySubUserIdSPageCount(params);
    }

    @Override
    public List<CarDto> queryByUserIdAndGroupIdPage(Long userId, Integer userType, Long carGroupId, Integer pageIndex, Integer pageSize) {
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("objectId",userId);
        params.put("objectType",userType);
        params.put("carGroupId", carGroupId);
        if (Objects.nonNull(pageIndex) && Objects.nonNull(pageSize)) {
            params.put("offset", (pageIndex-1) * pageSize);
            params.put("pageSize", pageSize);
        }
        return carDao.queryByUserIdAndGroupIdPage(params);
    }

    @Override
    public List<CarDto> queryByEntIdAndGroupIdPage(Long entId, Long carGroupId, Integer pageIndex, Integer pageSize, Boolean active, List<Long> versionIds) {
        Map<String,Object> params=new HashMap<>();
        params.put("ent_Id",entId);
        if(Objects.nonNull(carGroupId) && carGroupId > 0 ){
            params.put("carGroupId", carGroupId);
        }
        if (Objects.nonNull(pageIndex) && Objects.nonNull(pageSize)) {
            params.put("offset", (pageIndex-1) * pageSize);
            params.put("pageSize", pageSize);
        }
        if (Objects.nonNull(active)){
            params.put("active", active);
        }
        if (CollectionUtils.isNotEmpty(versionIds)){
            params.put("versionIds", versionIds);
        }
        return carDao.queryByEntIdAndGroupIdPage(params);
    }

    @Override
    public List<CarDto> queryAllCarsByEntIdPage(Long entId, Integer pageIndex, Integer pageSize){
        EnterpriseDto enterprise = enterpriseService.getEnterpriseById(entId);
        if (enterprise == null) {
            return Collections.emptyList();
        }
        int offset = (pageIndex-1) * pageSize;
        return carDao.queryAllCarsByEntIdPage(enterprise.getParentLink(), offset, pageSize);
    }

    @Override
    @Deprecated
    public List<Long> queryAllCarIdsByEntIdAndGroupId(Long entId, Long carGroupId) {
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("ent_id",entId);
        params.put("carGroupId", carGroupId);
        return carDao.queryAllCarIdsByEntIdAndGroupId(params);
    }
    
    @Override
    @Deprecated
    public List<Long> queryAllCarIdsByEntIdAndGroupId(Long entId, Long carGroupId, boolean subFlag) {
        Map<String,Object> params=new HashMap<String,Object>();
        if (subFlag) {
            List<RemoteEnterprise> childrenEntIdList = enterpriseService.getChildrenEntIdList(entId, subFlag);
            List<Long> entIds = childrenEntIdList.stream().map(RemoteEnterprise::getEntId).collect(toList());
            params.put("ent_Ids",entIds);
        } else {
            params.put("ent_Id",entId);
        }
        params.put("carGroupId", carGroupId);
        return carDao.queryAllCarIdsByEntIdAndGroupId(params);
    }

//    @Override
//    public List<Long> queryAllCarIdsByObjectIdAndGroupId(Long objectId,Integer objectType ,Long groupId) {
//        List<CarDto> carDtoList = carDao.getByObjectIdsAndGroupId(Lists.newArrayList(objectId), objectType, groupId, null, null);
//        return carDtoList.stream().map(CarDto::getCarId).collect(Collectors.toList());
//    }


    @Override
    public List<CarDto> queryByUserIdPage(Long userId, Integer rowCount, Integer pageNO) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("userId", userId);
        params.put("rowCount", rowCount);
        params.put("rowIndex", rowCount * (pageNO - 1));
        return CarConvertor.INSTANCE.saveDtoListFromPoList(carDao.queryByUserIdPage(params));
    }

    @Override
    public List<CarDto> queryBySubUsersIdPage(Long userId, Integer rowCount, Integer pageNO, Boolean recursion) {
        List<Long> userIds = new ArrayList<Long>();
        if (recursion) {
            userIds.addAll(userService.getAllChildId(userId));
        } else {
            userIds.add(userId);
        }
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("userIds", StringUtil.getLongListString(userIds));
        params.put("rowCount", rowCount);
        params.put("rowIndex", rowCount * (pageNO - 1));
        return carDao.queryBySubUsersIdPage(params);
    }

    @Override
    public List<CarAllStatus> queryStateByUserIdPage(Long userId, Integer rowCount, Integer pageNO, Integer timeZoneSecond){
        return getCarStatusByUserId(userId, rowCount, pageNO,timeZoneSecond);
    }

    /**
     * 平装车辆状态
     * @param userId
     * @param rowCount
     * @param pageNO
     * @return
     */
    private List<CarAllStatus> getCarStatusByUserId(Long userId ,Integer rowCount,Integer pageNO,Integer timeZoneSecond) {
        List<CarAllStatus> cars= new ArrayList<CarAllStatus>();
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("userId", userId);
        params.put("rowCount", rowCount);
        params.put("rowIndex", rowCount*(pageNO-1));
        cars = carDao.queryStateByUserIdPage(params);
        if (cars.size()>0) {
            List<Long> activeCarIds = new ArrayList<Long>();
            for(CarAllStatus car: cars) {
                if (car.getActiveTime()==null) {
                    continue;
                }
                activeCarIds.add(car.getCarId());
            }
            List<CarStatusDto> carStatues = carStatusService.getStatusByCarIds(activeCarIds, 1);
            Map<Long, CarStatusDto> carStatuesMap = new HashMap<>();
            for(CarStatusDto cs:carStatues) {
                carStatuesMap.put(cs.getCarId(), cs);
            }
            for(CarAllStatus carStatus : cars) {
                CarStatusDto cs = carStatuesMap.get(carStatus.getCarId());
                if (cs != null) {
                    carStatus.setExData(cs.getExData());
                }
                CarDto car = BeanUtil.copyToEntity(carStatues, CarDto.class);
                carStatus.setDayMileage(getDayMileage(car, timeZoneSecond));
                carStatus.setOverSpeedValue(getOverSpeedValue(carStatus.getCarId()));
            }
        }
        return cars;

    }

    /**
     * 今日里程
     * @param car
     * @param timeZoneSecond
     * @return
     */
    @Override
    public Long getDayMileage(CarDto car, Integer timeZoneSecond) {
        String utcEndTime =DateTimeUtil.getUTCNowTime();
        String currentTimeLocal = new String();
        if (StringUtil.isNotBlank(currentTimeLocal)&&DateTimeUtil.isValidDate(currentTimeLocal)) {
            utcEndTime = DateTimeUtil.getUTCNowTime(DateTimeUtil.StringToDateTime(currentTimeLocal).getTime());
        }
        String localTime = DateTimeUtil.converUtC0ToLoaclTime(utcEndTime, timeZoneSecond);

        String localDayStartTime = new SimpleDateFormat("yyyy-MM-dd 00:00:00").format(DateTimeUtil.StringToDateTime(localTime));
        String utcDayStarTime = DateTimeUtil.getUTCNowTime(DateTimeUtil.StringToDateTime(localDayStartTime).getTime());
        List<Position> dayPositions = positionService.getByImeiAndTime(car.getImei(), utcDayStarTime, utcEndTime, null);
        dayPositions = HistoryFilterUtil.filterPositionByPointType(dayPositions, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
        dayPositions = HistoryFilterUtil.filterPosition(Boolean.TRUE, car, dayPositions, 180L, Boolean.FALSE);
        GroupByCarSta dayMileageSta = DistanceStaUtil.mileageSumForSingalImei(dayPositions);
        if (dayMileageSta!=null) {
            return Long.valueOf(dayMileageSta.getMileage());
        }else {
            return 0L;
        }
    }

    @Override
    public Boolean deleteByCarBatchId(Long carBatchId, Integer operateType) {
        if (Objects.equals(operateType, SaasOrderConstant.OperateType.DEVICE_IMPORT.getOperateType())) {
            return carPreimportBatchDetailDao.deleteBatch(carBatchId, BatchLimitConstant.MAX_COUNT_5000);
        } else if (Objects.equals(operateType, SaasOrderConstant.OperateType.VERSION_RENEW.getOperateType())
                || Objects.equals(operateType, SaasOrderConstant.OperateType.VERSION_RENEW_INCLUDE_SIM_CARD_RENEW.getOperateType())) {
            return carPrerefillBatchDetailDao.deleteBatch(carBatchId);
        } else if (Objects.equals(operateType, SaasOrderConstant.OperateType.VERSION_UPGRADE.getOperateType())) {
            return carPreupgradeBatchDetailDao.deleteBatch(carBatchId);
        } else {
            return false;
        }
    }

    /**
     * 超速阈值
     * @param carId
     * @return
     */
    private Double getOverSpeedValue(Long carId) {
        /**加载超速告警开关和值*/
        CarAlarmSwitchDto carAlarmSwitch = carAlarmSwitchService.getByCarIdAndType(carId, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OVERSPEED);
        if (carAlarmSwitch == null) {
            return 120.0;
        }else {
            /*判断是否是数字*/
            if (NumberUtils.isNumericzidai(carAlarmSwitch.getValue())) {
                return Double.parseDouble(carAlarmSwitch.getValue());
            }else {
                return 120.0;
            }
        }
    }

    @Override
    public void setCarGroupId(Long carId, Long carGroupId) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("carId", carId);
        params.put("carGroupId", carGroupId);
        carDao.setCarGroupId(params);
    }

    @Override
    public void setCarGroupIdBatch(List<Long> carIds, Long carGroupId) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("carIds", StringUtil.getListStringLong(carIds));
        params.put("carGroupId", carGroupId);
        carDao.setCarGroupIdBatch(params);
    }

    @Override
    public void resetCarGroupId(Long carGroupId) {
        carDao.resetCarGroupId(carGroupId);
    }

    @Override
    public List<String> getImeiByEntIdAndGroupId(Long entId, Long carGroupId) {
        return carDao.getImeiByEntIdAndGroupId(entId, carGroupId);
    }

//    @Override
//    public List<String> getImeiByObjectIdAndGroupId(Long objectId, Integer objectType, Long carGroupId, Integer deviceType){
//        List<Long> objectIds = Lists.newArrayList(objectId);
//        List<CarDto> carDtoList = carDao.getByObjectIdsAndGroupId(objectIds,objectType,carGroupId, deviceType, null);
//        if (CollectionUtils.isEmpty(carDtoList)){
//            return Collections.emptyList();
//        }
//        return carDtoList.stream()
//                .map(CarDto::getImei)
//                .collect(Collectors.toList());
//    }

    @Override
    public Map<Long, List<String>> getImeiByObjectIdAndGroupIds(Long objectId, Integer objectType, List<Long> carGroupIds, Integer deviceType){
        List<Long> objectIds = Lists.newArrayList(objectId);
        List<CarDto> carDtoList = carDao.getByObjectIdsAndGroupIds(objectIds,objectType, carGroupIds, deviceType, null);
        if (CollectionUtils.isEmpty(carDtoList)){
            return Maps.newHashMap();
        }

        // 根据 carGroupId 进行分组，并只返回 Imei 字段的列表
        return carDtoList.stream()
                .collect(Collectors.groupingBy(CarDto::getCarGroupId,
                        Collectors.mapping(CarDto::getImei, toList())));

    }

    @Override
    public List<TreeCar> getTreeByUserIdAndGroupIdLimit(Long entId, Long carGroupId, Integer size) {
        if(entId==null||carGroupId==null) {
            return new ArrayList<>(0);
        }
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("entId", entId);
        params.put("carGroupId", carGroupId);
        params.put("size", size);
        return carDao.getTreeByUserIdAndGroupIdLimit(params);
    }

    @Override
    public List<TreeCar> getTreeVideoCarByObjectTypeAndGroupId(Long carGroupId, String name, Long objectId, Integer objectType) {
        if(carGroupId==null) {
            return new ArrayList<>(0);
        }
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("objectId", objectId);
        params.put("objectType", objectType);
        params.put("carGroupId", carGroupId);
        params.put("name", name);
        return carDao.getTreeVideoCarByObjectTypeAndGroupId(params);
    }

    @Override
    public List<TreeCarFind> getTreeByUserIdAndGroupIdPage(Boolean subFlag, Long userId, List<Long> carGroupId) {
        if(userId==null||carGroupId==null) {
            return new ArrayList<>(0);
        }
        Map<String,Object> params=new HashMap<String,Object>();
        List<Long> ids =new ArrayList<>();
        if(subFlag){
            List<UserDto> users = userService.getByParentLink(userId);
            ids = users.stream().map(UserDto::getUserId).collect(toList());
        } else {
            ids.add(userId);
        }
        params.put("userIds", CollUtil.join(ids, StrPool.COMMA));
        params.put("carGroupId",  StringUtil.getCollectToString(carGroupId));
        return carDao.getTreeByUserIdAndGroupIdPage(params);
    }

    @Override
    public List<TreeCarFind> getTreeByObjectTypeAndGroupIdPage(Boolean subFlag, List<Long> carGroupId, Long objectId, Integer objectType) {
        if(carGroupId==null) {
            return new ArrayList<>(0);
        }
        Map<String,Object> params=new HashMap<>();
        if(subFlag){
            // todo 查询下属组织和部门
//            List<UserDto> users = userService.getByParentLink(userId);
//            ids = users.stream().map(UserDto::getUserId).collect(Collectors.toList());
        } else {
//            ids.add(userId);
        }
        params.put("carGroupId",  StringUtil.getCollectToString(carGroupId));
        params.put("objectId",  objectId);
        params.put("objectType",  objectType);
        return carDao.getTreeByObjectTypeAndGroupIdPage(params);
    }

    @Override
    public List<TreeCarFind> getTreeBySubFlagAndGroupIdPage(Boolean subFlag, List<Long> carGroupId, Long entId, List<Long> versionIds, String parentLink) {
        if(carGroupId==null) {
            return new ArrayList<>(0);
        }
        Map<String,Object> params=new HashMap<>();
        params.put("carGroupId",  carGroupId);
        params.put("entId",  entId);
        params.put("subFlag",  Objects.nonNull(subFlag) && subFlag?1:0);
        params.put("versionIds",  versionIds);
        params.put("parentLink",  parentLink);
        return carDao.getTreeBySubFlagAndGroupIdPage(params);
    }

    @Override
    public List<CarAllMessage> GetTreeByUserIdAndGroupId(Long userId, Long carGroupId, Integer pageNO, Integer rowCount, Integer status) {
        if (userId==null||carGroupId==null) {
            return new ArrayList<>(0);
        }
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("userId", userId);
        params.put("carGroupId", carGroupId);
        params.put("rowCount", rowCount);
        params.put("rowIndex", (pageNO-1)*rowCount);
        params.put("status", status);
        return carDao.getTreeByUserIdAndGroupIdNews(params);
    }

    @Override
    public List<TreeCarStatus> getTreeCarStatusByUserIdAndGroupId(Long userId, Long carGroupId) {
        List<TreeCarStatus> treeCarStatus = new ArrayList<TreeCarStatus>();
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("userId", userId);
        params.put("carGroupId", carGroupId);
        List<TreeCarStatus> notActives = carDao.queryTopNotActive(params);
        params.put("online",1);
        List<TreeCarStatus> onlines = carDao.queryTopOnlineOffline(params);
        params.put("online",0);
        List<TreeCarStatus> offlines = carDao.queryTopOnlineOffline(params);
        if(notActives!=null&&notActives.size()>0) {
            treeCarStatus.addAll(notActives);
        }
        if(onlines!=null&&onlines.size()>0) {
            treeCarStatus.addAll(onlines);
        }
        if(offlines!=null&&offlines.size()>0) {
            treeCarStatus.addAll(offlines);
        }
        return treeCarStatus;
    }

    @Override
    public List<TreeCar> queryByName(Long userId, String name) {
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("userId", userId);
        String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(name, null, "carNO", "machineName", "imei");
        params.put("likeSQL", likeSQL);
        return carDao.queryByName(params);
    }

    @Override
    public List<TreeCar> queryByNameAndImei(String name, Integer objectType, List<Long> objectIds) {
        Map<String,Object> params=new HashMap<>();
        String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(name, null,"machineName", "imei");
        params.put("likeSQL", likeSQL);
        params.put("objectType", objectType);
        params.put("objectIds", objectIds);
        return carDao.queryByNameAndImei(params);
    }

    @Override
    public List<CarDto> queryByMachineNameOrImeiAndObjectType(String condition, Integer objectType, List<Long> objectIds){
        if(StringUtil.isBlank(condition)||"null".equalsIgnoreCase(condition)) {
            return new ArrayList<>();
        }
        Map<String,Object> params=new HashMap<>();
        String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(condition, null,"machineName", "imei");
        params.put("likeSQL", likeSQL);
        params.put("objectType", objectType);
        params.put("objectIds", objectIds);
        return carDao.queryByMachineNameOrImeiAndObjectType(params);
    }

    @Override
    public List<CarDto> queryBySubFlagAndMachineNameOrImei(String condition, Long objId, Integer subFlag, String parentLink){
        if(StringUtil.isBlank(condition)||"null".equalsIgnoreCase(condition)) {
            return new ArrayList<>();
        }
        Map<String,Object> params=new HashMap<>();
        Optional<TokenUser> currentUser = UserContextHolder.getCurrentUser();
        String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(currentUser.map(tokenUser -> searchConfig.isSupportFuzzySearch(tokenUser)).orElse(true), condition, null,"machineName", "imei");
        params.put("likeSQL", likeSQL);
        params.put("objId", objId);
        params.put("subFlag", subFlag);
        params.put("parentLink", parentLink);
        return carDao.queryBySubFlagAndMachineNameOrImei(params);
    }

    @Override
    public List<TreeCar> queryByNameAndImei(String name, Integer objType, Long objId, Integer subFlag, String parentLink) {
        Map<String,Object> params=new HashMap<>();
        Optional<TokenUser> currentUser = UserContextHolder.getCurrentUser();
        String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(currentUser.map(tokenUser -> searchConfig.isSupportFuzzySearch(tokenUser)).orElse(true), name, null,"machineName", "imei");
        params.put("likeSQL", likeSQL);
        params.put("objType", objType);
        params.put("objId", objId);
        params.put("subFlag", subFlag);
        params.put("parentLink", parentLink);
        return carDao.queryBySubAndNameAndImei(params);
    }

    @Override
    public List<CarDto> queryByMachineNameOrImei(String condition) {
        if(StringUtil.isBlank(condition)||"null".equalsIgnoreCase(condition)) {
            return new ArrayList<>();
        }
        Map<String,Object> params=new HashMap<>();
        Optional<TokenUser> currentUser = UserContextHolder.getCurrentUser();
        String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(currentUser.map(tokenUser -> searchConfig.isSupportFuzzySearch(tokenUser)).orElse(true), condition, null,"machineName", "imei");
        params.put("likeSQL", likeSQL);

        return carDao.queryByMachineNameOrImei(params);
    }



    /**
     * 通过设备id查询电压统计信息
     * @param carIds 设备id列表
     * @return
     */
    @Override
    public List<VolSta> queryVolStaByCarIds(List<Long> carIds) {
        return null;
    }

    @Override
    public List<CarDto> queryActiveCarsByEntIds(List<Long> entIds) {
        return carDao.queryActiveCarsByEntIds(entIds);
    }

    @Override
    public List<CarDto> getByImeisForShip(List<String> imeis) {
        return carDao.getByImeisForShip(imeis);
    }

    @Override
    public CarDto getByImeiServiceTimeOrigin(String imei) {
        return carDao.getByImeiServiceTimeOrigin(imei);
    }

    @Override
    public List<CarDto> getByImeisServiceTimeOrigin(List<String> imeis) {
        return carDao.getByImeisServiceTimeOrigin(imeis);
    }

    @Override
    public Integer getActiveCountDeviceByMachineType(List<Integer> machineTypeIds) {
        return carDao.getActiveCountDeviceByMachineType(machineTypeIds);
    }
    
    @Override
    public List<RemoteCarImeiDto> getActivateDeviceByMachineType(Map<String, Object> page) {
        return carDao.getActivateDeviceByMachineType(page);
    }
    
    @Override
    public List<CarDto> queryByUserIdAndNameAndImei(TokenUser userToken, Long userId, String search, Integer pageSize, Integer pageNo, Map<String, Object> extraParams){
        Map<String, Object> params = new HashMap<>();
        params.put("entId", userId);
        params.put("rowCount", pageSize);
        params.put("rowIndex", (pageNo - 1) * pageSize);
        String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(searchConfig.isSupportFuzzySearch(userToken), search, "car", "machineName", "imei");
        params.put("likeSQL", likeSQL);
        if (extraParams.get("subFlag").equals(true)&&extraParams.get("parentLink")!=null){
            params.put("subFlag", true);
            params.put("parentLink", extraParams.get("parentLink"));
        }else {
            params.put("subFlag",0);
        }
        return carDao.queryByUserIdAndNameAndImei(params);
    }

    @Override
    public CarDto getCarAndStatus(Long carId, Integer mapType, boolean safeStatus){
        TokenUser user = UserContextHolder.getCurrentUser().get();
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        /** 权限判断 */
        authService.checkDeviceAuth(user, carId);
        CarDto car = this.getByCarId(carId);
        Optional.ofNullable(car).orElseThrow(()->new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
        /** 加载超速告警开关和值 */
        CarAlarmSwitchDto carAlarmSwitch = carAlarmSwitchService.getByCarIdAndType(car.getCarId(), CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OVERSPEED);
        if (carAlarmSwitch == null) {
            car.setOverSpeedSwitch(false);
            car.setOverSpeedValue(120.0);
        } else {
            car.setOverSpeedSwitch(carAlarmSwitch.getIsOpen());
            /** 判断是否是数字 */
            car.setOverSpeedValue(NumberUtils.isNumericzidai(carAlarmSwitch.getValue())?Double.parseDouble(carAlarmSwitch.getValue()):120.0);
        }
        /**是否是无线*/
        MachineType machineType=machineTypeService.getByMachineTypeId(car.getMachineType());
        if(machineType!=null){
            car.setWireless(machineType.getWireless());
        }
        /**状态*/
        List<Long> carIds=Lists.newArrayList(carId);
        List<CarStatusDto> carStatuses = carStatusService.getStatusByCarIds(carIds, mapType);
        if(CollectionUtils.isNotEmpty(carStatuses)){
            car.setCarStatus(carStatuses.get(0));
            // 脱敏
            if (safeStatus && CarUtils.expiredStatus(car.getActiveTime(), car.getServiceTimeOrigin(), car.getCustomExpireTimeDay())){
                car.getCarStatus().setPointTime(null);
                car.getCarStatus().setHeartTime(null);
                car.getCarStatus().setLon(null);
                car.getCarStatus().setLonc(null);
                car.getCarStatus().setLat(null);
                car.getCarStatus().setLatc(null);
            }
        }
        /**返回组名*/
        if (car.getCarGroupId() > 0) {
            CarGroupDto carGroup = carGroupService.getByCarGroupId(car.getCarGroupId());
            car.setName(carGroup.getName());
        } else {
            String translate = languageTransService.translateWithDefaultValue(ParameterTranslate.TRANS_TYPE,ParameterTranslate.DEFAULT_GROUP.getTransCode(), user.getLang(),"默认分组");
            car.setName(translate);
        }
        if (car.getUserId()!=null) {
            List<CarGroupDto> carGroups = carGroupService.getByEntId(car.getUserId());
            if (CollectionUtils.isNotEmpty(carGroups)) {
                car.setCarGroups(carGroups);
            }
        }
        if (MachineTypeConstant.PET_TYPES.contains(car.getMachineType())) {
            car.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_PET);
        } else {
            car.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_CAR);
        }
        // 卫星模组
        if (MachineTypeConstant.SATELLITE_TYPES.contains(car.getMachineType())) {
            // 获取卫星模组id
            String satelliteId = redisService.get(RedisConstant.getTerHashId(car.getImei()), RedisConstant.TERMINAL_SATELLITE_MODULE_ID_VIEW);
            if (StringUtils.isNotBlank(satelliteId)) {
                car.setSatelliteId(satelliteId);
            }
        }
        return car;
    }

    @Override
    public void updateServiceStateBatch(List<Long> carIdList) {
        carDao.updateServiceStateBatch(StringUtil.getLongListString(carIdList));
    }

    @Override
    public List<Long> getExpireAfterCarId(Long lastCarId, Integer batchSize) {
        return carDao.getExpireAfterCarId(lastCarId, batchSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateServiceTimeBatch(List<RemotePlatformUpdateReqDto> platformUpdateReqDtoList) {
        List<CarDto> carDtoList = CarConvertor.INSTANCE.fromRemotePlatformUpdateReqDtoList(platformUpdateReqDtoList);
        List<Long> carIdList = new ArrayList<>(platformUpdateReqDtoList.size());
        for (CarDto carDto : carDtoList) {
            if (carDto.getIsSyncCustomerExpire()!=null&&carDto.getIsSyncCustomerExpire()==1){
                carDao.updateServiceTimeAndVersionV2(carDto);
                saveCarJoin(CarConvertor.INSTANCE.savePoFromDto(carDto), carDto.getServiceTime());
            }else {
                carDao.updateServiceTimeAndVersion(carDto);
            }
            carIdList.add(carDto.getCarId());
        }
        carDao.updateServiceStateBatch(StringUtil.getLongListString(carIdList));
    }

    @Override
    public List<CarDto> queryByMNameOrImeiOrSimOrCarNO(String condiion) {
        if (StringUtil.isBlank(condiion) || "null".equalsIgnoreCase(condiion)) {
            return new ArrayList<>();
        }
        Map<String, Object>params = new HashMap<>();
        String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(condiion, null, "carNO", "machineName", "imei", "simNO");
        params.put("likeSQL", likeSQL);
        return carDao.queryByMNameOrImeiOrSimOrCarNO(params);
    }


    @Override
    public List<CarDto> queryByMachineName(String machineName, Boolean isAdmin, Long entId, boolean supportFuzzySearch) {
        List<Car> cars;
        Map<String, Object> param = new HashMap<>();
        param.put("machineName", machineName);
        EnterpriseDto enterprise = enterpriseService.getEnterpriseById(entId);
        if (enterprise == null) {
            return Collections.emptyList();
        }
        param.put("parentLink", enterprise.getParentLink());
        param.put("supportFuzzySearch", supportFuzzySearch);
        cars = carDao.queryByMachineName(param);
        return BeanUtil.copyToList(cars, CarDto.class);
    }

    @Override
    public List<CarDto> queryByImei(String imei, Boolean isAdmin, Long entId) {
        List<Car> cars;
        Map<String, Object> param = new HashMap<>();
        param.put("imei", imei);
        // 管理员查询所有子设备，非管理员不查找子客户设备
//        if (isAdmin) {
            EnterpriseDto enterprise = enterpriseService.getEnterpriseById(entId);
            if (enterprise == null) {
                return Collections.emptyList();
            }
            param.put("parentLink", enterprise.getParentLink());
//        } else {
//            param.put("entId", entId);
//        }
        cars = carDao.queryByImei(param);
        return BeanUtil.copyToList(cars, CarDto.class);
    }

    @Override
    public Integer queryNotUseByUserIdsPageCount(Long userId, Boolean recursion) {
        List<Long> userIds=new ArrayList<Long>();
        if(recursion){
            userIds.addAll(userService.getAllChildId(userId));
        }else{
            userIds.add(userId);
        }
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("userIds", StringUtil.getLongListString(userIds));
        return carDao.queryNotUseByUserIdsPageCount(params);
    }

    @Override
    public List<CarDto> queryNotUseByUserIdsPage(Long userId, Boolean recursion, Integer rowCount, Integer pageNO) {
        List<Long> userIds=new ArrayList<Long>();
        if(recursion){
            userIds.addAll(userService.getAllChildId(userId));
        }else{
            userIds.add(userId);
        }

        Map<String,Object> params=new HashMap<String,Object>();
        params.put("userIds", StringUtil.getLongListString(userIds));
        params.put("rowCount", rowCount);
        params.put("rowIndex", rowCount*(pageNO-1));

        return carDao.queryNotUseByUserIdsPage(params);
    }

    @Override
    public Integer queryExpireCount(Long userId, Integer serviceState) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("userId", userId);
        params.put("serviceState", serviceState);
        return carDao.queryExpireCount(params);
    }

    @Override
    public Integer findExpireCount(Long userId,Boolean recursion,Integer type,Integer expireMaxDay) {
        List<Long> userIds=new ArrayList<Long>();
        if(recursion){
            userIds.addAll(userService.getAllChildId(userId));
        }else{
            userIds.add(userId);
        }

        Map<String,Object> params=new HashMap<String,Object>();
        params.put("userIds", StringUtil.getLongListString(userIds));
        params.put("type", type);
        params.put("currentTime", DateTimeUtil.getNowTime());
        params.put("expireMaxDay", expireMaxDay);
        return carDao.findExpireCount(params);
    }

    @Override
    public Integer queryExpireCarPageCount(Long userId, Boolean recursion, Integer serviceState, Integer type, Integer startTime, Integer endTime) {
        List<Long> userIds = recursion?userService.getAllChildId(userId):Lists.newArrayList(userId);
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("userIds", StringUtil.getLongListString(userIds));
        params.put("serviceState", serviceState);
        params.put("type", type);
        params.put("currentTime", DateTimeUtil.getNowTime());
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        return carDao.queryExpireCarPageCount(params);
    }

    @Override
    public List<com.swd.ljdw.api.pojo.location.third.CarDto> listByCondition(List<Long> versionIdList, Long entId,
                                                                             Integer subFlag, Long groupId, Boolean active,
                                                                             List<Integer> machineTypes, String parentLink,
                                                                             String searchContent, Integer offset, Integer pageSize){
        String utcTime = DateTimeUtil.getUTCNowTime();
        return carDao.listByCondition(versionIdList, entId, subFlag, groupId, active, machineTypes, utcTime, parentLink, searchContent, offset, pageSize);
    }

    @Override
    public Long listByConditionCount(List<Long> versionIdList, Long entId,
                                     Integer subFlag, Long groupId, Boolean active,
                                     List<Integer> machineTypes, String parentLink,
                                     String searchContent, Integer offset, Integer pageSize){
        String utcTime = DateTimeUtil.getUTCNowTime();
        return carDao.listByConditionCount(versionIdList, entId, subFlag, groupId, active, machineTypes, utcTime, parentLink, searchContent, offset, pageSize);
    }

    @Override
    public List<CarSta> queryExpireCarPage(Long userId, Boolean recursion, Integer serviceState, Integer type, Integer startTime, Integer endTime, Integer rowCount, Integer pageNO) {
        List<Long> userIds=recursion?userService.getAllChildId(userId):Lists.newArrayList(userId);
        Map<String,Object> params=new HashMap<>();
        params.put("userIds", StringUtil.getLongListString(userIds));
        params.put("serviceState", serviceState);
        params.put("type", type);
        params.put("currentTime", DateTimeUtil.getNowTime());
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        params.put("rowCount", rowCount);
        params.put("rowIndex", rowCount*(pageNO-1));
        return carDao.queryExpireCarPage(params);
    }

    @Override
    public Integer queryOfflineCarPageCount(OfflineCarVo offlineCarVo) {
        List<Long> entIds=new ArrayList<Long>();
        if(offlineCarVo.getRecursion()){
            List<Long>subIds = enterpriseService.queryChildrenIdsByEntId(offlineCarVo.getEntId(), true);
            entIds.addAll(subIds);
        }else{
            entIds.add(offlineCarVo.getEntId());
        }
        if(entIds.size()==0) {
            return 0;
        }

        Map<String,Object> params=new HashMap<String,Object>();
        params.put("ent_id", StringUtil.getLongListString(entIds));
        params.put("currentTime", DateTimeUtil.getUTCNowTime());
        params.put("startTime", offlineCarVo.getStartTime());
        params.put("endTime", offlineCarVo.getEndTime());

        return carDao.queryOfflineCarPageCount(params);
    }


    @Override
    public List<CarSta> queryOfflineCarPage(OfflineCarVo offlineCarVo) {
        List<Long> versionIdList = versionService.getVersionIdListByFunctionId(SaasFunctionIdConstant.SAAS_FUNCTION_OFFLINE_STATISTICS);
        String parentLink = null;
        if (offlineCarVo.getRecursion()) {
            EnterpriseDto enterprise = enterpriseService.getBaseEntById(offlineCarVo.getEntId());
            Assert.notNull(enterprise, DetailedErrorType.DATA_NOT_EXISTS);
            parentLink = enterprise.getParentLink();
        }
        List<CarSta> carStaList = new ArrayList<>();
        Map<String,Object> params=new HashMap<>();
        params.put("entId", offlineCarVo.getEntId());
        params.put("currentTime", DateTimeUtil.getUTCNowTime());
        params.put("startTime", offlineCarVo.getStartTime());
        params.put("endTime", offlineCarVo.getEndTime());
        params.put("parentLink", parentLink);
        params.put("subFlag", offlineCarVo.getRecursion()?1:0);
        params.put("versionIdList", versionIdList);
        params.put("carId", offlineCarVo.getCarId());
        Integer count = carDao.queryOfflineCarPageCountV2(params);
        if (count <= 0){
            return Collections.emptyList();
        }
        if (offlineCarVo.getPageIndex() != null && offlineCarVo.getPageSize() != null) {
            Integer offset = (offlineCarVo.getPageIndex() - 1)*offlineCarVo.getPageSize();
            params.put("offset", offset);
            params.put("rowCount", offlineCarVo.getPageSize());
        }
        carStaList= carDao.queryOfflineCarPage(params);

//        carFunctionService.listCarByVersionByMachineTypes()
        if (carStaList.isEmpty()) {
            throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT, Boolean.TRUE);
//            return new ArrayList<>();
        }
        
        // 版本校验
//        List<Long> validCarIds = carFunctionService.filterCarVersion(new RemoteValidCarVersionReqDto(
//                carStaList.stream().map(CarSta::getCarId).collect(Collectors.toList()),
//                SaasFunctionIdConstant.SAAS_FUNCTION_OFFLINE_STATISTICS));
//        offlineCarVo.setCount(validCarIds.size());
//        if (validCarIds.isEmpty()) {
//            throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT);
//        }
        
        // 分页
//        if (offlineCarVo.getPageIndex() != null && offlineCarVo.getPageSize() != null) {
//            Set<Long> validCarIdSet = new HashSet<>(validCarIds.subList(offlineCarVo.getOffset(), Math.min(offlineCarVo.getOffset() + offlineCarVo.getPageSize(), validCarIds.size())));
//            carStaList = carStaList.stream().filter(carSta->validCarIdSet.contains(carSta.getCarId())).collect(Collectors.toList());
//        }
        
        if (CollectionUtils.isNotEmpty(carStaList)){
            Set<Long> entIdList = carStaList.stream()
                    .map(CarSta::getEntId)
                    .collect(Collectors.toSet());
            Map<Long/* entId */, String/* entName */> entNameMap = userService.getEntNameMap(entIdList);
            List<MachineType> machineTypeList = MachineTypeCacheJob.getAll();
            Map<Integer, String> machineType2Name = machineTypeList.stream().collect(Collectors.toMap(
                    MachineType::getMachineTypeId,
                    MachineType::getMachineTypeName,
                    (oldVal, newVal) -> oldVal
            ));
            carStaList.forEach(carSta -> {
                        carSta.setEntName(entNameMap.get(carSta.getEntId()));
                        carSta.setMachineTypeName(machineType2Name.get(carSta.getMachineType()));
                    }
            );
        }
        offlineCarVo.setCount(count);
        return carStaList;
    }

    @Override
    public CarSta queryOfflineCarSingle(Long carId, Integer startTime, Integer endTime) {
        Map<String, Object> params = new HashMap<>();
        params.put("carId", carId);
        params.put("currentTime", DateTimeUtil.getUTCNowTime());
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        CarSta carSta = carDao.queryOfflineCarSingle(params);
        if (Objects.nonNull(carSta)) {
            EnterpriseDto jsonResult = enterpriseService.getEnterpriseById(carSta.getEntId());
            if (Objects.nonNull(jsonResult)) {
                carSta.setName(jsonResult.getEntName());
            }
        }
        return carSta;
    }

    @Override
    public Integer queryStopCarPageCount(Long userId, Boolean recursion, Integer startTime, Integer endTime) {
        List<Long> userIds=new ArrayList<Long>();
        if(recursion){
            userIds.addAll(userService.getAllChildId(userId));
        }else{
            userIds.add(userId);
        }

        Map<String,Object> params=new HashMap<String,Object>();
        params.put("userIds", StringUtil.getLongListString(userIds));
        params.put("currentTime", DateTimeUtil.getUTCNowTime());
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        return carDao.queryStopCarPageCount(params);
    }

    @Override
    public Integer queryOnlineCarCount(TokenUser userToken, Long userId, String nameOrImei, Map<String, Object> extraParams){
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("entId", userId);
        String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(searchConfig.isSupportFuzzySearch(userToken), nameOrImei, "car", "machineName", "imei");
        params.put("likeSQL", likeSQL);
        if (extraParams.get("subFlag").equals(true)&&extraParams.get("parentLink")!=null){
            params.put("subFlag", true);
            params.put("parentLink", extraParams.get("parentLink"));
        }else {
            params.put("subFlag",0);
        }
        return carDao.queryOnlineCarCountV3(params);
    }

    @Override
    public List<CarDto> queryOnlineCarPage(TokenUser userToken, Long userId, String nameOrImei, Integer rowCount, Integer rowIndex, Map<String, Object> extraParams){
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("entId", userId);
        params.put("rowCount", rowCount);
        params.put("rowIndex", (rowIndex - 1) * rowCount);
        String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(searchConfig.isSupportFuzzySearch(userToken), nameOrImei, "car", "machineName", "imei");
        params.put("likeSQL", likeSQL);
        if (extraParams.get("subFlag").equals(true)&&extraParams.get("parentLink")!=null){
            params.put("subFlag", true);
            params.put("parentLink", extraParams.get("parentLink"));
        }else {
            params.put("subFlag",0);
        }
        return carDao.queryOnlineCarPageV3(params);
    }

    @Override
    public Integer queryOfflineAndUnActiveCarCount(Long userId, String nameOrImei){
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("entId", userId);
        String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(nameOrImei, "car", "machineName", "imei");
        params.put("likeSQL", likeSQL);
        return carDao.queryOfflineAndUnActiveCarCountV3(params);
    }

    @Override
    public List<CarDto> queryOfflineAndUnActiveCarPage(Long userId, String nameOrImei, Integer rowCount, Integer rowIndex){
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("entId", userId);
        params.put("rowCount", rowCount);
        params.put("rowIndex", (rowIndex - 1) * rowCount);
        String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(nameOrImei, "car", "machineName", "imei");
        params.put("likeSQL", likeSQL);
        return carDao.queryOfflineAndUnActiveCarPageV3(params);
    }

    @Override
    public Integer queryOfflineCarCount(TokenUser userToken, Long userId, String nameOrImei, Map<String, Object> extraParams){
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("entId", userId);
        String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(searchConfig.isSupportFuzzySearch(userToken), nameOrImei, "car", "machineName", "imei");
        params.put("likeSQL", likeSQL);
        if (extraParams.get("subFlag").equals(true)&&extraParams.get("parentLink")!=null){
            params.put("subFlag", true);
            params.put("parentLink", extraParams.get("parentLink"));
        }else {
            params.put("subFlag",0);
        }
        return carDao.queryOfflineCarCountV3(params);
    }

    @Override
    public List<CarDto> queryOfflineCarPage(TokenUser userToken, Long userId, String nameOrImei, Integer rowCount, Integer rowIndex,Map<String, Object> extraParams){
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("entId", userId);
        params.put("rowCount", rowCount);
        params.put("rowIndex", (rowIndex - 1) * rowCount);
        String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(searchConfig.isSupportFuzzySearch(userToken), nameOrImei, "car", "machineName", "imei");
        params.put("likeSQL", likeSQL);
        if (extraParams.get("subFlag").equals(true)&&extraParams.get("parentLink")!=null){
            params.put("subFlag", true);
            params.put("parentLink", extraParams.get("parentLink"));
        }else {
            params.put("subFlag",0);
        }
        return carDao.queryOfflineCarPageV3(params);
    }

    @Override
    public Integer queryUnActiveCarCount(TokenUser userToken, Long userId, String nameOrImei, Map<String, Object> extraParams){
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("entId", userId);
        String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(searchConfig.isSupportFuzzySearch(userToken), nameOrImei, "car", "machineName", "imei");
        params.put("likeSQL", likeSQL);
        if (extraParams.get("subFlag").equals(true)&&extraParams.get("parentLink")!=null){
            params.put("subFlag", true);
            params.put("parentLink", extraParams.get("parentLink"));
        }else {
            params.put("subFlag",0);
        }
        return carDao.queryUnActiveCarCount(params);
    }

    @Override
    public List<CarDto> queryUnActiveCarPage(TokenUser userToken, Long userId, String nameOrImei, Integer rowCount, Integer rowIndex, Map<String, Object> extraParams){
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("entId", userId);
        params.put("rowCount", rowCount);
        params.put("rowIndex", (rowIndex - 1) * rowCount);
        String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(searchConfig.isSupportFuzzySearch(userToken), nameOrImei, "car", "machineName", "imei");
        params.put("likeSQL", likeSQL);
        if (extraParams.get("subFlag").equals(true)&&extraParams.get("parentLink")!=null){
            params.put("subFlag", true);
            params.put("parentLink", extraParams.get("parentLink"));
        }else {
            params.put("subFlag",0);
        }
        return carDao.queryUnActiveCarPage(params);
    }

    @Override
    public List<CarSta> queryStopCarPage(Long userId, Boolean recursion, Integer startTime, Integer endTime, Integer rowCount, Integer pageNO) {
        List<Long> userIds=new ArrayList<>();
        if(recursion){
            userIds.addAll(userService.getAllChildId(userId));
        }else{
            userIds.add(userId);
        }
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("userIds", StringUtil.getLongListString(userIds));
        params.put("currentTime", DateTimeUtil.getUTCNowTime());
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        params.put("rowCount", rowCount);
        params.put("rowIndex", rowCount*(pageNO-1));
        return carDao.queryStopCarPage(params);
    }

    @Override
    public CarDto queryTop1ByImei(UserDto user, String condition) {
        Map<String,Object> params= new HashMap<>();
        params.put("condition",condition);
        //管理员无需获取子级
        if (user.getUserType().equals(UserConstant.ACCOUNT_ADMIN)) {
            params.put("isAdmin", true);
            return carDao.queryTop1ByImei(params);
        }
        List<Long> userIds = userService.getChildIdByUser(user, true);
        if (userIds.size() <= 2000) {
            params.put("userIds", StringUtil.getCollectToString(userIds));
            return carDao.queryTop1ByImei(params);
        }

        List<List<Long>> subList = ListUtils.subList(userIds, 2000);
        for (List<Long> sub : subList) {
            params.put("userIds", StringUtil.getCollectToString(sub));
            CarDto car = carDao.queryTop1ByImei(params);
            if (car != null) {
                return car;
            }
        }
        return null;
    }

    @Override
    public void updateSale(CarDto car) {
        /**销售时间*/
        car.setSaleTime(DateTimeUtil.getNowTime());
        carDao.updateSale(car);
//		updateServiceState(car.getCarId());
    }

    @Override
    public List<CarDto> queryByImeiBatch(List<String> imeis) {
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("imeis", StringUtil.getArrayListString(imeis));

        /**判断是否要搜索指定用户*/
//		if(userId!=null){
//			List<Long> userIds=new ArrayList<Long>();
//			userIds.addAll(userService.getAllChildId(userId));
//
//			params.put("userIds", StringUtil.getLongListString(userIds));
//		}
        List<CarDto> carDtos = carDao.queryByImeiBatch(params);
        if (CollectionUtils.isEmpty(carDtos)){
            return Lists.newArrayList();
        }
        List<RemoteEnterpriseDto> enterpriseList = enterpriseService.getEnterpriseByEntIdList(carDtos.stream().map(CarDto::getEntId).collect(toList()));
        Map<Long, String> entNameMap = enterpriseList.stream().collect(Collectors.toMap(RemoteEnterpriseDto::getEntId, RemoteEnterpriseDto::getEntName, (oldVal, newVal) -> oldVal));
        carDtos.forEach(car -> car.setEntName(entNameMap.get(car.getEntId())));
        return carDtos;
    }

    @Override
    public List<CarDto> selectByImeiBatch(TokenUser tokenUser, List<String> imeis) {
        List<Car> carList = searchByImei(tokenUser, imeis);

        if (CollectionUtils.isEmpty(carList)) {
            return Collections.emptyList();
        }

        Set<Long> entIdSet = carList.stream()
                .map(Car::getEntId)
                .collect(Collectors.toSet());
        Map<Long, String> nameMap = userService.getEntNameMap(entIdSet);
        return carList.stream()
                .map(CarConvertor.INSTANCE::saveDtoFromPo)
                .peek(car -> car.setUserName(nameMap.get(car.getEntId())))
                .collect(toList());
    }

    @Override
    public Integer getImeiCount(List<String> imeis,Long userId) {
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        params.put("imeis", StringUtil.getArrayListString(imeis));
        return carDao.getImeiCount(params);
    }

    @Override
    public Integer getImeiCountIncludeChild(List<String> imeis, List<Long> userIds) {
        Map<String, Object> params = new HashMap<>();
        params.put("userIds", CollUtil.join(userIds, StrPool.COMMA));
        params.put("imeis", StringUtil.getArrayListString(imeis));
        return carDao.getImeiCountIncludeChild(params);
    }

    @Override
    public void updateTransferBatch(Long userId, List<Long> carIds) {
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("carIds", StringUtil.getLongListString(carIds));
        params.put("userId", userId);
        params.put("updateTime", DateTimeUtil.getNowTime());

        carDao.updateTransferBatch(params);
    }

    @Override
    public List<CarPast> getList() {
        return carDao.getListWithoutParam();
    }

    @Override
    public List<CarPastDto> getList(List<Long> carId) {
        return carDao.getList(carId);
    }

    @Override
    public void resetCarGroupIdNull(Long carId) {
        carDao.resetCarGroupIdNull(carId);
    }

    @Override
    public TreeCar getTreeByCarId(Long carId) {
        if(carId==null) {
            return null;
        }
        return carDao.getTreeByCarId(carId);
    }

    @Override
    public TreeCarFind getTreeByCarIdTreeCarFind(Long carId) {
        if(carId==null) {
            return null;
        }
        return carDao.getTreeByCarIdTreeCarFind(carId);
    }

    @Override
    public List<TreeCar> queryByNameInUserIds(List<Long> userIds, String name) {
        if(userIds==null||userIds.size()==0) {
            return new ArrayList<>(0);
        }
        Map<String,Object> params=new HashMap<>();
        params.put("userIds", StringUtil.getLongListString(userIds));
        if(StringUtil.isNotBlank(name)&&!"null".equalsIgnoreCase(name)) {
            String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(name, null, "carNO", "machineName", "imei");
            params.put("likeSQL", likeSQL);
        }

        return carDao.queryByNameInUserIds(params);
    }

    /**
     * 数据库获取修改为从树组件获取数据
     *modify by xuejun on 2019-10-22
     */
    @Override
    public Integer getNotActiveCount(Long userId) {
        Integer notActiveCount = treeService.getGroupAttr(userId, 1,false);
        notActiveCount = notActiveCount==null?0:notActiveCount;
        return notActiveCount;
//		List<Long> userIds = new ArrayList<Long>();
//		userIds.addAll(userService.getAllChildId(userId));
//
//		Map<String, Object> params = new HashMap<String, Object>();
//		params.put("userIds", StringUtil.getLongListString(userIds));
//
//		return carDao.getNotActiveCount(params);
    }

    @Override
    public List<CarDto> getByObjectIds(RemoteCarReqDto remoteCarReqDto) {
        return carDao.getByObjectIds(remoteCarReqDto.getObjectIdList(), remoteCarReqDto.getObjectType());
    }

    @Override
    public List<CarDto> getBySubFlag(Long entId, Integer subFlag, String parentLink) {
        return carDao.getBySubFlag(entId, subFlag, parentLink);
    }

    @Override
    public Long countCarVersionStatic(Long versionId, Integer expired, Long entId, String parentLink, Integer subFlag, Integer days) {
        return carDao.countCarVersionStatic(versionId, expired, entId, parentLink, subFlag, days);
    }

    /**
     * 发送通知消息给网关
     *
     * @param msgId
     * @param params
     */
    private void sendMsgToGateway(int msgId, JSONObject params) {
        MqMsg mqMsg = new MqMsg(msgId, "", "", "", params);

        //发送消息到队列
        mQProducer.sendDataToQueue(RocketMQConstant.TOPIC_CAR_CHANGE, JSONObject.toJSONString(mqMsg));
    }

    @Override
    public List<CarDto> getByCarIds(List<Long> carIds) {
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("carIds", StringUtil.getLongListString(carIds));
        return carDao.getByCarIds(params);
    }

    @Override
    public List<CarBusinessPathPlanOriginDto> getCarBusinessPathPlanByCarIds(List<Long> carIds) {

        Map<String, Object> params = new HashMap<>();
        params.put("carIds", StringUtil.getLongListString(carIds));
        List<CarBusinessPathPlanOriginDto> dtoList = carDao.getCarBusinessPathPlanByCarIds(params);
        if (CollectionUtil.isEmpty(dtoList)) {
            return Collections.emptyList();
        }
//        Map<Long, CarBusinessPathPlanOriginDto> userIdMap = dtoList.stream().collect(Collectors.toMap(CarBusinessPathPlanOriginDto::getUserId, val -> val));
//        List<Long> userIds = dtoList.stream().map(CarBusinessPathPlanOriginDto::getUserId).collect(Collectors.toList());
//        List<UserDto> userDtoList = userService.getByUserIdBatch(userIds);
//        List<CarBusinessPathPlanOriginDto> result = new ArrayList<>();
//        userDtoList.forEach(val -> {
//            CarBusinessPathPlanOriginDto carBusinessPathPlanOriginDto = userIdMap.get(val.getUserId());
//            carBusinessPathPlanOriginDto.setUserName(val.getUserName());
//            carBusinessPathPlanOriginDto.setName(val.getName());
//            result.add(carBusinessPathPlanOriginDto);
//        });
        try {
            TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
            if (UserUtils.singleDevice(tokenUser)){
                dtoList.stream().forEach(dto->{
                    dto.setUserName(tokenUser.getUserName());
                    dto.setName(tokenUser.getUserName());
                });
                return dtoList;
            }
        } catch (Exception e){
            log.warn("getCarBusinessPathPlanByCarIds 用户未登录，carIds：{}", carIds, e);
        }
        List<Long> entIds = dtoList.stream().map(CarBusinessPathPlanOriginDto::getEntId).collect(toList());
        List<RemoteEnterpriseDto> enterpriseByEntIdList = enterpriseService.getEnterpriseByEntIdList(entIds);
//        List<RemoteDepartmentDto> departmentDtos = departmentService.getDepartmentByDeptIdList(deptIds);
        dtoList.stream().forEach(dto->{
            Long entId = dto.getEntId();
            String name = enterpriseByEntIdList.stream()
                    .filter(de -> de.getEntId().equals(entId))
                    .map(RemoteEnterpriseDto::getEntName)
                    .findFirst()
                    .orElse("");

            dto.setUserName(name);
            dto.setName(name);
        });
        return dtoList;
    }

    @Override
    public List<Long> getCarIdsByUserId(Long userId) {
        return carDao.findCarIdByUserId(userId);
    }

    @Override
    public List<Long> getCarIdsByUserIds(Long userId) {
        List<Long> allChildId = userService.getAllChildId(userId);
        return carDao.getCarIdsByUserIds(CollUtil.join(allChildId, StrPool.COMMA));
    }

    @Override
    public List<CarDto> getByImeis(List<String> imeis) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("imeis", StringUtil.getArrayListString(imeis));

        return carDao.getByImeis(params);
    }

    @Override
    public List<CarDto> getCarListByEntIds (List<Long> entIds) {

        return carDao.getCarListByEntIds(entIds);
    }

    @Override
    public List<CarGroupSimpleDto> getCarByGroupId(Long entId, Long carGroupId) {
        return carDao.getCarByGroupId(entId, carGroupId);
    }

    @Override
    public List<CarDto> getByObjectIdsAndGroupId(List<Long> objectIdList,Integer objectType,Long carGroupId, Boolean active){
        return carDao.getByObjectIdsAndGroupId(objectIdList, objectType, carGroupId, null, active);
    }

    @Override
    public List<CarDto> getBySubFlagAndGroupId(Long objId,Integer objType, Long carGroupId, Boolean active, Integer subFlag, String parentLink){
        return carDao.getBySubFlagAndGroupId(objId, objType, carGroupId, active, subFlag, parentLink);
    }

//    @Override
//    public List<CarDto> listActiveByObjIdsGroupIdMachineTypes(List<Long> objectIdList,Integer objectType,Long carGroupId, Boolean active, List<Integer> machineTypes, Integer packVersion, Integer offeset){
//        return carDao.listActiveByObjIdsGroupIdMachineTypesStandard(objectIdList, objectType, carGroupId, null, active, machineTypes, packVersion, offeset);
//    }

//    @Override
//    public List<CarDto> getByObjectIdsAndGroupIdPage(List<Long> objectIdList,Integer objectType,Long carGroupId, Integer rowIndex,Integer rowCount){
//        return carDao.getByObjectIdsAndGroupIdPage(objectIdList, objectType, carGroupId, null, rowIndex, rowCount);
//    }

    @Override
    public List<TreeCar> getByObjectIdsAndGroupIdLimit(List<Long> objectIdList,Integer objectType,Long carGroupId,Integer size){
        return carDao.getByObjectIdsAndGroupIdLimit(objectIdList, objectType, carGroupId, size);
    }

    @Override
    public List<CarGroupCount> getCarGroupCount(Long entId) {
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("entId", entId);
        return carDao.getCarGroupCount(params);
    }

    @Override
    public Integer getLastMonthImportCount() {
        Map<String, Object> params = new HashMap<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
        String joinTimeStart = sdf.format(DateTimeUtil.StringToDateTime(DateTimeUtil.getAMonthAgo()));
        String joinTimeEnd = sdf.format(DateTimeUtil.StringToDateTime(DateTimeUtil.getNowTime()));
        joinTimeStart = joinTimeStart + "-01 00:00:00";
        joinTimeEnd = joinTimeEnd + "-01 00:00:00";
        params.put("joinTimeStart", joinTimeStart);
        params.put("joinTimeEnd", joinTimeEnd);
        return carDao.getLastMonthImportCount(params);
    }

    @Override
    public Map<Integer, CarGroupStatDto> statisticCountByUserId(Long userId) {
        Map<Integer,CarGroupStatDto> carGroup = new HashMap<>();
        List<CarGroupStatDto> groups = carDao.statisticCountByUserId(userId);
        if(groups != null) {
            for(CarGroupStatDto group:groups) {
                carGroup.put(group.getCarGroupId(), group);
            }
        }

        return carGroup;
    }

    @Override
    public void updateCarMachineTypeBatch(String machineTypeName, List<String> imeis, Integer machineTypeId, Boolean wireless, Integer deviceType) {
        if (CollectionUtils.isEmpty(imeis)) {
            return;
        }
        Map<String, Object> params = new HashMap<>();
        params.put("imeis", imeis);
        params.put("machineType", machineTypeId);
        params.put("machineName", machineTypeName + "-");
        params.put("deviceType", deviceType);
        carDao.updateCarMachineTypeBatch(params);
    }

    @Override
    public void updateTcarTypeBatch(String machineTypeName, List<String> imeis, Integer machineTypeId, Boolean wireless, Integer deviceType) {
        if (CollectionUtils.isEmpty(imeis)) {
            return;
        }
        Map<String, Object> params = new HashMap<>();
        params.put("imeis", imeis);
        params.put("machineType", machineTypeId);
        params.put("deviceType", deviceType);
        carDao.updateTcarTypeBatch(params);
    }

    /**
     * 车辆信息批量更新至redis
     *
     * @author: saiuna
     * @Date: 2020/9/30  11:05
     */
    @Override
    public void updateBatchCarToRedis(List<String> imeis, Integer machineTypeId, Boolean wireless) {
        //更新至redis
        for (String imei : imeis) {
            redisService.set(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_TYPE, machineTypeId + "," + (wireless ? "1" : "0"));

            //发送消息通知网关更新
            JSONObject jsonobject = new JSONObject();
            jsonobject.put("imei", imei);
            sendMsgToGateway(MqMsgIdConstant.MQ_MSG_ID_CAR_DEL, jsonobject);
        }
    }

    @Override
    public Integer queryAllCarsByUserIdsPageCount(Long userId, Boolean recursion) {

        List<Long> userIds = new ArrayList<Long>();
        if (recursion) {
            userIds.addAll(userService.getAllChildId(userId));
        } else {
            userIds.add(userId);
        }

        Map<String, Object> params = new HashMap<String, Object>();
        params.put("userIds", StringUtil.getLongListString(userIds));

        return carDao.queryAllCarsByUserIdsPageCount(params);
    }

    @Override
    public List<CarDto> queryAllCarsByUserIdsPage(Long userId, Boolean recursion, Integer rowCount, Integer pageNO) {

        List<Long> userIds = new ArrayList<Long>();
        if (recursion) {
            userIds.addAll(userService.getAllChildId(userId));
        } else {
            userIds.add(userId);
        }
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("userIds", StringUtil.getLongListString(userIds));
        params.put("rowCount", rowCount);
        params.put("rowIndex", rowCount * (pageNO - 1));

        return CarConvertor.INSTANCE.saveDtoListFromPoList(carDao.queryAllCarsByUserIdsPage(params));
    }

    @Override
    public List<TreeCar> getAllNotActiveCar(Long userId) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("userId", userId);

        return carDao.getAllNotActiveCar(params);
    }

    @Override
    public List<Long> getByImeiBatch(String[] imeis) {

        return carDao.getByImeiBatch(imeis);
    }

    @Override
    public void updateCarMachineNameBatch(String machineTypeName, List<Long> carIds, Integer machineTypeId, Boolean wireless) {
        Map<String, Object> params = new HashMap<>();
        params.put("carIds", StringUtil.getLongListString(carIds));
        params.put("machineType", machineTypeId);
        params.put("machineName", machineTypeName);
//		carDao.updateCarMachineNameBatch(params);
    }

    @Override
    public List<CarUserDTO> getCarUserBatchByCarId(Long[] carIds) {
        List<CarUserDTO> carUserDTOList = carDao.getCarUserBatchByCarId(carIds);
        List<Long> userIds = carUserDTOList.stream().distinct().map(CarUserDTO::getUserId).collect(toList());
        List<UserDto> userDtoList = userService.getByUserIdBatch(userIds);
        Map<Long, String> userIdAndUserNameMap = userDtoList.stream().collect(Collectors.toMap(UserDto::getUserId, UserDto::getUserName));
        carUserDTOList.forEach(val -> {
            val.setUserName(userIdAndUserNameMap.get(val.getUserId()));
        });
        return carUserDTOList;
    }

    @Override
    public List<CarUserDTO> getCarUserBatchByImei(List<String> imeis) {
        List<CarUserDTO> carUserDTOList = carDao.getCarUserBatchByImei(imeis);
        List<Long> userIds = carUserDTOList.stream().distinct().map(CarUserDTO::getUserId).collect(toList());
        List<UserDto> userDtoList = userService.getByUserIdBatch(userIds);
        Map<Long, String> userIdAndUserNameMap = userDtoList.stream().collect(Collectors.toMap(UserDto::getUserId, UserDto::getUserName));
        carUserDTOList.forEach(val -> {
            val.setUserName(userIdAndUserNameMap.get(val.getUserId()));
        });
        return carUserDTOList;
    }

    @Override
    public Integer queryExpireCarCount(Long parentId, Long userId, Boolean recursion, Integer serviceState) {
        Map<String, Object> params = new HashMap<>(8);
        if (recursion) {
            if (UserConstant.ADMIN_PARENT_ID.equals(parentId)) {
                params.put("admin", Boolean.TRUE);
            } else {
                List<Long> allChildId = userService.getAllChildId(userId);
                params.put("userIds", allChildId);
            }
        } else {
            params.put(QueryConstant.USER_ID, userId);
        }

        params.put("serviceState", serviceState);
        return carDao.queryExpireCarPageCountWihtLink(params);
    }

    @Override
    public List<CarDto> getActiveTimeByImeiBatch(String[] arr, String parentLink) {
        return carDao.getActiveTimeByImeiBatch(arr, parentLink);
    }

    @Override
    public Integer getCarsByUserCount(List<Long> userIds, Boolean active, List<Long> versionIds) {
        Map<String, Object> params = new HashMap<>();
        params.put("entIds", CollUtil.join(userIds, StrPool.COMMA));
        if (Objects.nonNull(active)) {
            params.put("active", active);
        }
        if (CollectionUtils.isNotEmpty(versionIds)){
            params.put("versionIds", versionIds);
        }
        return carDao.getCarsByUserCount(params);
    }

    @Override
    public List<CarDto> getCarsByUser(List<Long> userIds, Boolean active, Integer pageIndex, Integer pageSize, List<Long> versionIds) {
        Map<String, Object> params = new HashMap<>();
        params.put("entIds", CollUtil.join(userIds, StrPool.COMMA));
        if (Objects.nonNull(active)) {
            params.put("active", active);
        }
        if (Objects.nonNull(pageIndex) && Objects.nonNull(pageSize)) {
            params.put("offset", pageSize * (pageIndex - 1));
            params.put("pageSize", pageSize);
        }
        if (CollectionUtils.isNotEmpty(versionIds)){
            params.put("versionIds", versionIds);
        }
        return carDao.getCarsByUser(params);
    }

    @Override
    public List<CarDto> getCarsByEnt(Long entId, Boolean active) {
        return carDao.getCarsByEnt(entId, active);
    }

    @Override
    public List<String> getImeisByUser(Long userId, Boolean isActice) {
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        if (isActice != null) {
            params.put("isActice", isActice);
        }
        return carDao.getImeisByUser(params);
    }

    @Override
    public List<CarDto> queryCarWithPage(Map<String, Object> map) {
        String search = map.get("search") != null ? map.get("search").toString() : null;
        String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(search, null,"machineName", "imei");
        map.put("likeSQL", likeSQL);
        return carDao.queryCarWithPage(map);
    }

    @Override
    public CarDto getNewCarbyUser(Long userId) {
        return carDao.getNewCarbyUser(userId);
    }

    @Override
    public CarDto getNewCarbyObjectId(Long objectId, Integer objectType) {
        return carDao.getNewCarbyObjectId(objectId, objectType);
    }

    @Override
    public List<Long> getActiveCarIdsByUser(Long userId) {
        return carDao.getActiveCarIdsByUser(userId);
    }

    @Override
    public JsonResult getActiveCount(User user, Boolean recursion, String startTime, String endTime) {
//        recursion = recursion == null ? Boolean.FALSE : recursion;
//        Map<String, Object> map = new HashMap<>();
//        Map<String, Object> result = new HashMap<>();
//        if (user.getUserType().equals(UserConstant.ACCOUNT_CAR)) {
//            result.put("activeCount", 0);
//            return JsonResponseUtil.succ(result);
//        }
//
//        Map<String,Object>mapLast = new HashMap<>();
//
//        if (user.getUserType().equals(UserConstant.ACCOUNT_ADMIN)) {
//            map.put("admin", true);
//        } else {
//            if (recursion) {
//                List<Long> allChildId = userService.getAllChildId(user.getUserId());
//                map.put("userIds", allChildId);
//            } else {
//                map.put("userId", user.getUserId());
//            }
//        }
//        mapLast.putAll(map);
//
//        map.put("startTime", startTime);
//        map.put("endTime", endTime);
//        //同比上一个时间段
//        long diffDays = DateTimeUtil.diffDays(startTime, endTime);
//        mapLast.put("startTime", DateTimeUtil.addDays(startTime, (int) diffDays));
//        mapLast.put("endTime", DateTimeUtil.addDays(endTime, (int) diffDays));
//
//        Integer activeCount = carDao.getActiveCarCount(map);
//        result.put("activeCount", activeCount);
//        Integer lastIntervalCount = carDao.getActiveCarCount(mapLast);
//        result.put("compareCount", activeCount - lastIntervalCount);
//        return JsonResponseUtil.succ(result);
        return null;
    }

    @Override
    public Integer getActiveCarCount(String startTime, String endTime, String parentLink, Long entId, Boolean subFlag) {
        return carDao.getActiveCarCount(startTime, endTime, parentLink, entId, subFlag);
    }

    @Override
    public List<CarDto> getActiveImeiAndCarIdByUser(Long userId) {
        return carDao.getActiveImeiAndCarIdByUser(userId);
    }

    @Override
    public List<String> getActiveImeisByUser(Long userId) {
        return carDao.getActiveImeisByUser(userId);
    }

    @Override
    public Integer getActiveCountByUserId(Long userId) {
        return carDao.getActiveCountByUserId(userId);
    }

    @Override
    @Deprecated
    public Integer getActiveCountByDeptId(Long deptId) {
        return carDao.getActiveCountByDeptId(deptId);
    }

    @Override
    public Integer getActiveCountByEntId(Long entId) {
        return carDao.getActiveCountByEntId(entId);
    }

    @Override
    public List<CarDto> getActiveCarMsg(Long userId,int pageIndex, int pageSize) {
        Map<String,Object> params= new HashMap<>();
        params.put("userId",userId);
        int offset = pageSize * (pageIndex - 1);
        params.put("pageSize", pageSize);
        params.put("offset", offset);
        return carDao.getActiveCarMsg(params);
    }

    @Override
    @Deprecated
    public List<CarDto> getActiveByDeptId(Long deptId,int pageIndex, int pageSize) {
        Map<String,Object> params= new HashMap<>();
        params.put("deptId",deptId);
        int offset = pageSize * (pageIndex - 1);
        params.put("pageSize", pageSize);
        params.put("offset", offset);
        return carDao.getActiveByDeptId(params);
    }

    @Override
    public List<CarDto> getActiveByEntId(Long entId, Integer pageIndex, Integer pageSize) {
        Map<String,Object> params= new HashMap<>();
        params.put("entId",entId);
        int offset = pageSize * (pageIndex - 1);
        params.put("pageSize", pageSize);
        params.put("offset", offset);
        return carDao.getActiveByEntId(params);
    }

    @Override
    public List<CarDto> getRecentExpireByEntIdAndExcludeNoRenewal(Long entId, Integer pageIndex, Integer pageSize) {
        Map<String,Object> params= new HashMap<>();
        params.put("entId",entId);
        int offset = pageSize * (pageIndex - 1);
        params.put("pageSize", pageSize);
        params.put("offset", offset);
        return carDao.getRecentExpireByEntId(params);
    }

    @Override
    public List<CarDto> getRecentExpireByEntIdIncludeSubAndExcludeNoRenewal(Long entId, String parentLink, Integer pageIndex, Integer pageSize) {
        Map<String,Object> params= new HashMap<>();
        params.put("entId",entId);
        int offset = pageSize * (pageIndex - 1);
        params.put("pageSize", pageSize);
        params.put("offset", offset);
        params.put("parentLink", parentLink);
        return carDao.getRecentExpireByEntIdIncludeSub(params);
    }

    @Override
    public List<CarBaseActive> getAllActive() {
        return carDao.getAllActive();
    }

    @Override
    public void sendDelayFallbackVersionMsgBefore(LocalDateTime endDateTime) {
        LocalDateTime startDateTime = null;
        String dateTimeStr = redisService.get(RedisConstant.DELAY_FALLBACK_VERSION_MSG_DATE_TIME);
        if (StringUtils.isNotBlank(dateTimeStr)) {
            startDateTime = LocalDateTime.parse(dateTimeStr, DateTimeUtil.FULL_DATE_TIME_FORMATTER);
        }
        log.info("开始分发 {}(UTC) 之后 {}(UTC) 之前版本到期的定时消息", startDateTime, endDateTime);
        List<Car> carList = carDao.getByServiceTime(startDateTime, endDateTime);

        Map<String, List<Long>> carIdListMap = new HashMap<>();
        for (Car car : carList) {
            List<Long> carIdList = carIdListMap.computeIfAbsent(car.getServiceTime(), (ignore) -> new ArrayList<>());
            carIdList.add(car.getCarId());
        }
        List<DelayFallbackVersionMsg> msgList = new ArrayList<>(carIdListMap.size());
        for (Map.Entry<String, List<Long>> entry : carIdListMap.entrySet()) {
            LocalDateTime deliverTime = LocalDateTime.parse(entry.getKey(), DateTimeUtil.FULL_DATE_TIME_FORMATTER);
            msgList.add(new DelayFallbackVersionMsg(entry.getValue(), deliverTime));
        }

        CompletableFuture<?>[] futureArr = new CompletableFuture<?>[msgList.size()];
        for (int index = 0; index < msgList.size(); index++) {
            DelayFallbackVersionMsg msg = msgList.get(index);
            CompletableFuture<Void> future = CompletableFuture.runAsync(
                    () -> mQProducer.sendWithDeliverTimeMs(RocketMQConstant.TOPIC_DELAY_FALLBACK_VERSION,
                                                            JSON.toJSONString(msg),
                                                            msg.getDeliverTime().toInstant(ZoneOffset.UTC).toEpochMilli()),
                                                            delayFallbackVersionMsgExecutor
            );
            futureArr[index] = future;
        }
        CompletableFuture.allOf(futureArr).join();
        redisService.add(RedisConstant.DELAY_FALLBACK_VERSION_MSG_DATE_TIME, endDateTime.format(DateTimeUtil.FULL_DATE_TIME_FORMATTER));
        log.info("分发 {}(UTC) 之后 {}(UTC) 之前版本到期的定时消息完成", startDateTime, endDateTime);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void fallbackVersion(RemoteFallbackVersionReqDto remoteFallbackVersionReqDto) {
        List<Car> fallbackCarList = carDao.getByCarIdAndServiceTime(remoteFallbackVersionReqDto.getCarIdList(), remoteFallbackVersionReqDto.getServiceTime());
        if (CollectionUtils.isEmpty(fallbackCarList)) {
            return;
        }
        List<Long> carIdList = new ArrayList<>(fallbackCarList.size());
        Set<Long> deptIdSet = new HashSet<>();
        for (Car car : fallbackCarList) {
            carIdList.add(car.getCarId());
            deptIdSet.add(car.getDeptId());
        }
        fallbackCarList = null; // help GC
        saasCarVersionService.updateOrSaveSaasCarVersion(carIdList, remoteFallbackVersionReqDto.getVersionId(), YesOrNoConstant.YES, null);
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("carIds", StringUtil.getLongListString(carIdList));
        params.put("serviceTime", CarStatusUtil.lifeLongFreeTime);
        params.put("updateTime", DateTimeUtil.getNowTime());
        carDao.updateCustomExpireTimeBatch(params);
    }

    @Override
    @Deprecated
    public List<MachineTypeSta> getMachineTypeSta(Map<String, Object> map) {
        return carDao.getMachineTypeSta(map);
    }

    @Override
    public List<CarDto> getBasebyCarIds(List<Long> carIds) {

        Map<String,Object> params= new HashMap<>();
        params.put("carIds", StringUtil.getLongListString(carIds));
        return carDao.getBasebyCarIds(params);
    }

    @Override
    public CarDto getBasebyCarId(Long carId) {
        if (carId == null) {
            return null;
        }
        return carDao.getBasebyCarId(carId);
    }

    @Override
    public CarDto getBasebyImei(String imei) {
        if (StringUtil.isBlank(imei)) {
            return null;
        }
        return carDao.getBasebyImei(imei);
    }

    @Override
    public List<CarDto> getCarByUserAndGroupId(Long userId, Integer userType, Long groupId) {
        List<CarDto> cars = new ArrayList<>();
        if (userId == null || userType == null) {
            return cars;
        }
        if (!userType.equals(UserConstant.ACCOUNT_CAR)) {
            Integer count = this.queryByUserIdAndGroupIdPageCount(userId, userType, groupId);
            if (count > 0) {
                cars.addAll(this.queryByUserIdAndGroupIdPage(userId, userType, groupId, count, 1));
            }
        } else {
            CarDto car = this.getByCarId(userId);
            if (car != null) {
                cars.add(car);
            }
        }
        return cars;
    }

    @Override
    public List<TreeCar> getCarsWithSub(Long userId) {
        List<TreeCar> treeCarList = new ArrayList<>();
        //包含下级用户
        List<Long> allChildId = userService.getAllChildId(userId);
        if (CollUtil.isEmpty(allChildId)) {
            return Collections.emptyList();
        }
        if (allChildId.size() > BatchLimitConstant.MAX_COUNT_1000) {
            List<List<Long>> partition = ListUtil.partition(allChildId, BatchLimitConstant.MAX_COUNT_1000);
            for (List<Long> sub : partition) {
                List<TreeCar> subList = carDao.getCarsWithSub(CollUtil.join(sub, StrPool.COMMA));
                treeCarList.addAll(subList);
            }
        } else {
            treeCarList = carDao.getCarsWithSub(CollUtil.join(allChildId, StrPool.COMMA));
        }
        return treeCarList;
    }

    @Override
    public List<TreeCar> getVideoCarsWithSub(Long userId,String name) {
        List<TreeCar> treeCarList = new ArrayList<>();
        //包含下级用户
        List<Long> allChildId = userService.getAllChildId(userId);
        if (CollUtil.isEmpty(allChildId)) {
            return Collections.emptyList();
        }
        if (allChildId.size() > BatchLimitConstant.MAX_COUNT_1000) {
            List<List<Long>> partition = ListUtil.partition(allChildId, BatchLimitConstant.MAX_COUNT_1000);
            for (List<Long> sub : partition) {
                List<TreeCar> subList = carDao.getVideoCarsWithSub(CollUtil.join(sub, StrPool.COMMA), name);
                treeCarList.addAll(subList);
            }
        } else {
            treeCarList = carDao.getVideoCarsWithSub(CollUtil.join(allChildId, StrPool.COMMA), name);
        }
        return treeCarList;
    }

    @Override
    public Long countCarsWithSub(Long userId) {
        Long count = 0L;
        //包含下级用户
        List<Long> allChildId = userService.getAllChildId(userId);
        if (CollUtil.isEmpty(allChildId)) {
            return count;
        }
        if (allChildId.size() > BatchLimitConstant.MAX_COUNT_1000) {
            List<List<Long>> partition = ListUtil.partition(allChildId, BatchLimitConstant.MAX_COUNT_1000);
            for (List<Long> sub : partition) {
                Long subDbCount = carDao.countCarsWithSub(CollUtil.join(sub, StrPool.COMMA));
                count += subDbCount;
            }
        } else {
            count = carDao.countCarsWithSub(CollUtil.join(allChildId, StrPool.COMMA));
        }
        return count;
    }

    @Override
    public List<TreeCar> getCarsWithSubPage(Long userId, Integer pageNo, Integer pageSize) {
        Map<String, Object> param = new HashMap<>();
        param.put("pageSize", pageSize);
        param.put("offset", (pageNo - 1) * pageSize);
        //包含下级用户
        List<Long> allChildId = userService.getAllChildId(userId);
        if (CollUtil.isEmpty(allChildId)) {
            return Collections.emptyList();
        }
        List<TreeCar> treeCarList = new ArrayList<>();
        if (allChildId.size() > BatchLimitConstant.MAX_COUNT_1000) {
            List<List<Long>> partition = ListUtil.partition(allChildId, BatchLimitConstant.MAX_COUNT_1000);
            for (List<Long> sub : partition) {
                param.put("userIds", CollUtil.join(sub, StrPool.COMMA));
                List<TreeCar> subList = carDao.getCarsWithSubPage(param);
                treeCarList.addAll(subList);
            }
        } else {
            param.put("userIds", CollUtil.join(allChildId, StrPool.COMMA));
            treeCarList = carDao.getCarsWithSubPage(param);
        }
        return treeCarList;
    }

    @Override
    @Deprecated
    public Integer getOnlineStatusCar(CarListReq req, UserDto user) {
        Map<String, Object> map = getAndCheckComplexParams(req, user);
        return Optional.ofNullable(carDao.getCarListStaCount(map)).orElse(0);
    }

    @Override
    public Map<String, Object> getComplexList(CarListReq req, UserDto user) {

        Map<String, Object> map = getAndCheckComplexParams(req, user);
        Map<String, Object> result = new HashMap<>();

        Integer count = carDao.getComplexListCount(map);
        List<CarAllStatus> cars = new ArrayList<>(req.getPageSize());
        if (count == 0) {
            result.put("cars", new ArrayList<>());
            result.put("count", 0);
            return result;
        }
        cars.addAll(carDao.getComplexList(map));
        // orderBy=serviceTime排序时需要重新排序
        if (req.getOrderBy() != null && req.getAsc() != null && "serviceTime".equals(req.getOrderBy())) {
            if (req.getAsc()) {
                cars = cars.stream().sorted(Comparator.comparing(CarAllStatus::getServiceTime)).collect(toList());
            } else {
                cars = cars.stream().sorted(Comparator.comparing(CarAllStatus::getServiceTime).reversed()).collect(toList());
            }
        }
        List<Long> activeCarIds = new LinkedList<>();
        Set<Long> userIdSet = new HashSet<>();
        for(CarAllStatus car: cars) {
            userIdSet.add(car.getUserId());
            if (car.getActiveTime()==null) {
                continue;
            }
            activeCarIds.add(car.getCarId());
        }

        Integer mapType = req.getMapType() == null ? MapConstant.MAP_BAIDU : req.getMapType();
        List<CarStatusDto> carStatues = carStatusService.getStatusByCarIds(activeCarIds, mapType);
        Map<Long, CarStatusDto> carStatuesMap = new HashMap<>();
        carStatues.forEach(cs -> carStatuesMap.put(cs.getCarId(), cs));
        for(CarAllStatus car:cars) {
            CarStatusDto cs = carStatuesMap.get(car.getCarId());
            if (cs != null) {
                car.setCarStatus(cs);
            }
        }

        //按需获取
        if (StringUtil.isNotBlank(req.getRequestParames())) {
            String[] requests = req.getRequestParames().split(",");
            Set<String> reqSet = new HashSet<>((int) (requests.length / 0.75) + 1);
            for (String request : requests) {
                reqSet.add(request);
            }

            List<Long> carIds = cars.stream().map(car -> car.getCarId()).collect(toList());
            if (reqSet.contains(ParameterConstant.OverSpeed_Value)) {
                handleOverSpeedValue(cars, carIds);
            }

            for(CarAllStatus carStatus:cars) {
                if (reqSet.contains(ParameterConstant.Mileage)) {
                    CarDto car = BeanUtil.copyToEntity(carStatus, CarDto.class);
                    carStatus.setDayMileage(getDayMileage(car, user.getTimeZoneSecond()));
                }
            }

            //获取分组信息
            if (reqSet.contains(ParameterConstant.Group_Name)) {
                // 平装组名, 前端根据carGoups 关联获取对应的组名
                Map<Long, String> carGroupMap = new HashMap<>();
                for(CarAllStatus car:cars) {
                    Long carUserId = car.getUserId();
                    if (carUserId == null) {
                        continue;
                    }
                    if (carGroupMap.containsKey(carUserId)) {
                        List<CarGroupDto> groups = JSONArray.parseArray(carGroupMap.get(carUserId), CarGroupDto.class);
                        car.setCarGroups(groups);
                    } else {
                        List<CarGroupDto> carGroups = carGroupService.getByEntId(carUserId);
                        car.setCarGroups(carGroups);
                        carGroupMap.put(carUserId, JSONArray.toJSONString(carGroups));
                    }
                }
            }
        }
        // 今日里程排序
        if(CarSearchOrderEunm.DayMileage.getLabel().equals(req.getOrderBy())){
            cars = cars.stream().sorted((o1, o2) -> {
                if(Objects.equals(true, req.getAsc())){
                    return (int) (o1.getDayMileage() - o2.getDayMileage());
                }else {
                    return (int) (o2.getDayMileage() - o1.getDayMileage());
                }
            }).collect(toList());
        }
//		List<CarAllStatus> resultCars = new ArrayList<>();
//		// 通过前端传入的status区分筛选在线和离线设备
//		Integer status = req.getStatus();
//		if (status != null) {
//			if (status == 1) {
//				for(CarAllStatus car : cars) {
//					if (car.getCarStatus().getOnline() == 1) {
//						resultCars.add(car);
//					}
//				}
//			} else if (status == 2) {
//				for(CarAllStatus car : cars) {
//					if (car.getCarStatus().getOnline() == 0) {
//						resultCars.add(car);
//					}
//				}
//			}
//		}
//		resultCars = CollectionUtils.isEmpty(resultCars) ? cars : resultCars;
        result.put("cars", cars);
        result.put("count", count);
        return result;
    }

    private void handleOverSpeedValue(List<CarAllStatus> cars, List<Long> carIds) {
        List<CarAlarmSwitchDto> carAlarmSwitchDtoList = carAlarmSwitchService.getByTypeAndCarIds(carIds, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OVERSPEED);
        Map<Long, String> alarmMap = carAlarmSwitchDtoList.stream().collect(Collectors.toMap(CarAlarmSwitchDto::getCarId, CarAlarmSwitchDto::getValue));
        for (CarAllStatus car : cars) {
            Long carId = car.getCarId();
            if (alarmMap.containsKey(carId)) {
                String speed = alarmMap.get(carId);
                Double speedValue = NumberUtils.isNumericzidai(speed) ? Double.parseDouble(speed) : 120.0;
                car.setOverSpeedValue(speedValue);
            } else {
                car.setOverSpeedValue(120.0);
            }
        }
    }

    @Override
    public void getComplexListExport(CarListReq req, UserDto user, HttpServletResponse response) {

        /**导出标题国际化*/
//		List<String[]> result = new ArrayList<>();
        List<List<String>> result = new ArrayList<>();
        Map<String, Object> map = getAndCheckComplexParams(req, user);
        String lang = user.getLang();

        Integer userType = user.getUserType();
        //追加分组名称
        boolean containsGroupName = false;
        if (StringUtil.isNotBlank(req.getExportParames())) {
            if (Arrays.asList(req.getExportParames().split(",")).contains(ParameterConstant.Group_Name)) {
                containsGroupName = true;
            }
        }
        //导出报表
        String tableHeaders = excelHeaderBuilderService.getComplexListTableHeaders(user, containsGroupName);

        Integer count = carDao.getComplexListCount(map);
        // 大于1w台设备限制不能导出
        if (count > 10000) {
            throw new BaseException(DetailedErrorType.PARAM_COUNT_ERROR);
        }
        List<CarAllStatus> cars = new ArrayList<>(count);
        if (count > 0) {
            map.put("pageSize", count);
            map.put("offset", 0);
            cars.addAll(carDao.getComplexList(map));
        }

        Integer exportType = req.getExportType() == null ? 1 : req.getExportType();
        if (cars.size() == 0) {
            if (exportType == 1) {
                ExportExcelUtils.exportExcelByList(response,tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
            } else {
                ExportPDFUtils.exprotPDF(response, DateTimeUtil.getNowTimeyyyyMMdd(), tableHeaders, result);
            }
        }

        List<Long> activeCarIds = new ArrayList<>(count);
        Set<Long> userIdSet = new HashSet<>();
        for (CarAllStatus car : cars) {
            userIdSet.add(car.getUserId());
            if (car.getActiveTime() == null) {
                continue;
            }
            activeCarIds.add(car.getCarId());
        }

        //获取设备状态
        Integer mapType = req.getMapType() == null ? MapConstant.MAP_BAIDU : req.getMapType();
        List<CarStatusDto> carStatus = carStatusService.getStatusByCarIds(activeCarIds, mapType);
        Map<Long, CarStatusDto> carStatuesMap = new HashMap<>((int) (activeCarIds.size() / 0.75) + 1);
        carStatus.forEach(cs -> carStatuesMap.put(cs.getCarId(), cs));

        /**解析设备类型名称*/
        List<MachineType> machineTypes = machineTypeService.getAllByUserBuzType();
        Map<Integer, String> machineTypeMap = new HashMap<>();
        machineTypes.forEach(m -> machineTypeMap.put(m.getMachineTypeId(), m.getMachineTypeName()));

        Map<Integer, String> translate = languageTransService.translate(CarStatusTranslate.TRANS_TYPE, CarStatusTranslate.TRANS_CODE_LIST, lang);

        Map<Long, String> groupMap = new HashMap<>();
        //默认分组
        groupMap.put(0L, translate.get(CarStatusTranslate.DEFAULT_GROUP.getTransCode()));

        Map<Long, String> carOwnerMap = new HashMap<>();
        carOwnerMap.put(user.getUserId(), user.getName());

        int i = 1;
        for (CarAllStatus car : cars) {
            //平装数据
            CarStatusDto cs = carStatuesMap.get(car.getCarId());
            if (cs != null) {
                car.setCarStatus(cs);
            }
            //参数翻译
            Map<String, String> tranParams = CarBusinessUtil.getParamsTrans(BeanUtil.copyToEntity(car, CarDto.class), translate);
            List<String> tempArray;
            if (UserConstant.ACCOUNT_USER.equals(userType)) {
                tempArray = Lists.newArrayList(i++ + "", car.getMachineName(), car.getImei(), car.getCarNO() == null ? "" : car.getCarNO(),
                        car.getSimNO(),car.getIccid(), tranParams.get(ParameterConstant.STATUS), machineTypeMap.getOrDefault(car.getMachineType(), ""),
                        car.getServiceTime(), car.getActiveTime());
            } else {
                String owner = "";
                if (carOwnerMap.containsKey(car.getUserId())) {
                    owner = carOwnerMap.get(car.getUserId());
                } else {
                    owner = getCarOwner(car.getUserId());
                    carOwnerMap.put(car.getUserId(), owner);
                }
                tempArray = Lists.newArrayList(i++ + "", owner, car.getMachineName(), car.getImei(), car.getCarNO() == null ? "" : car.getCarNO(),
                        car.getSimNO(), car.getIccid(),tranParams.get(ParameterConstant.STATUS), machineTypeMap.getOrDefault(car.getMachineType(), ""),
                        car.getJoinTime(), car.getServiceTime(), car.getPlatformTime(), car.getSaleTime(), car.getActiveTime(), tranParams.get(ParameterConstant.SERVICE_TYPE));
            }

            //追加分组名称
            if (containsGroupName) {
                Long groupId = car.getCarGroupId();
                if (groupMap.containsKey(groupId)) {
                    tempArray.add(groupMap.get(groupId));
                } else  {
                    String tempGroupName = "";
                    if (groupId.intValue() == 0) {
                        tempGroupName = translate.get(CarStatusTranslate.DEFAULT_GROUP.getTransCode());
                        groupMap.put(groupId, tempGroupName);
                    } else {
                        CarGroupDto carGroup = carGroupService.getByCarGroupId(groupId);
                        if (carGroup != null) {
                            tempGroupName = carGroup.getName();
                            groupMap.put(groupId, carGroup.getName());
                        }
                    }
                    tempArray.add(tempGroupName);
                }
            }

//			//追加超速阈值
//			if (reqSet.contains(ParameterConstant.OverSpeed_Value)) {
//				tempArray.add(getOverSpeedValue(car.getCarId()).toString());
//			}
//
//			//追加温度，所有温度集中一个参数，以逗号隔开
//			if (reqSet.contains(ParameterConstant.Temperature)) {
//				String temperatures = cs == null ? "" : ExDataUtil.getTemperatures(jsonObject, cs.getExData());
//				tempArray.add(temperatures);
//			}
//			if (reqSet.contains(ParameterConstant.Last_Position)) {
//				tempArray.add(PositionUtil.getPositionUrl(cs.getLatc(), cs.getLonc(), isLocal));
//			}
            result.add(tempArray);
        }

        if (req.getExportType() == null || req.getExportType() == 1) {
            ExportExcelUtils.exportExcelByList(response, tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
        } else {
            ExportPDFUtils.exprotPDF(response, DateTimeUtil.getNowTimeyyyyMMdd(), tableHeaders, result);
        }
    }

    private String getCarOwner(@NonNull Long userId) {
        UserDto user = userService.getByUserId(userId);
        return user == null ? "" : user.getName();
    }

    @Override
    @Deprecated
    public List<String> getImeisByMachineType(@NonNull List<Integer> machineTypes, Long entId, Boolean active, Boolean subFlag, Integer groupId) {
        Map<String, Object> map = new HashMap<>();
        map.put("machineTypeIds", machineTypes);
        map.put("active", active == null ? Boolean.TRUE : active);
        List<Long>entIds = new ArrayList<>();
        if (subFlag != null && subFlag) {
            //包含下级
            entIds = enterpriseService.queryChildrenIdsByEntId(entId, true);
        } else {
            entIds.add(entId);
        }
        if(entIds.size()>0) map.put("entIds",entIds);
        if (groupId != null && groupId != 0) {
            map.put("carGroupId", groupId);
        }
        return carDao.getImeisByMachineType(map);
    }

    @Override
    public List<CarDto> listCarDtoByMachineType(@NonNull List<Integer> machineTypes, Long entId, Boolean active, Boolean subFlag, Integer groupId) {
        Map<String, Object> map = new HashMap<>();
        map.put("machineTypeIds", machineTypes);
        map.put("active", active == null ? Boolean.TRUE : active);
        map.put("subFlag", subFlag);
        map.put("entId", entId);
        if (subFlag != null && subFlag) {
            EnterpriseDto enterprise = enterpriseService.getBaseEntById(entId);
            Assert.notNull(enterprise, DetailedErrorType.DATA_NOT_EXISTS);
            String parentLink = enterprise.getParentLink();
            map.put("parentLink", parentLink);
        }
//        if(entIds.size()>0) map.put("entIds",entIds);
        if (groupId != null && groupId > 0) {
            map.put("carGroupId", groupId);
        }
        return carDao.listSubFlagAndCarDtoByMachineType(map);
    }

//    @Override
//    public List<CarDto> getMachineNameAndImei(Collection imeis) {
//        if (CollectionUtils.isEmpty(imeis)) {
//            return Collections.emptyList();
//        }
//        Map<String,Object> params= new HashMap<>();
//        params.put("imeis",  StringUtil.getCollecToStringWithApostrophe(imeis));
//        return carDao.getMachineNameAndImei(params);
//    }

    @Override
    public List<TreeCar> getCarsByBaseCndition(CarGroupReq req) {
        List<Integer> machineTypeIds = new ArrayList<>();
        if (req.getMachineTypeId() != null) {
            machineTypeIds.add(req.getMachineTypeId());
        }
        if (StringUtil.isNotEmpty(req.getMachineTypeIds())) {
            machineTypeIds.addAll(StringUtil.getIntegerList(req.getMachineTypeIds()));
        }
        req.setMachineTypeId(null);
        Map<String, Object> map = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);
        map.put("machineTypeIds", machineTypeIds);
        return carDao.getCarsByBaseCndition(map);
    }

    @Override
    public List<TreeCar> getTopCarByMap(Integer top, Boolean isActive) {
        Map<String, Object> map = new HashMap<>();
        map.put("limitSize", top);
        map.put("active", isActive);
        return carDao.getTopCarByMap(map);
    }

    @Override
    public List<TreeCar> getTopVideoCarByMap(Integer top, String name) {
        Map<String, Object> map = new HashMap<>();
        map.put("limitSize", top);
        map.put("imei", name);
        map.put("name",name);
        return carDao.getTopVideoCarByMap(map);
    }

    @Override
    public List<CarBaseResDto> getUserNameByCarIds(List<Long> carIds) {
        Map<String, Object> map = new HashMap<>();
        map.put("carIds", StringUtil.getCollectToString(carIds));
        return carDao.getUserNameByCarIds(map);
    }

    @Override
    public List<CarBaseResDto> getUserNameByImeis(List<String> imeis) {
        Map<String, Object> map = new HashMap<>();
        map.put("imeis", StringUtil.getCollecToStringWithApostrophe(imeis));
        return carDao.getUserNameByImeis(map);
    }

    @Override
    public String getImeiByCarId(Long carId) {
        return carDao.getImeiByCarId(carId);
    }

    @Override
    public Long getCarIdByImei(String imei) {
        return carDao.getCarIdByImei(imei);
    }

    @Override
    public List<String> getImeisByCarIds(List<Long> carIds) {
        return carDao.getImeisByCarIds(carIds);
    }

    @Override
    public List<String> checkImeisByImeis(List<String> imeis) {
        return carDao.checkImeisByImeis(imeis);
    }

    @Override
    public List<Long> getCarIdsByImeis(List<String> imeis) {
        return carDao.getCarIdsByImeis(imeis);
    }

    @Override
    public List<Long> checkCarIdsByCarIds(List<Long> carIds) {
        return carDao.checkCarIdsByCarIds(carIds);
    }

    @Override
    public List<CarBaseResDto> getCarUserByCarIds(List<Long> carIds) {
        return carDao.getCarUserByCarIds(new HMapUtils().put("carIds", StringUtil.getCollectToString(carIds)));
    }

    @Override
    public List<CarBaseResDto> getCarDtoByCarIds(List<Long> carIds) {
        return carDao.getCarDtoByCarIds(carIds);
    }

    @Override
    public Long queryCarBaseTotal(Map<String, Object> map) {
        return carDao.queryCarBaseTotal(map);
    }

    @Override
    public List<CarBaseResDto> queryCarBasePage(Map<String, Object> params) {
        return carDao.queryCarBasePage(params);
    }

    @Override
    public List<CarBaseResDto> queryAllCarBase(Map<String, Object> params) {
        return carDao.queryAllCarBase(params);
    }

    @Override
    public List<TreeCar> queryByNameInUserType(TokenUser user, Boolean subFlag, String name, Long entId) {
        if (Objects.isNull(entId)) {
            entId = user.getEntId();
        }
        Map<String,Object> params= new HashMap<>(3);
        params.put("objId", entId);
        if(StringUtil.isNotBlank(name)&&!"null".equalsIgnoreCase(name)) {
            Optional<TokenUser> currentUser = UserContextHolder.getCurrentUser();
            String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(currentUser.map(tokenUser -> searchConfig.isSupportFuzzySearch(tokenUser)).orElse(true), name, null,"carNO", "machineName", "imei");
            params.put("likeSQL", likeSQL);
        }
        params.put("subFlag", Objects.nonNull(subFlag)&&subFlag?1:0);
        String parentLink = null;
        if (Objects.nonNull(subFlag)&&subFlag) {
            EnterpriseDto enterprise = enterpriseService.getBaseEntById(entId);
            Assert.notNull(enterprise, DetailedErrorType.DATA_NOT_EXISTS);
            parentLink = enterprise.getParentLink();
            params.put("parentLink", parentLink);
        }
        return carDao.queryBySubFlagAndNameInUserId(params);
    }

    @Override
    public List<TreeCar> queryByNameInUserTypeAndEntId(TokenUser user, Boolean subFlag, String name, Long entId) {
        return this.queryByNameInUserType(user, subFlag, name, entId);
    }

    @Override
    public void fillCarInfo(CarDto carDto, TokenUser user) {
        // 权限判断
        if (!userService.checkDeviceAuth(user, carDto.getCarId())){
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }

        //汽车金融特殊处理，返回所选客户类型
//        UserDto carUser = userService.getByUserId(carDto.getUserId());
        carDto.setUserType(user.getUserType());

        //加载超速告警开关和值
        CarAlarmSwitchDto carAlarmSwitch = carAlarmSwitchService.getByCarIdAndType(carDto.getCarId(), CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OVERSPEED);
        if (carAlarmSwitch == null) {
            carDto.setOverSpeedSwitch(false);
            carDto.setOverSpeedValue(Double.valueOf(CarAlarmSwitchConstant.CAR_ALARM_OVERSPEED_VALUE_DEFAULT));
        } else {
            carDto.setOverSpeedSwitch(carAlarmSwitch.getIsOpen());
            //判断是否是数字
            if (NumberUtils.isNumericzidai(carAlarmSwitch.getValue())) {
                carDto.setOverSpeedValue(Double.parseDouble(carAlarmSwitch.getValue()));
            } else {
                carDto.setOverSpeedValue(Double.valueOf(CarAlarmSwitchConstant.CAR_ALARM_OVERSPEED_VALUE_DEFAULT));
            }
        }

        //modify by xuejun on 2019-07-30
//        List<CarAlarmSwitchDto> carAlarmSwitches = carAlarmSwitchService.getByCarId(carDto.getCarId());
//        carDto.setCarAlarmSwitches(carAlarmSwitches);


        //modify by xuejun on 2019-07-30
        List<CarAlarmSwitchDto> carAlarmSwitches = carAlarmSwitchService.getByCarIdV2(carDto.getCarId());
        carDto.setCarAlarmSwitches(carAlarmSwitches);

        //是否是无线
        MachineType machineType = machineTypeService.getByMachineTypeId(carDto.getMachineType());
        if (machineType != null) {
            carDto.setWireless(machineType.getWireless());
            /** 获取设备类型归属：宠物，车辆，人 */
            Integer machineTypeId = machineType.getMachineTypeId();
            if (MachineTypeConstant.PET_TYPES.contains(machineTypeId)) {
                carDto.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_PET);
            } else {
                carDto.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_CAR);
            }
        }
    }

    @Override
    public String getDemoModifyExcelUrl(TokenUser userToken) {
        Long entId = userToken.getEntId();
        if (Objects.isNull(entId)) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        String fileName;
        if (SysConstant.PROFILE_ABROAD.equals(proFilesActive)) {
            fileName = SysConstant.JW_CAR_DEMO_MODIFY;
        } else {
            fileName = SysConstant.JN_CAR_DEMO_MODIFY;
        }
        if (EntType.DISTRIBUTOR.getValue().equals(userToken.getEntType())) {
            fileName += SysConstant.DISTRIBUTOR;
        } else if (EntType.SERVICE_PROVIDER.getValue().equals(userToken.getEntType())) {
            fileName += SysConstant.SERVICE_PROVIDER;
        } else {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }

        return DEMO_ACCESS_ENDPOINT + "file/" + fileName  + SysConstant.SUFFIX;
    }

    @Override
    public Map<String,List<CarInfoApi>> findByCarNo(CarInfoApiVo carInfoApiVo) {
        Map<String,List<CarInfoApi>> stringListMap=new HashMap<>();
        List<String> carNos=carInfoApiVo.getCarNos();
        Integer mapType=carInfoApiVo.getMapType();
        Map<String, String> carNoMap=redisService.getAll(carInfoApiVo.getUserId()+"imeiFrequently");
        if(carNoMap==null || carNoMap.size()==0){
            List<Long> allChildId = userService.getAllChildId(carInfoApiVo.getUserId());
            List<CarDto> carList=carDao.findByCarNo(CollUtil.join(allChildId, StrPool.COMMA));
            for (CarDto car:carList){
                carNoMap.put(car.getCarNO(),car.getImei());
            }
            redisService.setAll(carInfoApiVo.getUserId()+"imeiFrequently",carNoMap,60*60);
        }


        /**哈希id*/
        List<String> hashIds = new ArrayList<>();
        for (String carNo : carNos) {
            if(carNoMap.get(carNo)!=null){
                hashIds.add(RedisUtil.getTerHashId(carNoMap.get(carNo)));
            }
        }
        List<String> fieldList = new ArrayList<>();
        fieldList.add(RedisConstant.REDIS_TER_LAST_POS);
        fieldList.add(RedisConstant.REDIS_TER_ID);
        Map<String, Map<String, String>> result = new HashMap<>();
        int batchSize = 100;
        int totalSize = hashIds.size();
        int batch = (int) Math.ceil(totalSize * 1D / batchSize);
        for (int i = 0; i < batch; i++) {
            int startIndex = i * batchSize;
            int endIndex = (i + 1) * batchSize;
            if (endIndex > (totalSize - 1)) {
                endIndex = totalSize - 1;
            }
            result.putAll(redisService.getByHashIdsSlave(hashIds.subList(startIndex, endIndex + 1), fieldList));
        }

        if (result == null || result.size() == 0) {
            List<CarInfoApi> carInfoApiList2 = new ArrayList<>();
            for (String carNo:carNos) {
                CarInfoApi carInfoApi=new CarInfoApi();
                carInfoApi.setCarNo(carNo);
                carInfoApiList2.add(carInfoApi);
            }
            stringListMap.put("failure",carInfoApiList2);
            return stringListMap;
        }
        List<CarInfoApi> carInfoApiList1 = new ArrayList<>();
        List<CarInfoApi> carInfoApiList2 = new ArrayList<>();
        for (String carNo : carNos) {
            String imei=carNoMap.get(carNo);
            if(StringUtil.isNotBlank(imei)){
                Map<String, String> dataMap = result.get(RedisUtil.getTerHashId(imei));
                if (dataMap == null) {
                    log.warn("redis无车辆信息数据imei=" + imei);
                    continue;
                }
                CarInfoApi carInfoApi=new CarInfoApi();
                carInfoApi.setCarNo(carNo);
                String positionString = dataMap.get(RedisConstant.REDIS_TER_LAST_POS);
                if(StringUtil.isNotBlank(positionString)){
                    Position position = JSONObject.parseObject(positionString, Position.class);
                    /**校准*/
                    calibrateService.calPosition(position, mapType);
                    carInfoApi.setLat(position.getLat());
                    carInfoApi.setLon(position.getLon());
                    carInfoApi.setLatc(position.getLatc());
                    carInfoApi.setLonc(position.getLonc());
                    carInfoApi.setPointDt(position.getPointDt()!=null?DateTimeUtil.NumberToString(Long.valueOf(position.getPointDt())):null);
                }
                carInfoApiList1.add(carInfoApi);
            }else{
                CarInfoApi carInfoApi=new CarInfoApi();
                carInfoApi.setCarNo(carNo);
                carInfoApiList2.add(carInfoApi);
            }

        }
        stringListMap.put("succeed",carInfoApiList1);
        stringListMap.put("failure",carInfoApiList2);
        return stringListMap;
    }

    @Override
    public int selectDeviceType(String imei) {
        return carDao.selectDeviceType(imei);
    }

    /***
     * 处理请求导出的字段
     * @param tagTrans
     * @param exportParames
     */
    private void handleExportParameter(List<String> tagTrans, String exportParames) {
        if (StringUtil.isBlank(exportParames)) {
            return;
        }

        String[] requests = exportParames.split(",");
        Set<String> reqSet = new HashSet<>((int) (requests.length / 0.75) + 1);
        for (String s : requests) {
            reqSet.add(s);
        }
        if (reqSet.contains(ParameterConstant.Group_Name)) {
            tagTrans.add(ParameterConstant.Group_Name);
        }
        if (reqSet.contains(ParameterConstant.OverSpeed_Value)) {
            tagTrans.add(ParameterConstant.OverSpeed_Value);
        }
        if (reqSet.contains(ParameterConstant.Temperature)) {
            tagTrans.add(ParameterConstant.Temperature);
        }
        if (reqSet.contains(ParameterConstant.Fuel_Consumption)) {
            tagTrans.add(ParameterConstant.Fuel_Consumption);
        }
        //里程待定
        if (reqSet.contains(ParameterConstant.Mileage)) {
            tagTrans.add(ParameterConstant.Mileage);
        }
        if (reqSet.contains(ParameterConstant.Last_Position)) {
            tagTrans.add(ParameterConstant.Last_Position);
        }
    }

    /**
     * 统一处理高级搜索的条件组合
     *
     * @author saiuna
     * @Date: 2021/3/31  9:38
     */
    private Map<String, Object> getAndCheckComplexParams(CarListReq req, UserDto user) {
        //在线离线与未激活不能交叉， 优先在线或离线
        Integer status = req.getStatus();
        //方便前端统一条件
        if (status != null && status == 3) {
            req.setNoActive(Boolean.TRUE);
            req.setStatus(null);
        } else {
            req.setNoActive(null);
        }

        req.setUserId(user.getUserId());
        Map<String, Object> map = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);
        if (StringUtil.isEmpty(req.getOrderBy()) || CarSearchOrderEunm.DayMileage.getLabel().equals(req.getOrderBy())) {
            map.put("orderBy", "carId");
            map.put("asc", "asc");
        } else {
            map.put("orderBy", req.getOrderBy());
            map.put("asc", Objects.equals(true, req.getAsc()) ? "asc" : "desc");
        }

        Boolean subFlage = req.getSubFlage() == null ? Boolean.FALSE : req.getSubFlage();
        Long targetUserId = req.getTargetUserId();

        Integer expireType = req.getExpireType();
        if (expireType != null) {
            map.put("currentTime", DateTimeUtil.getNowTime());
        }
        if (req.getExpireTimeType() != null && req.getExpireStartTime()!=null && req.getExpireEndTime()!=null) {
            ValidatorUtils.validParmsOfTime(req.getExpireStartTime(), req.getExpireEndTime());
        }

        // TODO 修改用户层级查询逻辑及权限校验逻辑
        boolean isAdmin = user.getParentId().equals(UserConstant.ADMIN_PARENT_ID) || user.getUserType().equals(UserConstant.ACCOUNT_ADMIN);
        if (targetUserId != null && !targetUserId.equals(user.getUserId())) {
            if (!isAdmin) {
                authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_AGENT, targetUserId);
            }
            user = userService.getByUserId(targetUserId);
            if (user == null) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            isAdmin = user.getParentId().equals(UserConstant.ADMIN_PARENT_ID) || user.getUserType().equals(UserConstant.ACCOUNT_ADMIN);
        }

        map.put("userId", user.getUserId());
        map.put("isAdmin", isAdmin);

        //TODO 修改用户层级查询逻辑
        //目标用户 or 目标用户的下级
        if (subFlage) {
            List<Long> allChildId = userService.getAllChildId(user.getUserId());
            map.put("userIds", CollUtil.join(allChildId, StrPool.COMMA));
        }


        // TODO 修改为B/C端设备标识
        // C端服务状态
        if (Objects.nonNull(req.getClientServiceStatus())) {
            map.put("clientServiceStatus", req.getClientServiceStatus());
        }
        return map;
    }

    /**
     * 查找user的子节点
     * @param root
     * @param list
     * @return
     */
    @Deprecated
    private UserTree findChildren(UserTree root, List<User> list, Set<Long> userIdsSet) {
        List<UserTree> children = new ArrayList<>();
        Long userId = root.getUserId();
        for (User node : list) {
            if (node.getParentId().equals(root.getUserId())) {
                //递归调用
                children.add(findChildren(new UserTree(node.getUserId()), list, userIdsSet));
                userIdsSet.add(node.getUserId());
            }
        }
        root.setChildren(children);
        return root;
    }

    @Override
    @Deprecated
    public void handleTaskExport(CarTaskReq req, UserDto user) {
        //TODO 处理任务导出
        if (req.getAllFlage()) {
            handleAllCarExport(req);
        }

        List<String> baseInfoParams = CarBusinessUtil.getTaskBaseInfoParams();
        List<String> stateParams = CarBusinessUtil.getTaskCarStateParams();

        List<Long> baseParamIds = ListUtils.getNonRepeatLongList(req.getBaseParams());
        Collections.sort(baseParamIds);

        Assert.notEmptyCollect(baseParamIds, DetailedErrorType.PARAM_IS_NULL);
        if (baseParamIds.get(0) < 0 || baseParamIds.get(baseParamIds.size() - 1) > 9) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        List<Long> stateParamIds = ListUtils.getNonRepeatLongList(req.getStateParams());

        List<String> titles = new ArrayList<>(baseParamIds.size() + stateParamIds.size());
        List<String> baseTitle= CarBusinessUtil.getTaskBaseInfoTitle(baseParamIds);
        titles.addAll(baseTitle);

        List<String> stateTitle = CarBusinessUtil.getTaskStateTitle(stateParamIds);
        if (CollectionUtils.isNotEmpty(stateParamIds)) {
            if (stateParamIds.get(0) < 0 || stateParamIds.get(stateParamIds.size() - 1) > 9) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
            titles.addAll(stateTitle);
        }

        if (req.getTargetUserId() != null && !req.getTargetUserId().equals(user.getUserId())) {
            authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_AGENT, req.getTargetUserId(), user.getParentId());
        }

        //分批获取车辆
        Map<String, Object> params = new HashMap<>();

        if (req.getSubFlage()) {
            if (UserConstant.ACCOUNT_ADMIN.equals(user.getUserType())) {
                params.put("admin", Boolean.TRUE);
            } else {
                List<Long> allChildId = userService.getAllChildId(user.getUserId());
                params.put("userIds", CollUtil.join(allChildId, StrPool.COMMA));
            }
        } else {
            params.put("userId", user.getUserId());
        }
        params.put("active", req.getActive());

        Integer count = carDao.getCountByMap(params);
        if (count == 0) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        List<CarTaskDto> taskDtos = new ArrayList<>(count);
        //大于5000 则分批多线程获取
        Integer pageIndex = 1;
        if (count < 5000) {
            taskDtos.addAll(carDao.getAllTaskCarInfo(params));
        } else {
            //每次获取10000台
            TimeRangePageDto pageDto = new TimeRangePageDto(10000, 1);
            while (true) {
                pageDto.setPageIndex(pageIndex);
                pageIndex++;
                List<CarTaskDto> carByPage = getTaskCarByPage(params, pageDto);
                if (CollectionUtils.isEmpty(carByPage)) {
                    break;
                }
                taskDtos.addAll(carByPage);
            }
//			taskDtos = handleByMultiExecute(count, params);
        }
        List<Long> userIds = taskDtos.stream().distinct().map(CarTaskDto::getUserId).collect(toList());
        List<UserDto> userDtoList = userService.getByUserIdBatch(userIds);
        Map<Long, String> userIdMap = userDtoList.stream().collect(Collectors.toMap(UserDto::getUserId, UserDto::getName));
        taskDtos.forEach(val -> {
            String name = userIdMap.get(val.getUserId());
            val.setUserName(name);
        });

    }

    @Override
    public Integer getCountByMap(Map<String, Object> params) {
        return carDao.getCountByMap(params);
    }

    @Override
    public List<CarTaskDto> getTaskCarByPage(Map<String, Object> params, TimeRangePageDto page) {
        Map<String, Object> map = new HashMap<>();
        map.put("pageSize", page.getPageSize());
        map.put("offset", page.getOffset());
        params.putAll(map);
        return carDao.getTaskCarByPage(params);
    }

    @Override
    public List<CarTaskDto> getAllTaskCarInfo(Map<String, Object> params) {
        return carDao.getAllTaskCarInfo(params);
    }

    @Override
    public Integer getMachineTypeCount(List<Integer> machineTypes, Long userId, Integer userType, Boolean active, Boolean subFlag, Integer groupId) {
        Map<String, Object> map = new HashMap<>();
        map.put("machineTypeIds", machineTypes);
        map.put("active", active == null ? Boolean.TRUE : active);
        subFlag = subFlag == null ? Boolean.FALSE : subFlag;
        if (subFlag) {
            List<Long> allChildId = userService.getAllChildId(userId);
            map.put("userIds", CollUtil.join(allChildId, StrPool.COMMA));
        } else {
            map.put("userId", userId);
        }
        if (groupId != null && groupId >= 0) {
            map.put("carGroupId", groupId);
        }
        return carDao.getMachineTypeCount(map);
    }

    private List<CarTaskDto> handleByMultiExecute(Integer count, Map<String, Object> params) {
        List<CarTaskDto> result=new ArrayList<>();//返回结果
        int num = 10000;//每次查询的条数
        //需要查询的次数
        int times=count / num;
        if(count%num !=0) {
            times=times+1;
        }
        //开始查询的行数
        int bindex = 0;
        return new ArrayList<>();

    }

    /***
     * 处理所有任务
     * @param req
     */
    private void handleAllCarExport(CarTaskReq req) {
    }

    @Override
    public void sendServiceStateToTree(CarDto carDto) {
        int expired = CarStatusUtil.isExpired(carDto);
        if (expired == 1) {
            treeService.setNodeAttr(carDto.getCarId(), 1, 1);//过期
        } else if (expired == 0) {
            treeService.setNodeAttr(carDto.getCarId(), 1, 0);//正常
        }
    }

    @Override
    public Integer updateClientServiceStatus(ServiceStatusUpdateDTO serviceStatusUpdateDTO) {
        return carDao.updateClientServiceStatus(serviceStatusUpdateDTO);
    }

    @Override
    public Integer updateClientServiceStatusBatch(ServiceStatusUpdateDTO serviceStatusUpdateDTO) {
        return carDao.updateClientServiceStatusBatch(serviceStatusUpdateDTO);
    }

    @Override
    public Long getServiceUserIdByCarId(Long carId) {
        return carDao.getServiceUserIdByCarId(carId);
    }

    @Override
    public MonitorCar getMonitorCarByCarId(Long carId) {
        return carDao.getMonitorCarByCarId(carId);
    }

    @Override
    public List<MonitorCar> getMonitorCarsByCarIds(List<Long> carIds, Long carGroupId) {
        return carDao.getMonitorCarsByCarIds(CollUtil.join(carIds, StrPool.COMMA), carGroupId);
    }

    @Override
    public List<MonitorCar> getMonitorCarsByEntIdWithSub(TokenUser user, Long entId, Integer limitSize, Integer deviceType, String name) {
        List<Long> entIdListByEmployee = userService.getEntIdListByEmployee(user, entId);
        return carDao.getMonitorCarsByUserIdWithSub(entIdListByEmployee, limitSize, deviceType, name, searchConfig.isSupportFuzzySearch(user));
    }

    @Override
    public List<MonitorCar> getMonitorCarsByEntId(Long entId, Long carGroupId, Integer activeFlag, Integer limitSize, Integer deviceType, String name) {
        Optional<TokenUser> currentUser = UserContextHolder.getCurrentUser();
        return carDao.getMonitorCarsByEntId(entId, carGroupId, activeFlag, limitSize, deviceType, name, currentUser.map(tokenUser -> searchConfig.isSupportFuzzySearch(tokenUser)).orElse(true));
    }

    @Override
    public List<MonitorCar> getMonitorCarsByObjectType(Long objectId, Integer objectType, Long carGroupId, Integer activeFlag, Integer limitSize, Integer deviceType) {
        return carDao.getMonitorCarsByObjectType(objectId, objectType, carGroupId, activeFlag, limitSize, deviceType);
    }

    @Override
    public List<CarDto> getCarListByUserId(Long userId) {
        return carDao.getCarListByUserId(userId);
    }

    @Override
    public List<CarBase> getAllExpire() {
        return carDao.getAllExpire();
    }

    @Override
    public void updateServiceStateSingle(Long carId, Integer serviceState) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("carId", carId);
        params.put("serviceState", serviceState);
        carDao.updateServiceStateSingle(params);
    }

    @Override
    public Long getMaxCarId() {
        return carDao.getMaxCarId();
    }

    @Override
    public List<Long> getActiveCarIdsByRand(long begin, long end) {
        Map<String, Object> map = new HashMap<>(4);
        map.put("begin", begin);
        map.put("end", end);
        return carDao.getActiveCarIdsByRand(map);
    }

    @Override
    public List<CarCount> carAll(String startTime, String endTime) {
        Map<String, Object> params = new HashMap<>();
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        return carDao.carAll(params);
    }

    @Override
    public List<CarDto> getByImeiListActive(List<String> imeiList) {
        return carDao.getByImeiListActive(imeiList);
    }

    @Override
    public CarUserBase getBaseByCarId(Long carId) {
        return carDao.getBaseByCarId(carId);
    }

    @Override
    public Long findMaxCarId() {
        return carDao.queryMaxCarId();
    }

    @Override
    public List<RemoteCarFenceBoundGroupResDto> queryGroupBound(List<Long> carIds, String search) {
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        com.swd.ljdw.commons.pojo.ObjectDto objectDto = UserUtils.getObjectDto(tokenUser);
        Integer objectType = objectDto.getObjectType();
        Long objectId = objectDto.getObjectId();
        Map<String, Object> map = new HashMap<>();
        map.put("carIds", carIds);
        map.put("search", search);
        List<RemoteCarFenceBoundGroupResDto> resDtos = carDao.queryGroupBound(map);
        if(Objects.equals(objectType, ObjectTypeEnum.PERSONAL.getType())){
            if (CollectionUtils.isNotEmpty(resDtos)){
                Map<Long, RemoteCarFenceBoundGroupResDto> tempMap = countMap(resDtos, RemoteCarFenceBoundGroupResDto::getCarId);
                resDtos = new ArrayList<>(tempMap.values());
                for (RemoteCarFenceBoundGroupResDto resDto : resDtos) {
                    resDto.setName(tokenUser.getNickName());
                    resDto.setObjectId(objectId);
                }
            }
        } else if (Objects.equals(objectType, ObjectTypeEnum.DEPARTMENT.getType())){
            if (CollectionUtils.isNotEmpty(resDtos)){
                Map<Long, RemoteCarFenceBoundGroupResDto> tempMap = countMap(resDtos, RemoteCarFenceBoundGroupResDto::getDeptId);
                resDtos = new ArrayList<>(tempMap.values());
                for (RemoteCarFenceBoundGroupResDto resDto : resDtos) {
                    RemoteDepartmentDto department = departmentService.getDepartment(resDto.getDeptId());
                    resDto.setName(Objects.isNull(department) ? "" : department.getDeptName());
                    resDto.setObjectId(resDto.getDeptId());
                }
            }
        } else {
            if (CollectionUtils.isNotEmpty(resDtos)){
                Map<Long, RemoteCarFenceBoundGroupResDto> tempMap = countMap(resDtos, RemoteCarFenceBoundGroupResDto::getEntId);
                resDtos = new ArrayList<>(tempMap.values());
                for (RemoteCarFenceBoundGroupResDto resDto : resDtos) {
                    EnterpriseDto enterprise = enterpriseService.getEnterpriseById(resDto.getEntId());
                    resDto.setName(Objects.isNull(enterprise)?"":enterprise.getEntName());
                    resDto.setObjectId(resDto.getEntId());
                }
            }
        }
        return resDtos;
    }

    private static Map<Long, RemoteCarFenceBoundGroupResDto> countMap(List<RemoteCarFenceBoundGroupResDto> resDtos, Function<RemoteCarFenceBoundGroupResDto, Long> keyMapper) {
        return resDtos.stream()
                .collect(Collectors.toMap(keyMapper,
                    val -> {
                        val.setCarNum(1);
                        return val;
                    },
                    (oldVal, newVal) -> {
                        oldVal.setCarNum(oldVal.getCarNum() + 1);
                        return oldVal;
                    }));
    }

    @Override
    public List<RemoteCarResDto> getCarsByUserAndId(List<Long> carIds, Long userId, String search) {
        Map<String, Object> params = new HashMap<>();
        params.put("carIds", carIds);
        params.put("userId", userId);
        params.put("search", search);
        return carDao.getCarsByMap(params);
    }

    @Override
    public List<RemoteCarResDto> getCarsByObjectTypeAndId(List<Long> carIds, Long objectId, Integer objectType, String search) {
        Map<String, Object> params = new HashMap<>();
        params.put("carIds", carIds);
        params.put("objectId", objectId);
        params.put("objectType", objectType);
        params.put("search", search);
        return carDao.getCarsByObjectTypeAndId(params);
    }

    @Override
    public Integer getCarsByEntIdCount(List<Long> entIds, List<Long> inCarIds, List<Long> notInCarIds, Integer pageIndex, Integer pageSize) {
//        List<Long> userIds = userService.getAllChildId(userId);
        Map<String, Object> params = new HashMap<>();
        params.put("entIds", entIds);
        params.put("inCarIds", inCarIds);
        params.put("notInCarIds", notInCarIds);
        return carDao.getCarsByEntIdCount(params);
    }

    @Override
    public JsonResult<List<RemoteCarResDto>> getCarsByEntIdPage(RemoteCarsByDeptPageReqDto reqDto) {
        List<Long> childrenEntIds = enterpriseService.queryChildrenIdsByEntId(reqDto.getEntId(), true, true);
//        List<Long> deptIds = userService.getAllChildId(userId);
        Integer count = this.getCarsByEntIdCount(childrenEntIds, reqDto.getInCarIds(), reqDto.getNotInCarIds(), reqDto.getPageNO(), reqDto.getRowCount());
        Map<String, Object> params = new HashMap<>();
        params.put("entIds", childrenEntIds);
        params.put("inCarIds", reqDto.getInCarIds());
        params.put("notInCarIds", reqDto.getNotInCarIds());
        params.put("offset", (reqDto.getPageNO() - 1) * reqDto.getRowCount());
        params.put("pageSize", reqDto.getRowCount());
        List<RemoteCarResDto> list = count > 0 ? carDao.getCarsByEntIdPage(params):Collections.emptyList();
        return JsonResponseUtil.succ(list, count, reqDto.getPageNO(), reqDto.getRowCount());
    }

    @Override
    public List<Long> getCarAlarmCarIdsByUser(Long objectId, Integer objectType, String searchValue, Boolean includeChild, TokenUser tokenUser) {
        Integer userType = tokenUser.getUserType();
        includeChild = Optional.ofNullable(includeChild).orElse(Boolean.FALSE);
        Map<String, Object> carQueryParams = new HashMap<>();
        carQueryParams.put("searchValue", searchValue);
        List<Long> carIds = new ArrayList<>();
        if (userType.equals(UserConstant.USER_TYPE_CAR)) {
            carIds = new ArrayList<>();
            //车辆类型登录的userid为carid
            carIds.add(objectId);
        } else if (UserConstant.ACCOUNT_CLIENT_USER.equals(userType)) {
            // todo 这里是为了兼容C端v1.3版本拆分前的逻辑，服务拆分后暂不兼容
            //C端手机用户类型，carId是C端用户绑定的设备
//            carIds = carDao.getBoundCarIdsByCondition(carQueryParams);
        } else {
            //其他类型用户查询
            carQueryParams.put("objectType", objectType);
            if (includeChild) {
                // 包含下级
                List<Long> allChildId = Lists.newArrayList();
                List<EnterpriseDto> enterpriseDtos = enterpriseService.queryChildrenByEntId(tokenUser.getEntId(), true);
                if (CollectionUtils.isNotEmpty(enterpriseDtos)){
                    allChildId.addAll(enterpriseDtos.stream().map(EnterpriseDto::getEntId).collect(toList()));
                }
                if (allChildId.size() > BatchLimitConstant.MAX_COUNT_1000) {
                    List<List<Long>> partition = ListUtil.partition(allChildId, BatchLimitConstant.MAX_COUNT_1000);
                    for (List<Long> sub : partition) {
                        carQueryParams.put("objectIds", CollUtil.join(sub, StrPool.COMMA));
                        carIds.addAll(carDao.getCarIdsByUserIdAndKeywordIncludeParent(carQueryParams));
                    }
                } else {
                    carQueryParams.put("objectIds", CollUtil.join(allChildId, StrPool.COMMA));
                    carIds = carDao.getCarIdsByUserIdAndKeywordIncludeParent(carQueryParams);
                }
            } else {
                // 不包含下级
                carQueryParams.put("objectId", objectId);
                carIds = carDao.getCarIdsByObjectTypeAndKeyword(carQueryParams);
            }
        }
        return carIds;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleMachineActive(Car car) throws ParseException {
        CarDto carDB = carDao.getByImeiForActive(car.getImei());
        if(carDB==null) {
            log.error("handleMachineActive车辆不存在,imei={}",car.getImei());
            return;
        }
        if(carDB.getActiveTime()!=null) {
            log.warn("设备已激活，不做再次激活处理；{}", JSON.toJSONString(carDB));
            return;
        }
        LambdaQueryWrapper<SaasCarVersion> eq = Wrappers.lambdaQuery(SaasCarVersion.class)
                .eq(SaasCarVersion::getCarId, carDB.getCarId())
                .eq(SaasCarVersion::getDeleted, YesOrNoConstant.NO)
                .eq(SaasCarVersion::getStatus, 1);
        SaasCarVersion saasCarVersion = saasCarVersionService.getOne(eq);
        if (Objects.isNull(saasCarVersion)) {
            log.error("设备版本不存在，不做激活处理；{}", JSON.toJSONString(carDB));
            return;
        }

        Car carLog = new Car();
        BeanUtils.copyProperties(carDB, carLog);

        int[] ymdAmount = DateTimeUtil.diffYearMonthDay(carDB.getServiceTime(),carDB.getJoinTime());
        String serviceTimeNew = DateTimeUtil.addYearMonthDay(
                new SimpleDateFormat("yyyy-MM-dd 00:00:00").format(new Date()),ymdAmount);
        //超出终生时间，则置为终生时间
        if(DateTimeUtil.diffDays(CarConstant.lifeLongFreeTime, serviceTimeNew)<=0) {
            serviceTimeNew = CarConstant.lifeLongFreeTime;
        }

        carDB.setActiveTime(car.getActiveTime());
        carDB.setServiceTime(serviceTimeNew);
        carDB.setCustomExpireTime(serviceTimeNew);
        carDB.setServiceState(0);

        Map<String,Object> updateParams=new HashMap<String,Object>();
        updateParams.put("imei", carDB.getImei());
        updateParams.put("activeTime", carDB.getActiveTime());
        updateParams.put("serviceState", carDB.getServiceState());
        updateParams.put("serviceTime", carDB.getServiceTime());
        updateParams.put("customExpireTime", carDB.getCustomExpireTime());
        updateParams.put("updateTime", DateTimeUtil.getNowTime());
        saasCarVersion.setStatus(2);
        saasCarVersion.setUpdateTime(DateTimeUtil.getUTCDate());

        carDao.updateActiveTime(updateParams);
        saasCarVersionService.updateById(saasCarVersion);

        log.info("设备imei={};可用{}年{}月{}日;激活前状态{};激活时间={};欠费状态={};到期时间={}",
                carDB.getImei(), ymdAmount[0], ymdAmount[1], ymdAmount[2], JSON.toJSONString(carLog),
                carDB.getActiveTime(), carDB.getServiceState(), carDB.getServiceTime());

        redisService.set(RedisUtil.getTerHashId(carDB.getImei()), RedisConstant.REDIS_TER_ACTIVE_TIME, carDB.getActiveTime());
        mQProducer.sendCarLifeCycleEvent(new CarLifeCycleEventDto(CarLifeCycleEvent.ACTIVE, carDB.getCarId(), DateTimeUtil.dateTimeStringToUTC(carDB.getActiveTime())));
        //属于C端设备则延长原有功能项服务时间
        if (!Objects.equals(carDB.getClientServiceStatus(), 0)) {
            mQProducer.sendDataToClientServiceExtensionQueue(RocketMQConstant.TOPIC_CLIENT_SERVICE_EXTENSION, JSONObject.toJSONString(carDB));
        }
    }

    @Override
    public void handleMachineOnline(Car car) {
        String imei = car.getImei();
        String carId = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ID);
        if(StringUtil.isBlank(carId)) {
            log.error("handleMachineOnline车辆不存在,imei={}",car.getImei());
            return;
        }
        //更新最后位置表
        LastPos lastPos = new LastPos();
        String utcNow = DateTimeUtil.getUTCNowTime();
        lastPos.setImei(imei);
        lastPos.setPointType(0);
        lastPos.setLon(0.0D);
        lastPos.setLat(0.0D);
        lastPos.setAltitude(0);
        lastPos.setSpeed(0);
        lastPos.setDir(0);
        lastPos.setPointDt(utcNow);
        lastPos.setDataDt(utcNow);
        lastPos.setStatus("");
        lastPos.setAlarm("");
        lastPos.setExData("");
        lastPos.setRemark("");
        Position pos = positionRedisService.getPrePosition(imei);
        if(pos!=null) {
            BeanUtils.copyProperties(pos, lastPos, BeanUtil.getNullPropertyNames(pos));
        }
        String lastPkg = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_LAST_PKGDT);
        if(StringUtil.isBlank(lastPkg)) {
            lastPkg = System.currentTimeMillis()+"";
        }
        String dataDt = DateTimeUtil.getUTCNowTime(Long.parseLong(lastPkg));
        lastPos.setDataDt(dataDt);
        try {
            lastPositionService.modify(lastPos);
        } catch (Exception e) {
            log.error("handleMachineOnline tLastPos更新失败，数据{}",lastPos, e);
            throw new RuntimeException(e);
        }
        redisService.set(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ONLINE, "1");
        //
        carStatisticsService.updateFleetCarStatusById(imei, dataDt);
        log.info("设备imei:["+imei+"]已上线");
    }


//    /**
//     * 重试上线
//     * @param count 重试次数
//     * @author saiuna
//     * @Date: 2021/3/30  17:24
//     */
    private void rePutOnlineNodeAttr(Long carId, int count) {
        if (count > 0) {
            try {
                for (int i = 0; i < count; i++) {
                    TimeUnit.MILLISECONDS.sleep(100);
                    log.info("重试上线(树组件)异常, 设备编号 = {}, 正在重试第 {} 次", carId, i + 1);
                    TreeResult treeResult = treeService.putNodeAttr(carId, 0X1000000, 0x1000000);
                    if (treeResult.code == TreeResponseCode.TREE_OK) {
                        break;
                    }
                }
            } catch (InterruptedException e) {
                log.error("重试上线异常, 设备编号 = {}, 异常 e ={}", carId, e.getMessage());
            }
        }
    }

    @Override
    public void handleMachineOffline(Car car) {
        String imei = car.getImei();
        log.info("imei={}延迟离线处理设置online为0", imei);
        String carId = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ID);
        car.setCarId(Long.valueOf(carId));
        //更新最后位置表
        String dataDt = DateTimeUtil.getUTCNowTime();
        try {
            String lastPkg = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_LAST_PKGDT);
            if (StringUtil.isBlank(lastPkg)) {
                lastPkg = System.currentTimeMillis() + "";
            }
            dataDt = DateTimeUtil.getUTCNowTime(Long.parseLong(lastPkg));
        } catch (Exception e) {
            log.error("handleMachineOffline获取最后位置数据失败,使用当前时间,设备imei={}",imei, e);
        }
        lastPositionService.offlineUpdate(imei, dataDt);

        //设置离线状态和离线状态变更时间，车队使用
        redisService.set(RedisUtil.getTerHashId(imei), RedisConstant.CONTINUOUS_STATE, FleetStatusTypeConstants.OFFLINE_CAR);
        redisService.set(RedisUtil.getTerHashId(imei), RedisConstant.CONTINUOUS_STATE_CHANGE_TIME, DateTimeUtil.getUTCNowTime());
        // 保存车队状态统计
        saveFleetCarStatusSta(car, imei, dataDt);

        //离线告警
        handleOfflineAlarm(car, dataDt);
        log.info("设备imei:["+imei+"]已离线");
    }

    private void saveFleetCarStatusSta(Car car, String imei, String dataDt) {
        boolean isExist = redisService.isMember(RedisConstant.FLEET_CAR_IMEI_CACHE_KEY, imei);
        // 不是车队设备，不做保存
        if (!isExist){
            LogUtil.debug("非车队设备，无需记录车队状态");
            return;
        }
        StringJoiner location = new StringJoiner("|");
        String posStr = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_LAST_POS);
        if (StringUtil.isNotBlank(posStr)){
            Position position = JSON.parseObject(posStr, Position.class);
            if (position.getLat() != null && position.getLon() != null) {
                location.add(position.getLon() + "," + position.getLat())
                        .add(position.getLon() + "," + position.getLat());
            }
        }
        carStatisticsService.saveFleetCarStatusById(car, location.toString(), dataDt);
    }

    private void handleOfflineAlarm(Car car, String offlineTime) {
        Map<Integer, CarAlarmSwitch> carAlarmSwitchMap = getCarAlarmSwitch(car);
        //单车总开关
        boolean carAlarmAllOpen = carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ALL).getIsOpen();
        if (!carAlarmAllOpen) {
            return;
        }
        //开关关闭
        Integer delayMinutes = 0;
        if (carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OFFLINE) == null
                || !carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OFFLINE).getIsOpen()) {
            return;
        }else {
            //获取告警值
            String value = carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OFFLINE).getValue();
            if(StringUtil.isBlank(value) || "0".equals(value)) {
                delayMinutes = 0;
            }else {
                delayMinutes = Integer.parseInt(value);
            }
        }
        //触发离线告警
        if(delayMinutes == 0) {
            String prePosStr = redisService.get(RedisUtil.getTerHashId(car.getImei()), RedisConstant.REDIS_TER_LAST_POS);
            if (StringUtil.isNotBlank(prePosStr)) {
                Position pos = JSONObject.parseObject(prePosStr, Position.class);
                //0723 修改报警时间与推送时间一致
                String nowTime = DateTimeUtil.getUTCNowTime();
                pos.setAlarmTime(nowTime);
                pos.setAlarm(AlarmTypeConstant.ALARM_TYPE_OFFLINE + "");
                pos.setFilterValidAlarm(":" + AlarmTypeConstant.ALARM_TYPE_OFFLINE);
                mQProducer.sendDataToAlarmQueue(RocketMQConstant.TOPIC_ALARM, pos);
            }
        }

    }

    private Map<Integer,CarAlarmSwitch> getCarAlarmSwitch(Car car) {
        String carSwitchesString = redisService.get(RedisUtil.getTerHashId(car.getImei()), RedisConstant.REDIS_TER_ALARM);

        List<CarAlarmSwitch> carAlarmSwitchList = new ArrayList<>(0);
        if(StringUtil.isNotBlank(carSwitchesString)) {//初始化状态redis中没有值
            carAlarmSwitchList = JSONArray.parseArray(carSwitchesString, CarAlarmSwitch.class);
        }

        Map<Integer,CarAlarmSwitch> carAlarmSwitchMap = new HashMap<>();
        //构造默认值
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ALL, new CarAlarmSwitch(car.getCarId(), CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ALL, true, ""));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OVERSPEED, new CarAlarmSwitch(car.getCarId(), CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OVERSPEED, false, ""));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ACC_OPEN, new CarAlarmSwitch(car.getCarId(), CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ACC_OPEN, false, ""));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ACC_CLOSE, new CarAlarmSwitch(car.getCarId(), CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ACC_CLOSE, false, ""));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OFFLINE, new CarAlarmSwitch(car.getCarId(), CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OFFLINE, false, ""));

        carAlarmSwitchMap.put(CarAlarmSwitchConstant.ALARM_TYPE_OVER_LOAD, new CarAlarmSwitch(car.getCarId(), CarAlarmSwitchConstant.ALARM_TYPE_OVER_LOAD, false, ""));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.ALARM_TYPE_NO_LOAD, new CarAlarmSwitch(car.getCarId(), CarAlarmSwitchConstant.ALARM_TYPE_NO_LOAD, false, ""));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.LOAD_MAIN_SWITCH, new CarAlarmSwitch(car.getCarId(), CarAlarmSwitchConstant.ALARM_TYPE_NO_LOAD, false, ""));
        //用户自定义值
        for(CarAlarmSwitch carAlarmSwitch:carAlarmSwitchList) {
            carAlarmSwitchMap.put(carAlarmSwitch.getType(), carAlarmSwitch);
        }
        return carAlarmSwitchMap;
    }

    @Override
    public void updateOnline2Tree(){
        Set<ZSetOperations.TypedTuple<String>> tuples = redisService.getAllWithScore(RedisConstant.OFFLINE_SET);
        //无数据处理则退出
        if(tuples==null||tuples.size()==0) {
            log.info("无在线设备需要处理===>>>");
            return;
        }
        long currentTimeLong = System.currentTimeMillis();
        boolean calcFlag = true;
        for(ZSetOperations.TypedTuple<String> tuple:tuples) {
            String imei = tuple.getValue();
            if(calcFlag) {
                long offlineTimeLong = tuple.getScore().longValue();
                long intervalMin = (currentTimeLong - offlineTimeLong)/60000;
                //离线设备跳过
                if(intervalMin>=0) {
                    continue;
                }
                //8-9-10排序，最近的没离线后续没必要计算
                calcFlag = false;
            }
            List<String> hashKeys = new ArrayList<>();
            hashKeys.add(RedisConstant.REDIS_TER_GATE_QUEUE);
            hashKeys.add(RedisConstant.REDIS_TER_ID);
            Map<String, String> resMap = redisService.multiGet(RedisUtil.getTerHashId(imei), hashKeys);
            String carId = resMap.get(RedisConstant.REDIS_TER_ID);
            String queueKey = resMap.get(RedisConstant.REDIS_TER_GATE_QUEUE);
            //设备已删除；设备从新网关转移到旧网关
            if(StringUtil.isBlank(carId)|| StringUtil.isBlank(queueKey) ||queueKey.startsWith("single.")) {
                redisService.zrem(RedisConstant.OFFLINE_SET, imei);
                continue;
            }

//			String carId = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ID);
            try {
                TreeResult result = treeService.putNodeAttr(Long.parseLong(carId), 0X1000000, 0x1000000);
                if (result.code != TreeResponseCode.TREE_OK) {
                    //重试 3 次
                    rePutOnlineNodeAttr(Long.parseLong(carId), 3);
                }
            } catch (Exception e) {
                log.error("设备imei:["+imei+"]更新在线统计失败",e);
                continue;
            }
        }
    }

    @Override
    public List<Car> getActiveCarIdsLimitSize(Long carId, String activeTime, Integer size) {
        return carDao.getActiveCarIdsLimitSize(carId, activeTime, size);
    }

    @Override
    public List<Long> getActiveCarIdByImeiEnd(String imeiEnd) {
        return carDao.getActiveCarIdByImeiEnd(imeiEnd);
    }


    @Override
    public String getImportExcelUrl() {
        String fileName;
        String url;
        if(SysConstant.PROFILE_ABROAD.equals(proFilesActive)){
            fileName = SysConstant.DEMO_ICCID_MSG_EN;
        }else  {
            fileName = SysConstant.DEMO_ICCID_MSG_CN;
        }

        if(SysConstant.PROFILE_TEST.equals(proFilesActive)){
            url = testOssAccessEndpoint;
        }else {
            url = DEMO_ACCESS_ENDPOINT;
        }
        return url + "file/" + fileName;
    }
    @Override
    public String improtExcel(MultipartFile file, TokenUser user) throws IOException {
        LogUtil.info("------------improtExcel iccid start");
        List<CarIccidExcelVO> carIccidExcelVOS = null;

        try {
            // 解析excel
            carIccidExcelVOS = readExcel(file, CarIccidExcelVO.class);
        }catch (RuntimeException e1){
            throw new BaseException(AbbreviatedErrorType.UPLOAD_FILE_ERROR);
        } catch (IOException e) {
            throw new BaseException(SourceErrorType.SERVICE);
        }
        if(CollectionUtils.isEmpty(carIccidExcelVOS)){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if((CollectionUtils.isNotEmpty(carIccidExcelVOS) && carIccidExcelVOS.size()> 500)){
            throw new BaseException(DetailedErrorType.PARAM_COUNT_ERROR);
        }

        AtomicBoolean res = new AtomicBoolean(true);
        carIccidExcelVOS.stream().forEach(e->{
            if(StringUtil.isEmpty(e.getIccid())){
                res.set(false);
                e.setRes(CarBatchConstant.ICCID_NULL);
                return;
            }

            if(StringUtil.isEmpty(e.getImei())){
                res.set(false);
                e.setRes(CarBatchConstant.IMEI_NULL);
                return;
            }
            CarDto car = carDao.getByImei(e.getImei());
            if(car == null){
                res.set(false);
                e.setRes(CarBatchConstant.IMEI_WEB_NULL);
                return;
            }
            if(StringUtil.isNotEmpty(car.getIccid())){
                res.set(false);
                e.setRes(CarBatchConstant.IMEI_ICCID_EXIST);
                return;
            }
            car.setIccid(e.getIccid());
            carDao.update(car);
            redisService.set(RedisUtil.getTerHashId(e.getImei()),RedisConstant.REDIS_TER_ICCID, e.getIccid());
            e.setRes(CarBatchConstant.SUCCESS);
        });
        if(res.get()){
            return "";
        }else {
            String sheetName = "IMEI关联ICCID情况表格_"+dateTimeToString(new Date());
            String filePath =filePathConfig.getAnnexFile()+AttachFileConstant.CAR_FILE_PATH+ File.separator+DateTimeUtil.getNowTimeyyyyMMdd()+File.separator+ sheetName+".xlsx";
            EasyExcelUtils.writeExcel(filePath, sheetName, carIccidExcelVOS, CarIccidExcelVO.class);
            StringJoiner objectName = new StringJoiner("/")
                    .add("attachFile")
                    .add(DateTimeUtil.getNowTimeyyyyMMdd())
                    .add(sheetName+".xlsx");
            return AliOSSUtil.upload(FileUtil.getInputStream(filePath), objectName.toString(), false);
        }
    }

    public static String dateTimeToString(Date d) {
        SimpleDateFormat s = new SimpleDateFormat("yyyy_MM_dd_HH_mm_ss");
        return s.format(d);
    }
    public static <T> List<T> readExcel(MultipartFile file, Class<T> clazz) throws IOException {
        List<T> dataList = new ArrayList<>();

        // 获取上传文件的输入流
        InputStream inputStream = file.getInputStream();

        // EasyExcel读取Excel文件
        EasyExcel.read(inputStream, clazz, new AnalysisEventListener<T>() {
            @Override
            public void invoke(T data, AnalysisContext context) {
                // 每次读取一行数据时调用，将数据添加到List中
                dataList.add(data);
            }

            @Override
            public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
                if(headMap.size() != 2 || !"IMEI".equals(headMap.get(0)) || !"ICCID".equals(headMap.get(1))){
                    throw new RuntimeException("表头错误");
                }
                super.invokeHeadMap(headMap, context);
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
                // 读取完成后的操作，可以在这里进行一些后续处理
            }
        }).sheet().doRead();
        // 关闭输入流
        inputStream.close();
        return dataList;
    }

    @Override
    @Deprecated
    public List<RemoteCarStatisticResDto> statisticByDepartment(List<Long> deptIdList) {
        return carDao.statisticByDepartment(deptIdList);
    }

    @Override
    public Boolean hasDevice(Long deptId) {
        return Objects.equals(carDao.hasDevice(deptId), Boolean.TRUE);
    }

    @Override
    public List<EnterpriseDeviceCountResDto> getEnterpriseDeviceCount(List<Long> entIdList) {
        return this.deviceCountByEntId(entIdList);
    }
    
    @Override
    public List<EnterpriseDeviceCountResDto> getEnterpriseDeviceAllCount() {
        return this.deviceCountByEntId(null);
    }


    private List<EnterpriseDeviceCountResDto> deviceCountByEntId(List<Long> reqEntIdList) {
        String utcNowTime = DateTimeUtil.getUTCNowTime(DateTimeUtil.GENERAL_FORMAT);
        // 1. 并行执行异步查询
        CompletableFuture<List<EnterpriseDeviceCountResDto>> deviceCountFuture = CompletableFuture.supplyAsync(
                () -> carDao.getEnterpriseDeviceCount(reqEntIdList), monitorThreadPool);

        CompletableFuture<List<EnterpriseDeviceCountResDto>> customExpireDeviceCountFuture = CompletableFuture.supplyAsync(
                () -> carDao.getCustomExpireDeviceCounts(reqEntIdList, utcNowTime), monitorThreadPool);

        CompletableFuture<List<EnterpriseDeviceCountResDto>> serviceExpireDeviceCountFuture = CompletableFuture.supplyAsync(
                () -> carDao.getServiceExpireDeviceCounts(reqEntIdList, utcNowTime), monitorThreadPool);

        CompletableFuture<List<EnterpriseDeviceCountResDto>> allExpireDeviceCountFuture = CompletableFuture.supplyAsync(
                () -> carDao.getAllExpireDeviceCounts(reqEntIdList, utcNowTime), monitorThreadPool);

        // 2. 等待所有任务完成（带超时）
        CompletableFuture<Void> allSteps = CompletableFuture.allOf(
                deviceCountFuture,
                customExpireDeviceCountFuture,
                serviceExpireDeviceCountFuture,
                allExpireDeviceCountFuture
        );

        try {
            allSteps.get(5, TimeUnit.SECONDS); // 总等待时间不超过 5 秒
        } catch (Exception e) {
            log.warn("CompletableFuture 执行超时或出错", e);
        }

        // 3. 获取每个 Future 的结果，失败则返回空列表兜底
        List<EnterpriseDeviceCountResDto> deviceCountList = deviceCountFuture.exceptionally(ex -> Collections.emptyList()).join();
        List<EnterpriseDeviceCountResDto> customExpireList = customExpireDeviceCountFuture.exceptionally(ex -> Collections.emptyList()).join();
        List<EnterpriseDeviceCountResDto> serviceExpireList = serviceExpireDeviceCountFuture.exceptionally(ex -> Collections.emptyList()).join();
        List<EnterpriseDeviceCountResDto> allExpireList = allExpireDeviceCountFuture.exceptionally(ex -> Collections.emptyList()).join();

        // 4. 将 List 转换为 Map，提升查找效率
        Map<Long, EnterpriseDeviceCountResDto> result = new HashMap<>();

        // 辅助方法：将 list 数据合并到 result 中
        mergeToResultMap(result, deviceCountList, (target, source) -> {
                target.setDeviceCount(source.getDeviceCount());
                target.setVideoDeviceCount(source.getVideoDeviceCount());
        });
        mergeToResultMap(result, customExpireList, (target, source) -> {
            target.setCustomExpireDeviceCount(source.getCustomExpireDeviceCount());
            target.setCustom7DayExpireDeviceCount(source.getCustom7DayExpireDeviceCount());
            target.setCustom30DayExpireDeviceCount(source.getCustom30DayExpireDeviceCount());
        });
        mergeToResultMap(result, serviceExpireList, (target, source) -> {
            target.setServiceExpireDeviceCount(source.getServiceExpireDeviceCount());
            target.setService7DayExpireDeviceCount(source.getService7DayExpireDeviceCount());
            target.setService30DayExpireDeviceCount(source.getService30DayExpireDeviceCount());
        });
        mergeToResultMap(result, allExpireList, (target, source) -> {
            target.setAllExpireDeviceCount(source.getAllExpireDeviceCount());
            target.setAll7DayExpireDeviceCount(source.getAll7DayExpireDeviceCount());
            target.setAll30DayExpireDeviceCount(source.getAll30DayExpireDeviceCount());
        });

        return new ArrayList<>(result.values());
    }

    /**
     * 将 list 中的数据合并到 resultMap 中
     */
    private void mergeToResultMap(Map<Long, EnterpriseDeviceCountResDto> resultMap,
                                  List<EnterpriseDeviceCountResDto> list,
                                  BiConsumer<EnterpriseDeviceCountResDto, EnterpriseDeviceCountResDto> merger) {
        if (list != null) {
            for (EnterpriseDeviceCountResDto dto : list) {
                resultMap.computeIfAbsent(dto.getEntId(), k -> new EnterpriseDeviceCountResDto(
                        dto.getEntId(), 0, 0, 0,
                        0, 0, 0, 0,
                        0, 0, 0, 0
                ));
                merger.accept(resultMap.get(dto.getEntId()), dto);
            }
        }
    }


    @Override
    public StatisticEnterpriseDeviceCount statisticEnterpriseDeviceCount(TokenUser tokenUser, Long entId) {
        // TODO 权限校验
        // 查询缓存数据
        String carStatusStatHashKey = RedisUtil.getCarStatusStatHashKey(entId);
        String sassEntTreeKey = RedisConstant.getSassEntTreeKey(entId);

//        String carStatusStatCache = redisService.get(carStatusStatHashKey,RedisConstant.CAR_STAT_SUB_FLAG_YES);
//        String sassEntTreeKeyCache = redisService.get(sassEntTreeKey, String.valueOf(entId));

        Map<String, String> stringStringMap = redisService.hGetMultiplePipeline(carStatusStatHashKey, RedisConstant.CAR_STAT_SUB_FLAG_YES,
                sassEntTreeKey, String.valueOf(entId));
        String carStatusStatCache = stringStringMap.get(carStatusStatHashKey);
        String sassEntTreeKeyCache = stringStringMap.get(sassEntTreeKey);

        if (StringUtil.isNotBlank(carStatusStatCache)){
            StatisticEnterpriseDeviceCount carStatusStatCount = JSONObject.parseObject(carStatusStatCache, StatisticEnterpriseDeviceCount.class);
            try {
                if (StringUtil.isNotBlank(sassEntTreeKeyCache)) {
                    EnterpriseTreeResDto sassEntTreeKeyMap = JSON.parseObject(sassEntTreeKeyCache, EnterpriseTreeResDto.class);
                    EnterpriseDeviceCountResDto empEntDeviceResDto = sassEntTreeKeyMap.getEmpEntDeviceResDto();
                    if (Objects.nonNull(sassEntTreeKeyMap) && Objects.nonNull(empEntDeviceResDto)){
                        Integer stockQuantity = sassEntTreeKeyMap.getDeviceCount();
                        Integer allDeviceCount = sassEntTreeKeyMap.getAllDeviceCount();
//                        Integer allCount = empEntDeviceResDto.getDeviceCount();
                        carStatusStatCount.setStock(stockQuantity);
                        carStatusStatCount.setRestock(allDeviceCount);
                    }
                }
            } catch (Exception e) {
                log.error("statisticEnterpriseDeviceCount error", e);
            }
            return carStatusStatCount;
        }

        EnterpriseDto enterprise = enterpriseService.getEnterpriseById(entId);
        if (Objects.isNull(enterprise)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        String parentLink = enterprise.getParentLink();
        // 进货-所有 库存-直属 未用-activeTime为NUll 到期-serviceState为1或2 在线-online为3 离线-online为4
        StatisticEnterpriseDeviceCount resDto = new StatisticEnterpriseDeviceCount();

        CompletableFuture<Integer> notUsedCountFuture = CompletableFuture.supplyAsync(
                () -> carDao.getEnterpriseNotUsedCount(parentLink), monitorThreadPool);
//        int expiredCount = getExpireCarCountForSaasV2(parentLink, true);
        CompletableFuture<Integer> expiredCountFuture = CompletableFuture.supplyAsync(
                () -> carDao.getEnterpriseExpiredCount(parentLink), monitorThreadPool);
//        int expiringCount = getExpireCarCountForSaasV2(parentLink, false);
        CompletableFuture<Integer> onlineCountFuture = CompletableFuture.supplyAsync(
                () -> carDao.getEnterpriseOnlineCount(parentLink), monitorThreadPool);
        CompletableFuture<Integer> offlineCountFuture = CompletableFuture.supplyAsync(
                () -> carDao.getEnterpriseOfflineCount(parentLink), monitorThreadPool);
        CompletableFuture<Integer> countStockAndRestockFuture = CompletableFuture.supplyAsync(
                () -> this.countStockAndRestock(parentLink, resDto, entId), monitorThreadPool);

        CompletableFuture<Void> allSteps = CompletableFuture.allOf(
                notUsedCountFuture, expiredCountFuture, onlineCountFuture, offlineCountFuture, countStockAndRestockFuture);

        Integer notUsedCount = 0;
        Integer expiredCount = 0;
        Integer onlineCount = 0;
        Integer offlineCount = 0;
        Integer restorck = 0;
        try {
            // 等待所有步骤完成
            allSteps.get();

            // 获取每个步骤的结果
            notUsedCount = notUsedCountFuture.get();
            expiredCount = expiredCountFuture.get();
            onlineCount = onlineCountFuture.get();
            offlineCount = offlineCountFuture.get();
            restorck = countStockAndRestockFuture.get();

            //        Integer notUsedCount = carDao.getEnterpriseNotUsedCount(parentLink);
            resDto.setNotUsed(Objects.isNull(notUsedCount) ? 0 : notUsedCount);
//        Integer expiredCount = carDao.getEnterpriseExpiredCount(parentLink);
            resDto.setExpired(Objects.isNull(expiredCount) ? 0 : expiredCount);
//        Integer onlineCount = carDao.getEnterpriseOnlineCount(parentLink);
            resDto.setOnline(Objects.isNull(onlineCount) ? 0 : onlineCount);
            resDto.setOffline(Objects.isNull(offlineCount) ? 0 : offlineCount);
            resDto.setStock(Objects.isNull(resDto.getStock()) ? 0 : resDto.getStock());
            resDto.setRestock(restorck);
        } catch (Exception e) {
            log.error("statisticEnterpriseDeviceCount error", e);
        }

        // 体验账号显示固定数据
        if (Objects.equals(RoleConstant.Role.TOB_EXPERIENCE_ACCOUNT.getRoleId(), tokenUser.getRoleId()) && ObjectUtil.isNotEmpty(resDto)) {
            int allCount = resDto.getRestock() - resDto.getNotUsed();
            int i = allCount / 7;
            resDto.setOnline(allCount - i);
            resDto.setOffline(i);
        }

        try {
            if (StringUtil.isNotBlank(sassEntTreeKeyCache)) {
                EnterpriseTreeResDto sassEntTreeKeyMap = JSON.parseObject(sassEntTreeKeyCache, EnterpriseTreeResDto.class);
                EnterpriseDeviceCountResDto empEntDeviceResDto = sassEntTreeKeyMap.getEmpEntDeviceResDto();
                if (Objects.nonNull(sassEntTreeKeyMap) && Objects.nonNull(empEntDeviceResDto)){
                    Integer stockQuantity = sassEntTreeKeyMap.getDeviceCount();
                    Integer allCount = sassEntTreeKeyMap.getAllDeviceCount();
                    resDto.setStock(stockQuantity);
                    resDto.setRestock(allCount);
                }
            }
        } catch (Exception e) {
           log.error("statisticEnterpriseDeviceCount error", e);
        }
        // 保存缓存
        redisService.set(carStatusStatHashKey, RedisConstant.CAR_STAT_SUB_FLAG_YES, JSONObject.toJSONString(resDto));
        redisService.expire(carStatusStatHashKey, 30, TimeUnit.MINUTES);
        return resDto;
    }


    private StatisticEnterpriseDeviceCount statisticEnterpriseDeviceCountV2(TokenUser tokenUser, Long entId) {
        // TODO 权限校验
        // 查询缓存数据
        String carStatusStatHashKey = RedisUtil.getCarStatusStatHashKey(entId);
        String sassEntTreeKey = RedisConstant.getSassEntTreeKey(entId);

        Map<String, String> stringStringMap = redisService.hGetMultiplePipeline(carStatusStatHashKey, RedisConstant.CAR_STAT_SUB_FLAG_YES,
                sassEntTreeKey, String.valueOf(entId));
        String carStatusStatCache = stringStringMap.get(carStatusStatHashKey);
        String sassEntTreeKeyCache = stringStringMap.get(sassEntTreeKey);

        if (StringUtil.isNotBlank(carStatusStatCache)){
            StatisticEnterpriseDeviceCount carStatusStatCount = JSONObject.parseObject(carStatusStatCache, StatisticEnterpriseDeviceCount.class);
            if (StringUtil.isNotBlank(sassEntTreeKeyCache)) {
                EnterpriseTreeResDto sassEntTreeKeyMap = JSON.parseObject(sassEntTreeKeyCache, EnterpriseTreeResDto.class);
                Integer allDeviceCount = sassEntTreeKeyMap.getAllDeviceCount();
                carStatusStatCount.setRestock(allDeviceCount);
            }
            return carStatusStatCount;
        }

        EnterpriseDto enterprise = enterpriseService.getEnterpriseById(entId);
        if (Objects.isNull(enterprise)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        String parentLink = enterprise.getParentLink();
        // 进货-所有 库存-直属 未用-activeTime为NUll 到期-serviceState为1或2 在线-online为3 离线-online为4
        StatisticEnterpriseDeviceCount resDto = new StatisticEnterpriseDeviceCount();

        CompletableFuture<Integer> notUsedCountFuture = CompletableFuture.supplyAsync(
                () -> carDao.getEnterpriseNotUsedCount(parentLink), monitorThreadPool);
        CompletableFuture<Integer> expiredCountFuture = CompletableFuture.supplyAsync(
                () -> carDao.getEnterpriseExpiredCount(parentLink), monitorThreadPool);
        CompletableFuture<Integer> onlineCountFuture = CompletableFuture.supplyAsync(
                () -> carDao.getEnterpriseOnlineCount(parentLink), monitorThreadPool);
        CompletableFuture<Integer> offlineCountFuture = CompletableFuture.supplyAsync(
                () -> carDao.getEnterpriseOfflineCount(parentLink), monitorThreadPool);

        CompletableFuture<Void> allSteps = CompletableFuture.allOf(
                notUsedCountFuture, expiredCountFuture, onlineCountFuture, offlineCountFuture);

        Integer notUsedCount = 0;
        Integer expiredCount = 0;
        Integer onlineCount = 0;
        Integer offlineCount = 0;
        Integer restorck = 0;
        if (StringUtil.isNotBlank(sassEntTreeKeyCache)) {
            EnterpriseTreeResDto sassEntTreeKeyMap = JSON.parseObject(sassEntTreeKeyCache, EnterpriseTreeResDto.class);
            if (Objects.nonNull(sassEntTreeKeyMap)){
                restorck = sassEntTreeKeyMap.getAllDeviceCount();
            }
        }
        try {
            // 等待所有步骤完成
            allSteps.get();

            // 获取每个步骤的结果
            notUsedCount = notUsedCountFuture.get();
            expiredCount = expiredCountFuture.get();
            onlineCount = onlineCountFuture.get();
            offlineCount = offlineCountFuture.get();

            resDto.setNotUsed(Objects.isNull(notUsedCount) ? 0 : notUsedCount);
            resDto.setExpired(Objects.isNull(expiredCount) ? 0 : expiredCount);
            resDto.setOnline(Objects.isNull(onlineCount) ? 0 : onlineCount);
            resDto.setOffline(Objects.isNull(offlineCount) ? 0 : offlineCount);
            resDto.setStock(Objects.isNull(resDto.getStock()) ? 0 : resDto.getStock());
            resDto.setRestock(restorck);
        } catch (Exception e) {
            log.error("statisticEnterpriseDeviceCount error", e);
        }

        // 体验账号显示固定数据
        if (Objects.equals(RoleConstant.Role.TOB_EXPERIENCE_ACCOUNT.getRoleId(), tokenUser.getRoleId()) && ObjectUtil.isNotEmpty(resDto)) {
            int allCount = resDto.getRestock() - resDto.getNotUsed();
            int i = allCount / 7;
            resDto.setOnline(allCount - i);
            resDto.setOffline(i);
        }

        if (StringUtil.isNotBlank(sassEntTreeKeyCache)) {
            EnterpriseTreeResDto sassEntTreeKeyMap = JSON.parseObject(sassEntTreeKeyCache, EnterpriseTreeResDto.class);
            Integer allCount = sassEntTreeKeyMap.getAllDeviceCount();
            resDto.setRestock(allCount);
        }
        // 保存缓存
        redisService.set(carStatusStatHashKey, RedisConstant.CAR_STAT_SUB_FLAG_YES, JSONObject.toJSONString(resDto));
        redisService.expire(carStatusStatHashKey, 30, TimeUnit.MINUTES);
        return resDto;
    }

    private Integer countStockAndRestock(String parentLink, StatisticEnterpriseDeviceCount resDto, Long entId){
        List<EntStockCountDto> endIdCountMap = carDao.getEnterpriseStockCount(parentLink);
        int restorck = 0;
        for (EntStockCountDto entStockCountDto : endIdCountMap) {
            int stockCount = Objects.isNull(entStockCountDto.getStockCount()) ? 0 : entStockCountDto.getStockCount();
            if (Objects.equals(entStockCountDto.getEntId(), entId)) {
                resDto.setStock(stockCount);
            }
            restorck += stockCount;
        }
        return restorck;
    }

    @Override
    public IPage<SearchDistributorDevicePageResDto> searchDistributorDevicePage(TokenUser tokenUser, SearchDistributorDevicePageReqDto reqDto) {
        Page<SearchDistributorDevicePageDto> page = Page.of(reqDto.getPageIndex(), reqDto.getPageSize());
        Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, State.TRANS_CODE_LIST, tokenUser.getLang());
        List<MachineTypeImportRes> machineTypeImportResList = machineTypeService.getAllByUser(tokenUser);
        Map<Integer/* machineTypeId */, String/* machineTypeName or machineTypeAlias */> machineTypeNameMap = machineTypeImportResList.stream()
                .collect(Collectors.toMap(MachineTypeImportRes::getMachineTypeId, MachineTypeImportRes::getMachineTypeName, (oldVal, newVal) -> oldVal));
        return getSearchDistributorDevicePageResDtoIPageV3(tokenUser, reqDto, page, translate, machineTypeNameMap, reqDto.getMapType());
    }

    private SearchDistributorDevicePageResDto getSearchDistributorDevicePageResDto(TokenUser tokenUser,
                                                                                   SearchDistributorDevicePageDto res,
                                                                                   Map<Integer, String> translate,
                                                                                   Map<Long, RemoteSaasVersionVo> versionMap,
                                                                                   Map<String/* ter.{imei} */, Map<String/* field */, String/* value */>> terMap,
                                                                                   Map<Long/* carId */, CarAlarmSwitchDto> carAlarmSwitchDtoMap,
                                                                                   Map<Integer, String> machineTypeNameMap,
                                                                                   Integer mapType, Map<Long, String> entNameMap,
                                                                                   Map<Integer, String> VersionNameTranslateMap) {
        Map<String, String> terInfoMap = terMap.getOrDefault(RedisConstant.getTerHashId(res.getImei()), Collections.emptyMap());
        // 体验账号不做在线校验
        if (!RoleConstant.Role.TOB_EXPERIENCE_ACCOUNT.getRoleId().equals(tokenUser.getRoleId())) {
            res.setOnline(calOnline(terInfoMap));
        }
        RemoteSaasVersionVo versionVo = versionMap.get(res.getVersionId());
        SearchDistributorDevicePageResDto searchDevicePageResDto = new SearchDistributorDevicePageResDto();
        searchDevicePageResDto.setCarId(res.getCarId());
        searchDevicePageResDto.setMachineName(res.getMachineName());
        searchDevicePageResDto.setImei(res.getImei());
        searchDevicePageResDto.setMachineType(res.getMachineType());
        searchDevicePageResDto.setMachineTypeName(machineTypeNameMap.get(res.getMachineType()));
        searchDevicePageResDto.setCarNo(res.getCarNo());
        searchDevicePageResDto.setIccid(res.getIccid());
        CarDto carDto = new CarDto();
        carDto.setImei(res.getImei());
        carDto.setMachineType(res.getMachineType());
        // 设备列表解耦今日里程，暂时注释掉，产品说暂时不需要
//        searchDevicePageResDto.setMileage(getDayMileage(carDto, tokenUser.getTimeZone()));
        searchDevicePageResDto.setFuelConsumption(res.getFuelConsumption());
        searchDevicePageResDto.setSimNo(res.getSimNo());
        if (Objects.nonNull(versionVo)) {
            Integer code = VersionNameTranslate.TRANS_CODE_MAP.get(versionVo.getVersionName());
            String versionName = VersionNameTranslateMap.get(code);
            if(StringUtil.isNotBlank(versionName)){
                searchDevicePageResDto.setServiceVer(versionName);
            } else {
                searchDevicePageResDto.setServiceVer(versionVo.getVersionName());
            }
            searchDevicePageResDto.setVersionType(versionVo.getVersionType());
        }
        searchDevicePageResDto.setState(res.calState(translate));
        searchDevicePageResDto.setStateValue(res.calStateValue());
        searchDevicePageResDto.setGroupName(res.getGroupName());
        searchDevicePageResDto.setActiveTime(res.getActiveTimeDisplay());
        searchDevicePageResDto.setServiceTime(res.getServiceTimeFormat());
        searchDevicePageResDto.setCustomExpireTime(res.getCustomExpireTimeFormat());
        searchDevicePageResDto.setCarType(res.getCarType());
        searchDevicePageResDto.setRemark(res.getRemark());
        searchDevicePageResDto.setJoinTime(res.getJoinTimeDisplay());
        searchDevicePageResDto.setSaleTime(res.getSaleTimeDisplay());
        searchDevicePageResDto.setAgentRemark(res.getAgentRemark());
        searchDevicePageResDto.setCarGroupId(res.getCarGroupId());
        String pos = terInfoMap.get(RedisConstant.REDIS_TER_LAST_POS);
        if (StringUtils.isNotBlank(pos)) {
            Position position = JSON.parseObject(pos, Position.class);
            if (position != null && position.getLat() != null && position.getLon() != null) {
                CoordinateDto coor = calibrateService.calCoordinate(position.getLat(), position.getLon(), mapType);
                searchDevicePageResDto.setLon(position.getLon());
                searchDevicePageResDto.setLat(position.getLat());
                searchDevicePageResDto.setLonc(coor.getLonc());
                searchDevicePageResDto.setLatc(coor.getLatc());
                Map<String, String> exDataMap = position.getExDataMap();
                exDataMap = exDataMap == null ? ExDataUtil.getExDataMap(position.getExData()) : exDataMap;
                String voltage = exDataMap.get(PositionEumDef.Ext_Voltage);
                if (StringUtils.isNotBlank(voltage)) {
                    searchDevicePageResDto.setVoltage(new Double(Double.parseDouble(voltage)).longValue());
                }
                String temperatureOne = exDataMap.get(PositionEumDef.Ext_Temperature);
                if (StringUtils.isNotBlank(temperatureOne)) {
                    searchDevicePageResDto.setTemperatureOne(Double.parseDouble(temperatureOne));
                }
            } else {
                // 处理 position 为 null 或 lat/lon 为 null 的情况
                log.error("position 为 null 或 lat/lon 为 null: {}", pos);
            }

        }
        CarAlarmSwitchDto carAlarmSwitchDto = carAlarmSwitchDtoMap.get(res.getCarId());
        searchDevicePageResDto.setOverSpeedingThreshold(Optional.ofNullable(carAlarmSwitchDto)
                .filter(dto -> Objects.equals(dto.getIsOpen(), Boolean.TRUE))
                .map(CarAlarmSwitchDto::getValue)
                .map(value -> {
                    if (StringUtils.isNoneBlank(value)) {
                        return NumberUtil.parseDouble(value);
                    } else {
                        return null;
                    }
                })
                .orElse(null));

        String entName = entNameMap.get(res.getEntId());
        searchDevicePageResDto.setEntId(res.getEntId());
        searchDevicePageResDto.setEnterpriseName(entName);
        return searchDevicePageResDto;
    }

    @Override
    public void exportDistributorDevice(TokenUser tokenUser, ExportDistributorDeviceReqDto reqDto, HttpServletResponse response) {
        ServletOutputStream outputStream;
        try {
            EasyExcelUtils.prepareExcelResponse(response);
            outputStream = response.getOutputStream();
        } catch (IOException e) {
            throw new BaseException(SourceErrorType.SERVICE);
        }
        
        Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, State.TRANS_CODE_LIST, tokenUser.getLang());
        List<MachineTypeImportRes> machineTypeImportResList = machineTypeService.getAllByUser(tokenUser);
        Map<Integer/* machineTypeId */, String/* machineTypeName or machineTypeAlias */> machineTypeNameMap = machineTypeImportResList.stream()
                .collect(Collectors.toMap(MachineTypeImportRes::getMachineTypeId, MachineTypeImportRes::getMachineTypeName, (oldVal, newVal) -> oldVal));

        // 将所属客户固定添加并排在最前
        List<String> fieldNames = reqDto.getFieldNames();
        fieldNames.remove(DistributorDeviceFieldName.ENT_NAME);
        fieldNames.add(0, DistributorDeviceFieldName.ENT_NAME);

        long current = 1;
        long maxPage = 0;
        long exportCount = 0;
        Page<SearchDistributorDevicePageDto> page = Page.of(current, EXPORT_BATCH_SIZE);
        IPage<SearchDistributorDevicePageResDto> convert;
        ExcelWriter excelWriter = null;
        try {
            ExcelWriterBuilder excelWriterBuilder = EasyExcel.write(outputStream);
            registerWriteHandler(fieldNames, excelWriterBuilder, tokenUser);
            excelWriter = excelWriterBuilder
                    .head(excelHeaderBuilderService.getDistributorDeviceHeaders(tokenUser, fieldNames))
                    .build();
            WriteSheet writeSheet = EasyExcel.writerSheet()
                    .includeColumnFieldNames(fieldNames)
                    .orderByIncludeColumn(Boolean.TRUE)
                    .build();
            do {
                page = page.setCurrent(current++);
                convert = getSearchDistributorDevicePageResDtoIPageV3(tokenUser, CarConvertor.INSTANCE.exportToSearchForDistributor(reqDto), page, translate, machineTypeNameMap, reqDto.getMapType());
                List<SearchDistributorDevicePageResDto> records = convert.getRecords();
                if (CollectionUtils.isNotEmpty(records)) {
                    excelWriter.write(records, writeSheet);
                    exportCount += records.size();
                }
                if (maxPage == 0) {
                    maxPage = PageUtils.getMaxPage(convert.getTotal(), EXPORT_BATCH_SIZE);
                    page.setSearchCount(false);
                }
            } while (current <= maxPage && exportCount < BatchLimitConstant.MAX_COUNT_10000); // 限制导出1W台
        } finally {
            if (Objects.nonNull(excelWriter)) {
                excelWriter.finish();
            }
        }
    }

    private void registerWriteHandler(List<String> fieldNames, ExcelWriterBuilder excelWriterBuilder, TokenUser tokenUser) {
        String mileageUnit = tokenUser.getMileageUnit();
        boolean isMiPreference = Objects.equals(mileageUnit, Preference.Mileage.MI);
        String lang = tokenUser.getLang();
        int index = fieldNames.indexOf(DistributorDeviceFieldName.MILEAGE);
        if (index >= 0) {
            excelWriterBuilder
                    .registerWriteHandler(new UnitHeadAppenderWriteHandler(index,
                            isMiPreference ? DistributorDeviceHeaders.MILE : DistributorDeviceHeaders.KILOMETRE));
            if (isMiPreference) {
                excelWriterBuilder
                        .registerWriteHandler(new UnitConvertorWriteHandler(index, MileageUtil::m2mi));
            } else {
                excelWriterBuilder
                        .registerWriteHandler(new UnitConvertorWriteHandler(index, MileageUtil::m2km));
            }
        }
        index = fieldNames.indexOf(DistributorDeviceFieldName.VOLTAGE);
        if (index >= 0) {
            excelWriterBuilder
                    .registerWriteHandler(new UnitHeadAppenderWriteHandler(index, DistributorDeviceHeaders.VOLT));
            excelWriterBuilder
                    .registerWriteHandler(new UnitConvertorWriteHandler(index, VoltageUtils::mv2v));
        }
        index = fieldNames.indexOf(DistributorDeviceFieldName.SPEED_THRESHOLD);
        if (index >= 0) {
            excelWriterBuilder
                    .registerWriteHandler(new UnitHeadAppenderWriteHandler(index,
                            isMiPreference ? DistributorDeviceHeaders.MILES_PRE_HOUR : DistributorDeviceHeaders.KILOMETRES_PRE_HOUR));
            if (isMiPreference) {
                excelWriterBuilder
                        .registerWriteHandler(new UnitConvertorWriteHandler(index, MileageUtil::km2mi));
            }
        }
        index = fieldNames.indexOf(DistributorDeviceFieldName.FUEL_CONSUMPTION);
        if (index >= 0) {
            excelWriterBuilder
                    .registerWriteHandler(new UnitHeadAppenderWriteHandler(index, DistributorDeviceHeaders.LITERS_PER_100_KILOMETERS));
        }
        index = fieldNames.indexOf(DistributorDeviceFieldName.TEMPERATURE);
        if (index >= 0) {
            excelWriterBuilder
                    .registerWriteHandler(new UnitHeadAppenderWriteHandler(index, DistributorDeviceHeaders.DEGREES_OF_CELSIUS));
        }
        index = fieldNames.indexOf(DistributorDeviceFieldName.ICON);
        if (index >= 0) {
            Map<Integer, String> translate = languageTransService.translate(CarTypeEnum.TRANS_TYPE, CarTypeEnum.TRANS_CODE_LIST, lang);
            excelWriterBuilder
                    .registerWriteHandler(new CustomMapStringValueWriteHandler<>(index, CarTypeEnum.getTypeDescMap(translate)));
        }
        index = fieldNames.indexOf(DistributorDeviceFieldName.LAST_POSITION);
        if (index >= 0) {
            excelWriterBuilder
                    .registerWriteHandler(new HyperlinkWriteHandler(index, null, HyperlinkData.HyperlinkType.URL));
        }
        index = fieldNames.indexOf(DistributorDeviceFieldName.JOIN_TIME);
        if (index >= 0) {
            excelWriterBuilder
                    .registerWriteHandler(new DateTimeFormatWriteHandler(index, DateTimeUtil.FULL_DATE_TIME_FORMATTER, DateTimeUtil.YMD_FORMATTER));
        }
        index = fieldNames.indexOf(DistributorDeviceFieldName.SALE_TIME);
        if (index >= 0) {
            excelWriterBuilder
                    .registerWriteHandler(new DateTimeFormatWriteHandler(index, DateTimeUtil.FULL_DATE_TIME_FORMATTER, DateTimeUtil.YMD_FORMATTER));
        }
        index = fieldNames.indexOf(DistributorDeviceFieldName.EXPIRE_TIME);
        if (index >= 0) {
            excelWriterBuilder
                    .registerWriteHandler(new DateTimeFormatWriteHandler(index, DateTimeUtil.FULL_DATE_TIME_FORMATTER, DateTimeUtil.YMD_FORMATTER));
        }
        index = fieldNames.indexOf(DistributorDeviceFieldName.CUSTOMER_EXPIRED_TIME);
        if (index >= 0) {
            excelWriterBuilder
                    .registerWriteHandler(new DateTimeFormatWriteHandler(index, DateTimeUtil.FULL_DATE_TIME_FORMATTER, DateTimeUtil.YMD_FORMATTER));
        }
        index = fieldNames.indexOf(DistributorDeviceFieldName.ACTIVE_TIME);
        if (index >= 0) {
            excelWriterBuilder
                    .registerWriteHandler(new DateTimeFormatWriteHandler(index, DateTimeUtil.FULL_DATE_TIME_FORMATTER, DateTimeUtil.YMD_FORMATTER));
        }
        index = fieldNames.indexOf(DistributorDeviceFieldName.VERSION_TYPE);
        if (index >= 0) {
            Map<Integer, String> translate = languageTransService.translate(VersionTypeEnum.TRANS_TYPE, VersionTypeEnum.TRANS_CODE_LIST, lang);
            excelWriterBuilder
                    .registerWriteHandler(new CustomMapStringValueWriteHandler<>(index, VersionTypeEnum.getTypeDescMap(translate)));
        }
        index = fieldNames.indexOf(DistributorDeviceFieldName.GROUP);
        if (index >= 0) {
            String defaultGroupName = languageTransService.translate(TranslationTypeEnum.EXPORT, CarConstant.DEFAULT_GROUP_NAME_TRANSCODE, lang);
            excelWriterBuilder
                    .registerWriteHandler(new DefaultStringValueWriteHandler(index, defaultGroupName));
        }
    }

    private IPage<SearchDistributorDevicePageResDto> getSearchDistributorDevicePageResDtoIPageV3(TokenUser tokenUser,
                                                                                               SearchDistributorDevicePageReqDto reqDto,
                                                                                               Page<SearchDistributorDevicePageDto> page,
                                                                                               Map<Integer, String> translate,
                                                                                               Map<Integer, String> machineTypeNameMap,
                                                                                               Integer mapType) {
        

        EnterpriseDto enterprise = enterpriseService.getBaseEntById(reqDto.getEntId());
        Assert.notNull(enterprise, DetailedErrorType.DATA_NOT_EXISTS);
        reqDto.setParentLink(enterprise.getParentLink());
        boolean isExperienceAccount = RoleConstant.Role.TOB_EXPERIENCE_ACCOUNT.getRoleId().equals(tokenUser.getRoleId());
        String searchCondition = getSearchCondition(reqDto, isExperienceAccount);
        log.info("getSearchDistributorDevicePageResDtoIPageV3 searchCondition:{}", searchCondition);
        Integer total = carDao.searchDistributorDevicePageCountV3(searchCondition);
        long size = page.getSize();
        long offset = (page.getCurrent() - 1) * size;
        // 体验账号如果涉及在线或离线搜索，需要修改offset和size
        if (isExperienceAccount && reqDto.getState() != null) {
            // 离线状态 有 total/7 个
            if (reqDto.getState() == 2) {
                total = total / 7;
                offset = 0;
                size = 1000;
            }
            // 在线状态 有 total - total/7 个
            if (reqDto.getState() == 1) {
                total = total - total / 7;
                offset = 0;
                size = 1000;
            }
        }
        List<SearchDistributorDevicePageDto> records = carDao.searchDistributorDevicePageV3(searchCondition, offset, size);
        records = this.fixCarsDataV2(isExperienceAccount, records, reqDto);
        Set<String> imeiSet = records.stream()
                .map(SearchDistributorDevicePageDto::getImei)
                .map(RedisConstant::getTerHashId)
                .collect(Collectors.toSet());
        Map<String/* ter.{imei} */, Map<String/* field */, String/* value */>> terMap = redisService.getByHashIds(new ArrayList<>(imeiSet));
        Set<Long> versionIds = records.stream()
                .map(SearchDistributorDevicePageDto::getVersionId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, RemoteSaasVersionVo> versionMap = CollectionUtils.isEmpty(versionIds) ? Collections.emptyMap() : functionPackageService.getVersionMap(versionIds);

        Map<Integer, String> VersionNameTranslateMap = languageTransService.translate(TranslationTypeEnum.OTHER,VersionNameTranslate.TRANS_CODE_LIST, tokenUser.getLang());


        List<Long> carIdList = records.stream()
                .map(SearchDistributorDevicePageDto::getCarId)
                .collect(toList());
        List<CarAlarmSwitchDto> overSpeedSwitchList = carAlarmSwitchService.getByTypeAndCarIds(carIdList, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OVERSPEED);
        Map<Long/* carId */, CarAlarmSwitchDto> carAlarmSwitchDtoMap = overSpeedSwitchList.stream()
                .collect(Collectors.toMap(CarAlarmSwitchDto::getCarId, Function.identity(), (oldVal, newVal) -> oldVal));
        List<Long> entIdList = records.stream()
                .map(SearchDistributorDevicePageDto::getEntId)
                .distinct()
                .collect(toList());
        List<RemoteEnterpriseDto> enterpriseByEntIdList = enterpriseService.getEnterpriseByEntIdList(entIdList);
        Map<Long/* entId */, String/* entName */> entNameMap = enterpriseByEntIdList.stream()
                .collect(Collectors.toMap(RemoteEnterpriseDto::getEntId, RemoteEnterpriseDto::getEntName, (oldVal, newVal) -> oldVal));
        List<SearchDistributorDevicePageResDto> collect = records.parallelStream()
                .map((res) -> getSearchDistributorDevicePageResDto(tokenUser, res, translate, versionMap, terMap, carAlarmSwitchDtoMap, machineTypeNameMap, Objects.isNull(mapType) ? MapConstant.MAP_BAIDU : mapType, entNameMap,VersionNameTranslateMap))
                .collect(toList());
        
        IPage<SearchDistributorDevicePageResDto> resPage = Page.of(page.getCurrent(), page.getSize());
        resPage.setRecords(collect);
        resPage.setTotal(total);
        
        // 今日里程排序（特殊：分页数据内排序）
        if (Objects.equals(reqDto.getOrderBy(), 4)) {
            resPage.getRecords().sort((o1, o2) -> {
                if (Objects.equals(Boolean.TRUE, reqDto.getAsc())) {
                    return (int) (o1.getMileage() - o2.getMileage());
                } else {
                    return (int) (o2.getMileage() - o1.getMileage());
                }
            });
        }
        String lang = tokenUser.getLang().toUpperCase();
        resPage.getRecords().forEach(car->{
            Integer machineType = car.getMachineType();
            if (MachineTypeConstant.PET_TYPES.contains(machineType)) {
                car.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_PET);
            } else {
                car.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_CAR);
            }

            // 产品让参考com.swd.ljdw.location.service.impl.PositionServiceImpl.createDistanceStaExportData
            if (Objects.nonNull(car.getLat()) && Objects.nonNull(car.getLon())) {
                String lastPosition = PlatformConstant.foreignURL + car.getLat() + "," + car.getLon();
                if (lang.contains("CN")) { //国内
                    lastPosition = PlatformConstant.interiorURL + PlatformConstant.latStr + car.getLat() + "&" + PlatformConstant.lngStr + car.getLon();
                }
                car.setLastPosition(lastPosition);
            }
        });
        return resPage;
    }
    
    /**
     * 生成sql，避免动态sql导致的parse时间过慢
     *
     * @param reqDto
     * @param isExperienceAccount
     * @return
     */
    @Override
    public String getSearchCondition(SearchDistributorDevicePageReqDto reqDto, boolean isExperienceAccount) {
        StringBuilder conditionBuilder = new StringBuilder();
        conditionBuilder.append(this.joinLastPosSql(reqDto.getState(), isExperienceAccount));
        conditionBuilder.append(this.joinNoRenewalCarSql(reqDto.getToRenewal()));
        conditionBuilder.append(" where ");
        conditionBuilder.append(this.subFlagSql(reqDto.getSubFlag(), reqDto.getEntId(), reqDto.getParentLink()));
        conditionBuilder.append(this.carIdSql(reqDto.getCarId()));
        conditionBuilder.append(this.groupIdSql(reqDto.getGroupId()));
        conditionBuilder.append(this.machineTypeSql(reqDto.getMachineTypeId()));
        conditionBuilder.append(this.packVersionSql(reqDto.getPackVersion()));
        conditionBuilder.append(this.queryStrSql(reqDto.getQueryStrList(), reqDto.getQueryType()));
        conditionBuilder.append(this.timeTypeSql(reqDto.getTimeType(), reqDto.getStartTime(), reqDto.getEndTime()));
        conditionBuilder.append(this.stateSql(reqDto.getState(), isExperienceAccount));
        conditionBuilder.append(this.versionSql(reqDto.getVersionStatus()));
        conditionBuilder.append(this.expireTimeSql(reqDto.getExpirTimeType(), reqDto.getExpirType()));
        conditionBuilder.append(this.toRenewalSql(reqDto.getToRenewal()));
        conditionBuilder.append(this.deviceTypeSql(reqDto.getDeviceType()));
        conditionBuilder.append(this.orderSql(reqDto.getOrderBy(), reqDto.getSubFlag(), reqDto.getAsc()));
        return conditionBuilder.toString();
    }

    private String toRenewalSql(Boolean toRenewal) {
        if (BooleanUtils.isTrue(toRenewal)) {
            return " and tnrc.car_id is null ";
        }
        return StringUtils.EMPTY;
    }

    private String joinNoRenewalCarSql(Boolean toRenewal) {
        if (BooleanUtils.isTrue(toRenewal)) {
            return " left join t_no_renewal_car tnrc on tcar.carId = tnrc.car_id ";
        }
        if (BooleanUtils.isFalse(toRenewal)) {
           return " join t_no_renewal_car tnrc on tcar.carId = tnrc.car_id ";
        }
        return StringUtils.EMPTY;
    }

    private String orderSql(Integer orderBy, Integer subFlag, Boolean asc) {
        String orderSql = "";
        if (orderBy != null) {
            switch (orderBy) {
                case 1:
                    orderSql = " order by tcar.activeTime ";
                    break;
                case 2:
                    orderSql = " order by tcar.serviceTime ";
                    break;
                case 3:
                    orderSql = " order by tcar.fuelConsumption ";
                    break;
                case 5:
                    orderSql = " order by tcar.customExpireTime ";
                    break;
                case 6:
                    orderSql = " order by tcar.joinTime ";
                    break;
                case 7:
                    orderSql = " order by tcar.saleTime ";
            }
        }
        if (orderSql.isEmpty()) {
            if (subFlag == null || subFlag.equals(1)) {
                orderSql = " order by e.parent_link ";
            } else {
                orderSql = " order by e.ent_id ";
            }
        }
        
        return orderSql + (asc != null && !asc ? " desc" : "");
    }

    private String versionSql(Integer versionStatus) {
        if (versionStatus == null) {
            return "";
        }
        String utcNow = DateTimeUtil.getUTCNowTime();
        switch (versionStatus) {
            case 1:
                return String.format(" and tcar.version_id = %s ", VersionConstant.BASE_VERSION_ID);
            case 2:
                return String.format(" and tcar.version_id = %s ", VersionConstant.STANDAR_VERSION_ID);
            case 3:
                return String.format(" and tcar.version_id = %s and TIMESTAMPDIFF(DAY, '%s', case when tcar.customExpireTime is null then serviceTime else customExpireTime end) < 0 ",
                        VersionConstant.STANDAR_VERSION_ID, utcNow);
            default:
                return "";
        }
    }

    /**
     *
     * @param expirType  到期类型:全部(1)、用户到期(2)、平台到期(3)。默认显示：全部
     * @param expirTimeType 到期时间:已过期（1）、7天内到期（2）、30天内到期（3）、全部（4）、已过期+30天内过期（5）。默认显示：已过期；
     * @return
     */
    private String expireTimeSql(Integer expirTimeType, Integer expirType) {
        if (expirTimeType == null|| expirType == null) {
            return "";
        }
        String utcNowTime = DateTimeUtil.getUTCNowTime(DateTimeUtil.GENERAL_FORMAT);
        // 所有
        if (expirType.equals(1)){
            if (expirTimeType.equals(1)){
                return " and customExpireTime < '"+utcNowTime+"' AND activeTime IS NOT NULL";
            }
            if (expirTimeType.equals(2)){
                return " and customExpireTime <= DATE_ADD('"+utcNowTime+"', INTERVAL 7 DAY) " +
                        " and customExpireTime > '"+utcNowTime+"' AND activeTime IS NOT NULL";
            }
            if (expirTimeType.equals(3)){
                return " and customExpireTime <=  DATE_ADD('"+utcNowTime+"', INTERVAL 30 DAY) " +
                        " and customExpireTime > '"+utcNowTime+"' AND activeTime IS NOT NULL";
            }
            if (expirTimeType.equals(5)) {
                return " and (" +
                        "(customExpireTime < '"+utcNowTime+"' AND activeTime IS NOT NULL)" +
                        " or " +
                        "(customExpireTime <=  DATE_ADD('"+utcNowTime+"', INTERVAL 30 DAY) and customExpireTime > '"+utcNowTime+"' AND activeTime IS NOT NULL)" +
                        ")";
            }
        }
        // 用户到期
        if (expirType.equals(2)){
            if (expirTimeType.equals(1)){
                return " and customExpireTime < '"+utcNowTime+"' and customExpireTime != serviceTime AND activeTime IS NOT NULL";
            }
            if (expirTimeType.equals(2)){
                return " and customExpireTime  <=  DATE_ADD('"+utcNowTime+"', INTERVAL 7 DAY) " +
                        " and customExpireTime > '"+utcNowTime+"' and customExpireTime != serviceTime AND activeTime IS NOT NULL";
            }
            if (expirTimeType.equals(3)){
                return " and customExpireTime <=  DATE_ADD('"+utcNowTime+"', INTERVAL 30 DAY) " +
                        " and customExpireTime > '"+utcNowTime+"' and customExpireTime != serviceTime AND activeTime IS NOT NULL";
            }
            if (expirTimeType.equals(5)) {
                return " and (" +
                        "(customExpireTime < '"+utcNowTime+"' and customExpireTime != serviceTime AND activeTime IS NOT NULL)" +
                        " or " +
                        "(customExpireTime <=  DATE_ADD('"+utcNowTime+"', INTERVAL 30 DAY) and customExpireTime > '"+utcNowTime+"' and customExpireTime != serviceTime AND activeTime IS NOT NULL)" +
                        ")";
            }
        }
        // 平台到期
        if (expirType.equals(3)){
            if (expirTimeType.equals(1)){
                return " and serviceTime < '"+utcNowTime+"' AND customExpireTime = serviceTime AND activeTime IS NOT NULL";
            }
            if (expirTimeType.equals(2)){
                return " and serviceTime <=  DATE_ADD('"+utcNowTime+"', INTERVAL 7 DAY) " +
                        " and serviceTime > '"+utcNowTime+"' AND customExpireTime = serviceTime AND activeTime IS NOT NULL";
            }
            if (expirTimeType.equals(3)){
                return " and serviceTime  <=  DATE_ADD('"+utcNowTime+"', INTERVAL 30 DAY) " +
                        " and serviceTime > '"+utcNowTime+"' AND customExpireTime = serviceTime AND activeTime IS NOT NULL";
            }
            if (expirTimeType.equals(5)) {
                return " and (" +
                        "(serviceTime < '"+utcNowTime+"' AND customExpireTime = serviceTime AND activeTime IS NOT NULL)" +
                        " or " +
                        "(serviceTime <=  DATE_ADD('"+utcNowTime+"', INTERVAL 30 DAY) and serviceTime > '"+utcNowTime+"' AND customExpireTime = serviceTime AND activeTime IS NOT NULL)" +
                        ")";
            }
        }
        return "";
    }
    private String stateSql(Integer state, boolean isExperienceAccount) {
        if (state == null) {
            return "";
        }
        // 体验账号忽略在线和离线状态搜索
        switch (state) {
            case 1:
                return !isExperienceAccount ? " and tcar.activeTime is not null and tcar.serviceState != 1 and tcar.serviceState != 2 and tlastpos.`online` in (1, 3) "
                        : " and tcar.activeTime is not null and tcar.serviceState != 1 and tcar.serviceState != 2 ";
            case 2:
                return !isExperienceAccount ? " and tcar.activeTime is not null and tcar.serviceState != 1 and tcar.serviceState != 2 and tlastpos.`online` in (0, 4) "
                        : " and tcar.activeTime is not null and tcar.serviceState != 1 and tcar.serviceState != 2 ";
            case 3:
                return " and tcar.activeTime is null ";
            case 4:
                return " and tcar.activeTime is not null and (tcar.serviceState = 1 or tcar.serviceState = 2) ";
            default:
                return "";
        }
    }
    
    private String timeTypeSql(Integer timeType, String startTime, String endTime) {
        if (timeType != null) {
            switch (timeType) {
                case 1:
                    return String.format(" and tcar.joinTime between '%s' and '%s' ", DateTimeUtil.convertUtc0ToLocalTime(startTime, DateTimeUtil.UTC8_TIME_ZONE_SECOND), DateTimeUtil.convertUtc0ToLocalTime(endTime, DateTimeUtil.UTC8_TIME_ZONE_SECOND));
                case 2:
                    return String.format(" and tcar.activeTime between '%s' and '%s' ", startTime, endTime);
                case 3:
                    return String.format(" and tcar.activeTime is not null and tcar.serviceTime between '%s' and '%s' ", startTime, endTime);
                case 4:
                    return String.format(" and tcar.activeTime is not null and tcar.customExpireTime between '%s' and '%s' ", startTime, endTime);
            }
        }
        return "";
    }
    
    private String queryStrSql(List<String> queryStrList, Integer queryType) {
        if (CollectionUtils.isEmpty(queryStrList) || queryType == null || queryType > 5 || queryType < 1) {
            return StringUtils.EMPTY;
        }
        Optional<TokenUser> currentUser = UserContextHolder.getCurrentUser();
        Boolean isSupportFuzzySearch = currentUser.map(tokenUser -> searchConfig.isSupportFuzzySearch(tokenUser)).orElse(true);
        switch (queryType) {
            case 1:
                return isSupportFuzzySearch ? fuzzySearch("tcar.machineName", queryStrList) : preSuffixMatching("tcar.machineName", queryStrList);
            case 2:
                return preSuffixMatching("tcar.imei", queryStrList);
            case 3:
                return isSupportFuzzySearch ? fuzzySearch("tcar.carNO", queryStrList) : preSuffixMatching("tcar.carNO", queryStrList);
            case 4:
                return preSuffixMatching("tcar.simNO", queryStrList);
            case 5:
                return preSuffixMatching("tcar.iccid", queryStrList);
            default:
                return StringUtils.EMPTY;
        }
    }

    private static String fuzzySearch(String column, List<String> queryStrList) {
        return " and (" + queryStrList.stream()
                .map(queryStr -> String.format("(%s like concat('%%', '%s', '%%')) ",
                        column, queryStr))
                .collect(Collectors.joining(" or ")) + ")";
    }

    private static String preSuffixMatching(String column, List<String> queryStrList) {
        String columnReverse = column + "Reverse";
        return " and (" + queryStrList.stream()
                .map(queryStr -> String.format("(%s like concat('%s', '%%') or %s like concat('%s', '%%')) ",
                        column, queryStr, columnReverse, StringUtils.reverse(queryStr)))
                .collect(Collectors.joining(" or ")) + ")";
    }
    
    private String machineTypeSql(Integer machineTypeId) {
        return machineTypeId != null ? String.format(" and tcar.machineType = %s ", machineTypeId) : "";
    }


    private String deviceTypeSql(Integer deviceType) {
        return deviceType != null ? String.format(" and tcar.deviceType = %s ", deviceType) : "";
    }

    private String packVersionSql(Integer packVersion) {
        return packVersion != null ? String.format(" and tcar.pack_version = %s ", packVersion) : "";
    }
    
    private String carIdSql(Long carId) {
        return carId != null ? String.format(" and tcar.carId = %s ", carId) : "";
    }

    private String groupIdSql(Long groupId) {
        return groupId != null ? String.format(" and tcar.carGroupId = %s ", groupId) : "";
    }

    private String subFlagSql(Integer subFlag, Long entId, String parentLink) {
        return subFlag == null || subFlag.equals(1) ?
                String.format(" e.parent_link like concat('%s', '%%') ", parentLink)
                 : String.format(" tcar.ent_id = %s ", entId);
    }
    
    private String joinLastPosSql(Integer state, boolean isExperienceAccount) {
        // 体验账号忽略在线和离线状态搜索
        return !isExperienceAccount
                && state != null
                && (state.equals(1) || state.equals(2)) ? " left join tlastpos on tcar.imei = tlastpos.imei " : "";
    }
    
    
    @Override
    public IPage<SearchServiceProviderDevicePageResDto> searchServiceProviderDevicePage(TokenUser tokenUser, SearchServiceProviderDevicePageReqDto reqDto) {
        List<Long> entIdList = userService.getEntIdListByEmployee(tokenUser, reqDto.getEntId());
        if (CollectionUtils.isEmpty(entIdList)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Page<SearchServiceProviderDevicePageDto> page = Page.of(reqDto.getPageIndex(), reqDto.getPageSize());
        Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, State.TRANS_CODE_LIST, tokenUser.getLang());
        translate.putAll(languageTransService.translate(TranslationTypeEnum.EXPORT, ClientServiceState.TRANS_CODE_LIST, tokenUser.getLang()));
        List<MachineTypeImportRes> machineTypeImportResList = machineTypeService.getAllByUser(tokenUser);
        Map<Integer/* machineTypeId */, String/* machineTypeName or machineTypeAlias */> machineTypeNameMap = machineTypeImportResList.stream()
                .collect(Collectors.toMap(MachineTypeImportRes::getMachineTypeId, MachineTypeImportRes::getMachineTypeName, (oldVal, newVal) -> oldVal));
        return getSearchServiceProviderDevicePageResDtoIPage(reqDto.getQueryType(), reqDto.getQueryStrList(), page, entIdList, translate, reqDto.getCarId(), machineTypeNameMap, reqDto.getMapType());
    }

    private SearchServiceProviderDevicePageResDto getSearchServiceProviderDevicePageResDto(SearchServiceProviderDevicePageDto res,
                                                                                           Map<Integer, String> translate,
                                                                                           Map<Long, String> phoneMap,
                                                                                           Map<String/* ter.{imei} */, Map<String/* field */, String/* value */>> terMap,
                                                                                           Map<Long/* carId */, CarAlarmSwitchDto> carAlarmSwitchDtoMap,
                                                                                           Map<Integer, String> machineTypeNameMap,
                                                                                           Integer mapType) {
        Map<String, String> terInfoMap = terMap.getOrDefault(RedisConstant.getTerHashId(res.getImei()), Collections.emptyMap());
        res.setOnline(calOnline(terInfoMap));
        SearchServiceProviderDevicePageResDto searchDevicePageResDto = new SearchServiceProviderDevicePageResDto();
        searchDevicePageResDto.setCarId(res.getCarId());
        searchDevicePageResDto.setMachineName(res.getMachineName());
        searchDevicePageResDto.setImei(res.getImei());
        searchDevicePageResDto.setMachineType(res.getMachineType());
        searchDevicePageResDto.setMachineTypeName(machineTypeNameMap.get(res.getMachineType()));
        ClientServiceState clientServiceState = ClientServiceState.getByState(res.getClientServiceStatus());
        if (Objects.nonNull(clientServiceState)) {
            searchDevicePageResDto.setPackageState(translate.get(clientServiceState.getTransCode()));
        }
        searchDevicePageResDto.setState(res.calState(translate));
        searchDevicePageResDto.setBoundPhone(phoneMap.get(res.getCarId()));
        searchDevicePageResDto.setGroupName(res.getGroupName());
        searchDevicePageResDto.setActiveTime(res.getActiveTimeDisplay());
        searchDevicePageResDto.setExpireTime(res.getServiceTimeDisplay());
        searchDevicePageResDto.setCarType(res.getCarType());
        searchDevicePageResDto.setRemark(res.getRemark());
        searchDevicePageResDto.setJoinTime(res.getJoinTimeDisplay());
        searchDevicePageResDto.setSaleTime(res.getSaleTimeDisplay());
        String pos = terInfoMap.get(RedisConstant.REDIS_TER_LAST_POS);
        if (StringUtils.isNotBlank(pos)) {
            Position position = JSON.parseObject(pos, Position.class);
            CoordinateDto coor = calibrateService.calCoordinate(position.getLat(), position.getLon(), mapType);
            searchDevicePageResDto.setLon(position.getLon());
            searchDevicePageResDto.setLat(position.getLat());
            searchDevicePageResDto.setLonc(coor.getLonc());
            searchDevicePageResDto.setLatc(coor.getLatc());
            Map<String, String> exDataMap = position.getExDataMap();
            String voltage = exDataMap.get(PositionEumDef.Ext_Voltage);
            if (StringUtils.isNotBlank(voltage)) {
                searchDevicePageResDto.setVoltage(new Double(Double.parseDouble(voltage)).longValue());
            }
            String temperatureOne = exDataMap.get(PositionEumDef.Ext_Temperature);
            if (StringUtils.isNotBlank(temperatureOne)) {
                searchDevicePageResDto.setTemperatureOne(Double.parseDouble(temperatureOne));
            }
        }
        CarAlarmSwitchDto carAlarmSwitchDto = carAlarmSwitchDtoMap.get(res.getCarId());
        searchDevicePageResDto.setOverSpeedingThreshold(Optional.ofNullable(carAlarmSwitchDto)
                .filter(dto -> Objects.equals(dto.getIsOpen(), Boolean.TRUE))
                .map(CarAlarmSwitchDto::getValue)
                .map(Double::parseDouble)
                .orElse(null));
        Integer machineType = searchDevicePageResDto.getMachineType();
        if (MachineTypeConstant.PET_TYPES.contains(machineType)) {
            searchDevicePageResDto.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_PET);
        } else {
            searchDevicePageResDto.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_CAR);
        }
        return searchDevicePageResDto;
    }

    @Override
    public void exportServiceProviderDevice(TokenUser tokenUser, ExportServiceProviderDeviceReqDto reqDto, HttpServletResponse response) {
        ServletOutputStream outputStream;
        try {
            EasyExcelUtils.prepareExcelResponse(response);
            outputStream = response.getOutputStream();
        } catch (IOException e) {
            throw new BaseException(SourceErrorType.SERVICE);
        }

        List<Long> entIdList = userService.getEntIdListByEmployee(tokenUser, reqDto.getEntId());
        if (CollectionUtils.isEmpty(entIdList)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, State.TRANS_CODE_LIST, tokenUser.getLang());
        translate.putAll(languageTransService.translate(TranslationTypeEnum.EXPORT, ClientServiceState.TRANS_CODE_LIST, tokenUser.getLang()));
        List<MachineTypeImportRes> machineTypeImportResList = machineTypeService.getAllByUser(tokenUser);
        Map<Integer/* machineTypeId */, String/* machineTypeName or machineTypeAlias */> machineTypeNameMap = machineTypeImportResList.stream()
                .collect(Collectors.toMap(MachineTypeImportRes::getMachineTypeId, MachineTypeImportRes::getMachineTypeName, (oldVal, newVal) -> oldVal));

        long current = 1;
        long maxPage = 0;
        Page<SearchServiceProviderDevicePageDto> page = Page.of(current, EXPORT_BATCH_SIZE);
        IPage<SearchServiceProviderDevicePageResDto> convert;
        ExcelWriter excelWriter = null;
        try {
            excelWriter = EasyExcel.write(outputStream)
                    .head(excelHeaderBuilderService.getServiceProviderDeviceHeaders(tokenUser))
                    .build();
            WriteSheet writeSheet = EasyExcel.writerSheet().build();
            do {
                page = page.setCurrent(current++);
                convert = getSearchServiceProviderDevicePageResDtoIPage(reqDto.getQueryType(), reqDto.getQueryStrList(), page, entIdList, translate, null, machineTypeNameMap, reqDto.getMapType());
                if (CollectionUtils.isNotEmpty(convert.getRecords())) {
                    excelWriter.write(convert.getRecords(), writeSheet);
                }
                if (maxPage == 0) {
                    maxPage = PageUtils.getMaxPage(convert.getTotal(), EXPORT_BATCH_SIZE);
                    page.setSearchCount(false);
                }
            } while (current <= maxPage);
        } finally {
            if (Objects.nonNull(excelWriter)) {
                excelWriter.finish();
            }
        }
    }

    @Override
    public List<DepartmentDeviceCountResDto> getDepartmentDeviceCount(List<Long> deptIdList) {
        return carDao.getDepartmentDeviceCount(deptIdList);
    }

    @Override
    public StatisticDepartmentDeviceCount statisticDepartmentDeviceCount(TokenUser tokenUser, Long deptId) {
        StatisticDepartmentDeviceCount res = new StatisticDepartmentDeviceCount();
        // 进货-所有 库存-直属 未用-activeTime为NUll 到期-serviceState为1或2 在线-online为3 离线-online为4
        RemoteDepartmentDto departmentDto = userService.getDepartment(deptId);
        if (Objects.isNull(departmentDto)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Integer stock = null;
        Boolean isAdmin = userService.isAdmin(tokenUser.getUserId());
        if (isAdmin && Objects.equals(departmentDto.getParentId(), DepartmentConstant.ROOT_PARENT_ID)) {
            List<Long> deptIdList = userService.getDeptIdListByEmployee(tokenUser.getUserId(), deptId);
            List<DeptStockCountDto> deptIdCountMap = CollectionUtils.isEmpty(deptIdList) ? Collections.emptyList() : carDao.getDepartmentStockCount(deptIdList);
            int restorck = 0;
            for (DeptStockCountDto deptStockCountDto : deptIdCountMap) {
                int stockCount = Objects.isNull(deptStockCountDto.getStockCount()) ? 0 : deptStockCountDto.getStockCount();
                if (Objects.equals(deptStockCountDto.getDeptId(), deptId)) {
                    res.setStock(stockCount);
                    stock = stockCount;
                }
                restorck += stockCount;
            }
            res.setRestock(restorck);
        }

        Integer notUsedCount = carDao.getDepartmentNotUsedCount(deptId);
        res.setNotUsed(Objects.isNull(notUsedCount) ? 0 : notUsedCount);
        Integer expiredCount = carDao.getDepartmentExpiredCount(deptId);
        res.setExpired(Objects.isNull(expiredCount) ? 0 : expiredCount);
        Integer onlineCount = carDao.getDepartmentOnlineCount(deptId);
        res.setOnline(Objects.isNull(onlineCount) ? 0 : onlineCount);
        Integer offlineCount;
        if (Objects.nonNull(stock)) {
            offlineCount = stock - notUsedCount - onlineCount;
        } else {
            offlineCount = carDao.getDepartmentOfflineCount(deptId);
        }
        res.setOffline(Objects.isNull(offlineCount) ? 0 : offlineCount);
        return res;
    }

    @Override
    public IPage<SearchGovernmentEnterpriseDevicePageResDto> searchGovernmentEnterpriseDevicePage(TokenUser tokenUser, SearchGovernmentEnterpriseDevicePageReqDto reqDto) {
        List<Long> entIdList = userService.getEntIdListByEmployee(tokenUser, reqDto.getEntId());
        if (CollectionUtils.isEmpty(entIdList)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Page<SearchGovernmentEnterpriseDevicePageDto> page = Page.of(reqDto.getPageIndex(), reqDto.getPageSize());
        String lifetimeDisplay = languageTransService.translate(TranslationTypeEnum.EXPORT, LifeTime.LIFETIME_TRANSCODE, tokenUser.getLang());
        Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, State.TRANS_CODE_LIST, tokenUser.getLang());
        List<MachineTypeImportRes> machineTypeImportResList = machineTypeService.getAllByUser(tokenUser);
        Map<Integer/* machineTypeId */, String/* machineTypeName or machineTypeAlias */> machineTypeNameMap = machineTypeImportResList.stream()
                .collect(Collectors.toMap(MachineTypeImportRes::getMachineTypeId, MachineTypeImportRes::getMachineTypeName, (oldVal, newVal) -> oldVal));
        return getSearchGovernmentEnterpriseDevicePageResDtoIPage(tokenUser, reqDto, page, entIdList, lifetimeDisplay, translate, machineTypeNameMap, reqDto.getMapType());
    }

    @Override
    public void exportGovernmentEnterpriseDevice(TokenUser tokenUser, ExportGovernmentEnterpriseDeviceReqDto reqDto, HttpServletResponse response) {
        ServletOutputStream outputStream;
        try {
            EasyExcelUtils.prepareExcelResponse(response);
            outputStream = response.getOutputStream();
        } catch (IOException e) {
            throw new BaseException(SourceErrorType.SERVICE);
        }

        List<Long> entIdList = userService.getEntIdListByEmployee(tokenUser, reqDto.getEntId());
        if (CollectionUtils.isEmpty(entIdList)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        String lifetimeDisplay = languageTransService.translate(TranslationTypeEnum.EXPORT, LifeTime.LIFETIME_TRANSCODE, tokenUser.getLang());
        Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, State.TRANS_CODE_LIST, tokenUser.getLang());
        List<MachineTypeImportRes> machineTypeImportResList = machineTypeService.getAllByUser(tokenUser);
        Map<Integer/* machineTypeId */, String/* machineTypeName or machineTypeAlias */> machineTypeNameMap = machineTypeImportResList.stream()
                .collect(Collectors.toMap(MachineTypeImportRes::getMachineTypeId, MachineTypeImportRes::getMachineTypeName, (oldVal, newVal) -> oldVal));

        long current = 1;
        long maxPage = 0;
        Page<SearchGovernmentEnterpriseDevicePageDto> page = Page.of(current, EXPORT_BATCH_SIZE);
        IPage<SearchGovernmentEnterpriseDevicePageResDto> convert;
        ExcelWriter excelWriter = null;
        try {
            excelWriter = EasyExcel.write(outputStream)
                    .head(excelHeaderBuilderService.getGovernmentEnterpriseDeviceHeaders(tokenUser))
                    .build();
            WriteSheet writeSheet = EasyExcel.writerSheet().build();
            do {
                page = page.setCurrent(current++);
                convert = getSearchGovernmentEnterpriseDevicePageResDtoIPage(tokenUser, CarConvertor.INSTANCE.exportToSearchForGovernmentEnterprise(reqDto), page, entIdList, lifetimeDisplay, translate, machineTypeNameMap, reqDto.getMapType());
                if (CollectionUtils.isNotEmpty(convert.getRecords())) {
                    excelWriter.write(convert.getRecords(), writeSheet);
                }
                if (maxPage == 0) {
                    maxPage = PageUtils.getMaxPage(convert.getTotal(), EXPORT_BATCH_SIZE);
                    page.setSearchCount(false);
                }
            } while (current <= maxPage);
        } finally {
            if (Objects.nonNull(excelWriter)) {
                excelWriter.finish();
            }
        }
    }

    @Override
    public SearchForChangeByImeiResDto searchForChangeByImei(TokenUser tokenUser, Set<String> imeiSet) {
        List<String> imeiList = new ArrayList<>(imeiSet);
        List<Car> carList = carDao.searchForChangeByImei(tokenUser.getEntId(), imeiList);
        List<SearchForChangeByImeiResDto.SearchCarDto> carDtoList = new ArrayList<>(carList.size());
        List<String> existsImeiList = new ArrayList<>(carList.size());
        Set<Long> entIdSet = carList.stream().map(Car::getEntId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> entMap = userService.getEntNameMap(entIdSet);
        for (Car car : carList) {
            SearchForChangeByImeiResDto.SearchCarDto searchCarDto = new SearchForChangeByImeiResDto.SearchCarDto();
            searchCarDto.setImei(car.getImei());
            searchCarDto.setMachineName(car.getMachineName());
            searchCarDto.setEntName(entMap.get(car.getEntId()));
            carDtoList.add(searchCarDto);
            existsImeiList.add(car.getImei());
        }
        existsImeiList.forEach(imeiList::remove);
        SearchForChangeByImeiResDto searchByImeiResDto = new SearchForChangeByImeiResDto();
        searchByImeiResDto.setCarList(carDtoList);
        searchByImeiResDto.setFailList(imeiList.stream()
                .map(imei -> new SearchForChangeByImeiResDto.FailInfo(imei, "IMEI不存在"))
                .collect(toList()));
        return searchByImeiResDto;
    }

    @Override
    public List<String> getImeiMatchEntId (List<String> imeiList, Long entId) {
        if (CollectionUtils.isEmpty(imeiList)) {
            return Collections.emptyList();
        }
        return carDao.getImeiMatchEntId(imeiList, entId);
    }

    @Override
    public void changeEnterpriseBatch(Long entId, Long deptId, List<String> imeiList, String updateUtcTime) {
        carDao.changeEnterpriseBatch(entId, deptId, imeiList, updateUtcTime);
    }

    @Override
    @Deprecated
    public List<CarChangeInfoDto> getChangeInfoByImeiList(List<String> imeiList) {
        return carDao.getChangeInfoByImeiList(imeiList);
    }

    @Override
    public List<CarDto> getByImeis(List<String> imeis, TokenUser user) {
        if (UserUtils.singleDevice(user)){
            Map<String,Object> params=new HashMap<>();
            params.put("carIds", StringUtil.getLongListString(Lists.newArrayList(user.getUserId())));
            return carDao.getByCarIds(params);
        }
        return carDao.getByImeiAndEntId(imeis, user.getEntId());
    }

    private IPage<SearchGovernmentEnterpriseDevicePageResDto> getSearchGovernmentEnterpriseDevicePageResDtoIPage(TokenUser tokenUser, SearchGovernmentEnterpriseDevicePageReqDto reqDto, Page<SearchGovernmentEnterpriseDevicePageDto> page,
                                                                                                                 List<Long> entIdList, String lifetimeDisplay, Map<Integer, String> translate, Map<Integer, String> machineTypeNameMap, Integer mapType) {
        IPage<SearchGovernmentEnterpriseDevicePageDto> tempPage = carDao.searchGovernmentEnterpriseDevicePage(page, entIdList, reqDto);
        List<SearchGovernmentEnterpriseDevicePageDto> records = tempPage.getRecords();
        Set<String> imeiSet = records.stream()
                .map(SearchGovernmentEnterpriseDevicePageDto::getImei)
                .map(RedisConstant::getTerHashId)
                .collect(Collectors.toSet());
        Map<String/* ter.{imei} */, Map<String/* field */, String/* value */>> terMap = redisService.getByHashIds(new ArrayList<>(imeiSet));
        Set<Long> versionIds = records.stream()
                .map(SearchGovernmentEnterpriseDevicePageDto::getVersionId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, RemoteSaasVersionVo> versionMap = CollectionUtils.isEmpty(versionIds) ? Collections.emptyMap() : functionPackageService.getVersionMap(versionIds);
        List<Long> carIdList = records.stream()
                .map(SearchGovernmentEnterpriseDevicePageDto::getCarId)
                .collect(toList());
        List<CarAlarmSwitchDto> overSpeedSwitchList = carAlarmSwitchService.getByTypeAndCarIds(carIdList, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OVERSPEED);
        Map<Long/* carId */, CarAlarmSwitchDto> carAlarmSwitchDtoMap = overSpeedSwitchList.stream()
                .collect(Collectors.toMap(CarAlarmSwitchDto::getCarId, Function.identity(), (oldVal, newVal) -> oldVal));
        IPage<SearchGovernmentEnterpriseDevicePageResDto> resPage = tempPage.convert((res) -> getSearchGovernmentEnterpriseDevicePageResDto(tokenUser, res, lifetimeDisplay, translate, versionMap, terMap, carAlarmSwitchDtoMap, machineTypeNameMap, Objects.isNull(mapType) ? MapConstant.MAP_BAIDU : mapType));
        // 今日里程排序（特殊：分页数据内排序）
        if (Objects.equals(reqDto.getOrderBy(), 4)) {
            resPage.getRecords().sort((o1, o2) -> {
                if (Objects.equals(Boolean.TRUE, reqDto.getAsc())) {
                    return (int) (o1.getMileage() - o2.getMileage());
                } else {
                    return (int) (o2.getMileage() - o1.getMileage());
                }
            });
        }
        resPage.getRecords().forEach(car->{
            Integer machineType = car.getMachineType();
            if (MachineTypeConstant.PET_TYPES.contains(machineType)) {
                car.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_PET);
            } else {
                car.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_CAR);
            }
        });
        return resPage;
    }

    private SearchGovernmentEnterpriseDevicePageResDto getSearchGovernmentEnterpriseDevicePageResDto(TokenUser tokenUser,
                                                                                                     SearchGovernmentEnterpriseDevicePageDto res,
                                                                                                     String lifetimeDisplay,
                                                                                                     Map<Integer, String> translate,
                                                                                                     Map<Long, RemoteSaasVersionVo> versionMap,
                                                                                                     Map<String/* ter.{imei} */, Map<String/* field */, String/* value */>> terMap,
                                                                                                     Map<Long/* carId */, CarAlarmSwitchDto> carAlarmSwitchDtoMap,
                                                                                                     Map<Integer, String> machineTypeNameMap,
                                                                                                     Integer mapType) {
        Map<String, String> terInfoMap = terMap.getOrDefault(RedisConstant.getTerHashId(res.getImei()), Collections.emptyMap());
        res.setOnline(calOnline(terInfoMap));
        RemoteSaasVersionVo versionVo = versionMap.get(res.getVersionId());
        SearchGovernmentEnterpriseDevicePageResDto searchDevicePageResDto = new SearchGovernmentEnterpriseDevicePageResDto();
        searchDevicePageResDto.setCarId(res.getCarId());
        searchDevicePageResDto.setMachineName(res.getMachineName());
        searchDevicePageResDto.setImei(res.getImei());
        searchDevicePageResDto.setMachineType(res.getMachineType());
        searchDevicePageResDto.setMachineTypeName(machineTypeNameMap.get(res.getMachineType()));
        searchDevicePageResDto.setCarNo(res.getCarNo());
        CarDto carDto = new CarDto();
        carDto.setImei(res.getImei());
        carDto.setMachineType(res.getMachineType());
        searchDevicePageResDto.setMileage(getDayMileage(carDto, tokenUser.getTimeZone()));
        searchDevicePageResDto.setFuelConsumption(res.getFuelConsumption());
        searchDevicePageResDto.setSimNo(res.getSimNo());
        if (Objects.nonNull(versionVo)) {
            searchDevicePageResDto.setServiceVer(versionVo.getVersionName());
            searchDevicePageResDto.setVersionType(versionVo.getVersionType());
        }
        searchDevicePageResDto.setState(res.calState(translate));
        searchDevicePageResDto.setGroupName(res.getGroupName());
        searchDevicePageResDto.setActiveTime(res.getActiveTimeDisplay());
        searchDevicePageResDto.setExpireTime(res.getServiceTimeDisplay(lifetimeDisplay));
        searchDevicePageResDto.setCarType(res.getCarType());
        searchDevicePageResDto.setRemark(res.getRemark());
        searchDevicePageResDto.setJoinTime(res.getJoinTimeDisplay());
        searchDevicePageResDto.setSaleTime(res.getSaleTimeDisplay());
        String pos = terInfoMap.get(RedisConstant.REDIS_TER_LAST_POS);
        if (StringUtils.isNotBlank(pos)) {
            Position position = JSON.parseObject(pos, Position.class);
            CoordinateDto coor = calibrateService.calCoordinate(position.getLat(), position.getLon(), mapType);
            searchDevicePageResDto.setLon(position.getLon());
            searchDevicePageResDto.setLat(position.getLat());
            searchDevicePageResDto.setLonc(coor.getLonc());
            searchDevicePageResDto.setLatc(coor.getLatc());
            Map<String, String> exDataMap = position.getExDataMap();
            String voltage = exDataMap.get(PositionEumDef.Ext_Voltage);
            if (StringUtils.isNotBlank(voltage)) {
                searchDevicePageResDto.setVoltage(new Double(Double.parseDouble(voltage)).longValue());
            }
            String temperatureOne = exDataMap.get(PositionEumDef.Ext_Temperature);
            if (StringUtils.isNotBlank(temperatureOne)) {
                searchDevicePageResDto.setTemperatureOne(Double.parseDouble(temperatureOne));
            }
        }
        CarAlarmSwitchDto carAlarmSwitchDto = carAlarmSwitchDtoMap.get(res.getCarId());
        searchDevicePageResDto.setOverSpeedingThreshold(Optional.ofNullable(carAlarmSwitchDto)
                    .filter(dto -> Objects.equals(dto.getIsOpen(), Boolean.TRUE))
                    .map(CarAlarmSwitchDto::getValue)
                    .map(Double::parseDouble)
                    .orElse(null));
        return searchDevicePageResDto;
    }

    private Integer calOnline(Map<String/* field */, String/* value */> terInfoMap) {
        String heartTimeString = terInfoMap.get(RedisConstant.REDIS_TER_LAST_PKGDT);
        String typeString = terInfoMap.get(RedisConstant.REDIS_TER_TYPE);
        String onlineString = terInfoMap.get(RedisConstant.REDIS_TER_ONLINE);
        String carSwitchesString = terInfoMap.get(RedisConstant.REDIS_TER_ALARM);

        Integer online = 0;
        if (StringUtils.isBlank(heartTimeString)) {
            return online;
        }
        Long heatTime = Long.parseLong(heartTimeString);
        /*默认是有线*/
        boolean wireless = false;
        if (typeString != null) {
            String[] field = typeString.split(",");
            if (field.length == 2) {
                wireless = Integer.parseInt(field[1]) == 1;
            }
        }

        /**无线设备就是30分钟，有线设备就是10分钟*/
        if (wireless) {
            online = (Math.abs(System.currentTimeMillis() - heatTime)) < 1800000 ? 1 : 0;
        } else {
            online = (Math.abs(System.currentTimeMillis() - heatTime)) < 600000 ? 1 : 0;
        }

        if (StringUtil.isNotBlank(onlineString)) {
            online = Integer.valueOf(onlineString);
        }
        // 部分设备自定义离线时长处理，通过预警开关控制
        int offLineSwitchValue = getOffLineSwitchValue(carSwitchesString);
        if(offLineSwitchValue > 0){
            online = (Math.abs(System.currentTimeMillis() - heatTime)) < offLineSwitchValue * 60000 ? 1 : 0;
        }
        return online;
    }

    private int getOffLineSwitchValue(String carSwitchesString){
        List<CarAlarmSwitch> carAlarmSwitchList;
        if(StringUtil.isNotBlank(carSwitchesString)) {//初始化状态redis中没有值
            carAlarmSwitchList = JSONArray.parseArray(carSwitchesString, CarAlarmSwitch.class);
            //用户自定义值
            for(CarAlarmSwitch carAlarmSwitch:carAlarmSwitchList) {
                if(Objects.equals(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OFFLINE_JUDGMENT, carAlarmSwitch.getType())
                        && CharSequenceUtil.isNotEmpty(carAlarmSwitch.getValue())){
                    return Integer.parseInt(carAlarmSwitch.getValue());
                }
            }
        }
        return 0;
    }

    private IPage<SearchServiceProviderDevicePageResDto> getSearchServiceProviderDevicePageResDtoIPage(Integer queryType, List<String> queryStrList,
                                                                                                       Page<SearchServiceProviderDevicePageDto> page,
                                                                                                       List<Long> entIdList,
                                                                                                       Map<Integer, String> translate,
                                                                                                       Long carId,
                                                                                                       Map<Integer, String> machineTypeNameMap,
                                                                                                       Integer mapType) {
        IPage<SearchServiceProviderDevicePageDto> tempPage = carDao.searchServiceProviderDevicePage(page, entIdList, queryType, queryStrList, carId);
        List<SearchServiceProviderDevicePageDto> records = tempPage.getRecords();
        Set<String> imeiSet = records.stream()
                .map(SearchServiceProviderDevicePageDto::getImei)
                .map(RedisConstant::getTerHashId)
                .collect(Collectors.toSet());
        Map<String/* ter.{imei} */, Map<String/* field */, String/* value */>> terMap = redisService.getByHashIds(new ArrayList<>(imeiSet));
        List<Long> userIdList = records
                .stream()
                .map(SearchServiceProviderDevicePageDto::getUserId)
                .filter(Objects::nonNull)
                .collect(toList());
        Map<Long, String> phoneMap = CollectionUtils.isEmpty(userIdList) ? Collections.emptyMap() : userService.getPhoneByClientUser(userIdList);
        List<Long> carIdList = records.stream()
                .map(SearchServiceProviderDevicePageDto::getCarId)
                .collect(toList());
        List<CarAlarmSwitchDto> overSpeedSwitchList = carAlarmSwitchService.getByTypeAndCarIds(carIdList, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OVERSPEED);
        Map<Long/* carId */, CarAlarmSwitchDto> carAlarmSwitchDtoMap = overSpeedSwitchList.stream()
                .collect(Collectors.toMap(CarAlarmSwitchDto::getCarId, Function.identity(), (oldVal, newVal) -> oldVal));
        return tempPage.convert((res) -> getSearchServiceProviderDevicePageResDto(res, translate, phoneMap, terMap, carAlarmSwitchDtoMap, machineTypeNameMap, Objects.isNull(mapType) ? MapConstant.MAP_BAIDU : mapType));
    }


    @Override
    public BatchSetAlarmSwitchRespDto updateSwitchBatchByImei(CarAlarmSwitchVo switchVo, TokenUser user) {
        List<String> imeis = switchVo.getImeis();
        Assert.notEmptyCollect(imeis, DetailedErrorType.PARAM_IS_NULL);
        List<CarAlarmSwitchDto> switches = switchVo.getSwitches();
        Assert.notEmptyCollect(switches, DetailedErrorType.PARAM_IS_NULL);
        for (CarAlarmSwitchDto carAlarmSwitch : switches) {
            checkOverSpeedValue(carAlarmSwitch, user);
            checkOffLineValue(carAlarmSwitch, user);
            fatigueDrivingValueInputAdapter(carAlarmSwitch);
            checkStealOilValue(carAlarmSwitch);
        }

        List<CarDto> carDtoList = getByImeis(imeis, user);
        // 获得imei和carId的map
        Map<Long, String> imeiCarIdMap = carDtoList.stream()
                .collect(Collectors.toMap(CarDto::getCarId, CarDto::getImei));
        List<Long> carIdList = carDtoList.stream()
                .peek(carDto -> imeis.remove(carDto.getImei()))
                .map(CarDto::getCarId)
                .collect(toList());

        // 版本校验
        List<RemoteValidCarVersionRespDto> invalidCars = carFunctionService.validCarVersion(
                new RemoteValidCarVersionReqDto(carIdList, SaasFunctionIdConstant.SAAS_FUNCTION_ALARM_SETTING));
        // 过滤不符合的版本
        List<Long> invalidCarIds = invalidCars.stream().map(RemoteValidCarVersionRespDto::getCarId).collect(toList());
        carIdList = carIdList.stream().filter(carId -> !invalidCarIds.contains(carId)).collect(toList());
        
        if (CollectionUtils.isEmpty(carIdList)) {
            throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT, Boolean.TRUE);
        }
        
        BatchSetAlarmSwitchRespDto dto = new BatchSetAlarmSwitchRespDto();
        dto.setSuccessCount(carIdList.size() - invalidCars.size());
        dto.setFailCount(imeis.size() + invalidCars.size());
        List<String> resultImeis = new ArrayList<>();
        List<String> resultMsg = new ArrayList<>();
        dto.setImeis(resultImeis);
        dto.setMsgs(resultMsg);
        if(CollUtil.isNotEmpty(imeis)){
            for (String paramImei : imeis) {
                resultImeis.add(paramImei);
                resultMsg.add("IMEI不存在");
            }
        }
        if (CollUtil.isNotEmpty(invalidCars)) {
            for (RemoteValidCarVersionRespDto invalidCar : invalidCars) {
                resultImeis.add(imeiCarIdMap.get(invalidCar.getCarId()));
                resultMsg.add(invalidCar.getRemark());
            }
        }

        carAlarmSwitchService.editBatchByCarIds(carIdList, switchVo.getSwitches());
        //获取有效的imei号
        List<String> validImeis = carIdList.stream()
                .map(imeiCarIdMap::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        switchVo.setImeis(validImeis);
        switchVo.setCarIds(carIdList);
        delayAlarmService.updateCarAlarmSwitchConfig(switchVo);
        return dto;
    }
    
    private void checkStealOilValue(CarAlarmSwitchDto carAlarmSwitch) {
        if (Boolean.TRUE.equals(carAlarmSwitch.getIsOpen()) && CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OIL_CHANGE.equals(carAlarmSwitch.getType())) {
            int value = Integer.parseInt(carAlarmSwitch.getValue());
            if (value < 1 || value > 299) {
                throw new BaseException(ErrorTranslateCode.PAGE_NUMBER_ILLEGAL, null);
            }
        }
    }
    
    private static void fatigueDrivingValueInputAdapter(CarAlarmSwitchDto carAlarmSwitch) {
        if (CarAlarmSwitchConstant.CAR_ALARM_SWITCH_FATIGUE_DRIVING.intValue() == carAlarmSwitch.getType()){
            if (Boolean.TRUE.equals(carAlarmSwitch.getIsOpen())){
                int value = Integer.parseInt(carAlarmSwitch.getValue());
                carAlarmSwitch.setValue(String.valueOf(value * 3600));
            }
        }
    }

    private static void checkOverSpeedValue(CarAlarmSwitchDto carAlarmSwitch, TokenUser user) {
        if (Boolean.TRUE.equals(carAlarmSwitch.getIsOpen()) && CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OVERSPEED.equals(carAlarmSwitch.getType())) {
            Assert.hasLength(carAlarmSwitch.getValue(), DetailedErrorType.PARAM_IS_NULL);
            boolean isNum = ValidatorUtils.isDouble(carAlarmSwitch.getValue());
            if (!isNum) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
            double overSpeed = Double.parseDouble(carAlarmSwitch.getValue());
            if (overSpeed <= 0) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
        }
    }

    private static void checkOffLineValue(CarAlarmSwitchDto carAlarmSwitch, TokenUser user) {
        if (Boolean.TRUE.equals(carAlarmSwitch.getIsOpen()) && CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OFFLINE_JUDGMENT.equals(carAlarmSwitch.getType())) {
            Assert.hasLength(carAlarmSwitch.getValue(), DetailedErrorType.PARAM_IS_NULL);
            boolean isNum = ValidatorUtils.isInteger(carAlarmSwitch.getValue());
            if (!isNum) {
                throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
            }
            Integer offline = Integer.valueOf(carAlarmSwitch.getValue());
            if (offline < 3 || offline > 60) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SaleBatchDto changeEnterpriseBatch(TokenUser user, Set<String> imeiSet, Long entId, String utcNowTime) {
        SaleBatchDto saleBatchResDto = new SaleBatchDto();
        List<String> imeiList = new ArrayList<>(imeiSet);

        SearchForChangeByImeiResDto searchForChangeByImeiResDto = searchService.searchForChangeByImei(user, imeiSet);
        if (Objects.nonNull(searchForChangeByImeiResDto) && CollectionUtils.isNotEmpty(searchForChangeByImeiResDto.getFailList())) {
            //去除失败的卡,留下校验成功的卡
            List<String> failImeiList = searchForChangeByImeiResDto.getFailList().stream()
                    .map(SearchForChangeByImeiResDto.FailInfo::getImei).distinct()
                    .collect(toList());
            imeiList.removeIf(failImeiList::contains);
        }

        RemoteEnterpriseChangeInfoResDto enterpriseChangeInfo = userService.getEnterpriseChangeInfoById(entId);
        if (Objects.isNull(enterpriseChangeInfo)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        List<String> existImeiList = getImeiMatchEntId(imeiList, entId);
        saleBatchResDto.setExist(existImeiList);
        imeiList.removeAll(existImeiList);

        if (CollectionUtils.isEmpty(imeiList)) {
            return saleBatchResDto;
        }

        List<CarChangeInfoDto> carDtoList = getChangeInfoByImeiList(imeiList);
        Set<Long> orignDeptIdSet = new HashSet<>(carDtoList.size());
        Set<String> varsionIdStrSet= new HashSet<>(carDtoList.size());
        List<Long> carIdList= new ArrayList<>(carDtoList.size());
        for (CarChangeInfoDto carChangeInfoDto : carDtoList) {
            orignDeptIdSet.add(carChangeInfoDto.getDeptId());
            varsionIdStrSet.add(Objects.toString(carChangeInfoDto.getVersionId()));
            carIdList.add(carChangeInfoDto.getCarId());
        }

        // 更新设备关系
        changeEnterpriseBatch(enterpriseChangeInfo.getEntId(), enterpriseChangeInfo.getDeptId(),
                            imeiList, utcNowTime);
        // 删除客户树缓存
        List<Long> entIds = carDtoList.stream().map(CarChangeInfoDto::getEntId).distinct().collect(toList());
        if (!entIds.contains(enterpriseChangeInfo.getEntId())) {
            entIds.add(enterpriseChangeInfo.getEntId());
        }
//        enterpriseService.deleteRedisTreeBatch(entIds);

        // TODO 以下操作均可修改为通过发送变更事件触发。避免更新设备关系的长事务。
        //清空录音消息
        if (CollectionUtils.isNotEmpty(carIdList)){
            voiceMessageService.deleteByCarIdIsNotUserId(carIdList);
        }

        // TODO 清除原有围栏
        // 发送变更消息
        sendCarJoinMsg(carDtoList, entId);

        saleBatchResDto.setSuccess(carDtoList);
        return saleBatchResDto;
    }

    private void sendCarJoinMsg(List<CarChangeInfoDto> carDtoList, Long entId) {
        List<CarJoin> carJoins = new ArrayList<>();
        carDtoList.forEach(car ->{
            CarJoin carJoin = new CarJoin();
            carJoin.setCarId(car.getCarId());
            carJoin.setEntId(entId);
            LocalDateTime utcNowTime = DateTimeUtil.string2LocalDateTime(DateTimeUtil.getUTCNowTime());
            carJoin.setUpdateTime(utcNowTime);
            carJoins.add(carJoin);
        });
        mQProducer.sendSyncCarJoinMsg(new SyncCarJoinMsg(null, carJoins, null));
    }

    @Override
    @Deprecated
    public SearchForAllocationByImeiResDto searchForAllocationByImei(TokenUser tokenUser, Set<String> imeiSet) {
        Map<Long, String> deptMap = userService.getDeptNameByEmployee(tokenUser.getUserId());
        List<String> imeiList = new ArrayList<>(imeiSet);
        List<Car> carList = carDao.searchForAllocationByImei(new ArrayList<>(deptMap.keySet()), imeiList);
        List<SearchForAllocationByImeiResDto.SearchCarDto> carDtoList = new ArrayList<>(carList.size());
        List<String> existsImeiList = new ArrayList<>(carList.size());
        for (Car car : carList) {
            SearchForAllocationByImeiResDto.SearchCarDto searchCarDto = new SearchForAllocationByImeiResDto.SearchCarDto();
            searchCarDto.setImei(car.getImei());
            searchCarDto.setMachineName(car.getMachineName());
            searchCarDto.setDeptName(deptMap.get(car.getDeptId()));
            carDtoList.add(searchCarDto);
            existsImeiList.add(car.getImei());
        }
        existsImeiList.forEach(imeiList::remove);
        SearchForAllocationByImeiResDto searchByImeiResDto = new SearchForAllocationByImeiResDto();
        searchByImeiResDto.setCarList(carDtoList);
        searchByImeiResDto.setFailList(imeiList.stream()
                .map(imei -> new SearchForAllocationByImeiResDto.FailInfo(imei, "IMEI不存在"))
                .collect(toList()));
        return searchByImeiResDto;
    }


    @Override
    @Deprecated
    public List<CarChangeInfoDto> changeDepartmentBatch(Set<String> imeiSet, Long deptId, String utcNowTime) {
        List<String> imeiList = new ArrayList<>(imeiSet);

        if (Objects.isNull(userService.getDepartment(deptId))) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        List<String> existImeiList = getImeiMatchDeptId(imeiList, deptId);
        imeiList.removeAll(existImeiList);

        if (CollectionUtils.isEmpty(imeiList)) {
            return Collections.emptyList();
        }

        List<CarChangeInfoDto> carDtoList = getChangeInfoByImeiList(imeiList);
        Set<Long> orignDeptIdSet = new HashSet<>(carDtoList.size());
        Set<String> varsionIdStrSet= new HashSet<>(carDtoList.size());
        List<Long> carIdList= new ArrayList<>(carDtoList.size());
        for (CarChangeInfoDto carChangeInfoDto : carDtoList) {
            orignDeptIdSet.add(carChangeInfoDto.getDeptId());
            varsionIdStrSet.add(Objects.toString(carChangeInfoDto.getVersionId()));
            carIdList.add(carChangeInfoDto.getCarId());
        }

        // 更新设备关系
        changeDepartmentBatch(deptId, imeiList, utcNowTime);

        // TODO 以下操作均可修改为通过发送变更事件触发。避免更新设备关系的长事务。
        //清空录音消息
        voiceMessageService.deleteByCarIdIsNotUserId(carIdList);

        // TODO 清除原有围栏


        return carDtoList;
    }

    @Override
    public String getValidImportInfoExcelUrl(TokenUser tokenUser) {
        String fileName;
        if(SysConstant.PROFILE_ABROAD.equals(proFilesActive)){
            fileName = SysConstant.DEMO_ADD_BATCH_MSG_EN;
        }else  {
            fileName = SysConstant.DEMO_ADD_BATCH_MSG_CN;
        }
        return DEMO_ACCESS_ENDPOINT + "file/" + fileName;
    }

    @Override
    public SearchForRefillByImeiResDto searchForRefillByImei(TokenUser tokenUser, SearchForRefillByImeiReqDto reqDto) {
        List<String> imeiList = new ArrayList<>(reqDto.getImeiList());
        EnterpriseDto baseEntById = enterpriseService.getBaseEntById(tokenUser.getEntId());
        List<Car> carList = carDao.searchByImeiForSaas(baseEntById.getParentLink(), imeiList);

        List<String> existsImeiList = new LinkedList<>();
        List<String> iccidList = new LinkedList<>();
        for (Car car : carList) {
            String imei = car.getImei();
            // imeiList只保留不存在的imei
            imeiList.remove(imei);
            existsImeiList.add(imei);
            iccidList.add(car.getIccid());
        }
        // TODO 根据existsImeiList查询版本费用
        Map<String, Object> versionMap = new HashMap<>();

        // TODO 根据iccid查询SIM卡费用
        Map<String, BigDecimal> cardFeeMap = new HashMap<>();

        List<String> notSameVersionList = new LinkedList<>();
        List<String> lifetimeVersionList = new LinkedList<>();
        List<SearchForRefillByImeiResDto.SearchCarDto> resCarList = new LinkedList<>();
        Object version = null;
        for (Car car : carList) {
            String imei = car.getImei();
            Object currVersion = versionMap.get(imei);
            if (false) { // TODO 终身版本检测
                lifetimeVersionList.add(imei);
                continue;
            } else if (Objects.isNull(version)) {
                version = currVersion;
            } else if (!Objects.equals(version, currVersion)) {
                notSameVersionList.add(imei);
                continue;
            }
            SearchForRefillByImeiResDto.SearchCarDto searchCarDto = new SearchForRefillByImeiResDto.SearchCarDto();
            searchCarDto.setImei(imei);
            searchCarDto.setMachineName(car.getMachineName());
            searchCarDto.setIccid(car.getIccid());
            // TODO searchCarDto.setServiceFee(currVersion);
            searchCarDto.setCardFee(cardFeeMap.get(car.getIccid()));
            resCarList.add(searchCarDto);
        }
        SearchForRefillByImeiResDto searchForRefillByImeiResDto = new SearchForRefillByImeiResDto();
        searchForRefillByImeiResDto.setCarList(resCarList);
        searchForRefillByImeiResDto.setLifetimeVersionList(lifetimeVersionList);
        searchForRefillByImeiResDto.setNotExistsList(imeiList);
        searchForRefillByImeiResDto.setNotSameVersionList(notSameVersionList);
        return searchForRefillByImeiResDto;
    }

    @Override
    public SearchForUpgradeByImeiResDto searchForUpgradeByImei(TokenUser tokenUser, SearchForUpgradeByImeiReqDto reqDto) {
        List<Long> entIdList = userService.getEntIdListByEmployee(tokenUser, tokenUser.getEntId());
        List<String> imeiList = new ArrayList<>(reqDto.getImeiList());
        List<Car> carList = carDao.searchForUpgradeByImei(entIdList, imeiList);

        List<String> existsImeiList = new LinkedList<>();
        List<String> iccidList = new LinkedList<>();
        for (Car car : carList) {
            String imei = car.getImei();
            // imeiList只保留不存在的imei
            imeiList.remove(imei);
            existsImeiList.add(imei);
            iccidList.add(car.getIccid());
        }
        // TODO 根据existsImeiList查询版本费用
        Map<String, Object> versionMap = new HashMap<>();

        List<String> notSameVersionList = new LinkedList<>();
        List<String> cannotUpgradeList = new LinkedList<>();
        List<SearchForUpgradeByImeiResDto.SearchCarDto> resCarList = new LinkedList<>();
        Object version = null;
        for (Car car : carList) {
            String imei = car.getImei();
            Object currVersion = versionMap.get(imei);
            if (false) { // TODO 不可升级版本检测
                cannotUpgradeList.add(imei);
                continue;
            } else if (Objects.isNull(version)) {
                version = currVersion;
            } else if (!Objects.equals(version, currVersion)) {
                notSameVersionList.add(imei);
                continue;
            }
            SearchForUpgradeByImeiResDto.SearchCarDto searchCarDto = new SearchForUpgradeByImeiResDto.SearchCarDto();
            searchCarDto.setImei(imei);
            searchCarDto.setMachineName(car.getMachineName());
            searchCarDto.setIccid(car.getIccid());
            // TODO searchCarDto.setServiceFee(currVersion);
            resCarList.add(searchCarDto);
        }
        SearchForUpgradeByImeiResDto searchForUpgradeByImeiResDto = new SearchForUpgradeByImeiResDto();
        searchForUpgradeByImeiResDto.setCarList(resCarList);
        searchForUpgradeByImeiResDto.setCannotUpgradeList(cannotUpgradeList);
        searchForUpgradeByImeiResDto.setNotExistsList(imeiList);
        searchForUpgradeByImeiResDto.setNotSameVersionList(notSameVersionList);
        return searchForUpgradeByImeiResDto;
    }

    @Override
//    @Transactional(rollbackFor = Exception.class)
    public ImportInfoResDto validImportInfo(TokenUser tokenUser, Long batchId, Integer machineTypeId, Long entId, Long versionId, Integer lifetime, List<ValidImportInfoDto> reqDtoList) {
        Boolean isVideoDevice = videoDeviceImportCheckServices.isVideoDevice(machineTypeId);
        // 是否是视频设备
        if (isVideoDevice){
            Boolean hasPermissions = videoDeviceImportCheckServices.hasVideoDevicePermissions(tokenUser);
            // 是否有视频设备导入权限
            if (!hasPermissions){
                List<InvalidImportInfoResDto> resDtoList =  reqDtoList.stream().map(item->
                                InvalidImportInfoResDto.builder()
                                        .imei(item.getImei())
                                        .code(Integer.valueOf(ErrorTranslateCode.VIDEO_DEVICE_IMPORT_FAILED.getTransCode()))
                                        .msg("操作失败，视频设备相关操作请联系上级进行处理").build())
                        .collect(Collectors.toList());
                return new ImportInfoResDto(batchId, reqDtoList.size(), resDtoList);
            }
        }


        CarPreimportBatch carPreimportBatch = null;
        if (Objects.nonNull(batchId)) {
            carPreimportBatch = getCarPreimportBatchAndCheck(tokenUser, batchId);
        }
        List<InvalidImportInfoResDto> resDtoList = new LinkedList<>();
        List<String> validFormatImeiList = new LinkedList<>();
        List<String> invalidFormatImeiList = new LinkedList<>();
        Map<String/* imei */, String/* iccid */> iccidMap = new HashMap<>();
        for (ValidImportInfoDto validImportInfoDto : reqDtoList) {
            String imei = validImportInfoDto.getImei();
            String iccid = validImportInfoDto.getIccid();
            if (ImeiUtil.isImei(imei)) {
                validFormatImeiList.add(imei);
                if (StringUtil.isNotBlank(iccid)) {
                    iccidMap.put(imei, iccid);
                }
                continue;
            }
            invalidFormatImeiList.add(imei);
        }
        List<String> existsImeiList = new ArrayList<>();
        List<String> noVideoToProImeiList = new ArrayList<>();
        List<String> videoToLifeImeiList = new ArrayList<>();

        if (CollectionUtils.isNotEmpty(validFormatImeiList)) {
            existsImeiList.addAll(carDao.getExistsImei(validFormatImeiList));
            validFormatImeiList.removeAll(existsImeiList);
        }
        if (CollectionUtils.isNotEmpty(validFormatImeiList)) {
            existsImeiList.addAll(carPreimportBatchDetailDao.getExistsImei(validFormatImeiList));
            validFormatImeiList.removeAll(existsImeiList);
        }
        if (CollectionUtils.isNotEmpty(validFormatImeiList)) {
            // 设备类型校验
            if (!isVideoDevice) {
                if (Objects.equals(versionId, VersionConstant.VIDEO_VERSION_ID)) {
                    noVideoToProImeiList.addAll(validFormatImeiList);
                    validFormatImeiList.removeAll(noVideoToProImeiList);
                }
            } else if (!Objects.equals(versionId, VersionConstant.BASE_VERSION_ID) && Objects.equals(lifetime, CarConstant.LIFE_LONG)) {
                videoToLifeImeiList.addAll(validFormatImeiList);
                validFormatImeiList.removeAll(videoToLifeImeiList);
            }
        }

        int count = 0;
        // 存在没有问题的imei则创建批次
        if (CollectionUtils.isEmpty(resDtoList) && CollectionUtils.isNotEmpty(validFormatImeiList)) {
            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
            if(Objects.isNull(batchId)) {
                carPreimportBatch = createCarPreimportBatch(tokenUser, machineTypeId, entId, now);
            }
            List<CarPreimportBatchDetail> detailList = new LinkedList<>();
            for (String imei : validFormatImeiList) {
                CarPreimportBatchDetail carPreimportBatchDetail = new CarPreimportBatchDetail();
                carPreimportBatchDetail.setBatchDetailId(SnowFlakeComponent.getInstance().nextId());
                carPreimportBatchDetail.setBatchId(carPreimportBatch.getBatchId());
                carPreimportBatchDetail.setImei(imei);
                carPreimportBatchDetail.setMachineName(carPreimportBatch.getMachineTypeName() + "-" + imei.substring(9, 15));
                carPreimportBatchDetail.setIccid(iccidMap.get(imei));
                carPreimportBatchDetail.setCreateTime(now);
                detailList.add(carPreimportBatchDetail);
            }
            List<List<CarPreimportBatchDetail>> partition = Lists.partition(detailList, BatchLimitConstant.MAX_COUNT_1000);
            for (List<CarPreimportBatchDetail> carPreimportBatchDetails : partition) {
                try {
                    carPreimportBatchDetailDao.insertBatch(carPreimportBatchDetails);
                } catch (DuplicateKeyException duplicateKeyException) {
                    log.error("carPreimportBatchDetailDao duplicateKeyException error detailList:{}", JSON.toJSONString(detailList), duplicateKeyException);
                    existsImeiList.addAll(carPreimportBatchDetailDao.getExistsImei(validFormatImeiList));
                }  catch (Exception e){
                    log.error("carPreimportBatchDetailDao.insertBatch error detailList:{}", JSON.toJSONString(detailList), e);
                }
            }
            if (CollectionUtils.isEmpty(existsImeiList)){
                count = detailList.size();
                if (Objects.isNull(batchId)) {
                    mQProducer.sendDelayCarPreimportBatchDelete(carPreimportBatch.getBatchId());
                }
            }
        }
        if (Objects.nonNull(batchId)) {
            count = carPreimportBatchDetailDao.getBatchCount(carPreimportBatch.getBatchId());
        }
        generateInvalidImportInfoResDto(resDtoList, invalidFormatImeiList, Integer.valueOf(ErrorTranslateCode.IMEI_ILLEGALITY.getTransCode()),"imei号不合法");
        generateInvalidImportInfoResDto(resDtoList, existsImeiList, Integer.valueOf(ErrorTranslateCode.IMEI_ALREADY_EXISTS.getTransCode()),"imei已存在");
        generateInvalidImportInfoResDto(resDtoList, noVideoToProImeiList, Integer.valueOf(ErrorTranslateCode.ONLY_VIDEO_DEVICE_IMPORT_ALLOWED.getTransCode()), "仅视频设备可导入至视频Pro版");
        generateInvalidImportInfoResDto(resDtoList, videoToLifeImeiList, Integer.valueOf(ErrorTranslateCode.VIDEO_DEVICE_IMPORT_LIFETIME_CARD_FORBIDDEN.getTransCode()), "视频设备无法导入为终生卡");
        return new ImportInfoResDto(Objects.isNull(carPreimportBatch) ? null : carPreimportBatch.getBatchId(), count, resDtoList);
    }

    private CarPreimportBatch getCarPreimportBatchAndCheck(TokenUser tokenUser, Long batchId) {
        CarPreimportBatch carPreimportBatch = carPreimportBatchDao.get(batchId);
        if (Objects.isNull(carPreimportBatch) || !Objects.equals(carPreimportBatch.getEmployeeId(), tokenUser.getUserId())) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        return carPreimportBatch;
    }

    @Override
//    @Transactional(rollbackFor = Exception.class)
    public CarPreimportBatch createCarPreimportBatch(TokenUser tokenUser, Integer machineTypeId, Long entId, LocalDateTime now) {
        String machineTypeName = machineTypeService.getMachineTypeName(tokenUser, machineTypeId);
        if (Objects.isNull(machineTypeName)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        CarPreimportBatch carPreimportBatch = new CarPreimportBatch();
        carPreimportBatch.setBatchId(SnowFlakeComponent.getInstance().nextId());
        carPreimportBatch.setEmployeeId(tokenUser.getUserId());
        carPreimportBatch.setEntId(tokenUser.getEntId());
        carPreimportBatch.setTargetEntId(entId);
        carPreimportBatch.setMachineTypeId(machineTypeId);
        carPreimportBatch.setMachineTypeName(machineTypeName);
        carPreimportBatch.setCreateTime(now);
        carPreimportBatchDao.insert(carPreimportBatch);
        return carPreimportBatch;
    }
    
    @Deprecated
    private List<String> getImeiMatchDeptId(List<String> imeiList, Long deptId) {
        return carDao.getImeiMatchDeptId(imeiList, deptId);
    }

    private void changeDepartmentBatch(Long deptId, List<String> imeiList, String utcNowTime) {
        carDao.changeDepartmentBatch(deptId, imeiList, utcNowTime);
    }
    @Override
    public Integer getCountByEntId(Long entId) {
        return carDao.getCountByEntId(entId);
    }

    @Override
    public List<EntCountResDto> getCountByEntIdList(List<Long> enterpriseList) {
        return carDao.getCountByEntIdList(enterpriseList);
    }

    @Override
    public DeviceDetailResDto deviceDetail(TokenUser tokenUser, Long carId) {
        authService.checkDeviceAuth(tokenUser, carId);
        Car car = carDao.getByCarId(carId);
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        DeviceDetailResDto deviceDetailResDto = CarConvertor.INSTANCE.toDeviceDetailResDto(car);
        String machineTypeName = machineTypeService.getMachineTypeName(tokenUser, car.getMachineType());
        if (StringUtils.isBlank(machineTypeName)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        deviceDetailResDto.setMachineTypeName(machineTypeName);
//        deviceDetailResDto.setServiceTime(getServiceTimeDisplay(car));
//        deviceDetailResDto.setCustomExpireTime(getCustomExpireTimeDisplay(car));
        Integer machineTypeId = car.getMachineType();
        if (MachineTypeConstant.PET_TYPES.contains(machineTypeId)) {
            deviceDetailResDto.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_PET);
        } else {
            deviceDetailResDto.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_CAR);
        }
        // 卫星模组
        if (MachineTypeConstant.SATELLITE_TYPES.contains(car.getMachineType())) {
            // 获取卫星模组id
            String satelliteId = redisService.get(RedisConstant.getTerHashId(deviceDetailResDto.getImei()), RedisConstant.TERMINAL_SATELLITE_MODULE_ID_VIEW);
            if (StringUtils.isNotBlank(satelliteId)) {
                deviceDetailResDto.setSatelliteId(satelliteId);
            }
        }
        return deviceDetailResDto;
    }

//    private String getServiceTimeDisplay(Car car) {
//        return Objects.nonNull(car.getActiveTime()) ? car.getServiceTime() : UNKNOWN;
//    }
//
//    private String getCustomExpireTimeDisplay(Car car) {
//        return Objects.equals(car.getServiceTime(), car.getCustomExpireTime()) ? getServiceTimeDisplay(car) : car.getCustomExpireTime();
//    }

    @Override
    public Integer existsBound(Long userId, Long carId) {
        return toClientUserCarBoundDao.exists(userId, carId);
    }

    @Override
    public List<CarDto> getCarList(TokenUser tokenUser, GetCarListReqDto reqDto) {
        switch (tokenUser.getUserType()) {
            case UserConstant.USER_TYPE_SAAS:
                return getCarListForSaas(tokenUser, reqDto);
            case UserConstant.USER_TYPE_CAR:
                return getCarListForCar(tokenUser, reqDto);
            case UserConstant.USER_TYPE_CLIENT:
                return getCarListForClient(tokenUser, reqDto);
            default:
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    @Override
    public List<CarBriefInfoResDto> getDeviceByNameOrImei(TokenUser tokenUser, String queryStr, Integer pageSize, Integer pageIndex, Boolean onlyVideo) {
        switch (tokenUser.getUserType()) {
            case UserConstant.USER_TYPE_SAAS:
                return getDeviceByNameOrImeiForSaas(tokenUser, queryStr,pageSize, pageIndex, onlyVideo);
            case UserConstant.USER_TYPE_CAR:
                return getDeviceByNameOrImeiForCar(tokenUser, queryStr,pageSize, pageIndex, onlyVideo);
            case UserConstant.USER_TYPE_CLIENT:
                return getDeviceByNameOrImeiForClient(tokenUser, queryStr,pageSize, pageIndex, onlyVideo);
            default:
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    private List<CarBriefInfoResDto> getDeviceByNameOrImeiForClient(TokenUser tokenUser, String queryStr, Integer pageSize, Integer pageIndex, Boolean onlyVideo) {
        Integer rowCount = pageSize;
        Integer rowIndex = (pageIndex-1)*pageSize;
        return CarConvertor.INSTANCE.toCarBriefInfoResDtoList(carDao.getDeviceByNameOrImeiForClient(tokenUser.getUserId(), queryStr, rowCount, rowIndex, onlyVideo));
    }

    private List<CarBriefInfoResDto> getDeviceByNameOrImeiForCar(TokenUser tokenUser, String queryStr, Integer pageSize, Integer pageIndex, Boolean onlyVideo) {
        Car car = carDao.getByCarId(tokenUser.getUserId());
        if (Objects.nonNull(car)
            && ((Objects.nonNull(car.getImei()) && car.getImei().contains(queryStr))
                    || (Objects.nonNull(car.getMachineName()) && car.getMachineName().contains(queryStr)))) {
            // 判断是否只查询视频设备
            if (BooleanUtils.isTrue(onlyVideo)) {
                if (Objects.equals(car.getDeviceType(), MachineTypeConstant.MACHINE_TYPE_VIDEO)) {
                    return Collections.singletonList(CarConvertor.INSTANCE.toCarBriefInfoResDto(car));
                }
            } else {
                return Collections.singletonList(CarConvertor.INSTANCE.toCarBriefInfoResDto(car));
            }
        }
        return Collections.emptyList();
    }

    private List<CarBriefInfoResDto> getDeviceByNameOrImeiForSaas(TokenUser tokenUser, String queryStr, Integer pageSize, Integer pageIndex, Boolean onlyVideo) {
        Integer rowCount = pageSize;
        Integer rowIndex = (pageIndex-1)*pageSize;
        String[] queryStrList = queryStr.trim().split(",");
        boolean isImeiList = true;
        
        for (String query : queryStrList) {
            isImeiList = ImeiUtil.isImei(query) && isImeiList;
        }
        
        List<Car> cars = new ArrayList<>();
        if (isImeiList) {
            cars.addAll(carDao.getDeviceByImeiForSaas(tokenUser.getEntId(), Arrays.asList(queryStrList), rowCount, rowIndex, onlyVideo));
        } else {
            cars.addAll(carDao.getDeviceByNameOrImeiForSaas(tokenUser.getEntId(), queryStr, rowCount, rowIndex, onlyVideo, searchConfig.isSupportFuzzySearch(tokenUser)));
        }
        return CarConvertor.INSTANCE.toCarBriefInfoResDtoList(cars);
    }

    private List<CarDto> getCarListForClient(TokenUser tokenUser, GetCarListReqDto reqDto) {
        List<CarDto> carDtoList = carDao.getCarListForClient(tokenUser.getUserId());
        if (Objects.isNull(reqDto.getCarId())) {
            return carDtoList;
        }
        boolean hasAuth = carDtoList.stream()
                .map(CarDto::getCarId)
                .anyMatch(carId -> Objects.equals(carId, reqDto.getCarId()));
        if (!hasAuth) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        return carDtoList;
    }

    private List<CarDto> getCarListForCar(TokenUser tokenUser, GetCarListReqDto reqDto) {
        if (Objects.nonNull(reqDto.getCarId())
                && !Objects.equals(tokenUser.getUserId(), reqDto.getCarId())) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        CarDto carDto = carDao.getSingleCarForList(tokenUser.getUserId());
        return Collections.singletonList(carDto);
    }

    private List<CarDto> getCarListForSaas(TokenUser tokenUser, GetCarListReqDto reqDto) {
        Integer entType = tokenUser.getEntType();
        if (EntType.DISTRIBUTOR.getValue().equals(entType)
            || EntType.SERVICE_PROVIDER.getValue().equals(entType)) {
            return getCarListForEnt(tokenUser, reqDto);
        } else if (EntType.GOVERNMENT_ENTERPRISE.getValue().equals(entType)) {
            return getCarListForEnt(tokenUser, reqDto);
        }
        throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
    }
    @Deprecated
    private List<CarDto> getCarListForDept(TokenUser tokenUser, GetCarListReqDto reqDto) {
        Long deptId = getDeptId(tokenUser, reqDto);
        return carDao.getCarListForDept(deptId);
    }

    private Long getDeptId(TokenUser tokenUser, GetCarListReqDto reqDto) {
        Long targetDeptId;
        Long deptId = userService.getDeptIdByEmployeeId(tokenUser.getUserId());
        List<Long> deptIdList = userService.getDeptIdListByEmployee(tokenUser.getUserId(), deptId);
        if (Objects.nonNull(reqDto.getCarId())) {
            Car car = carDao.getByCarId(reqDto.getCarId());
            targetDeptId = car.getDeptId();
            if (!deptIdList.contains(targetDeptId)) {
                throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
            }
            if (Objects.nonNull(reqDto.getDeptId())
                && !Objects.equals(reqDto.getDeptId(), targetDeptId)) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
        } else if (Objects.nonNull(reqDto.getDeptId())) {
            if (!deptIdList.contains(reqDto.getDeptId())) {
                throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
            }
            targetDeptId = reqDto.getDeptId();
        } else {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        return targetDeptId;
    }

    private List<CarDto> getCarListForEnt(TokenUser tokenUser, GetCarListReqDto reqDto) {
        Long entId = getEntId(tokenUser, reqDto);
        return carDao.getCarListForEnt(entId);
    }

    private Long getEntId(TokenUser tokenUser, GetCarListReqDto reqDto) {
        Long targetEntId;
        List<Long> entIdList = userService.getEntIdListByEmployee(tokenUser, tokenUser.getEntId());
        if (Objects.nonNull(reqDto.getCarId())) {
            Car car = carDao.getByCarId(reqDto.getCarId());
            targetEntId = car.getEntId();
            if (!entIdList.contains(targetEntId)) {
                throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
            }
            if(Objects.nonNull(reqDto.getEntId())
                && !Objects.equals(reqDto.getEntId(), targetEntId)) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
        } else if (Objects.nonNull(reqDto.getEntId())) {
            if (!entIdList.contains(reqDto.getEntId())) {
                throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
            }
            targetEntId = reqDto.getEntId();
        } else {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        return targetEntId;
    }

    @Override
    public CarDto getByConditionByEntId(String condition, Long entId) {
        Car car = carDao.getByConditionByEntId(condition, entId);
        return BeanUtil.copyToEntity(car, CarDto.class);
    }

    @Override
    public CarOverviewVo getCarOverview(TokenUser user) {
        CarOverviewVo carOverviewVo = new CarOverviewVo();
        String firstDay = DateTimeUtil.getNowMonthFD();
        carOverviewVo.setIncreaseMachine(carDao.getIncreaseMachineByEntIdBefore(user.getEntId(), firstDay));
        String entIdKey = RedisConstant.getSassEntTreeKey(user.getEntId());
        String entIdKeyString = redisService.get(entIdKey, user.getEntId().toString());
        if (StringUtil.isNotBlank(entIdKeyString)){
            EnterpriseTreeResDto updateEntDto = JSON.parseObject(entIdKeyString, EnterpriseTreeResDto.class);
            carOverviewVo.setStockQuantity(updateEntDto.getDeviceCount());
            carOverviewVo.setAllCount(updateEntDto.getAllDeviceCount());
            return carOverviewVo;
        }
        carOverviewVo.setStockQuantity(carDao.getStockCountByEntId(user.getEntId()));
        carOverviewVo.setAllCount(carDao.getAllCountByEntId(user.getEntId()));
        return carOverviewVo;
    }

    @Override
    public CarStatusCountVo getCarStatusCount(Boolean includeSubFlag, TokenUser user) {
        CarStatusCountVo carStatusCountVo = new CarStatusCountVo();
        int carCount;
        int onlineCount = 0;
        int noUsedCount = 0;
        int offlineCount = 0;
        Map<String, Object> param = new HashMap<>();
        if (!includeSubFlag) {
            param.put("entId", user.getEntId());
            List<Car> carList = carDao.getCarStatusByParam(param);
            carCount = CollectionUtils.isEmpty(carList) ? 0 : carList.size();
            if (carCount != 0) {
                // 计算在线和离线数量
                for (Car car : carList) {
                    Integer online = car.getOnline();
                    if (Objects.isNull(car.getActiveTime())) {
                        noUsedCount += 1;
                    } else if (Objects.equals(online, 1) || Objects.equals(online, 3)) {
                        // 1\3在线，0\4离线
                        onlineCount += 1;
                    }
                }
            }
            offlineCount = carCount - noUsedCount - onlineCount;
        } else {
            StatisticEnterpriseDeviceCount statisticEnterpriseDeviceCount = statisticEnterpriseDeviceCountV2(user, user.getEntId());
            carCount = Objects.nonNull(statisticEnterpriseDeviceCount.getRestock())?statisticEnterpriseDeviceCount.getRestock():0;
            onlineCount = Objects.nonNull(statisticEnterpriseDeviceCount.getOnline())?statisticEnterpriseDeviceCount.getOnline():0;
            noUsedCount = Objects.nonNull(statisticEnterpriseDeviceCount.getNotUsed())?statisticEnterpriseDeviceCount.getNotUsed():0;
            offlineCount = Objects.nonNull(statisticEnterpriseDeviceCount.getOffline())?statisticEnterpriseDeviceCount.getOffline():0;
        }
        carStatusCountVo.setAllCount(carCount);
        carStatusCountVo.setOnlineCount(onlineCount);
        carStatusCountVo.setOfflineCount(offlineCount);
        carStatusCountVo.setNotActiveCount(noUsedCount);

        // 体验账号显示固定数据
        if (Objects.equals(RoleConstant.Role.TOB_EXPERIENCE_ACCOUNT.getRoleId(), user.getRoleId()) && ObjectUtil.isNotEmpty(carStatusCountVo)) {
            int allCount = carStatusCountVo.getAllCount() - carStatusCountVo.getNotActiveCount();
            int i = allCount / 7;
            carStatusCountVo.setOnlineCount(allCount - i);
            carStatusCountVo.setOfflineCount(i);
        }

        return carStatusCountVo;
    }

    @Override
    public List<UserCount> findCarCountAll() {
        return carDao.findCarCountAll();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCarImportBatch(TokenUser tokenUser, Long batchId) {
        if (functionPackageService.hasOrder(batchId, Arrays.asList(SaasOrderConstant.OperateType.DEVICE_IMPORT.getOperateType()))) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        int affected = carPreimportBatchDao.deleteByOwner(batchId, tokenUser.getUserId());
        if (affected > 0) {
            carPreimportBatchDetailDao.deleteBatch(batchId, BatchLimitConstant.MAX_COUNT_5000);
        } else {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
    }

    @Override
//    @Transactional(rollbackFor = Exception.class)
    public RefillInfoResDto validRefillImei(TokenUser tokenUser, Long batchId, Integer renewLifeTime, List<String> imeiList) {
        CarPrerefillBatch carPrerefillBatch = null;
        if (Objects.nonNull(batchId)) {
            carPrerefillBatch = getCarPrerefillBatchAndCheck(tokenUser, batchId);
        }

//        List<Car> carList = searchByImei(tokenUser, imeiList);

        List<Car> carList = searchCarsByImei(tokenUser, imeiList);

        List<String> existsImeiList = new LinkedList<>();
        List<String> videoDeviceImeiList = new LinkedList<>();
        for (Car car : carList) {
            String imei = car.getImei();
            imeiList.remove(imei);
            existsImeiList.add(imei);
            // 是否是视频设备
            if (videoDeviceImportCheckServices.isVideoDevice(car.getMachineType())){
                videoDeviceImeiList.add(imei);
            }
        }

        List<InvalidRefillInfoResDto> resDtoList = new LinkedList<>();
        generateInvalidRefillInfoResDto(resDtoList, imeiList, Integer.valueOf(ErrorTranslateCode.IMEI_NO_EXIST.getTransCode()), "imei不存在");

        // 是否有视频设备权限
        Boolean hasPermissions = videoDeviceImportCheckServices.hasVideoDevicePermissions(tokenUser);
        if(!hasPermissions){
            generateInvalidRefillInfoResDto(resDtoList, videoDeviceImeiList, Integer.valueOf(ErrorTranslateCode.VIDEO_DEVICE_IMPORT_FAILED.getTransCode()), "操作失败，视频设备相关操作请联系上级进行处理");
            existsImeiList.removeAll(videoDeviceImeiList);
        }

        if (CollectionUtils.isNotEmpty(existsImeiList)) {
            List<String> alreadyPrerefillList = carPrerefillBatchDetailDao.getExistsImei(existsImeiList);
            existsImeiList.removeAll(alreadyPrerefillList);
            carList.removeIf(car -> alreadyPrerefillList.contains(car.getImei()));
            generateInvalidRefillInfoResDto(resDtoList, alreadyPrerefillList, Integer.valueOf(ErrorTranslateCode.IMEI_ALREADY_EXISTS.getTransCode()), "IMEI已存在");
        }

        if (CollectionUtils.isNotEmpty(existsImeiList)) {
            List<SaasCarVersion> versionList = saasCarVersionService.getByImeis(existsImeiList);
            if (!Objects.equals(existsImeiList.size(), versionList.size())) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            Map<String/* imei */, SaasCarVersion/* 版本信息 */> versionMap = versionList.stream()
                    .collect(Collectors.toMap(SaasCarVersion::getImei, Function.identity()));
            SaasCarVersion saasCarVersion = versionMap.get(org.springframework.util.CollectionUtils.firstElement(existsImeiList));
            Long versionId = saasCarVersion.getVersionId();

            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
            if (Objects.isNull(batchId)) {
                carPrerefillBatch = createCarPrerefillBatch(tokenUser, versionId, now);
            }
            versionId = carPrerefillBatch.getVersionId();

            List<CarPrerefillBatchDetail> detailList = new LinkedList<>();
            // 暂时取消线上支付，所以取消代理
            // if (!functionPackageService.checkSaasVersionAgentConfigExists(tokenUser.getEntId(), versionId)) {
            //     generateInvalidRefillInfoResDto(resDtoList,
            //             existsImeiList,
            //             "版本未开放，请联系上级服务商");
            // } else {
            List<String> notSameVersionList = new LinkedList<>();
            List<String> lifetimeVersionList = new LinkedList<>();
            List<String> baseVersionList = new LinkedList<>();
            List<String> videoDeviceToLifeList = new LinkedList<>();
            for (Car car : carList) {
                if (!existsImeiList.contains(car.getImei())) {
                    continue;
                }
                String imei = car.getImei();
                SaasCarVersion currVersion = versionMap.get(imei);
                Long currVersionId = currVersion.getVersionId();
                if (VersionConstant.BASE_VERSION_ID.equals(currVersionId)) {
                    baseVersionList.add(imei);
                    continue;
                } else if (Objects.equals(currVersion.getLifetime(), Boolean.TRUE)) {
                    lifetimeVersionList.add(imei);
                    continue;
                } else if (videoDeviceImportCheckServices.isVideoDevice(car.getMachineType()) && Objects.equals(renewLifeTime, CarConstant.LIFE_LONG)) {
                    videoDeviceToLifeList.add(imei);
                    continue;
                } else if (!Objects.equals(versionId, currVersionId)) {
                    notSameVersionList.add(imei);
                    continue;
                }
                CarPrerefillBatchDetail carPrerefillBatchDetail = new CarPrerefillBatchDetail();
                carPrerefillBatchDetail.setBatchDetailId(SnowFlakeComponent.getInstance().nextId());
                carPrerefillBatchDetail.setBatchId(carPrerefillBatch.getBatchId());
                carPrerefillBatchDetail.setImei(car.getImei());
                carPrerefillBatchDetail.setMachineName(car.getMachineName());
                carPrerefillBatchDetail.setIccid(car.getIccid());
                carPrerefillBatchDetail.setCreateTime(now);
                detailList.add(carPrerefillBatchDetail);
            }
            generateInvalidRefillInfoResDto(resDtoList, notSameVersionList, Integer.valueOf(ErrorTranslateCode.VERSIONS_ARE_INCONSISTENT.getTransCode()), "版本不一致");
            generateInvalidRefillInfoResDto(resDtoList, lifetimeVersionList, Integer.valueOf(ErrorTranslateCode.THE_LIFETIME_RENEWED_FORBIDDEN.getTransCode()), "终身版本无需续订");
            generateInvalidRefillInfoResDto(resDtoList, baseVersionList, Integer.valueOf(ErrorTranslateCode.THE_BASIC_EDITION_IS_NOT_RENEWABLE.getTransCode()), "基础版不可续订,请先升级");
            generateInvalidRefillInfoResDto(resDtoList, videoDeviceToLifeList, Integer.valueOf(ErrorTranslateCode.VIDEO_DEVICES_NOT_RENEWED_LIFETIME.getTransCode()), "视频设备无法续费为终生卡");
            // }
            if (CollectionUtils.isNotEmpty(detailList)) {
                carPrerefillBatchDetailDao.insertBatch(detailList);
                // optimize 可以捕获键重复异常，重新过滤已添加设备和重新插入
                // optimize 可以二次校验避免并发问题出现设备重复导入
                if (Objects.isNull(batchId)) {
                    mQProducer.sendDelayCarPrerefillBatchDelete(carPrerefillBatch.getBatchId());
                }
            } else {
                carPrerefillBatchDao.delete(carPrerefillBatch.getBatchId());
                carPrerefillBatch.setBatchId(null);
                // TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            }
        }

        return new RefillInfoResDto(Objects.isNull(carPrerefillBatch) ? null: carPrerefillBatch.getBatchId(), resDtoList);
    }

    private CarPrerefillBatch getCarPrerefillBatchAndCheck(TokenUser tokenUser, Long batchId) {
        CarPrerefillBatch carPrerefillBatch = carPrerefillBatchDao.get(batchId);
        if (Objects.isNull(carPrerefillBatch) || !Objects.equals(carPrerefillBatch.getEmployeeId(), tokenUser.getUserId())) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        return carPrerefillBatch;
    }

    @Override
    public List<Car> searchByImei(TokenUser tokenUser, List<String> imeiList) {
        if (CollectionUtils.isEmpty(imeiList)) {
            return Collections.emptyList();
        }
        switch (tokenUser.getUserType()) {
            case UserConstant.USER_TYPE_SAAS:
                return searchByImeiForSaas(tokenUser, imeiList);
            case UserConstant.USER_TYPE_CAR:
                return searchByImeiForCar(tokenUser, imeiList);
            case UserConstant.USER_TYPE_CLIENT:
                return searchByImeiForClient(tokenUser, imeiList);
            default:
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    private List<Car> searchCarsByImei(TokenUser tokenUser, List<String> imeiList) {
        if (CollectionUtils.isEmpty(imeiList)) {
            return Collections.emptyList();
        }
        switch (tokenUser.getUserType()) {
            case UserConstant.USER_TYPE_SAAS:
                return searchCarsByImeiForSaas(tokenUser, imeiList);
            case UserConstant.USER_TYPE_CAR:
                return searchByImeiForCar(tokenUser, imeiList);
            case UserConstant.USER_TYPE_CLIENT:
                return searchByImeiForClient(tokenUser, imeiList);
            default:
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    private List<Car> searchByImeiForClient(TokenUser tokenUser, List<String> imeiList) {
        return carDao.searchByImeiForClient(tokenUser.getUserId(), imeiList);
    }

    private List<Car> searchByImeiForCar(TokenUser tokenUser, List<String> imeiList) {
        CarDto carDto = carDao.getSingleCarForList(tokenUser.getUserId());
        if (Objects.isNull(carDto) || !imeiList.contains(carDto.getImei())) {
            return Collections.emptyList();
        }
        return Collections.singletonList(CarConvertor.INSTANCE.savePoFromDto(carDto));
    }

    private List<Car> searchByImeiForSaas(TokenUser tokenUser, List<String> imeiList) {
        if (CollectionUtils.isEmpty(imeiList)) {
            return Collections.emptyList();
        }
        EnterpriseDto enterpriseDto = enterpriseService.getBaseEntById(tokenUser.getEntId());
        return carDao.searchByImeiForSaas(enterpriseDto.getParentLink(), imeiList);
    }

    private List<Car> searchCarsByImeiForSaas(TokenUser tokenUser, List<String> imeiList) {
        if (CollectionUtils.isEmpty(imeiList)) {
            return Collections.emptyList();
        }
        EnterpriseDto enterpriseDto = enterpriseService.getBaseEntById(tokenUser.getEntId());
        return carDao.searchCarsByImeiForSaas(enterpriseDto.getParentLink(), imeiList);
    }

    private void generateInvalidImportInfoResDto(List<InvalidImportInfoResDto> resDtoList, List<String> imeiList, Integer code, String msg) {
        for (String imei : imeiList) {
            InvalidImportInfoResDto invalidImportInfoResDto = new InvalidImportInfoResDto();
            invalidImportInfoResDto.setImei(imei);
            invalidImportInfoResDto.setCode(code);
            invalidImportInfoResDto.setMsg(msg);
            resDtoList.add(invalidImportInfoResDto);
        }
    }

    private void generateInvalidRefillInfoResDto(List<InvalidRefillInfoResDto> resDtoList, List<String> imeiList, Integer code, String msg) {
        for (String imei : imeiList) {
            InvalidRefillInfoResDto invalidRefillInfoResDto = new InvalidRefillInfoResDto();
            invalidRefillInfoResDto.setImei(imei);
            invalidRefillInfoResDto.setCode(code);
            invalidRefillInfoResDto.setMsg(msg);
            resDtoList.add(invalidRefillInfoResDto);
        }
    }

    @Override
//    @Transactional(rollbackFor = Exception.class)
    public CarPrerefillBatch createCarPrerefillBatch(TokenUser tokenUser, Long versionId, LocalDateTime now) {
        CarPrerefillBatch carPrerefillBatch = new CarPrerefillBatch();
        carPrerefillBatch.setBatchId(SnowFlakeComponent.getInstance().nextId());
        carPrerefillBatch.setEmployeeId(tokenUser.getUserId());
        carPrerefillBatch.setEntId(tokenUser.getEntId());
        carPrerefillBatch.setVersionId(versionId);
        carPrerefillBatch.setCreateTime(now);
        carPrerefillBatchDao.insert(carPrerefillBatch);
        return carPrerefillBatch;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCarRefillBatch(TokenUser tokenUser, Long batchId) {
        if (functionPackageService.hasOrder(batchId, Arrays.asList(SaasOrderConstant.OperateType.VERSION_RENEW.getOperateType(), SaasOrderConstant.OperateType.VERSION_RENEW_INCLUDE_SIM_CARD_RENEW.getOperateType()))) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        int affected = carPrerefillBatchDao.deleteByOwner(batchId, tokenUser.getUserId());
        if (affected > 0) {
            carPrerefillBatchDetailDao.deleteBatch(batchId);
        } else {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
    }

    @Override
//    @Transactional(rollbackFor = Exception.class)
    public UpgradeInfoResDto validUpgradeImei(TokenUser tokenUser, Long batchId, Long upVersionId, Integer lifetime, List<String> imeiList) {
        CarPreupgradeBatch carPreupgradeBatch = null;
        if (Objects.nonNull(batchId)) {
            carPreupgradeBatch = getCarPreupgradeBatchAndCheck(tokenUser, batchId);
        }

        imeiList = imeiList.stream().distinct().collect(toList());
        List<Car> carList = searchByImei(tokenUser, imeiList);

        List<String> videoDeviceImeiList = new LinkedList<>();
        Map<String/* imei */, Integer/* deviceType */> imeiDeviceTypeMap=new HashMap<>();
        List<String> existsImeiList = new LinkedList<>();
        for (Car car : carList) {
            String imei = car.getImei();
            imeiList.remove(imei);
            existsImeiList.add(imei);
            //是否是视频设备
            if (videoDeviceImportCheckServices.isVideoDevice(car.getMachineType())) {
                videoDeviceImeiList.add(imei);
                imeiDeviceTypeMap.put(imei, CarConstant.DEVICE_TYPE_VIDEO);
            } else {
                imeiDeviceTypeMap.put(imei, CarConstant.DEVICE_TYPE_OTHER);
            }
        }
        List<InvalidUpgradeInfoResDto> resDtoList = new LinkedList<>();
        generateInvalidUpgradeInfoResDto(resDtoList, imeiList, Integer.valueOf(ErrorTranslateCode.IMEI_NO_EXIST.getTransCode()), "imei不存在");

        // 是否有视频设备权限
        Boolean hasPermissions = videoDeviceImportCheckServices.hasVideoDevicePermissions(tokenUser);
        if(!hasPermissions){
            generateInvalidUpgradeInfoResDto(resDtoList, videoDeviceImeiList, Integer.valueOf(ErrorTranslateCode.VIDEO_DEVICE_IMPORT_FAILED.getTransCode()), "操作失败，视频设备相关操作请联系上级进行处理");
            existsImeiList.removeAll(videoDeviceImeiList);
        }

        if (CollectionUtils.isNotEmpty(existsImeiList)) {
            List<String> alreadyPrerefillList = carPreupgradeBatchDetailDao.getExistsImei(existsImeiList);
            existsImeiList.removeAll(alreadyPrerefillList);
            generateInvalidUpgradeInfoResDto(resDtoList, alreadyPrerefillList, Integer.valueOf(ErrorTranslateCode.IMEI_ALREADY_EXISTS.getTransCode()), "IMEI已存在");
        }

        if (CollectionUtils.isNotEmpty(existsImeiList)) {
            List<SaasCarVersion> carVersionList = saasCarVersionService.getByImeis(existsImeiList);
            if (existsImeiList.size() != carVersionList.size()) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            Map<String/* imei */, Long/* versionId */> imeiVersionMap = carVersionList.stream()
                    .collect(Collectors.toMap(SaasCarVersion::getImei, SaasCarVersion::getVersionId));
            List<String> upgradeFailImeiList = new LinkedList<>();

            for (Map.Entry<String, Long> entry : imeiVersionMap.entrySet()) {
                String imei = entry.getKey();
                Long versionId = entry.getValue();
                Integer deviceType = imeiDeviceTypeMap.get(imei);
                generateInvalidUpgradeInfoResDto(resDtoList, upgradeFailImeiList, versionId, upVersionId, lifetime, imei, deviceType, tokenUser.getLang());
                existsImeiList.removeAll(upgradeFailImeiList);
            }
        }

        if (CollectionUtils.isNotEmpty(existsImeiList)) {
            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
            if (Objects.isNull(batchId)) {
                carPreupgradeBatch = createCarPreupgradeBatch(tokenUser, now);
            }
            List<CarPreupgradeBatchDetail> detailList = new LinkedList<>();
            for (Car car : carList) {
                if (!existsImeiList.contains(car.getImei())) {
                    continue;
                }
                CarPreupgradeBatchDetail carPreupgradeBatchDetail = new CarPreupgradeBatchDetail();
                carPreupgradeBatchDetail.setBatchDetailId(SnowFlakeComponent.getInstance().nextId());
                carPreupgradeBatchDetail.setBatchId(carPreupgradeBatch.getBatchId());
                carPreupgradeBatchDetail.setImei(car.getImei());
                carPreupgradeBatchDetail.setMachineName(car.getMachineName());
                carPreupgradeBatchDetail.setIccid(car.getIccid());
                carPreupgradeBatchDetail.setCreateTime(now);
                detailList.add(carPreupgradeBatchDetail);
            }
            carPreupgradeBatchDetailDao.insertBatch(detailList);
            // optimize 可以捕获键重复异常，重新过滤已添加设备和重新插入
            // optimize 可以二次校验避免并发问题出现设备重复导入
            if (Objects.isNull(batchId)) {
                mQProducer.sendDelayCarPreupgrateBatchDelete(carPreupgradeBatch.getBatchId());
            }
        }
        return new UpgradeInfoResDto(Objects.nonNull(carPreupgradeBatch) ? carPreupgradeBatch.getBatchId() : null, resDtoList);
    }

    private void generateInvalidUpgradeInfoResDto(List<InvalidUpgradeInfoResDto> resDtoList, List<String> upgradeFailImeiList, Long curVersionId, Long upVersionId, Integer lifetime, String imei, Integer deviceType, String lang) {
        List<Integer> errorMsgs = new ArrayList<>();

        if (deviceType.equals(CarConstant.DEVICE_TYPE_OTHER)) {
            if (curVersionId.equals(VersionConstant.BASE_VERSION_ID) && upVersionId.equals(VersionConstant.VIDEO_VERSION_ID)) {
                errorMsgs.add(Integer.valueOf(ErrorTranslateCode.ONLY_VIDEO_DEVICE_UPGRADE_ALLOWED.getTransCode()));
            }
            if (curVersionId.equals(VersionConstant.STANDAR_VERSION_ID) && (upVersionId.equals(VersionConstant.STANDAR_VERSION_ID) || upVersionId.equals(VersionConstant.VIDEO_VERSION_ID))) {
                errorMsgs.add(Integer.valueOf(ErrorTranslateCode.NO_UPGRADE_FOR_NON_VIDEO_DEVICES.getTransCode()));
            }
        } else if (deviceType.equals(CarConstant.DEVICE_TYPE_VIDEO)) {
            if (curVersionId.equals(VersionConstant.STANDAR_VERSION_ID) && upVersionId.equals(VersionConstant.STANDAR_VERSION_ID)) {
                errorMsgs.add(Integer.valueOf(ErrorTranslateCode.DEVICE_ALREADY_STANDARD_VERSION.getTransCode()));
            }
            if (curVersionId.equals(VersionConstant.VIDEO_VERSION_ID)) {
                errorMsgs.add(Integer.valueOf(ErrorTranslateCode.VIDEO_PRO_DEVICE_UPGRADE_FORBIDDEN.getTransCode()));
            }
            if (lifetime.equals(CarConstant.LIFE_LONG)) {
                errorMsgs.add(Integer.valueOf(ErrorTranslateCode.VIDEO_DEVICE_LIFETIME_CARD_UPGRADE_FORBIDDEN.getTransCode()));
            }
        }
        if (CollectionUtils.isNotEmpty(errorMsgs)) {
            List<String> tranErrorMsgs = languageService.getLanguageByCodes(new RemoteGetLanguageByCodeReqDto(lang, errorMsgs)).stream()
                    .map(LanguageTransVo::getTrans)
                    .collect(toList());
            String fullErrorMsg = String.join(",", tranErrorMsgs);
            InvalidUpgradeInfoResDto invalidUpgradeInfoResDto = new InvalidUpgradeInfoResDto();
            invalidUpgradeInfoResDto.setImei(imei);
            invalidUpgradeInfoResDto.setMsg(fullErrorMsg);
            resDtoList.add(invalidUpgradeInfoResDto);
            upgradeFailImeiList.add(imei);
        }
    }

    private CarPreupgradeBatch getCarPreupgradeBatchAndCheck(TokenUser tokenUser, Long batchId) {
        CarPreupgradeBatch carPreupgradeBatch = carPreupgradeBatchDao.get(batchId);
        if (Objects.isNull(carPreupgradeBatch) || !Objects.equals(carPreupgradeBatch.getEmployeeId(), tokenUser.getUserId())) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        return carPreupgradeBatch;
    }

    private void generateInvalidUpgradeInfoResDto(List<InvalidUpgradeInfoResDto> resDtoList, List<String> imeiList, Integer code, String msg) {
        for (String imei : imeiList) {
            InvalidUpgradeInfoResDto invalidUpgradeInfoResDto = new InvalidUpgradeInfoResDto();
            invalidUpgradeInfoResDto.setImei(imei);
            invalidUpgradeInfoResDto.setCode(code);
            invalidUpgradeInfoResDto.setMsg(msg);
            resDtoList.add(invalidUpgradeInfoResDto);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCarUpgradeBatch(TokenUser tokenUser, Long batchId) {
        if (functionPackageService.hasOrder(batchId, Arrays.asList(SaasOrderConstant.OperateType.VERSION_UPGRADE.getOperateType()))) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        int affected = carPreupgradeBatchDao.deleteByOwner(batchId, tokenUser.getUserId());
        if (affected > 0) {
            carPreupgradeBatchDetailDao.deleteBatch(batchId);
        } else {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
    }

    @Override
//    @Transactional(rollbackFor = Exception.class)
    public CarPreupgradeBatch createCarPreupgradeBatch(TokenUser tokenUser, LocalDateTime now) {
        CarPreupgradeBatch carPreupgradeBatch = new CarPreupgradeBatch();
        carPreupgradeBatch.setBatchId(SnowFlakeComponent.getInstance().nextId());
        carPreupgradeBatch.setEmployeeId(tokenUser.getUserId());
        carPreupgradeBatch.setEntId(tokenUser.getEntId());
        carPreupgradeBatch.setCreateTime(now);
        carPreupgradeBatchDao.insert(carPreupgradeBatch);
        return carPreupgradeBatch;
    }

    @Override
    public void deleteCarImport(TokenUser tokenUser, DeleteCarImportReqDto reqDto) {
        if (functionPackageService.hasOrder(reqDto.getBatchId(), Arrays.asList(SaasOrderConstant.OperateType.DEVICE_IMPORT.getOperateType()))) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        CarPreimportBatch carPreimportBatch = carPreimportBatchDao.get(reqDto.getBatchId());
        if (Objects.isNull(carPreimportBatch) || !Objects.equals(carPreimportBatch.getEmployeeId(), tokenUser.getUserId())) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        carPreimportBatchDetailDao.deleteImei(reqDto.getBatchId(), reqDto.getImei());
    }

    @Override
    public void deleteCarRefill(TokenUser tokenUser, DeleteCarRefillReqDto reqDto) {
        if (functionPackageService.hasOrder(reqDto.getBatchId(), Arrays.asList(SaasOrderConstant.OperateType.VERSION_RENEW.getOperateType(), SaasOrderConstant.OperateType.VERSION_RENEW_INCLUDE_SIM_CARD_RENEW.getOperateType()))) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        CarPrerefillBatch carPrerefillBatch = carPrerefillBatchDao.get(reqDto.getBatchId());
        if (Objects.isNull(carPrerefillBatch) || !Objects.equals(carPrerefillBatch.getEmployeeId(), tokenUser.getUserId())) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        carPrerefillBatchDetailDao.deleteImei(reqDto.getBatchId(), reqDto.getImei());
    }

    @Override
    public void deleteCarUpgrade(TokenUser tokenUser, DeleteCarUpgradeReqDto reqDto) {
        if (functionPackageService.hasOrder(reqDto.getBatchId(), Arrays.asList(SaasOrderConstant.OperateType.VERSION_UPGRADE.getOperateType()))) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        CarPreupgradeBatch carPreupgradeBatch = carPreupgradeBatchDao.get(reqDto.getBatchId());
        if (Objects.isNull(carPreupgradeBatch) || !Objects.equals(carPreupgradeBatch.getEmployeeId(), tokenUser.getUserId())) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        carPreupgradeBatchDetailDao.deleteImei(reqDto.getBatchId(), reqDto.getImei());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCarImportBatch(Long batchId) {
        if (functionPackageService.hasOrder(batchId, Arrays.asList(SaasOrderConstant.OperateType.DEVICE_IMPORT.getOperateType()))) {
            return;
        }
        int affected = carPreimportBatchDao.delete(batchId);
        if (affected > 0) {
            carPreimportBatchDetailDao.deleteBatch(batchId, BatchLimitConstant.MAX_COUNT_5000);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCarRefillBatch(Long batchId) {
        if (functionPackageService.hasOrder(batchId, Arrays.asList(SaasOrderConstant.OperateType.VERSION_RENEW.getOperateType(), SaasOrderConstant.OperateType.VERSION_RENEW_INCLUDE_SIM_CARD_RENEW.getOperateType()))) {
            return;
        }
        int affected = carPrerefillBatchDao.delete(batchId);
        if (affected > 0) {
            carPrerefillBatchDetailDao.deleteBatch(batchId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCarUpgradeBatch(Long batchId) {
        if (functionPackageService.hasOrder(batchId, Arrays.asList(SaasOrderConstant.OperateType.VERSION_UPGRADE.getOperateType()))) {
            return;
        }
        int affected = carPreupgradeBatchDao.delete(batchId);
        if (affected > 0) {
            carPreupgradeBatchDetailDao.deleteBatch(batchId);
        }
    }

    @Override
    public List<RemoteSaasCarBatchProcessDto> getByCarBatchId(Long carBatchId, Integer operateType) {
        List<RemoteSaasCarBatchProcessDto> resultList = new ArrayList<>();
        if (Objects.equals(operateType, SaasOrderConstant.OperateType.DEVICE_IMPORT.getOperateType())) {
            List<CarPreimportBatchDetail> list = carPreimportBatchDetailDao.getBatchDetail(carBatchId);
            list.forEach(val -> {
                RemoteSaasCarBatchProcessDto dto = new RemoteSaasCarBatchProcessDto();
                dto.setId(IdUtil.getSnowflakeNextId());
                dto.setCarBatchId(val.getBatchId());
                dto.setImei(val.getImei());
                dto.setMachineName(val.getMachineName());
                dto.setIccid(val.getIccid());
                resultList.add(dto);
            });
        } else if (Objects.equals(operateType, SaasOrderConstant.OperateType.VERSION_RENEW.getOperateType())
                    || Objects.equals(operateType, SaasOrderConstant.OperateType.VERSION_RENEW_INCLUDE_SIM_CARD_RENEW.getOperateType())) {
            List<CarPrerefillBatchDetail> list = carPrerefillBatchDetailDao.getByBatchId(carBatchId);
            list.forEach(val -> {
                RemoteSaasCarBatchProcessDto dto = new RemoteSaasCarBatchProcessDto();
                dto.setId(IdUtil.getSnowflakeNextId());
                dto.setCarBatchId(val.getBatchId());
                dto.setImei(val.getImei());
                dto.setMachineName(val.getMachineName());
                dto.setIccid(val.getIccid());
                resultList.add(dto);
            });
        } else if (Objects.equals(operateType, SaasOrderConstant.OperateType.VERSION_UPGRADE.getOperateType())) {
            List<CarPreupgradeBatchDetail> list = carPreupgradeBatchDetailDao.getByBatchId(carBatchId);
            list.forEach(val -> {
                RemoteSaasCarBatchProcessDto dto = new RemoteSaasCarBatchProcessDto();
                dto.setId(IdUtil.getSnowflakeNextId());
                dto.setCarBatchId(val.getBatchId());
                dto.setImei(val.getImei());
                dto.setMachineName(val.getMachineName());
                dto.setIccid(val.getIccid());
                resultList.add(dto);
            });
        }
        return resultList;
    }

    @Override
    public void updateDetail(TokenUser tokenUser, UpdateDetailReqDto reqDto) {
        authService.checkDeviceAuth(tokenUser, reqDto.getCarId());
        Car carDb = carDao.getByCarId(reqDto.getCarId());
        if (Objects.isNull(carDb)){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        editCar(carDb, reqDto);
        carDao.updateDetail(carDb);
        supervisorDeviceRelationDao.updateMachineName(reqDto.getCarId(), reqDto.getMachineName());
        //插入or更新
        DateTime now = DateTime.now();
        String imagePath = reqDto.getImagePath();
        Integer type = DeviceImageType.CAR_IMAGE.getType();
        Tdeviceimage tdeviceimage = tdeviceimageService.queryByDeviceId(carDb.getCarId(), type);
        // 绑定车辆照片
        if (StringUtils.isNotBlank(imagePath)) {
            String imageId = imageService.addImageAndBoundDevice(carDb.getCarId(), imagePath, DeviceImageType.CAR_IMAGE.getType(), now.toString());
            if (StringUtils.isBlank(imageId)) {
                throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
            }
            //图片-设备绑定
            if (Objects.nonNull(tdeviceimage)) {
                tdeviceimage.setImageId(imageId);
                tdeviceimage.setUpdateTime(now);
                tdeviceimageService.update(tdeviceimage);
            } else {
                //添加图片-设备绑定关联关系
                tdeviceimage = new Tdeviceimage();
                tdeviceimage.setId(IdUtil.getSnowflakeNextId());
                tdeviceimage.setDeviceId(carDb.getCarId());
                tdeviceimage.setImageId(imageId);
                tdeviceimage.setImageType(type);
                tdeviceimage.setUpdateTime(now);
                tdeviceimage.setCreateTime(now);
                tdeviceimageService.insert(tdeviceimage);
            }
        } else if (Objects.nonNull(tdeviceimage)) {
            //删除
            tdeviceimage.setDeleted(1);
            tdeviceimageService.update(tdeviceimage);
        }
        saveCarJoin(carDb, carDb.getCustomExpireTime() + " 00:00:00");
    }

    private void saveCarJoin(Car car, String customExpireTime) {
        SyncCarJoinMsg syncCarJoinMsg = new SyncCarJoinMsg();
        List<CarJoin> carJoinArrayList = Lists.newArrayList();
        CarJoin carJoin = new CarJoin();
        carJoin.setCarId(car.getCarId());
        if (Objects.nonNull(car.getCarGroupId())) {
            carJoin.setCarGroupId(car.getCarGroupId().longValue());
        }
        if (Objects.nonNull(car.getMachineType())) {
            carJoin.setMachineType(car.getMachineType());
        }
        carJoin.setCustomExpireTime(DateTimeUtil.string2LocalDateTime(customExpireTime));
        carJoin.setUpdateTime(DateTimeUtil.string2LocalDateTime(DateTimeUtil.getNowTime()));
        carJoinArrayList.add(carJoin);
        syncCarJoinMsg.setUpdateList(carJoinArrayList);
        mQProducer.sendSyncCarJoinMsg(syncCarJoinMsg);
    }

    private void editCar(Car carDb, UpdateDetailReqDto reqDto) {
        /** 设备名称 */
        if (reqDto.getMachineName() != null) {
            // 设备名称最多只能输入50个字符
            if (reqDto.getMachineName().length() > BatchLimitConstant.MAX_COUNT_50){
                throw new BaseException(ErrorTranslateCode.MACHINE_NAME_LENGTH_LIMIT);
            }
            carDb.setMachineName(reqDto.getMachineName());
        }
        /** 车牌号 */
        if (reqDto.getCarNo() != null) {
            carDb.setCarNO(reqDto.getCarNo());
        }
        /** sim卡号 */
        if (reqDto.getSimNo() != null) {
            carDb.setSimNO(reqDto.getSimNo());
        }
        /** 车主姓名 */
        if (reqDto.getDriverName() != null) {
            carDb.setDriverName(reqDto.getDriverName());
        }
        /** 车主手机 */
        if (reqDto.getDriverTel() != null) {
            carDb.setDriverTel(reqDto.getDriverTel());
        }
        /** 备注 */
        if (StringUtils.isNoneBlank(reqDto.getRemark())) {
            carDb.setRemark(reqDto.getRemark());
        } else {
            carDb.setRemark("");
        }
        /** 经销商备注 */
        if (StringUtils.isNotBlank(reqDto.getAgentRemark())) {
            carDb.setAgentRemark(reqDto.getAgentRemark());
        } else {
            carDb.setAgentRemark("");
        }
        /** 车辆类型 */
        if (reqDto.getCarType() != null) {
            carDb.setCarType(reqDto.getCarType());
        }
        /** 油耗 */
        if (reqDto.getFuelConsumption() != null) {
            carDb.setFuelConsumption(reqDto.getFuelConsumption().doubleValue());
        }
        /** iccid */
        if (StringUtil.isNotEmpty(reqDto.getIccid())) {
            carDb.setIccid(reqDto.getIccid());
        }
        carDb.setUpdateTime(DateTimeUtil.getNowTime());
    }


    @Override
    public List<String> getDirectlyImeiList(TokenUser user) {
        switch (user.getUserType()) {
            case UserConstant.USER_TYPE_SAAS:
                return getDirectlyImeiListForSaas(user);
            case UserConstant.USER_TYPE_CAR:
                return getDirectlyImeiListForCar(user.getUserId());
            case UserConstant.USER_TYPE_CLIENT:
                return getDirectlyImeiListForClient(user.getUserId());
            default:
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    @Override
    public int getExpireCarCountForClient(TokenUser tokenUser, Boolean expired) {
        return carDao.getExpireCarCountForClient(tokenUser.getUserId(), expired);
    }

    @Override
    public List<CarBaseResDto> getExpireCarListForClient(OverviewReqDto params, TokenUser tokenUser) {
        return carDao.getExpireCarListForClient(params, tokenUser.getUserId());
    }

    @Override
    public int getExpireCarCountForSaas(Long entId, Boolean expired, Boolean subFlag, String parentLink) {
        return carDao.getExpireCarCountForSaas(entId, expired, subFlag, CarConstant.SOON_EXPIRING_DAY, parentLink);
    }

    @Override
    public int getExpireCarCountForSaasV2(String parentLink, Boolean expired) {
        return carDao.getExpireCarCountForSaasV2(parentLink, expired);
    }

    @Override
    public IPage<CarBaseResDto> getExpireCarListForSaas(Page<CarBaseResDto> page, OverviewReqDto params) {
        return carDao.getExpireCarListForSaas(page, params);
    }

    @Override
    @Deprecated
    public List<CarBriefInfoResDto> getDeviceByDept(Long deptId) {
        return CarConvertor.INSTANCE.toCarBriefInfoResDtoList(carDao.getDeviceByDept(deptId));
    }

    @Override
    public List<CarBriefInfoResDto> getDeviceByEnt(Long entId) {
        return CarConvertor.INSTANCE.toCarBriefInfoResDtoList(carDao.getDeviceByEnt(entId));
    }

    @Override
    public void updateCardInfoByImei(CarDto car) {
        car.setUpdateTime(DateTimeUtil.getNowTime());
        carDao.updateCardInfoByImei(car);
    }

    @Override
    public DeviceOverviewVo getDeviceOverview(TokenUser user, Long targetEntId) {
        int allCount = 0;
        int underCount = 0;
        boolean hasChild=false;
        if (Objects.equals(user.getUserType(), UserConstant.USER_TYPE_CAR)) { // 单车
            allCount = 1;
            underCount = 1;
        } else if (Objects.equals(user.getUserType(), UserConstant.USER_TYPE_SAAS)) { // Saas用户
            if (Objects.isNull(targetEntId)) {
                targetEntId = user.getEntId();
            }
            if (Objects.equals(user.getEntType(), EntType.GOVERNMENT_ENTERPRISE.getValue())) {
                // 政企不支持
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
            }

            allCount = carDao.getAllCountByEntId(targetEntId);
            underCount = carDao.getStockCountByEntId(targetEntId);
            hasChild = userService.hasChild(targetEntId);
        } else { // C端用户暂不支持
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        DeviceOverviewVo deviceOverviewVo = new DeviceOverviewVo();
        deviceOverviewVo.setAllCount(allCount);
        deviceOverviewVo.setUnderCount(underCount);
        deviceOverviewVo.setHasChild(hasChild);
        return deviceOverviewVo;
    }

    @Override
    public Integer getAllCount(TokenUser user) {
        switch (user.getUserType()) {
            case UserConstant.USER_TYPE_SAAS:
                return getAllCountForSaas(user);
            case UserConstant.USER_TYPE_CAR:
                return getAllCountForCar(user);
            case UserConstant.USER_TYPE_CLIENT:
                return getAllCountForClient(user);
            default:
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    @Override
    public Integer getAllCountV2(TokenUser user) {
        switch (user.getUserType()) {
            case UserConstant.USER_TYPE_SAAS:
                return getAllCountForSaasV2(user);
            case UserConstant.USER_TYPE_CAR:
                return getAllCountForCar(user);
            case UserConstant.USER_TYPE_CLIENT:
                return getAllCountForClient(user);
            default:
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    @Override
    public List<Long> getActiveCarIdsByEnId(Long entId, Boolean isActive) {
        Map<String, Object> params = new HashMap<>();
        params.put("entId", entId);
        if (isActive != null) {
            params.put("isActive", isActive);
        }
        return carDao.getActiveCarIdsByEnId(params);
    }

    @Override
    public List<NotExpireActiveCarVO> getActiveAndNotExpiredCarIdsByDeptId(Long entId, Boolean isActive, Boolean isExpire, String searchContent) {
        Map<String, Object> params = new HashMap<>();
        params.put("entId", entId);
        if (isActive != null) {
            params.put("isActive", isActive);
        }
        if (isExpire != null) {
            params.put("isExpire", isExpire);
        }
        if (StringUtil.isNotBlank(searchContent)) {
            String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(searchContent, null,"machineName", "imei");
            params.put("likeSQL", likeSQL);
        }
        return carDao.getActiveAndNotExpiredCarIdsByEntId(params);
    }

    @Override
    public FleetCarSta queryOfflineCarByImei(String imei){
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("imei", imei);
        return carDao.queryOfflineCarByImei(params);
    }

    @Override
    public void updateFleetDetails(FleetCarRequestDto fleetCarRequestDto) {
        carDao.updateFleetDetails(fleetCarRequestDto, DateTimeUtil.getUTCNowTime());
    }

    @Override
    public RemoteCarPageDto getCarsByObjectTypeLimit(List<Long> objectIds, Integer objectType, Boolean isActive, Integer offset, Integer pageSize, List<Integer> machineTypes){
        Integer count = carDao.countCarsByObjectTypeLimit(objectIds, objectType, isActive, machineTypes);
        List<CarDto> carDtoList = count > 0 ? carDao.getCarsByObjectTypeLimit(objectIds, objectType, isActive, offset, pageSize, machineTypes):Collections.emptyList();
        List<com.swd.ljdw.api.pojo.location.third.CarDto> carDtos = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(carDtoList)){
            carDtos = BeanUtil.copyToList(carDtoList, com.swd.ljdw.api.pojo.location.third.CarDto.class);
        }
        return RemoteCarPageDto
                .builder()
                .carDtoList(carDtos)
                .total(Objects.isNull(count)?0:count)
                .build();
    }

    @Override
    public RemoteCarPageDto getCarsBySubFlagLimit(Long entId, Boolean isActive, Integer offset, Integer pageSize, List<Integer> machineTypes, Integer subFlag, String parentLink){
        Integer count = carDao.countCarsBySubFlagLimit(entId, isActive, machineTypes, subFlag, parentLink);
        List<CarDto> carDtoList = count > 0 ? carDao.getCarsBySubFlagLimit(entId, isActive, offset, pageSize, machineTypes, subFlag, parentLink):Collections.emptyList();
        List<com.swd.ljdw.api.pojo.location.third.CarDto> carDtos = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(carDtoList)){
            carDtos = BeanUtil.copyToList(carDtoList, com.swd.ljdw.api.pojo.location.third.CarDto.class);
        }
        return RemoteCarPageDto
                .builder()
                .carDtoList(carDtos)
                .total(Objects.isNull(count)?0:count)
                .build();
    }

    @Override
    public RemoteCarPageDto queryByObjectTypeAndNameAndImei(List<Long> objectIds, Integer objectType, String searchContent, Integer pageSize, Integer pageIndex){
        String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(searchContent, null, "machineName", "imei");
        Integer count = carDao.countByObjectTypeAndNameAndImei(objectIds, objectType, likeSQL);
        Integer offset = ((pageIndex-1) * pageSize);
        List<CarDto> carDtoList = count > 0 ? carDao.queryByObjectTypeAndNameAndImei(objectIds, objectType, likeSQL, pageSize, offset):Collections.emptyList();
        List<com.swd.ljdw.api.pojo.location.third.CarDto> carDtos = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(carDtoList)){
            carDtos = BeanUtil.copyToList(carDtoList, com.swd.ljdw.api.pojo.location.third.CarDto.class);
        }
        return RemoteCarPageDto
                .builder()
                .carDtoList(carDtos)
                .total(Objects.isNull(count)?0:count)
                .build();
    }

    @Override
    public RemoteCarPageDto queryBySubFlagAndNameAndImei(Long entId, String searchContent, Integer pageSize, Integer pageIndex, Integer subFlag, String parentLink){
        String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(searchContent, null, "machineName", "imei");

        Integer count = carDao.countBySubFlagAndNameAndImei(entId, likeSQL, subFlag, parentLink);
        Integer offset = ((pageIndex-1) * pageSize);
        List<CarDto> carDtoList = count > 0 ? carDao.queryBySubFlagAndNameAndImei(entId, likeSQL, pageSize, offset, subFlag, parentLink):Collections.emptyList();

        List<com.swd.ljdw.api.pojo.location.third.CarDto> carDtos = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(carDtoList)){
            carDtos = BeanUtil.copyToList(carDtoList, com.swd.ljdw.api.pojo.location.third.CarDto.class);
        }
        return RemoteCarPageDto
                .builder()
                .carDtoList(carDtos)
                .total(Objects.isNull(count)?0:count)
                .build();
    }

//    @Override
//    public RemoteCarPageDto queryByObjectTypeAndNameAndImeiBatch(RemoteQueryByObjectTypeBatchReqDto reqDto){
//        String likeSQL = LikeQueryUtil.createOptimizeQuerySQL(reqDto.getSearchContent(), null, "machineName", "imei");
//        Integer count = carDao.countByObjectTypeAndNameAndImeiBatch(reqDto.getObjectIds(), reqDto.getObjectType(), likeSQL);
//        Integer offset = ((reqDto.getPageIndex()-1) * reqDto.getPageSize());
//        List<CarDto> carDtoList = count > 0 ? carDao.queryByObjectTypeAndNameAndImeiBatch(reqDto.getObjectIds(), reqDto.getObjectType(), likeSQL, reqDto.getPageSize(), offset):Collections.emptyList();
//        List<com.swd.ljdw.api.pojo.location.third.CarDto> carDtos = Lists.newArrayList();
//        if (CollectionUtils.isNotEmpty(carDtoList)){
//            carDtos = BeanUtil.copyToList(carDtoList, com.swd.ljdw.api.pojo.location.third.CarDto.class);
//        }
//        return RemoteCarPageDto
//                .builder()
//                .carDtoList(carDtos)
//                .total(Objects.isNull(count)?0:count)
//                .build();
//    }

//    @Override
//    public List<TreeCar> queryByNameInUserTypeAndDeptId(TokenUser user, Boolean recursion, String name, Long deptId) {
//        if (Objects.nonNull(deptId)){
//            user.getEntTypeCommonReq().setDeptId(deptId);
//        }
//        return this.queryByNameInUserType(user, recursion, name);
//    }

    @Override
    public List<FleetDownloadExpiredCarInfoListDto> selectDownloadFleetExpireCarList(String parentLink) {
        return carDao.selectDownloadFleetExpireCarList(parentLink);
    }

    @Override
    public IPage<FleetExpiredCarInfoListDto> getFleetExpiredCarInfoListDto(Page<FleetExpiredCarInfoListDto> page, String parentLink) {
        return carDao.getFleetExpiredCarInfoListDto(page, parentLink);
    }

    @Override
    public com.swd.ljdw.api.pojo.device.CarStatusDto getCarStatusByImei(String imei, Integer mapOri) {
        CarStatusDto carStatus = carStatusService.getCarStatusByImei(imei, mapOri);
        return cn.hutool.core.bean.BeanUtil.copyProperties(carStatus, com.swd.ljdw.api.pojo.device.CarStatusDto.class);
    }

    @Override
    public CarDto checkEntVersionCar(Long functionId, Long entId, Integer subFlag, Long groupId) {
        List<Long> versionIds = versionService.getVersionIdListByFunctionId(functionId);
        EnterpriseDto enterprise = enterpriseService.getEnterpriseById(entId);
        Assert.notEmptyCollect(versionIds, DetailedErrorType.DATA_NOT_EXISTS);
        Map<String, Object> params = new HashMap<>();
        params.put("versionIds", versionIds);
        params.put("entId", entId);
        params.put("subFlag", subFlag);
        params.put("groupId", groupId);
        params.put("parentLink", enterprise.getParentLink());
        params.put("utcNowTime", DateTimeUtil.getUTCNowTime());
        return carDao.checkEntVersionCar(params);
    }

    @Override
    public List<RemoteS711LMileageVo> getS711LCarMileages(RemoteS711LMileageDto mileageDto) {
        List<Long> carIds = mileageDto.getCarIds();
        List<String> imeis = mileageDto.getImeis();

        List<String> dbImeis = new ArrayList<>();
        List<RemoteS711LMileageVo> list = new ArrayList<>();
        /**哈希id*/
        List<String> hashIds = new ArrayList<>();

        if (!CollectionUtils.isEmpty(carIds)) {
            dbImeis.addAll(getImeisByCarIds(carIds));
        }
        if (!CollectionUtils.isEmpty(imeis)) {
            dbImeis.addAll(checkImeisByImeis(imeis));
        }

        for (String imei : dbImeis) {
            hashIds.add(RedisUtil.getTerHashId(imei));
        }

        List<String> fieldList = new ArrayList<>();
        fieldList.add(RedisConstant.REDIS_TER_LAST_POS);
        fieldList.add(RedisConstant.REDIS_TER_LAST_PKGDT);
        fieldList.add(RedisConstant.REDIS_TER_VIN);

        Map<String, Map<String, String>> result = new HashMap<>();
        int batchSize = 100;
        int totalSize = hashIds.size();
        int batch = (int) Math.ceil(totalSize * 1D / batchSize);
        for (int i = 0; i < batch; i++) {
            int startIndex = i * batchSize;
            int endIndex = (i + 1) * batchSize;
            if (endIndex > (totalSize - 1)) {
                endIndex = totalSize - 1;
            }
            result.putAll(redisService.getByHashIdsSlave(hashIds.subList(startIndex, endIndex + 1), fieldList));
        }

        if (result.isEmpty()) {
            return list;
        }

        for (String imei : dbImeis) {
            Map<String, String> dataMap = result.get(RedisUtil.getTerHashId(imei));
            if (dataMap == null) {
                log.warn("redis无车辆信息数据imei={}", imei);
                continue;
            }
            String positionString = dataMap.get(RedisConstant.REDIS_TER_LAST_POS);
            String heartTimeString = dataMap.get(RedisConstant.REDIS_TER_LAST_PKGDT);
            String carVin = dataMap.get(RedisConstant.REDIS_TER_VIN);

            Position position = null;
            boolean positionStringBlank = StringUtil.isBlank(positionString) || positionString.equalsIgnoreCase("null");
            boolean heartTimeStringBlank = StringUtil.isBlank(heartTimeString) || heartTimeString.equalsIgnoreCase("null");
            // 未激活设备
            if (positionStringBlank && heartTimeStringBlank) {
                continue;
            }
            // 有定位，无心跳，异常数据
            if (!positionStringBlank && heartTimeStringBlank) {
                log.warn("redis有定位，无心跳，异常数据，imei={}", imei);
                continue;
            }
            // 有定位,有心跳
            if (!positionStringBlank && !heartTimeStringBlank) {
                position = JSONObject.parseObject(positionString, Position.class);
            }
            if (position == null) {
                log.warn("redis查询定位数据异常，imei={}", imei);
                continue;
            }

            RemoteS711LMileageVo vo = new RemoteS711LMileageVo();
            vo.setImei(imei);
            vo.setVin(carVin);

            JSONObject jsonObject = new JSONObject();
            PositionExDataView positionExDataView = ExDataUtil.autoParseToBean(jsonObject, position, PositionExDataView.class, false);
            if (positionExDataView != null) {
                // 仪表里程
                String meterMileage = positionExDataView.getMeterMileage();
                // 速度里程
                String speedMileage = positionExDataView.getSpeedMileage();
                vo.setMeterMileage(meterMileage == null ? "0" : meterMileage);
                vo.setSpeedMileage(speedMileage == null ? "0" : speedMileage);
            }

            CarDto car = getByImei(imei);
            vo.setActiveTime(car.getActiveTime());
            Integer alarmCount = alarmService.getPowerOffAndDismantleCount(car.getEntId(), car.getCarId());
            vo.setAlarmCount(alarmCount);

            list.add(vo);
        }
        return list;
    }

    @Override
    public List<RemoteS722LCarInfoVO> getS722LCarInfo(RemoteS722LCarDTO remoteS722LCarDTO) {
        List<String> imeis = remoteS722LCarDTO.getImeis();

        List<String> dbImeis = checkImeisByImeis(imeis);
        List<RemoteS722LCarInfoVO> list = new ArrayList<>();
        /**哈希id*/
        List<String> hashIds = new ArrayList<>();

        for (String imei : dbImeis) {
            hashIds.add(RedisUtil.getTerHashId(imei));
        }

        List<String> fieldList = new ArrayList<>();
        fieldList.add(RedisConstant.REDIS_TER_LAST_POS);
        fieldList.add(RedisConstant.REDIS_TER_LAST_PKGDT);
        fieldList.add(RedisConstant.REDIS_TER_VIN);
        fieldList.add(RedisConstant.REDIS_TER_ALARM);

        Map<String, Map<String, String>> result = new HashMap<>();
        int batchSize = 100;
        int totalSize = hashIds.size();
        int batch = (int) Math.ceil(totalSize * 1D / batchSize);
        for (int i = 0; i < batch; i++) {
            int startIndex = i * batchSize;
            int endIndex = (i + 1) * batchSize;
            if (endIndex > (totalSize - 1)) {
                endIndex = totalSize - 1;
            }
            result.putAll(redisService.getByHashIdsSlave(hashIds.subList(startIndex, endIndex + 1), fieldList));
        }

        if (result.isEmpty()) {
            return list;
        }

        for (String imei : dbImeis) {
            Map<String, String> dataMap = result.get(RedisUtil.getTerHashId(imei));
            if (dataMap == null) {
                log.warn("redis无车辆信息数据imei={}", imei);
                continue;
            }
            String positionString = dataMap.get(RedisConstant.REDIS_TER_LAST_POS);
            String heartTimeString = dataMap.get(RedisConstant.REDIS_TER_LAST_PKGDT);
            String alarm = dataMap.get(RedisConstant.REDIS_TER_ALARM);
            String carVin = dataMap.get(RedisConstant.REDIS_TER_VIN);


            boolean positionStringBlank = StringUtil.isBlank(positionString) || positionString.equalsIgnoreCase("null");
            boolean heartTimeStringBlank = StringUtil.isBlank(heartTimeString) || heartTimeString.equalsIgnoreCase("null");
            // 未激活设备
            if (positionStringBlank && heartTimeStringBlank) {
                continue;
            }
            // 有定位，无心跳，异常数据
            if (!positionStringBlank && heartTimeStringBlank) {
                log.warn("redis有定位，无心跳，异常数据，imei={}", imei);
                continue;
            }
            Position position = null;
            // 有定位,有心跳
            if (!positionStringBlank) {
                position = JSONObject.parseObject(positionString, Position.class);
            }
            if (position == null) {
                log.warn("redis查询定位数据异常，imei={}", imei);
                continue;
            }

            /**校准*/
            calibrateService.calPosition(position, remoteS722LCarDTO.getMapType() == null ? 0 : remoteS722LCarDTO.getMapType());

            position.setAlarm(alarm == null ? "" : alarm);

            JSONObject jsonObject = new JSONObject();
            RemoteS722LPositionExDataView positionExDataView = ExDataUtil.autoParseToBean(jsonObject, position, RemoteS722LPositionExDataView.class, false);
            RemoteS722LCarInfoVO vo = PositionConvertor.INSTANCE.toS722LCarInfoVO(position);
            vo.setVin(carVin);
            vo.setPower("0");
            if (positionExDataView != null) {
                // 设置总里程和总里程类型
                if (StringUtil.isNotBlank(positionExDataView.getPower())) {
                    vo.setPower(positionExDataView.getPower());
                }
                vo.setVoltage(positionExDataView.getVoltage() == null ? "" : positionExDataView.getVoltage());
            }

            list.add(vo);
        }
        return list;
    }

    @Override
    public IPage<com.swd.ljdw.api.pojo.device.api.CarAllStatus> getComplexListApi(com.swd.ljdw.api.pojo.device.api.CarListReq req, TokenUser user) {
        Map<String, Object> map = getAndCheckComplexParamsApi(req, user);

        IPage<com.swd.ljdw.api.pojo.device.api.CarAllStatus> page = carDao.getComplexListApi(Page.of(req.getPageIndex(), req.getPageSize()), map);
        List<com.swd.ljdw.api.pojo.device.api.CarAllStatus> cars = page.getRecords();
        if (CollectionUtils.isEmpty(cars)) {
            return page;
        }

        // orderBy=serviceTime排序时需要重新排序
        if (req.getOrderBy() != null && req.getAsc() != null && "serviceTime".equals(req.getOrderBy())) {
            if (req.getAsc()) {
                cars = cars.stream().sorted(Comparator.comparing(com.swd.ljdw.api.pojo.device.api.CarAllStatus::getServiceTime)).collect(toList());
            } else {
                cars = cars.stream().sorted(Comparator.comparing(com.swd.ljdw.api.pojo.device.api.CarAllStatus::getServiceTime).reversed()).collect(toList());
            }
        }

        List<Long> activeCarIds = new LinkedList<>();
        for(com.swd.ljdw.api.pojo.device.api.CarAllStatus car: cars) {
            if (car.getActiveTime()==null) {
                continue;
            }
            activeCarIds.add(car.getCarId());
        }
        Integer mapType = req.getMapType() == null ? SysConstant.BAIDU : req.getMapType();
        List<CarStatusDto> carStatues = carStatusService.getStatusByCarIds(activeCarIds, mapType);
        Map<Long, CarStatusDto> carStatuesMap = carStatues.stream()
                .collect(Collectors.toMap(CarStatusDto::getCarId, Function.identity(), (oldVal, newVal) -> oldVal));
        for(com.swd.ljdw.api.pojo.device.api.CarAllStatus car:cars) {
            CarStatusDto cs = carStatuesMap.get(car.getCarId());
            if (cs != null) {
                com.swd.ljdw.api.pojo.device.api.CarStatusDto carStatusDto = BeanUtil.copyToEntity(cs, com.swd.ljdw.api.pojo.device.api.CarStatusDto.class);
                car.setCarStatus(carStatusDto);
            }
        }

        //按需获取
        if (StringUtil.isNotBlank(req.getRequestParames())) {
            String[] requests = req.getRequestParames().split(",");
            Set<String> reqSet = new HashSet<>(Arrays.asList(requests));

            List<Long> carIds = cars.stream().map(com.swd.ljdw.api.pojo.device.api.CarAllStatus::getCarId).collect(toList());
            if (reqSet.contains(ParameterConstant.OverSpeed_Value)) {
                handleOverSpeedValueApi(cars, carIds);
            }

            for(com.swd.ljdw.api.pojo.device.api.CarAllStatus carStatus:cars) {
                if (reqSet.contains(ParameterConstant.Mileage)) {
                    CarDto car = BeanUtil.copyToEntity(carStatus, CarDto.class);
                    carStatus.setDayMileage(getDayMileage(car, user.getTimeZone()));
                }
            }

            //获取分组信息
            if (reqSet.contains(ParameterConstant.Group_Name)) {
                // 平装组名, 前端根据carGoups 关联获取对应的组名
                Map<Long, List<com.swd.ljdw.api.pojo.device.api.CarGroupDto>> carGroupMap = new HashMap<>();
                for(com.swd.ljdw.api.pojo.device.api.CarAllStatus car:cars) {
                    Long carEntId = car.getUserId();
                    if (carEntId == null) {
                        continue;
                    }
                    if (carGroupMap.containsKey(carEntId)) {
                        car.setCarGroups(carGroupMap.get(carEntId));
                    } else {
                        List<CarGroupDto> carGroups = carGroupService.getCarGroupByEntId(carEntId, user.getLang());
                        List<com.swd.ljdw.api.pojo.device.api.CarGroupDto> carGroupList = BeanUtil.copyToList(carGroups, com.swd.ljdw.api.pojo.device.api.CarGroupDto.class);
                        car.setCarGroups(carGroupList);
                        carGroupMap.put(carEntId, carGroupList);
                    }
                }
            }
        }

        // 今日里程排序
        if(CarSearchOrderEunm.DayMileage.getLabel().equals(req.getOrderBy())){
            cars = cars.stream().sorted((o1, o2) -> {
                if(Objects.equals(true, req.getAsc())){
                    return (int) (o1.getDayMileage() - o2.getDayMileage());
                }else {
                    return (int) (o2.getDayMileage() - o1.getDayMileage());
                }
            }).collect(toList());
        }

        cars = cars.stream().peek(car -> {
            /**设备类型归属：1：宠物 2：车*/
            Integer machineType = car.getMachineType();
            if (MachineTypeConstant.PET_TYPES.contains(machineType)) {
                car.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_PET);
            } else {
                car.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_CAR);
            }
            if (machineType.equals(MachineTypeID.A1)){
                String terHashId = RedisUtil.getTerHashId(car.getImei());
                String online = redisService.get(terHashId, RedisConstant.REDIS_TER_ONLINE);
                if (String.valueOf(YesOrNoConstant.YES).equals(online)){
                    com.swd.ljdw.api.pojo.device.api.CarStatusDto carStatus = new com.swd.ljdw.api.pojo.device.api.CarStatusDto();
                    carStatus.setOnline(YesOrNoConstant.YES);
                    car.setCarStatus(carStatus);
                }else if (String.valueOf(YesOrNoConstant.NO).equals(online)){
                    com.swd.ljdw.api.pojo.device.api.CarStatusDto carStatus = new com.swd.ljdw.api.pojo.device.api.CarStatusDto();
                    carStatus.setOnline(YesOrNoConstant.NO);
                    car.setCarStatus(carStatus);
                }
            }
        }).collect(toList());
        page.setRecords(cars);
        return page;
    }

    @Override
    public void updateWithCustomExpireTime(CarDto car, TokenUser tokenUser, String oldCustomExpireTime) {
        CarStatusUtil.setServiceState(car);
        carDao.updateWithCustomExpireTime(car);
        CarCustomExpireTimeLog log = new CarCustomExpireTimeLog();
        log.setFkId(tokenUser.getUserId());
        log.setFkIdType(FkIdType.fromUserType(tokenUser.getUserType()));
        log.setUserName(tokenUser.getUserName());
        log.setNickName(tokenUser.getNickName());
        log.setCarId(car.getCarId());
        log.setImei(car.getImei());
        log.setMachineName(car.getMachineName());
        log.setOldCustomExpireTime(oldCustomExpireTime);
        log.setNewCustomExpireTime(car.getCustomExpireTime());
        log.setCreateTime(car.getUpdateTime());
        log.setEditRemark("updateWithCustomExpireTime");
        carCustomExpireTimeLogService.insert(log);
    }

    @Override
    public void updateVersionId(List<Long> newCarIds, Long oldVersionId, Integer packVersion) {
        carDao.updateVersionId(newCarIds, oldVersionId, packVersion);
    }

    @Override
    public void clearClientDevice() {
        log.info("开始删除");
        List<String> imeiList = getClientDevice();
        List<List<String>> partition = Lists.partition(imeiList, BatchLimitConstant.MAX_COUNT_1000);
        List<CompletableFuture<Void>> futureList = new ArrayList<>(partition.size());
        for (List<String> imeiSubList : partition) {
            CompletableFuture<Void> voidCompletableFuture = CompletableFuture.runAsync(() -> {
                String[] keyArr = imeiSubList.stream()
                        .map(RedisConstant::getTerHashId)
                        .toArray(String[]::new);
                redisService.delPipeline(keyArr);
                String imeiStr = imeiSubList.stream()
                        .collect(Collectors.joining("','", "'", "'"));
                saasCarVersionService.delByImeiStr(imeiStr);
                lastPositionService.delByImeiStr(imeiStr);
                positionTotalArchiveService.delByImeiList(imeiSubList);
                expirePoolService.delByImeiStr(imeiStr);
                delByImeiStr(imeiStr);
                log.info("删除以下设备, {}", imeiStr);
            });
            futureList.add(voidCompletableFuture);
        }
        CompletableFuture.allOf(futureList.toArray(new CompletableFuture[partition.size()])).join();
    }

    private void delByImeiStr(String imeiStr) {
        carDao.delByImeiStr(imeiStr);
    }

    private List<String> getClientDevice() {
        return carDao.getClientDevice();
    }

    @Override
    public List<CarJoin> getAllCarJoin() {
        return carDao.getAllCarJoin();
    }
    
    @Override
    public MachineDataViewVo getMachineDataViewVo(TokenUser tokenUser, Long entId, Integer expiredType) {
        authService.checkEntAuth(tokenUser, entId);
        String entIdKey = RedisConstant.getSassEntTreeKey(entId);
        Integer expiredCount = 0;
        Integer expiringCount = 0;
        MachineDataViewVo vo = new MachineDataViewVo(expiredCount, expiringCount);
        String entIdKeyString= redisService.get(entIdKey, entId.toString());
        if(expiredType.equals(1)){
            if (StringUtils.isNotBlank(entIdKeyString)){
                EnterpriseTreeResDto entDto = JSON.parseObject(entIdKeyString, EnterpriseTreeResDto.class);
                vo.setExpiredCount(entDto.getAllExpireDeviceCountSub());
                vo.setExpiringCount(entDto.getAll30DayExpireDeviceCountSub());
            } else {
                vo.setExpiredCount(0);
                vo.setExpiringCount(0);
            }
        } else if(expiredType.equals(2)){
            // 用户到期
            if (StringUtils.isNotBlank(entIdKeyString)){
                EnterpriseTreeResDto entDto = JSON.parseObject(entIdKeyString, EnterpriseTreeResDto.class);
                vo.setExpiredCount(entDto.getCustomExpireDeviceCountSub());
                vo.setExpiringCount(entDto.getCustom30DayExpireDeviceCountSub());
            } else {
                vo.setExpiredCount(0);
                vo.setExpiringCount(0);
            }
        } else if(expiredType.equals(3)){
            // 平台到期
            if (StringUtils.isNotBlank(entIdKeyString)){
                EnterpriseTreeResDto entDto = JSON.parseObject(entIdKeyString, EnterpriseTreeResDto.class);
                vo.setExpiredCount(entDto.getServiceExpireDeviceCountSub());
                vo.setExpiringCount(entDto.getService30DayExpireDeviceCountSub());
            } else {
                vo.setExpiredCount(0);
                vo.setExpiringCount(0);
            }
        }
        return vo;
    }

    @Override
    public List<SaleArchive> getDeviceSaleArchiveList(String nowDate, String futureDate, String beginOfMonth, String endOfDate) {
        return carDao.getDeviceSaleArchiveList(nowDate, futureDate, beginOfMonth, endOfDate);
    }
    
    @Override
    public List<Long> queryAllCarIdsByEntIdAndActive(Long targetEntId, boolean isActive) {
        return carDao.queryAllCarIdsByEntIdAndActive(targetEntId, isActive);
    }
    
    @Override
    public Boolean addImageAndBoundDevice(Long deviceId, String imageId, Integer type) {
        try {
            Tdeviceimage tdeviceimage = tdeviceimageService.queryByDeviceId(deviceId, type);
            if (StringUtil.isNotEmpty(imageId)) {
                //插入or更新
                DateTime now = DateTime.now();
                //图片-设备绑定
                if (tdeviceimage != null) {
                    tdeviceimage.setImageId(imageId);
                    tdeviceimage.setUpdateTime(now);
                    tdeviceimageService.update(tdeviceimage);
                } else {
                    //添加图片-设备绑定关联关系
                    tdeviceimage = new Tdeviceimage();
                    tdeviceimage.setId(IdUtil.getSnowflakeNextId());
                    tdeviceimage.setDeviceId(deviceId);
                    tdeviceimage.setImageId(imageId);
                    tdeviceimage.setImageType(type);
                    tdeviceimage.setUpdateTime(now);
                    tdeviceimage.setCreateTime(now);
                    tdeviceimageService.insert(tdeviceimage);
                }
            } else {
                //删除
                tdeviceimage.setDeleted(1);
                tdeviceimageService.update(tdeviceimage);
            }
        } catch (Exception e) {
            log.error("addImageAndBoundDevice error", e);
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    @Override
    public Integer getActiveImeisCount() {
        return carDao.getActiveImeisCount();
    }

    @Override
    public List<String> getActiveImeisByPage(Map<String, Object> page) {
        return carDao.getActiveImeisByPage(page);
    }


    /**
     * 状态按5:1:1显示
     * @param complexList
     */
    @Override
    public void fixCarsData(Map<String, Object> complexList) {
        List<CarAllStatus> cars = (ArrayList<CarAllStatus>) complexList.get("cars");
        if (CollectionUtils.isEmpty(cars)) {
            return;
        }
        // 将分组信息按5:1:1拆分
        int size = cars.size();
        int i = size / 7;
        for (int j = 0; j < cars.size(); j++) {
            CarAllStatus carAllStatus = cars.get(j);
            CarStatusDto carStatus = carAllStatus.getCarStatus();
            if (ObjectUtil.isEmpty(carStatus)) {
                continue;
            }
            if (j < size - i * 2) {
                // 运动中的设备
                if (carStatus.getSpeed() == 0 || carStatus.getOnline() == 0) {
                    int speed = RandomUtil.randomInt(20, 140);
                    carStatus.setSpeed(speed);
                    carStatus.setAccStatus(1);
                    carStatus.setStaticTime(carStatus.getPointTime());
                    carStatus.setOnline(1);
                }
                continue;
            }
            if (j < size - i) {
                // 静止中的设备
                carStatus.setSpeed(0);
                carStatus.setAccStatus(0);
                carStatus.setStaticTime(System.currentTimeMillis() - 161 * 60 * 1000); // 默认静止2小时41分钟
                carStatus.setOnline(1);
                continue;
            }
            // 离线设备
            carStatus.setSpeed(0);
            carStatus.setAccStatus(-1);
            carStatus.setStaticTime(System.currentTimeMillis() - 200 * 60 * 1000); // 默认离线3小时20分钟
            carStatus.setHeartTime(System.currentTimeMillis() - 200 * 60 * 1000); // 默认离线3小时20分钟
            carStatus.setPointTime(System.currentTimeMillis() - 200 * 60 * 1000); // 默认离线3小时20分钟
            carStatus.setOnline(0);
        }
    }

    @Override
    public List<SearchDistributorDevicePageDto> fixCarsDataV2(boolean isExperienceAccount, List<SearchDistributorDevicePageDto> records, SearchDistributorDevicePageReqDto reqDto) {
        // 非体验账号，无需继续执行
        if (CollectionUtils.isEmpty(records) || !isExperienceAccount) {
            return records;
        }
        // 搜索的状态是1或2，需要执行特殊逻辑
        if (reqDto.getState() != null && (reqDto.getState() == 1 || reqDto.getState() == 2)) {
            return this.fixOnlineData(records, reqDto.getState(), reqDto.getPageIndex(), reqDto.getPageSize());
        }
        return extractedCarOnlineStatus(records);
    }

    @Override
    public void refreshCarVersionCache(List<String> imeis, TokenUser user) {
        List<CarDto> carDtoList = getByImeis(imeis);
        String nowTime = DateTimeUtil.getNowTime();
        carDtoList.forEach(carResDto -> {
            if (Objects.isNull(carResDto)){
                throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
            }
            long liveTime = DateTimeUtil.diffSeconds(carResDto.getServiceTimeOrigin(), nowTime);
            if (liveTime > 0){
                redisService.setNx(RedisConstant.DEVICE_VERSION_KEY+carResDto.getCarId(), carResDto.getVersionId().toString(), liveTime , TimeUnit.SECONDS);
            }
        });
    }

    @Override
    public RemoteVideoCountStatResDto getVideoCountStatDto(RemoteVideoCountStatReqDto reqDto) {
        String parentLink = null;
        if (BooleanUtils.isTrue(reqDto.getIncludeSub())) {
            EnterpriseDto enterpriseDto = enterpriseService.getEnterpriseById(reqDto.getEntId());
            parentLink = enterpriseDto.getParentLink();
        }
        Integer videoCount = carDao.countEnterpriseVideo(reqDto.getEntId(), parentLink);
        Integer onlineVideoCount = carDao.countEnterpriseOnlineVideo(reqDto.getEntId(), parentLink);
        return RemoteVideoCountStatResDto.builder()
                .videoCount(videoCount)
                .onlineVideoCount(onlineVideoCount)
                .build();
    }

    @Override
    public List<RemoteCarResDto> getAllVideoCars(RemoteCarsByUserReqDto reqDto) {
        String parentLink = null;
        if (BooleanUtils.isTrue(reqDto.getSubFlag())) {
            EnterpriseDto enterpriseDto = enterpriseService.getEnterpriseById(reqDto.getEntId());
            if (Objects.nonNull(enterpriseDto)) {
                parentLink = enterpriseDto.getParentLink();
            }
        }
        return carDao.getAllVideoCars(reqDto.getEntId(), parentLink, null);
    }

    @Override
    public Integer getCarIdsByMachineTypesCount(List<Integer> machineTypes) {
        return carDao.getCarIdsByMachineTypesCount(machineTypes);
    }

    @Override
    public List<RemoteCarResDto> getCarIdsByMachineTypes(List<Integer> machineTypes, Integer offset, Integer pageSize) {
        return carDao.getCarIdsByMachineTypes(machineTypes, offset, pageSize);
    }


    @Override
    public Integer getEnterpriseSpecificExpiredCount(Long entId, Boolean subFlag, Integer expiredType) {
        return carDao.getEnterpriseSpecificExpiredCount(entId, subFlag, expiredType);
    }

    @Override
    public Integer getEnterpriseSpecificExpiringCount(Long entId, Boolean subFlag, Integer expiredType) {
        return carDao.getEnterpriseSpecificExpiringCount(entId, subFlag, expiredType, CarConstant.SOON_EXPIRING_DAY);
    }

    @Override
    public Integer getEnterpriseSpecificExpiredCountWithTime(Long entId, Boolean subFlag, Integer expiredType, String startTime, String endTime) {
        return carDao.getEnterpriseSpecificExpiredCountWithTime(entId, subFlag, expiredType, startTime, endTime);
    }

    @Override
    public Integer getEnterpriseSpecificExpiringCountWithTime(Long entId, Boolean subFlag, Integer expiredType, String startTime, String endTime) {
        return carDao.getEnterpriseSpecificExpiringCountWithTime(entId, subFlag, expiredType, CarConstant.SOON_EXPIRING_DAY, startTime, endTime);
    }

    @Override
    public int countByEntIdsAndExcludeCarIds(List<Long> entIds, List<Long> existCarIds, String searchValue) {
        return carDao.countByEntIdsAndExcludeCarIds(entIds, existCarIds, searchValue);
    }

    @Override
    public List<CarDto> pageListByEntIdsAndExcludeCarIds(List<Long> entIds, List<Long> existCarIds, String searchValue, int offset, Integer pageSize) {
        return carDao.pageListByEntIdsAndExcludeCarIds(entIds, existCarIds, searchValue, offset, pageSize);
    }

    @Override
    public List<CountDeviceByParentLinkListResDto> countDeviceByParentLinkListApi(CountDeviceByParentLinkListReqDto countDeviceByParentLinkListReqDto) {
        List<CountDeviceByParentLinkListResDto> countDeviceByParentLinkListResDtoList = carDao.countDeviceByParentLinkListApi(countDeviceByParentLinkListReqDto);
        Map<String, Integer> parentLinkMap = countDeviceByParentLinkListResDtoList.stream()
                .collect(Collectors.toMap(CountDeviceByParentLinkListResDto::getParentLink, CountDeviceByParentLinkListResDto::getDeviceCount));
        PatriciaTrie<Integer> integerPatriciaTrie = new PatriciaTrie<>(parentLinkMap);
        List<String> parentLinkList = countDeviceByParentLinkListReqDto.getParentLinkList();
        return parentLinkList.stream().map(parentLink -> {
            SortedMap<String, Integer> prefixMap = integerPatriciaTrie.prefixMap(parentLink);
            Integer deviceCount = prefixMap.values().stream().reduce(Integer::sum).orElse(0);
            return new CountDeviceByParentLinkListResDto(parentLink, deviceCount);
        }).collect(toList());
    }

    @Override
    public RemoteExportResDto getByUserIdForExport(Boolean recursion, Long userId) {
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        if (Objects.isNull(userId)) {
            userId = tokenUser.getUserId();
        } else {
            authService.checkEntAuth(tokenUser, userId);
        }
        if (Objects.isNull(recursion)) {
            recursion = false;
        }

        RemoteExportResDto remoteExportResDto = new RemoteExportResDto();
        remoteExportResDto.setTableHeads(excelHeaderBuilderService.exportCarByParentIdHeaders(tokenUser));
        Map<Integer, String> stateTranslateMap = languageTransService.translate(TranslationTypeEnum.EXPORT, State.TRANS_CODE_LIST, tokenUser.getLang());
        List<MachineTypeImportRes> machineTypeImportResList = machineTypeService.getAllByUser(tokenUser);
        Map<Integer/* machineTypeId */, String/* machineTypeName or machineTypeAlias */> machineTypeNameMap = machineTypeImportResList.stream()
                .collect(Collectors.toMap(MachineTypeImportRes::getMachineTypeId, MachineTypeImportRes::getMachineTypeName, (oldVal, newVal) -> oldVal));
        String parentLink = StringUtils.EMPTY;
        if (recursion) {
            parentLink = userService.getIndexParentLinkStr(userId);
        }
        List<CarDto> carDtoList = carDao.getBySubFlag(userId, recursion ? 1 : 0, parentLink);
        Set<String> imeiSet = carDtoList.stream()
                .map(CarDto::getImei)
                .collect(Collectors.toSet());
        Map<String/* ter.{imei} */, Map<String/* field */, String/* value */>> terMap = redisService.getByHashIds(new ArrayList<>(imeiSet));
        List<String[]> list = carDtoList.stream()
                .map(car -> {
                    Map<String, String> terInfoMap = terMap.getOrDefault(RedisConstant.getTerHashId(car.getImei()), Collections.emptyMap());
                    Integer online = calOnline(terInfoMap);
                    String stateStr;
                    if (Objects.isNull(car.getActiveTime())) {
                        stateStr = stateTranslateMap.get(State.NOT_USED.getTransCode());
                    } else if ((Objects.nonNull(car.getServiceState()))
                            && (car.getServiceState() == 1 || car.getServiceState() == 2)) {
                        stateStr = stateTranslateMap.get(State.EXPIRED.getTransCode());
                    } else {
                        stateStr = Objects.equals(online, 1) ? stateTranslateMap.get(State.ONLINE.getTransCode()) : stateTranslateMap.get(State.OFFLINE.getTransCode());
                    }
                    return new String[]{
                            car.getMachineName(),
                            car.getImei(),
                            Objects.toString(car.getCarNO(), StringUtils.EMPTY),
                            car.getSimNO(),
                            stateStr,
                            machineTypeNameMap.get(car.getMachineType()),
                            car.getJoinTime(),
                            car.getCustomExpireTime(),
                            car.getServiceTime(),
                            car.getSaleTime(),
                            car.getActiveTime()
                    };
                })
                .collect(toList());
        remoteExportResDto.setResult(list);
        return remoteExportResDto;
    }


    private static List<SearchDistributorDevicePageDto> extractedCarOnlineStatus(List<SearchDistributorDevicePageDto> records) {
        // 将分组信息按5:1:1拆分
        int size = records.size();
        int i = size / 7;
        for (int j = 0; j < records.size(); j++) {
            SearchDistributorDevicePageDto carStatus = records.get(j);
            if (ObjectUtil.isEmpty(carStatus)) {
                continue;
            }
            // 最后一个设备不在线
            if (j < size - i) {
                // 运动中的设备
                if (carStatus.getOnline() == null || carStatus.getOnline() == 0) {
                    carStatus.setOnline(1);
                }
                continue;
            }
            // 离线设备
            carStatus.setOnline(0);
        }
        return records;
    }

    @Override
    public List<RemoteCarResDto> getAllVideoProCars(RemoteCarsByUserReqDto reqDto) {
        String parentLink = null;
        if (BooleanUtils.isTrue(reqDto.getSubFlag())) {
            EnterpriseDto enterpriseDto = enterpriseService.getEnterpriseById(reqDto.getEntId());
            parentLink = enterpriseDto.getParentLink();
        }
        return carDao.getAllVideoCars(reqDto.getEntId(), parentLink, PackVersionEnum.VIDEO.getId());
    }

    private List<SearchDistributorDevicePageDto> fixOnlineData(List<SearchDistributorDevicePageDto> records, Integer state, Integer pageIndex, Integer pageSize) {
        int online = state == 1 ? 1 : 0;
        // 按照分页进行拆分
        List<List<SearchDistributorDevicePageDto>> splitList = CollectionUtil.split(records, pageSize);
        List<SearchDistributorDevicePageDto> newRecords = new ArrayList<>();
        splitList.stream().peek(CarServiceImpl::extractedCarOnlineStatus)
                // 过滤出对应状态的设备清单
                .forEach(list ->
                        newRecords.addAll(list.stream().filter(item -> item.getOnline() == online).collect(toList())));
        // 按照搜索内容切割
        return newRecords.subList((pageIndex - 1) * pageSize, Math.min(pageIndex * pageSize, newRecords.size()));
    }

    private void handleOverSpeedValueApi(List<com.swd.ljdw.api.pojo.device.api.CarAllStatus> cars, List<Long> carIds) {
        List<CarAlarmSwitchDto> carAlarmSwitchDtoList = carAlarmSwitchService.getByTypeAndCarIds(carIds, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OVERSPEED);
        Map<Long, String> alarmMap = carAlarmSwitchDtoList.stream().collect(Collectors.toMap(CarAlarmSwitchDto::getCarId, CarAlarmSwitchDto::getValue));
        for (com.swd.ljdw.api.pojo.device.api.CarAllStatus car : cars) {
            Long carId = car.getCarId();
            if (alarmMap.containsKey(carId)) {
                String speed = alarmMap.get(carId);
                Double speedValue = NumberUtils.isNumericzidai(speed) ? Double.parseDouble(speed) : 120.0;
                car.setOverSpeedValue(speedValue);
            } else {
                car.setOverSpeedValue(120.0);
            }
        }
    }

    private Map<String, Object> getAndCheckComplexParamsApi(com.swd.ljdw.api.pojo.device.api.CarListReq req, TokenUser user) {
        //在线离线与未激活不能交叉， 优先在线或离线
        Integer status = req.getStatus();
        //方便前端统一条件
        if (status != null && status == 3) {
            req.setNoActive(Boolean.TRUE);
            req.setStatus(null);
        } else {
            req.setNoActive(null);
        }

        req.setUserId(user.getEntId());

        Map<String, Object> map = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);
        if(StringUtil.isEmpty(req.getOrderBy()) || CarSearchOrderEunm.DayMileage.getLabel().equals(req.getOrderBy())){
            map.put("orderBy", "carId");
            map.put("asc", "asc");
        }else{
            map.put("orderBy", req.getOrderBy());
            map.put("asc", Objects.equals(true, req.getAsc()) ? "asc" : "desc");
        }

        Integer expireType = req.getExpireType();
        if (expireType != null) {
            map.put("currentTime", DateTimeUtil.getNowTime());
        }
        if (req.getExpireTimeType() != null && req.getExpireStartTime()!=null && req.getExpireEndTime()!=null) {
            ValidatorUtils.validParmsOfTime(req.getExpireStartTime(), req.getExpireEndTime());
        }

        boolean isAdmin = userService.isSwdAdmin(user.getEntId());
        Long targetEntId = req.getTargetUserId();
        RemoteEnterpriseBriefInfoDto enterprise = new RemoteEnterpriseBriefInfoDto();
        enterprise.setEntId(Optional.ofNullable(req.getTargetUserId()).orElse(user.getEntId()));
        if (targetEntId != null && !targetEntId.equals(user.getUserId())) {
            if (!isAdmin) {
                authService.checkEntAuth(user, targetEntId);
            }
            enterprise = userService.getEnterpriseById(targetEntId);
            if (enterprise == null) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            map.put("userId", enterprise.getEntId());

            isAdmin = userService.isSwdAdmin(enterprise.getEntId());
        }

        map.put("isAdmin", isAdmin);

        //目标用户 or 目标用户的下级
        Boolean subFlage = req.getSubFlage() == null ? Boolean.FALSE : req.getSubFlage();
        if(subFlage){
            //改成父级链路
            //获取父级的层级索引字段
            String indexParentLinkStr = userService.getIndexParentLinkStr(enterprise.getEntId());
            map.put("parentLink", indexParentLinkStr);
        }

        // C端服务状态
        if (Objects.nonNull(req.getClientServiceStatus())) {
            map.put("clientServiceStatus", req.getClientServiceStatus());
        }
        if (req.getPackVersion() != null) {
            map.put("packVersion", req.getPackVersion());
        }
        return map;
    }

    private Integer getAllCountForClient(TokenUser user) {
        return carDao.getAllCountForClient(user.getUserId());
    }

    private Integer getAllCountForCar(TokenUser user) {
        return 1;
    }

    private Integer getAllCountForSaas(TokenUser user) {
        EnterpriseDto baseEntById = enterpriseService.getBaseEntById(user.getEntId());
        String parentLink = baseEntById.getParentLink();
        return carDao.countAll(user.getEntId(), parentLink);
    }

    private Integer getAllCountForSaasV2(TokenUser user) {
        EnterpriseDto baseEntById = enterpriseService.getBaseEntById(user.getEntId());
        String parentLink = baseEntById.getParentLink();
        return carDao.countAllV2ByParentLink(parentLink, null);
    }

    private void sResetPipeline(Map<Long, List<Long>> longListMap, Function<Long, String> keyFunc) {
        Map<String, List<String>> map = new HashMap<>(longListMap.size());
        for (Map.Entry<Long, List<Long>> entry : longListMap.entrySet()) {
            List<String> list = entry.getValue().stream().map(Objects::toString).collect(toList());
            map.put(keyFunc.apply(entry.getKey()), list);
        }
        redisService.sResetPipeline(map);
    }

    private List<String> getDirectlyImeiListForClient(Long userId) {
        return carDao.getDirectlyImeiListForClient(userId);
    }

    private List<String> getDirectlyImeiListForCar(Long userId) {
        String imei = carDao.getImeiByCarId(userId);
        return StringUtil.isBlank(imei) ? Collections.emptyList() : Collections.singletonList(imei);
    }

    private List<String> getDirectlyImeiListForSaas(TokenUser user) {
        return carDao.getDirectlyImeiListForSaas(user.getEntId());
    }

    @Override
    public boolean getCarOnlineStatus(String imei) {
        Boolean isOnline = Boolean.FALSE;
        if (StringUtil.isNotBlank(imei)) {
            String onLine = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ONLINE);
            isOnline = StringUtil.isNotBlank(onLine) && onLine.equals("1");
        }
        return isOnline;
    }

    @Override
    public List<CarDto> getCarsMatchentIdAndImes(List<String> imeis, Long entId) {
        return carDao.getCarsMatchentIdAndImes(imeis,entId);
    }

    @Override
    public List<CarDto> queryCarByEntIdAndNameAndImeiAndGroupId(Long userId, String nameOrImei, Long groupId,
                                                                List<Integer> machineTypes,Long offSize) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("entId", userId);
        params.put("groupId", groupId);
        params.put("name", nameOrImei);
        params.put("machineTypes", machineTypes);
        params.put("offSize",offSize);
        return carDao.queryCarByEntIdAndNameAndImeiAndGroupId(params);
    }

    @Override
    public List<RemoteCarUserDTO> listCarUserBatchByImei (List<String> imeiList) {

        List<RemoteCarUserDTO> remoteList = carDao.listCarUserBatchByImei(imeiList);
        if (CollectionUtils.isNotEmpty(imeiList)) {
            List<Long> entIds = remoteList.stream().map(RemoteCarUserDTO::getEntId).distinct().collect(toList());

            Map<Long, String> userMap =  enterpriseService.getEnterpriseByEntIdList(entIds)
                    .stream()
                    .collect(Collectors.toMap(RemoteEnterpriseDto::getEntId, RemoteEnterpriseDto::getEntName));

            for (RemoteCarUserDTO remoteCarUserDTO : remoteList) {
                String userName = userMap.getOrDefault(remoteCarUserDTO.getEntId(), null);
                if (Objects.isNull(userName)) {
                    continue;
                }
                remoteCarUserDTO.setUserName(userName);
            }
        }
        return remoteList;
    }

    @Override
    public List<CarDto> getCarsByUserIdMachineTypeId(List<Long> allChildId, Integer machineTypeId) {
        return carDao.getCarsByUserIdMachineTypeId(allChildId, machineTypeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBatch(List<CarDto> carList) {
        if (CollectionUtils.isEmpty(carList)) {
            return;
        }
        try {
            // 批量更新车辆信息
            carDao.updateBatch(carList);
            // 批量更关系表
            List<SupervisorDeviceRelation> relations = carList.stream()
                    .filter(car -> StringUtils.isNotBlank(car.getMachineName()))
                    .map(car -> SupervisorDeviceRelation.builder()
                            .carId(car.getCarId())
                            .machineName(car.getMachineName())
                            .build())
                    .collect(Collectors.toList());

            if (!relations.isEmpty()) {
                supervisorDeviceRelationDao.updateMachineNameBatch(relations);
            }

            log.info("批量更新车辆信息成功，数量: {}", carList.size());
        } catch (Exception e) {
            log.error("批量更新车辆信息失败，数量: {}", carList.size(), e);
            throw e;
        }
    }

    @Override
    public Map<String, Long> getCarIdsMapByImeis(List<String> imeiList) {
        if (CollectionUtils.isEmpty(imeiList)) {
            return Collections.emptyMap();
        }
        List<Map<String, Object>> rawData = carDao.selectCarIdMapByImeis(imeiList);

        Map<String, Long> result = new HashMap<>();
        for (Map<String, Object> row : rawData) {
            String imei = (String) row.get("imei");
            Number carId = (Number) row.get("carId");
            if (imei != null && carId != null) {
                result.put(imei, carId.longValue());
            }
        }
        return result;
    }


    @Override
    public List<CarDto> getRunningAndNotActivatedDevices() {
        return carDao.getRunningAndNotActivatedDevices();
    }

    @Override
    public List<CarDto> getActiveCars(Long carId,Integer offset) {
        return carDao.getActiveCars(carId,offset);
    }


}
