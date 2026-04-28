package com.swd.ljdw.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.cloud.commons.lang.StringUtils;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasOrderDetailCarBatchResDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasOrderDetailResDto;
import com.swd.ljdw.api.pojo.user.pointcar.RemotePointCarDto;
import com.swd.ljdw.api.pojo.user.pointcar.RemoteReduceNumAndRecordLogDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.EasyExcelUtils;
import com.swd.ljdw.commons.util.PageUtils;
import com.swd.ljdw.user.config.SnowFlakeComponent;
import com.swd.ljdw.user.constant.PointCardLogOperaTypeEnum;
import com.swd.ljdw.user.constant.PointCardLogTypeEnum;
import com.swd.ljdw.user.constant.PointCardTypeEnum;
import com.swd.ljdw.user.convertor.PointCardConvertor;
import com.swd.ljdw.user.entity.dto.req.*;
import com.swd.ljdw.user.entity.dto.res.PointCardStatisticsResDto;
import com.swd.ljdw.user.entity.dto.res.enterprise.ResDto;
import com.swd.ljdw.user.entity.excel.PointCardLogExcelDto;
import com.swd.ljdw.user.entity.po.Employee;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.pojo.PointCard;
import com.swd.ljdw.user.entity.pojo.PointCardLog;
import com.swd.ljdw.user.mapper.core.PointCardLogMapper;
import com.swd.ljdw.user.mapper.core.PointCardMapper;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2024/11/25
 */
@Slf4j
@Service
public class PointCardServiceImpl implements PointCardService {
    @Autowired
    private PointCardMapper pointCardMapper;
    @Autowired
    private PointCardLogMapper pointCardLogMapper;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private FuncPackService funcPackService;

    private static final long EXPORT_BATCH_SIZE = 500;

    @Override
    public PointCard getOrInitByEntId(Long entId) {
        PointCard pointCard = pointCardMapper.getByEntId(entId);
        if (Objects.isNull(pointCard)) {
            String nowTime = DateTimeUtil.getNowTime();
            pointCard = new PointCard(entId, 0, 0, 0, 0, nowTime, nowTime);
            try {
                pointCardMapper.insert(pointCard);
            } catch (DuplicateKeyException duplicateKeyException) {
                pointCard = pointCardMapper.getByEntId(entId);
            }
        }
        return pointCard;
    }

//    @Override
//    public JsonResult<Void> pay(RemotePointCarDto remotePointCarDto) {
//        if (Objects.isNull(remotePointCarDto.getReduceNum()) ||
//                remotePointCarDto.getReduceNum() <= 0 ||
//                Objects.isNull(remotePointCarDto.getLifetime()) ||
//                Objects.isNull(remotePointCarDto.getOperateType()) ||
//                Objects.isNull(remotePointCarDto.getEntId())){
//
//            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
//        }
//        PointCard pointCard = pointCardMapper.getByEntId(remotePointCarDto.getEntId());
//        if (Objects.isNull(pointCard)){
//            throw new BaseException(DetailedErrorType.INSUFFICIENT_BALANCE);
//        }
//        if (SaasOrderConstant.OperateType.DEVICE_IMPORT.getOperateType().equals(remotePointCarDto.getOperateType()) ||
//                SaasOrderConstant.OperateType.VERSION_UPGRADE.getOperateType().equals(remotePointCarDto.getOperateType())){
//            if (YesOrNoConstant.YES.equals(remotePointCarDto.getLifetime())){
//                if (Objects.isNull(pointCard.getAnnualImportCount()) || pointCard.getAnnualImportCount() < remotePointCarDto.getReduceNum()){
//                    throw new BaseException(DetailedErrorType.INSUFFICIENT_BALANCE);
//                }
//                reduceNumAndRecordLog(remotePointCarDto, pointCard);
//            } else if (YesOrNoConstant.NO.equals(remotePointCarDto.getLifetime())){
//                if (Objects.isNull(pointCard.getLifeImportCount()) || pointCard.getLifeImportCount() < remotePointCarDto.getReduceNum()){
//                    throw new BaseException(DetailedErrorType.INSUFFICIENT_BALANCE);
//                }
//                reduceNumAndRecordLog(remotePointCarDto, pointCard);
//            } else {
//                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
//            }
//        } else if (SaasOrderConstant.OperateType.VERSION_RENEW.getOperateType().equals(remotePointCarDto.getOperateType())){
//            if (YesOrNoConstant.YES.equals(remotePointCarDto.getLifetime())){
//                if (Objects.isNull(pointCard.getLifeRenewCardCount()) || pointCard.getLifeRenewCardCount() < remotePointCarDto.getReduceNum()){
//                    throw new BaseException(DetailedErrorType.INSUFFICIENT_BALANCE);
//                }
//                reduceNumAndRecordLog(remotePointCarDto, pointCard);
//            } else if (YesOrNoConstant.NO.equals(remotePointCarDto.getLifetime())){
//                if (Objects.isNull(pointCard.getAnnualRenewCardCount()) || pointCard.getAnnualRenewCardCount() < remotePointCarDto.getReduceNum()){
//                    throw new BaseException(DetailedErrorType.INSUFFICIENT_BALANCE);
//                }
//                reduceNumAndRecordLog(remotePointCarDto, pointCard);
//            } else {
//                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
//            }
//        } else {
//            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
//        }
//        return JsonResponseUtil.succ();
//    }

    @Override
    public void reduceNumAndRecordLog(RemoteReduceNumAndRecordLogDto logDto){
        this.reduceNumAndRecordLog(logDto.getRemotePointCarDto(), BeanUtil.copyProperties(logDto.getPointCard(), PointCard.class));
    }

    private void reduceNumAndRecordLog(RemotePointCarDto carDto, PointCard pointCard){
        Integer row = pointCardMapper.updateByEntId(carDto.getEntId(), carDto.getReduceNum(), carDto.getLifetime(), carDto.getOperateType());
        if (Objects.isNull(row) || row <= 0){
            throw new BaseException(DetailedErrorType.FREQUENT_OPERATIONS);
        }
        Enterprise enterprise = enterpriseService.getEnterpriseByEntId(carDto.getEntId());
        Employee employee = employeeService.get(carDto.getOperaEmployeeId());
        PointCardLog pointCardLog = new PointCardLog();
        pointCardLog.setBelongEntId(enterprise.getEntId());
        pointCardLog.setPointCardType(this.getPointCardType(carDto.getLifetime(), carDto.getOperateType()));
        pointCardLog.setOperaType(PointCardLogOperaTypeEnum.CONSUME.getCode());
        pointCardLog.setOperaEmployeeId(employee.getEmployeeId());
        pointCardLog.setOperaEmployeeName(employee.getNickName());
        pointCardLog.setOperaEntId(enterprise.getEntId());
        pointCardLog.setOperaEntName(enterprise.getEntName());
        pointCardLog.setTargetEntId(enterprise.getEntId());
        pointCardLog.setTargetEntName(enterprise.getEntName());
        pointCardLog.setBusTradeNo(carDto.getBusTradeNo());
        pointCardLog.setType(PointCardLogTypeEnum.SPENDING.getCode());
        pointCardLog.setOldPointCardCount(this.getOldPointCardCount(pointCard, carDto.getLifetime(), carDto.getOperateType()));
        pointCardLog.setChangePointCardCount(carDto.getReduceNum());
        pointCardLog.setNewPointCardCount(this.getNewPointCardCount(pointCard, carDto.getLifetime(), carDto.getOperateType(), carDto.getReduceNum()));
        pointCardLog.setRemark("");
        pointCardLog.setCreateTime(DateTimeUtil.getUTCNowTime());
        pointCardLogMapper.insert(pointCardLog);
    }

    private Integer getNewPointCardCount(PointCard pointCard, Integer lifetime, Integer operateType, Integer reduceNum) {
        if (SaasOrderConstant.OperateType.DEVICE_IMPORT.getOperateType().equals(operateType) &&
                YesOrNoConstant.YES.equals(lifetime)){
            return pointCard.getLifeImportCount() - reduceNum;
        } else if (SaasOrderConstant.OperateType.DEVICE_IMPORT.getOperateType().equals(operateType) &&
                YesOrNoConstant.NO.equals(lifetime)) {
            return pointCard.getAnnualImportCount() - reduceNum;
        } else if (SaasOrderConstant.OperateType.VERSION_UPGRADE.getOperateType().equals(operateType) &&
                YesOrNoConstant.YES.equals(lifetime)){
            return pointCard.getLifeImportCount() - reduceNum;
        } else if (SaasOrderConstant.OperateType.VERSION_UPGRADE.getOperateType().equals(operateType) &&
                YesOrNoConstant.NO.equals(lifetime)) {
            return pointCard.getAnnualImportCount() - reduceNum;
        } else if (SaasOrderConstant.OperateType.VERSION_RENEW.getOperateType().equals(operateType) &&
                YesOrNoConstant.YES.equals(lifetime)){
            return pointCard.getLifeRenewCardCount() - reduceNum;
        } else if (SaasOrderConstant.OperateType.VERSION_RENEW.getOperateType().equals(operateType) &&
                YesOrNoConstant.NO.equals(lifetime)) {
            return pointCard.getAnnualRenewCardCount() - reduceNum;
        } else {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    private Integer getOldPointCardCount(PointCard pointCard, Integer lifetime, Integer operateType) {
        if (SaasOrderConstant.OperateType.DEVICE_IMPORT.getOperateType().equals(operateType) &&
                YesOrNoConstant.YES.equals(lifetime)){
            return pointCard.getLifeImportCount();
        } else if (SaasOrderConstant.OperateType.DEVICE_IMPORT.getOperateType().equals(operateType) &&
                YesOrNoConstant.NO.equals(lifetime)) {
            return pointCard.getAnnualImportCount();
        } else if (SaasOrderConstant.OperateType.VERSION_UPGRADE.getOperateType().equals(operateType) &&
                YesOrNoConstant.YES.equals(lifetime)){
            return pointCard.getLifeImportCount();
        } else if (SaasOrderConstant.OperateType.VERSION_UPGRADE.getOperateType().equals(operateType) &&
                YesOrNoConstant.NO.equals(lifetime)) {
            return pointCard.getAnnualImportCount();
        } else if (SaasOrderConstant.OperateType.VERSION_RENEW.getOperateType().equals(operateType) &&
                YesOrNoConstant.YES.equals(lifetime)){
            return pointCard.getLifeRenewCardCount();
        } else if (SaasOrderConstant.OperateType.VERSION_RENEW.getOperateType().equals(operateType) &&
                YesOrNoConstant.NO.equals(lifetime)) {
            return pointCard.getAnnualRenewCardCount();
        } else {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    private Integer getPointCardType(Integer lifetime, Integer operateType){
        if (SaasOrderConstant.OperateType.DEVICE_IMPORT.getOperateType().equals(operateType) &&
                YesOrNoConstant.YES.equals(lifetime)){
            return PointCardTypeEnum.LIFE_IMPORT.getCode();
        } else if (SaasOrderConstant.OperateType.DEVICE_IMPORT.getOperateType().equals(operateType) &&
                     YesOrNoConstant.NO.equals(lifetime)) {
            return PointCardTypeEnum.ANNUAL_IMPORT.getCode();
        } else if (SaasOrderConstant.OperateType.VERSION_UPGRADE.getOperateType().equals(operateType) &&
                YesOrNoConstant.YES.equals(lifetime)){
            return PointCardTypeEnum.LIFE_IMPORT.getCode();
        } else if (SaasOrderConstant.OperateType.VERSION_UPGRADE.getOperateType().equals(operateType) &&
                YesOrNoConstant.NO.equals(lifetime)) {
            return PointCardTypeEnum.ANNUAL_IMPORT.getCode();
        } else if (SaasOrderConstant.OperateType.VERSION_RENEW.getOperateType().equals(operateType) &&
                YesOrNoConstant.YES.equals(lifetime)){
            return PointCardTypeEnum.LIFE_RENEW_CARD.getCode();
        } else if (SaasOrderConstant.OperateType.VERSION_RENEW.getOperateType().equals(operateType) &&
                YesOrNoConstant.NO.equals(lifetime)) {
            return PointCardTypeEnum.ANNUAL_RENEW_CARD.getCode();
        } else {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    @Override
    public IPage<PointCardLog> queryLog(QueryPointCardLogReqDto reqDto) {
        Page<PointCardLog> page = Page.of(reqDto.getPageIndex(), reqDto.getPageSize());
        return doQueryLog(page, reqDto);
    }

    private IPage<PointCardLog> doQueryLog(Page<PointCardLog> page, QueryPointCardLogReqDto reqDto) {
        return pointCardLogMapper.queryLog(page, reqDto);
    }

    @Override
    public List<PointCardStatisticsResDto> pointCardStatisticsByMonth(TokenUser tokenUser, PointCardStatisticsByMonthReqDto reqDto) {
        String localStartTime = DateTimeUtil.converUtC0ToLoaclTime(reqDto.getStartTime(), tokenUser.getTimeZone());
        String localEndTime = DateTimeUtil.converUtC0ToLoaclTime(reqDto.getEndTime(), tokenUser.getTimeZone());
        List<String> timeList = DateTimeUtil.getMonthBetweenDate(localStartTime, localEndTime);
        if (CollectionUtils.isEmpty(timeList)) {
            return Collections.emptyList();
        }

        List<PointCardStatisticsResDto> resList = pointCardLogMapper.pointCardStatisticsByMonth(reqDto);

        Map<String, PointCardStatisticsResDto> resDtoMap = resList.stream()
                .collect(Collectors.toMap(PointCardStatisticsResDto::getStatisticsDate, Function.identity(),
                        (oldVal, newVal) -> oldVal, TreeMap::new));

        for (String time : timeList) {
            resDtoMap.computeIfAbsent(time, (key) -> new PointCardStatisticsResDto(key, 0, 0));
        }

        return new ArrayList<>(resDtoMap.values());
    }

    @Override
    public PointCardStatisticsResDto pointCardStatistics(PointCardStatisticsReqDto reqDto) {
        PointCardStatisticsResDto pointCardStatisticsResDto = pointCardLogMapper.pointCardStatistics(reqDto);
        if (Objects.isNull(pointCardStatisticsResDto)) {
            pointCardStatisticsResDto = new PointCardStatisticsResDto(null, 0, 0);
        }
        return pointCardStatisticsResDto;
    }

    @Override
    public void exportLog(TokenUser tokenUser, ExportPointCardLogReqDto reqDto, HttpServletResponse response) {
        ServletOutputStream outputStream;
        try {
            Map<Integer, String> transMap = languageTransService.translate(TranslationTypeEnum.OTHER, Arrays.asList(TabelHeadersTranscodeConstant.POINT_CARD_RECORD), tokenUser.getLang());
            String pointCardRecord = transMap.get(TabelHeadersTranscodeConstant.POINT_CARD_RECORD);
            EasyExcelUtils.prepareExcelResponse(response, StringUtil.isNotBlank(pointCardRecord) ? pointCardRecord : "点卡记录");
            outputStream = response.getOutputStream();
        } catch (IOException e) {
            throw new BaseException(SourceErrorType.SERVICE);
        }
        Map<Integer, String> operaTypeTransMap = languageTransService.translate(PointCardLogOperaTypeEnum.TRANS_TYPE, PointCardLogOperaTypeEnum.TRANS_CODE_LIST, tokenUser.getLang());
        Map<Integer, String> pointCardTypeTransMap = languageTransService.translate(PointCardTypeEnum.TRANS_TYPE, PointCardTypeEnum.TRANS_CODE_LIST, tokenUser.getLang());
        Map<Integer, String> pointCardLogTypeTransMap = languageTransService.translate(PointCardLogTypeEnum.TRANS_TYPE, PointCardLogTypeEnum.TRANS_CODE_LIST, tokenUser.getLang());

        long current = 1;
        long maxPage = 0;
        QueryPointCardLogReqDto queryPointCardLogReqDto = PointCardConvertor.INSTANCE.exportPointCardLogReqDtoToQueryPointCardLogReqDto(reqDto);
        Page<PointCardLog> page = Page.of(current, EXPORT_BATCH_SIZE);
        IPage<PointCardLog> convert;
        ExcelWriter excelWriter = null;
        try {
            excelWriter = EasyExcel.write(outputStream)
                    .head(excelHeaderBuilderService.getPointCardLogHeaders(tokenUser))
                    .build();
            WriteSheet writeSheet = EasyExcel.writerSheet().build();
            do {
                page = page.setCurrent(current++);
                convert = this.doQueryLog(page, queryPointCardLogReqDto);
                if (!CollectionUtils.isEmpty(convert.getRecords())) {
                    excelWriter.write(toPointCardLogExcelDto(convert.getRecords(), operaTypeTransMap, pointCardTypeTransMap, pointCardLogTypeTransMap, tokenUser), writeSheet);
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

    /**
     * 生成
     *
     * @see PointCardServiceImpl#recycleOrTransfer(TokenUser, ChangePointCardReqDto, PointCardLogOperaTypeEnum)
     *
     * @param tokenUser 登录用户
     * @param reqDto 请求实体
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generate(TokenUser tokenUser, ChangePointCardReqDto reqDto) {
        ResDto targetEnt = enterpriseService.get(reqDto.getTargetEntId());
        if (Objects.isNull(targetEnt)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        if (EntType.COMMON_USER.isMatch(targetEnt.getEntType())) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }

        ResDto operaEnt = enterpriseService.get(tokenUser.getEntId());
        if (Objects.isNull(operaEnt)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        List<PointCardLog> pointCardLogList = new ArrayList<>();
        String utcNowTime = DateTimeUtil.getUTCNowTime();

        PointCard oldPointCard = getOrInitByEntId(reqDto.getTargetEntId());
        PointCard newPointCard = getNewPointCardAndLog(tokenUser, reqDto, oldPointCard,
                operaEnt, targetEnt, utcNowTime,
                PointCardLogOperaTypeEnum.NEW_GENERATION, PointCardLogTypeEnum.INCOMER, Integer::sum,
                pointCardLogList);
        checkPointCardCount(newPointCard);

        if (!Objects.equals(tokenUser.getEntId(), reqDto.getTargetEntId())) {
            // 生成操作者日志
            List<PointCardLog> operatorPointCardLogList = new ArrayList<>(pointCardLogList.size());
            for (PointCardLog pointCardLog : pointCardLogList) {
                PointCardLog operatorPointCardLog = new PointCardLog();
                BeanUtils.copyProperties(pointCardLog, operatorPointCardLog);
                operatorPointCardLog.setPointCardLogId(SnowFlakeComponent.getInstance().nextId());
                operatorPointCardLog.setBelongEntId(tokenUser.getEntId());
                operatorPointCardLog.setOldPointCardCount(-1);
                operatorPointCardLog.setNewPointCardCount(-1);
                operatorPointCardLog.setType(null);
                operatorPointCardLogList.add(operatorPointCardLog);
            }
            pointCardLogList.addAll(operatorPointCardLogList);
        }

        if (pointCardMapper.update(newPointCard, oldPointCard)) {
            pointCardLogMapper.insertBatch(pointCardLogList);
        } else {
            throw new BaseException(DetailedErrorType.FREQUENT_OPERATIONS);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recycle(TokenUser tokenUser, ChangePointCardReqDto reqDto) {
        recycleOrTransfer(tokenUser, reqDto, PointCardLogOperaTypeEnum.RECYCLE);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transfer(TokenUser tokenUser, ChangePointCardReqDto reqDto) {
        recycleOrTransfer(tokenUser, reqDto, PointCardLogOperaTypeEnum.TRANSFER);
    }

    @Override
    public PointCard getByEntId(Long entId){
        return pointCardMapper.getByEntId(entId);
    }

    /**
     * 回收或转移
     *
     * @see PointCardServiceImpl#generate(TokenUser, ChangePointCardReqDto)
     *
     * @param tokenUser 登录用户
     * @param reqDto 请求实体
     * @param operaType 操作类型 {@link PointCardLogOperaTypeEnum#RECYCLE} or {@link PointCardLogOperaTypeEnum#TRANSFER}
     */
    private void recycleOrTransfer(TokenUser tokenUser, ChangePointCardReqDto reqDto, PointCardLogOperaTypeEnum operaType) {
        // region deal with params which diff between recycle and transfer
        PointCardLogTypeEnum targetPointCardLogType, operaPointCardLogType;
        BinaryOperator<Integer> targetChangeFunc, operaChangeFunc;
        if (operaType == PointCardLogOperaTypeEnum.RECYCLE) {
            targetPointCardLogType = PointCardLogTypeEnum.SPENDING;
            operaPointCardLogType = PointCardLogTypeEnum.INCOMER;
            targetChangeFunc = (old, change) -> old - change;
            operaChangeFunc = Integer::sum;
        } else if (operaType == PointCardLogOperaTypeEnum.TRANSFER) {
            targetPointCardLogType = PointCardLogTypeEnum.INCOMER;
            operaPointCardLogType = PointCardLogTypeEnum.SPENDING;
            targetChangeFunc = Integer::sum;
            operaChangeFunc = (old, change) -> old - change;
        } else {
            throw new BaseException(SourceErrorType.SERVICE);
        }
        // endregion

        if (Objects.equals(tokenUser.getEntId(), reqDto.getTargetEntId())) {
            throw new BaseException(ErrorTranslateCode.UNABLE_TO_OPERATE_ON_ITSELF);
        }

        ResDto targetEnt = enterpriseService.get(reqDto.getTargetEntId());
        if (Objects.isNull(targetEnt)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (EntType.COMMON_USER.isMatch(targetEnt.getEntType())) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }

        ResDto operaEnt = enterpriseService.get(tokenUser.getEntId());
        if (Objects.isNull(operaEnt)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        List<PointCardLog> pointCardLogList = new ArrayList<>();
        String utcNowTime = DateTimeUtil.getUTCNowTime();

        PointCard targetOldPointCard = getOrInitByEntId(reqDto.getTargetEntId());
        PointCard targetNewPointCard = getNewPointCardAndLog(tokenUser, reqDto, targetOldPointCard,
                operaEnt, targetEnt, utcNowTime,
                operaType, targetPointCardLogType, targetChangeFunc,
                pointCardLogList);
        checkPointCardCount(targetNewPointCard);

        PointCard operaOldPointCard = getOrInitByEntId(tokenUser.getEntId());
        PointCard operaNewPointCard = getNewPointCardAndLog(tokenUser, reqDto, operaOldPointCard,
                operaEnt, targetEnt, utcNowTime,
                operaType, operaPointCardLogType, operaChangeFunc,
                pointCardLogList);
        checkPointCardCount(operaNewPointCard);

        if (pointCardMapper.update(targetNewPointCard, targetOldPointCard)
                && pointCardMapper.update(operaNewPointCard, operaOldPointCard)) {
            pointCardLogMapper.insertBatch(pointCardLogList);
        } else {
            throw new BaseException(DetailedErrorType.FREQUENT_OPERATIONS);
        }
    }

    /**
     * 检查点卡数是否正常(为负或溢出)
     * @param pointCard 点卡
     */
    private static void checkPointCardCount(PointCard pointCard) {
        if (Objects.nonNull(pointCard.getAnnualImportCount())
            && pointCard.getAnnualImportCount() < 0) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        if (Objects.nonNull(pointCard.getLifeImportCount())
                && pointCard.getLifeImportCount() < 0) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        if (Objects.nonNull(pointCard.getAnnualRenewCardCount())
                && pointCard.getAnnualRenewCardCount() < 0) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        if (Objects.nonNull(pointCard.getLifeRenewCardCount())
                && pointCard.getLifeRenewCardCount() < 0) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
    }

    @NotNull
    private static PointCard getNewPointCardAndLog(TokenUser tokenUser, ChangePointCardReqDto reqDto, PointCard oldPointCard,
                                                   ResDto operaEnt, ResDto targetEnt, String utcNowTime,
                                                   PointCardLogOperaTypeEnum operaType, PointCardLogTypeEnum pointCardLogType, BinaryOperator<Integer> changeFunc,
                                                   List<PointCardLog> pointCardLogList) {
        List<PointCardReqDto> pointCardList = reqDto.getPointCardList();
        PointCard newPointCard = new PointCard();
        Set<Integer> pointCardTypeSet = new HashSet<>(pointCardList.size());
        for (PointCardReqDto pointCardReqDto : pointCardList) {
            if (!pointCardTypeSet.add(pointCardReqDto.getPointCardType())) {
                throw new BaseException(DetailedErrorType.REPEAT_PARAM);
            }

            Integer oldPointCardCount;
            Integer newPointCardCount;
            if (Objects.equals(pointCardReqDto.getPointCardType(), PointCardTypeEnum.ANNUAL_IMPORT.getCode())) {
                oldPointCardCount = oldPointCard.getAnnualImportCount();
                newPointCardCount = changeFunc.apply(oldPointCard.getAnnualImportCount(), pointCardReqDto.getChangePointCardCount());
                newPointCard.setAnnualImportCount(newPointCardCount);
            } else if (Objects.equals(pointCardReqDto.getPointCardType(), PointCardTypeEnum.LIFE_IMPORT.getCode())) {
                oldPointCardCount = oldPointCard.getLifeImportCount();
                newPointCardCount = changeFunc.apply(oldPointCard.getLifeImportCount(), pointCardReqDto.getChangePointCardCount());
                newPointCard.setLifeImportCount(newPointCardCount);
            } else if (Objects.equals(pointCardReqDto.getPointCardType(), PointCardTypeEnum.ANNUAL_RENEW_CARD.getCode())) {
                oldPointCardCount = oldPointCard.getAnnualRenewCardCount();
                newPointCardCount = changeFunc.apply(oldPointCard.getAnnualRenewCardCount(), pointCardReqDto.getChangePointCardCount());
                newPointCard.setAnnualRenewCardCount(newPointCardCount);
            } else if (Objects.equals(pointCardReqDto.getPointCardType(), PointCardTypeEnum.LIFE_RENEW_CARD.getCode())) {
                oldPointCardCount = oldPointCard.getLifeRenewCardCount();
                newPointCardCount = changeFunc.apply(oldPointCard.getLifeRenewCardCount(), pointCardReqDto.getChangePointCardCount());
                newPointCard.setLifeRenewCardCount(newPointCardCount);
            } else {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }

            PointCardLog pointCardLog = new PointCardLog(SnowFlakeComponent.getInstance().nextId(),
                    oldPointCard.getEntId(),
                    pointCardReqDto.getPointCardType(),
                    operaType.getCode(),
                    tokenUser.getUserId(),
                    tokenUser.getNickName(),
                    operaEnt.getEntId(),
                    operaEnt.getEntName(),
                    targetEnt.getEntId(),
                    targetEnt.getEntName(),
                    null,
                    pointCardLogType.getCode(),
                    oldPointCardCount,
                    pointCardReqDto.getChangePointCardCount(),
                    newPointCardCount,
                    reqDto.getRemark(),
                    utcNowTime);
            pointCardLogList.add(pointCardLog);
        }
        return newPointCard;
    }

    private List<PointCardLogExcelDto> toPointCardLogExcelDto(List<PointCardLog> records,
                                                              Map<Integer, String> operaTypeTransMap,
                                                              Map<Integer, String> pointCardTypeTransMap,
                                                              Map<Integer, String> pointCardLogTypeTransMap,
                                                              TokenUser tokenUser) {
        List<PointCardLogExcelDto> list = new ArrayList<>(records.size());
        List<String> busTradeNoList = records.stream()
                .map(PointCardLog::getBusTradeNo)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        List<RemoteSaasOrderDetailResDto> orderDetailResDtoList = funcPackService.getListByBusTradeNoList(busTradeNoList);
        Map<String, List<RemoteSaasOrderDetailCarBatchResDto>> collect = orderDetailResDtoList.stream()
                .collect(Collectors.toMap(RemoteSaasOrderDetailResDto::getBusTradeNo,
                        dto -> Objects.isNull(dto.getCarBatchList()) ? Collections.emptyList() : dto.getCarBatchList(),
                        (oldVal, newVal) -> oldVal));
        for (PointCardLog record : records) {
            String busTradeNo = record.getBusTradeNo();
            List<RemoteSaasOrderDetailCarBatchResDto> carBatchResDtoList = collect.get(busTradeNo);
            if (StringUtils.isBlank(busTradeNo) || CollectionUtils.isEmpty(carBatchResDtoList)) {
                list.add(new PointCardLogExcelDto(
                        pointCardTypeTransMap.get(PointCardTypeEnum.getTransCodeByCode(record.getPointCardType())),
                        operaTypeTransMap.get(PointCardLogOperaTypeEnum.getTransCodeByCode(record.getOperaType())),
                        record.getOperaEmployeeName(),
                        record.getTargetEntName(),
                        Objects.toString(busTradeNo, "-"),
                        "-",
                        pointCardLogTypeTransMap.get(PointCardLogTypeEnum.getTransCodeByCode(record.getType())),
                        Objects.toString(record.getChangePointCardCount()),
                        !Objects.equals(record.getNewPointCardCount(), -1) ? Objects.toString(record.getNewPointCardCount()) : "-",
                        DateTimeUtil.convertUtc0ToLocalTime(record.getCreateTime(), tokenUser.getTimeZone(), tokenUser.getTimeScale()),
                        record.getRemark()));
            } else {
                for (RemoteSaasOrderDetailCarBatchResDto remoteSaasOrderDetailCarBatchResDto : carBatchResDtoList) {
                    list.add(new PointCardLogExcelDto(
                            pointCardTypeTransMap.get(PointCardTypeEnum.getTransCodeByCode(record.getPointCardType())),
                            operaTypeTransMap.get(PointCardLogOperaTypeEnum.getTransCodeByCode(record.getOperaType())),
                            record.getOperaEmployeeName(),
                            record.getTargetEntName(),
                            busTradeNo,
                            remoteSaasOrderDetailCarBatchResDto.getImei(),
                            pointCardLogTypeTransMap.get(PointCardLogTypeEnum.getTransCodeByCode(record.getType())),
                            "-",
                            !Objects.equals(record.getNewPointCardCount(), -1) ? Objects.toString(record.getNewPointCardCount()) : "-",
                            DateTimeUtil.convertUtc0ToLocalTime(record.getCreateTime(), tokenUser.getTimeZone(), tokenUser.getTimeScale()),
                            record.getRemark()));
                }
            }
        }
        return list;
    }
}
