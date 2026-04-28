package com.swd.ljdw.device.constant;

import cn.hutool.core.util.NumberUtil;
import com.swd.ljdw.commons.constant.LangConstant;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.OrderLogDto;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.LanguageTransService;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.commons.collections4.keyvalue.MultiKey;
import org.apache.commons.collections4.map.MultiKeyMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.text.DecimalFormat;
import java.util.*;

/**
 * 系统提示错误消息
 *
 * @author Leon
 * 2017年4月21日 上午10:00:02
 */
@Slf4j
@SuppressWarnings("rawtypes")
@Component
@RefreshScope
public class RemoteControlMsg {

    @Autowired
    private CarService carService;

    @Autowired
    private LanguageTransService languageTransService;

    @Value("#{T(com.swd.ljdw.commons.util.JacksonUtils).getBeanToMapString(${cmd-translate.txt-code})}")
    private HashMap<String, String> cmdTranslateMap;


    /**
     * 获取远程指令信息
     *
     * @param lang
     * @param orderLogs
     */
    public void getRemoteMsg(String lang, List<OrderLogDto> orderLogs) {
        String lanCode = LangConstant.getLanCode(lang);
        lanCode = LangConstant.Indonesian.equals(lanCode) ? LangConstant.Indonesian_Alisa : lanCode;
        String enValue;  //指令的英文名称
        String langValue;
        Map<String, String> enOrderMap = new HashMap<>();
        for (OrderLogDto orderLog : orderLogs) {
            Map<Integer, String> ordermMap = new HashMap<>();
            if (orderLog.getOrderValue() == null) {
                continue;
            }
            if ("4".equals(orderLog.getOrderType())) {
                orderLog.setOrderName(LangConstant.Chinese.equals(lanCode) ? "自定义指令" : "Custom directive");
                continue;
            }

            // 需要特殊处理的型号(指令)，已有：S310L的“设置上传间隔”指令
            CarDto orderCar = carService.getByCarId(orderLog.getCarId());
            String orderValue = orderLog.getOrderValue();
            // 临时版: 删除设备不做特殊型号处理
            // 获取特殊处理型号指令的enValue
            if(orderCar != null){
                enValue = isSpecialMachineTypeAndOrder(orderCar.getMachineType(), orderValue);
                if (StringUtil.isNotBlank(enValue)) {
                    enOrderMap.put(orderValue, enValue.trim());
                    continue;
                }
            }

            Map<Integer, String> spareMap = new HashMap<>();
            for (String propK : cmdTranslateMap.keySet()) {
                if (orderValue.startsWith(propK)) {
                    if (orderValue.equals(propK)) {
                        ordermMap.put(999, propK);
                        break;
                    }

                    int simply = levenshtein(orderValue, propK);
                    if (simply > 29) {
                        ordermMap.put(simply, propK);
                    } else {
                        spareMap.put(simply, propK);
                    }
                }
            }

            enValue = null;
            if (ordermMap.size() > 0) {
                int max = max(ordermMap.keySet());
                enValue = cmdTranslateMap.get(ordermMap.get(max));
            } else if (spareMap.size() > 0) {
                int max = max(spareMap.keySet());
                enValue = cmdTranslateMap.get(spareMap.get(max));
            }
            if (StringUtil.isNotBlank(enValue)) {
                enOrderMap.put(orderValue, enValue.trim());
            }
        }

        List<String> keys = new ArrayList<>(enOrderMap.values());
        if (CollectionUtils.isEmpty(keys)) {
            return;
        }

        for (OrderLogDto orderLog : orderLogs) {
            String orderValue = orderLog.getOrderValue();
            enValue = enOrderMap.get(orderValue);
            if (enValue == null) {
                continue;
            }
            langValue = languageTransService.translate(TranslationTypeEnum.COMMAND, NumberUtils.toInt(enValue, 0), lanCode);
            orderLog.setOrderName(langValue);
        }
    }

    /**
     * 需要特殊处理的型号指令(暂时处理，待后续优化)
     * @param machineType 设备型号id
     * @param orderValue  指令
     * @return
     */
    private String isSpecialMachineTypeAndOrder(Integer machineType, String orderValue) {
        // 特殊的指令：设置上传间隔
        String setUploadInterVal = "<SPBSJ*P:BSJGPS*C:";
        // 设备型号S310L，指令“设置上传间隔”
        if(machineType.equals(MachineTypeID.S310L) && orderValue.startsWith(setUploadInterVal)) {
            return cmdTranslateMap.get(setUploadInterVal);
        }
        // 特殊处理设备型号S718L/S21L/I1，“上传间隔”指令
        String uploadInterval = "FREQ,123456,";
        String specialUploadInterval = "S718L-FREQ,123456,";
        if (orderValue.startsWith(uploadInterval)) {
            if (Objects.equals(machineType, MachineTypeID.S718L)
                    || Objects.equals(machineType, MachineTypeID.S21L)
                    || Objects.equals(machineType, MachineTypeID.I1)) {
                return cmdTranslateMap.get(specialUploadInterval);
            }
        }
        // 特殊处理设备型号S311L，“查询经纬度”指令
        String queryLonLat = "POSUP#";
        String specialQueryLonLat = "S311L-POSUP#";
        if (Objects.equals(machineType, MachineTypeID.S311L) && orderValue.startsWith(queryLonLat)) {
            return cmdTranslateMap.get(specialQueryLonLat);
        }
        // C端S16L系列：自动录音->持续录音，单纯因为客户丁要求换个说法而做的特(s)殊(b)处理
        String continuousRecording = "continuousRecording";
        String stopRecording = "stopRecording";
        if (MachineTypeID.filterS16LMachineIds.contains(machineType)) {
            if (orderValue.contains(OrderMatchConstant.getVoiceOpenOrder(machineType, VoiceConstant.GENERAL_QUALITY_VOICE).get(VoiceStatusConstant.AUTO_VOICE_OPEN))) {
                return cmdTranslateMap.get(continuousRecording);
            }
            if (orderValue.contains(OrderMatchConstant.getVoiceCloseOrder(machineType, VoiceConstant.GENERAL_QUALITY_VOICE).get(VoiceStatusConstant.AUTO_VOICE_CLOSE))) {
                return cmdTranslateMap.get(stopRecording);
            }
        }
        // C端G480系列：点名->立即定位，单纯因为客户丁要求换个说法而做的特(s)殊(b)处理
        String ljdw = "G480LJDW";
        if (MachineTypeID.filterG480MachineIds.contains(machineType) && Objects.equals(orderValue, "LJDW#")) {
            return cmdTranslateMap.get(ljdw);
        }
        // C端G510/G610：立即定位
        String LJDW = "LJDW#";
        String specialLJDW = "G510-LJDW#";
        if (MachineTypeID.filterG510MachineIds.contains(machineType) && orderValue.startsWith(LJDW)) {
            return cmdTranslateMap.get(specialLJDW);
        }
        //C端G430/G440/G710/G611/G511：立即定位
        if (MachineTypeID.filterG430MachineIds.contains(machineType) && orderValue.startsWith(LJDW)) {
            return cmdTranslateMap.get(specialLJDW);
        }
        // C端R16L/G511/G611：设防
        String SF = "DEFMODE,0#";
        String specialSF = "R16L-DEFMODE,0#";
        boolean specialMachineType = Objects.equals(machineType, MachineTypeID.R16L) || Objects.equals(machineType, MachineTypeID.G511) || Objects.equals(machineType, MachineTypeID.G611);
        if (specialMachineType && orderValue.startsWith(SF)) {
            return cmdTranslateMap.get(specialSF);
        }
        // C端R16L：撤防
        String CF = "DEFMODE,2#";
        String specialCF = "R16L-DEFMODE,2#";
        if (Objects.equals(machineType, MachineTypeID.R16L) && orderValue.startsWith(CF)) {
            return cmdTranslateMap.get(specialCF);
        }
//        = Format Card 1
//        = Format Card 2
        // V6
        String formattedCard1 = "<EXT00HEXT24/dvr/bin/bsjctl format a>";
        String specialFormattedCard1 = "V6-<EXT00HEXT24/dvr/bin/bsjctlformata>";

        String formattedCard2 = "<EXT00HEXT24/dvr/bin/bsjctl format b>";
        String specialFormattedCard2 = "V6-<EXT00HEXT24/dvr/bin/bsjctlformatb>";

        if ((Objects.equals(machineType, MachineTypeID.V6) || Objects.equals(machineType, MachineTypeID.V8)
                || Objects.equals(machineType, MachineTypeID.V7PRO) || Objects.equals(machineType, MachineTypeID.V8PRO)) && orderValue.startsWith(formattedCard1)) {
            return cmdTranslateMap.get(specialFormattedCard1);
        }
        if ((Objects.equals(machineType, MachineTypeID.V6) || Objects.equals(machineType, MachineTypeID.V8)
                || Objects.equals(machineType, MachineTypeID.V7PRO) || Objects.equals(machineType, MachineTypeID.V8PRO)) && orderValue.startsWith(formattedCard2)) {
            return cmdTranslateMap.get(specialFormattedCard2);
        }

        // C端G431、G481X、G481Z、G481D、G432：打开LBS定位
        String openLBSPositioning = "MODE,2,30,1,1,1,1#";
        String specialOpenLBSPositioning= "G431-MODE,2,30,1,1,1,1#";
        if (Objects.equals(machineType, MachineTypeID.G431) && orderValue.startsWith(openLBSPositioning)
                || Objects.equals(machineType, MachineTypeID.G481X) && orderValue.startsWith(openLBSPositioning)
                || Objects.equals(machineType, MachineTypeID.G481Z) && orderValue.startsWith(openLBSPositioning)
                || Objects.equals(machineType, MachineTypeID.G481D) && orderValue.startsWith(openLBSPositioning)
                || Objects.equals(machineType, MachineTypeID.G432) && orderValue.startsWith(openLBSPositioning)) {
            return cmdTranslateMap.get(specialOpenLBSPositioning);
        }
        if(Objects.equals(machineType, MachineTypeID.G510) || Objects.equals(machineType, MachineTypeID.G610)){
            //持续录音
            String voiceOnCmdCX = "SZCS#VOICE_CTRL_EN=1";
            String voiceOnCmdCXReplace = "SZCS#VOICE_CTRL_EN#1";
            String voiceOffCmdCX = "SZCS#VOICE_CTRL_EN=0";
            String voiceOffCmdCXReplace = "SZCS#VOICE_CTRL_EN#0";
            //声控录音
            String voiceOnCmd = "SZCS#REC_TIMING=19999";
            String voiceOnCmdReplace = "SZCS#REC_TIMING#19999";
            String voiceOffCmd = "SZCS#REC_TIMING=0";
            String voiceCmdReplace = "SZCS#REC_TIMING#0";

            if(orderValue.equals(voiceOnCmdCX)){
                return cmdTranslateMap.get(voiceOnCmdCXReplace);
            }
            if(orderValue.equals(voiceOffCmdCX)){
                return cmdTranslateMap.get(voiceOffCmdCXReplace);
            }
            if(orderValue.equals(voiceOnCmd)){
                return cmdTranslateMap.get(voiceOnCmdReplace);
            }
            if(orderValue.equals(voiceOffCmd)){
                return cmdTranslateMap.get(voiceCmdReplace);
            }

            String fastPointCmd = "SZCS#FREQ=5";
            String fastPointCmdReplace = "SZCS#FREQ#5";
            String propertyCmd = "SZCS#FREQ=30";
            String propertyCmdReplace = "SZCS#FREQ#30";
            String normalCmd = "SZCS#FREQ=60";
            String normalCmdReplace = "SZCS#FREQ#60";
            String powerSavingCmd = "SZCS#FREQ=120";
            String powerSavingCmdReplace = "SZCS#FREQ#120";
            String otherCmd = "SZCS#FREQ=";
            String otherCmdReplace = "SZCS#FREQ#9999";
            if(orderValue.equals(fastPointCmd)){
                return cmdTranslateMap.get(fastPointCmdReplace);
            }
            if (orderValue.equals(propertyCmd)){
                return cmdTranslateMap.get(propertyCmdReplace);
            }
            if(orderValue.equals(normalCmd)){
                return cmdTranslateMap.get(normalCmdReplace);
            }
            if(orderValue.equals(powerSavingCmd)){
                return cmdTranslateMap.get(powerSavingCmdReplace);
            }
            if(orderValue.startsWith(otherCmd)){
                return cmdTranslateMap.get(otherCmdReplace);
            }

        }

        if (Objects.equals(machineType, MachineTypeID.G612A)) {

            String G612ASF = "DEFMODE,1#";
            String specialG612ASF = "G612A-DEFMODE,1#";

            String G612ACF = "DEFMODE,0#";
            String specialG612ACF = "G612A-DEFMODE,0#";

            String G612LJDW = "LJDW#";
            String specialG612LJDW = "G612A-LJDW#";

            if (orderValue.startsWith(G612ASF)){
                return cmdTranslateMap.get(specialG612ASF);
            }

            if (orderValue.startsWith(G612ACF)){
                return cmdTranslateMap.get(specialG612ACF);
            }

            if (orderValue.startsWith(G612LJDW)){
                return cmdTranslateMap.get(specialG612LJDW);
            }
        }

        if (Objects.equals(machineType, MachineTypeID.G430)) {
            String G430VoiceBroadcast = "txtAudioMsg,1";
            String specialG430VoiceBroadcast = "G430-txtAudioMsg,1";
            if (orderValue.startsWith(G430VoiceBroadcast)){
                return cmdTranslateMap.get(specialG430VoiceBroadcast);
            }
        }

        if (Objects.equals(machineType, MachineTypeID.S18L)
                ||Objects.equals(machineType, MachineTypeID.S18LZ)
                ||Objects.equals(machineType, MachineTypeID.S18LX)
                ||Objects.equals(machineType, MachineTypeID.S18LQ)
                ||Objects.equals(machineType, MachineTypeID.S18LP)) {

            String continuousRecordingOn = "CXLY,ON#";
            String continuousRecordingOnSF = "S18L-CXLY,ON#";
            if (orderValue.startsWith(continuousRecordingOn)){
                return cmdTranslateMap.get(continuousRecordingOnSF);
            }

            String queryStatus = "PARAM#";
            String queryStatusSF = "S18L-PARAM#";
            if (orderValue.startsWith(queryStatus)){
                return cmdTranslateMap.get(queryStatusSF);
            }

            String continuousRecordingSwitch = "CXLY,OFF#";
            String continuousRecordingSwitchSF = "S18L-CXLY,OFF#";

            if (orderValue.startsWith(continuousRecordingSwitch)){
                return cmdTranslateMap.get(continuousRecordingSwitchSF);
            }

            String S18LJDW = "LJDW";
            String S18LJDWSF = "S18L-LJDW#";
            if (orderValue.startsWith(S18LJDW)){
                return cmdTranslateMap.get(S18LJDWSF);
            }
        }
        // R12L-E/DWS4GM/D10/D11L/R56L-F/GS03C/GS03D/GS05C/GS05D/S116L/S102/S102T/S102M/S116-B，上传间隔白话文
        if (Objects.equals(machineType, MachineTypeID.R12LE)
                || Objects.equals(machineType, MachineTypeID.DWS4GM)
                || Objects.equals(machineType, MachineTypeID.R56LF)
                || Objects.equals(machineType, MachineTypeID.D10)
                || Objects.equals(machineType, MachineTypeID.D11L)
                || Objects.equals(machineType, MachineTypeID.GS03C)
                || Objects.equals(machineType, MachineTypeID.GS03D)
                || Objects.equals(machineType, MachineTypeID.GS05C)
                || Objects.equals(machineType, MachineTypeID.GS05D)
                || Objects.equals(machineType, MachineTypeID.S116L)
                || Objects.equals(machineType, MachineTypeID.S102)
                || Objects.equals(machineType, MachineTypeID.S102T)
                || Objects.equals(machineType, MachineTypeID.S102M)
                || Objects.equals(machineType, MachineTypeID.S116B)) {
            String timer = "TIMER,";
            String timerReplace = "R12LE-TIMER,";
            if (orderValue.startsWith(timer)) {
                return cmdTranslateMap.get(timerReplace);
            }
        }

        if (Objects.equals(machineType, MachineTypeID.FMB920)) {
            String fmb920Command = "setdigout 1";
            String fmb920CommandReplace = "FMB920-setdigout-1";
            if (orderValue.startsWith(fmb920Command)) {
                return cmdTranslateMap.get(fmb920CommandReplace);
            }
            String fmb920Command0 = "setdigout 0";
            String fmb920CommandReplace0 = "FMB920-setdigout-0";
            if (orderValue.startsWith(fmb920Command0)) {
                return cmdTranslateMap.get(fmb920CommandReplace0);
            }
        }

        if (Objects.equals(machineType, MachineTypeID.C7) || Objects.equals(machineType, MachineTypeID.C8) ) {
            String senalmOnCommand = "SENALM,ON,1#";
            String senalmOnCommandReplace = "C7C8_SENALM,ON,1#";
            if (orderValue.startsWith(senalmOnCommand)) {
                return cmdTranslateMap.get(senalmOnCommandReplace);
            }
            String senalmOffCommand = "SENALM,OFF,1#";
            String senalmOffCommandReplace = "C7C8_SENALM,OFF,1#";
            if (orderValue.startsWith(senalmOffCommand)) {
                return cmdTranslateMap.get(senalmOffCommandReplace);
            }
            String timer10Command = "TIMER,10#";
            String timer10CommandReplace = "C7C8_TIMER,10#";
            if (orderValue.startsWith(timer10Command)) {
                return cmdTranslateMap.get(timer10CommandReplace);
            }
            String timer30Command = "TIMER,30#";
            String timer30CommandReplace = "C7C8_TIMER,30#";
            if (orderValue.startsWith(timer30Command)) {
                return cmdTranslateMap.get(timer30CommandReplace);
            }
        }
        if (Objects.equals(machineType, MachineTypeID.i1)){
            String nmodCommand = "NMOD,123456";
            String nmodCommandReplace = "i1_NMOD,123456";
            if (orderValue.startsWith(nmodCommand)) {
                return cmdTranslateMap.get(nmodCommandReplace);
            }
            String smodCommand = "SMOD,123456";
            String smodCommandReplace = "i1_SMOD,123456";
            if (orderValue.startsWith(smodCommand)) {
                return cmdTranslateMap.get(smodCommandReplace);
            }
            String tmodCommand = "tmod,123456,60";
            String tmodCommandReplace = "i1_tmod,123456,60";
            if (orderValue.startsWith(tmodCommand)) {
                return cmdTranslateMap.get(tmodCommandReplace);
            }
        }
        if (Objects.equals(machineType, MachineTypeID.W15LE)){
            String nmodCommand = "TIMER,";
            String nmodCommandReplace = "WINTERAL,";
            if (orderValue.startsWith(nmodCommand)) {
                return cmdTranslateMap.get(nmodCommandReplace);
            }
        }
        if (Objects.equals(machineType, MachineTypeID.iH11)){
            String nmodCommand = "AMIC,0";
            String nmodCommandReplace = "iH11_AMIC,0";
            if (orderValue.startsWith(nmodCommand)) {
                return cmdTranslateMap.get(nmodCommandReplace);
            }
        }
        if (Objects.equals(machineType, MachineTypeID.S16LA) || Objects.equals(machineType, MachineTypeID.S16LB)) {
            String realtimeTrackingCommand = "MODE,1,";
            String realtimeTrackingCommandReplace = "S16L_MODE,1,";
            if (orderValue.startsWith(realtimeTrackingCommand)) {
                return cmdTranslateMap.get(realtimeTrackingCommandReplace);
            }
            String normalTrackingCommand = "MODE,2,";
            String normalTrackingCommandReplace = "S16L_MODE,2,";
            if (orderValue.startsWith(normalTrackingCommand)) {
                return cmdTranslateMap.get(normalTrackingCommandReplace);
            }
            String intervalTrackingCommand = "MODE,3,";
            String intervalTrackingCommandReplace = "S16L_MODE,3,";
            if (orderValue.startsWith(intervalTrackingCommand)) {
                return cmdTranslateMap.get(intervalTrackingCommandReplace);
            }
        }
        if (Objects.equals(machineType, MachineTypeID.S15L)) {
            String intervalTrackingCommand = "<SPBSJ*P:BSJGPS*B2:";
            String intervalTrackingCommandReplace = "S15L_<SPBSJ*P:BSJGPS*B2:";
            if (orderValue.startsWith(intervalTrackingCommand)) {
                return cmdTranslateMap.get(intervalTrackingCommandReplace);
            }
            String realtimeTrackingCommand = "<SPBSJ*P:BSJGPS*C:";
            String realtimeTrackingCommandReplace = "S15L_<SPBSJ*P:BSJGPS*C:";
            if (orderValue.startsWith(realtimeTrackingCommand)) {
                return cmdTranslateMap.get(realtimeTrackingCommandReplace);
            }
            String smartSleepCommand = "<SPBSJ*P:BSJGPS*3P:2>";
            String smartSleepCommandReplace = "S15L_<SPBSJ*P:BSJGPS*3P:2>";
            if (orderValue.startsWith(smartSleepCommand)) {
                return cmdTranslateMap.get(smartSleepCommandReplace);
            }
        }
        if (Objects.equals(machineType, MachineTypeID.S13B) || Objects.equals(machineType, MachineTypeID.S13)) {
            String trackingCommand = "<SPBSJ*P:BSJGPS*7H:";
            String intervalTrackingCommandReplace = "<SPBSJ*P:BSJGPS*7H:A";
            String realtimeTrackingCommandReplace = "<SPBSJ*P:BSJGPS*7H:B";
            if (orderValue.startsWith(trackingCommand +  "0,")) {
                String intervalStr = orderValue.replace(trackingCommand +  "0,", "").replaceAll(">", "");
                int interval = Integer.parseInt(intervalStr);
                if (interval >= 10 && interval <= 179) {
                    return cmdTranslateMap.get(intervalTrackingCommandReplace);
                } else if (interval >= 180 && interval <= 86400) {
                    return cmdTranslateMap.get(realtimeTrackingCommandReplace);
                }
            }
            if (orderValue.startsWith(trackingCommand + "1,")) {
                return cmdTranslateMap.get(trackingCommand + "C");
            }
            if (orderValue.startsWith(trackingCommand + "0,0")) {
                return cmdTranslateMap.get(trackingCommand + "D");
            }
            if (orderValue.startsWith(trackingCommand + "2,R,")) {
                return cmdTranslateMap.get(trackingCommand + "E");
            }
            if (orderValue.startsWith(trackingCommand + "2,W,")) {
                return cmdTranslateMap.get(trackingCommand + "F");
            }
            
        }
        if (Objects.equals(machineType, MachineTypeID.G11L) || Objects.equals(machineType, MachineTypeID.D21L)) {
            String vibrationAlarmCommand = "SENALM,";
            String vibrationAlarmCommandReplace = "G11L_SENALM,";
            if (orderValue.startsWith(vibrationAlarmCommand)) {
                return cmdTranslateMap.get(vibrationAlarmCommandReplace);
            }
        }
        if (Objects.equals(machineType, MachineTypeID.S708L)) {
            String command1 = "admin,";
            String command1Replace = "S708L_admin,";
            if (orderValue.startsWith(command1)) {
                return cmdTranslateMap.get(command1Replace);
            }
            String command2 = "VIBALARM,";
            String command2Replace = "S708L_VIBALARM,";
            if (orderValue.startsWith(command2)) {
                return cmdTranslateMap.get(command2Replace);
            }
            String command3 = "PWRALARM,";
            String command3Replace = "S708L_PWRALARM,";
            if (orderValue.startsWith(command3)) {
                return cmdTranslateMap.get(command3Replace);
            }
            String command4 = "FREQ,";
            String command4Replace = "S708L_FREQ,";
            if (orderValue.startsWith(command4)) {
                return cmdTranslateMap.get(command4Replace);
            }
        }
        if (Objects.equals(machineType, MachineTypeID.S09L)) {
            String command1 = "Mode,2,";
            String command1Replace = "S09L_Mode,2,";
            if (orderValue.startsWith(command1)) {
                return cmdTranslateMap.get(command1Replace);
            }
            String command2 = "MODE,";
            String command2Replace = "S09L_MODE,";
            if (orderValue.startsWith(command2)) {
                return cmdTranslateMap.get(command2Replace);
            }
        }
        if (Objects.equals(machineType, MachineTypeID.S28L)) {
            String command1 = "SENALM,";
            String command1Replace = "S28L_SENALM,";
            if (orderValue.startsWith(command1)) {
                return cmdTranslateMap.get(command1Replace);
            }
        }


        if (Objects.equals(machineType, MachineTypeID.W18L)
                || Objects.equals(machineType, MachineTypeID.W18LE)
                || Objects.equals(machineType, MachineTypeID.W18LC)) {
            String command1 = "MODE,21,";
            String command1Replace = "W18L_MODE,21,";
            if (orderValue.startsWith(command1)) {
                return cmdTranslateMap.get(command1Replace);
            }
            String command2 = "MODE,23,";
            String command2Replace = "W18L_MODE,23,";
            if (orderValue.startsWith(command2)) {
                return cmdTranslateMap.get(command2Replace);
            }
            String command3 = "MODE,2,";
            String command3Replace = "W18L_MODE,2,";
            if (orderValue.startsWith(command3)) {
                return cmdTranslateMap.get(command3Replace);
            }
            String command4 = "MODE,3,";
            String command4Replace = "W18L_MODE,3,";
            if (orderValue.startsWith(command4)) {
                return cmdTranslateMap.get(command4Replace);
            }
            String command5 = "MODE,4,";
            String command5Replace = "W18L_MODE,4,";
            if (orderValue.startsWith(command5)) {
                return cmdTranslateMap.get(command5Replace);
            }
        }
        //D80L 跌落报警
        if (Objects.equals(machineType, MachineTypeID.D80L)) {
            String command1 = "#0000*SET*DL:0#";
            String command2 = "#0000*SET*DL:";
            String command2Rep = "#0000*SET*DL:*,*,*#";
            if (orderValue.equals(command1)) {
                return cmdTranslateMap.get(command1);
            }else if (orderValue.startsWith(command2)){
                return cmdTranslateMap.get(command2Rep);
            }
        }
        if (Objects.equals(machineType,MachineTypeID.W21L)) {
            String command1 = "MODE,21,";
            String command1Replace = "W18L_MODE,21,";
            if (orderValue.startsWith(command1)) {
                return cmdTranslateMap.get(command1Replace);
            }
            String command2 = "MODE,23,";
            String command2Replace = "W18L_MODE,23,";
            if (orderValue.startsWith(command2)) {
                return cmdTranslateMap.get(command2Replace);
            }

            String command3 = "MODE,2,";
            String command3Replace = "W21L_MODE,2,";
            if (orderValue.startsWith(command3)) {
                return cmdTranslateMap.get(command3Replace);
            }
            String command4 = "MODE,3,";
            String command4Replace = "W21L_MODE,3,";
            if (orderValue.startsWith(command4)) {
                return cmdTranslateMap.get(command4Replace);
            }
            String command5 = "MODE,4,";
            String command5Replace = "W21L_MODE,4,";
            if (orderValue.startsWith(command5)) {
                return cmdTranslateMap.get(command5Replace);
            }
            String command6 = "MODE,1,";
            String command6Replace = "W21L_MODE,1,";
            if (orderValue.startsWith(command6)) {
                return cmdTranslateMap.get(command6Replace);
            }
        }
        if (Objects.equals(machineType,MachineTypeID.MH40)
        ||Objects.equals(machineType,MachineTypeID.MH100)) {
            String command1 = "SZCS#SOS_CODE2";
            String command1Replace = "MH40_SZCS#SOS_CODE2";
            if (orderValue.startsWith(command1)) {
                return cmdTranslateMap.get(command1Replace);
            }
            String command2 = "SZCS#SOS_CODE3";
            String command2Replace = "MH40_SZCS#SOS_CODE3";
            if (orderValue.startsWith(command2)) {
                return cmdTranslateMap.get(command2Replace);
            }

        }
        return null;
    }

    /**
     * 匹配相似度
     *
     * @param str1
     * @param str2
     */
    public static int levenshtein(String str1, String str2) {
        //计算两个字符串的长度。
        int len1 = str1.length();
        int len2 = str2.length();
        int[][] dif = new int[len1 + 1][len2 + 1];
        for (int a = 0; a <= len1; a++) {
            dif[a][0] = a;
        }
        for (int a = 0; a <= len2; a++) {
            dif[0][a] = a;
        }
        //计算两个字符是否一样，计算左上的值
        int temp;
        for (int i = 1; i <= len1; i++) {
            for (int j = 1; j <= len2; j++) {
                if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
                    temp = 0;
                } else {
                    temp = 1;
                }
                //取三个值中最小的
                dif[i][j] = min(dif[i - 1][j - 1] + temp, dif[i][j - 1] + 1,
                        dif[i - 1][j] + 1);
            }
        }
        DecimalFormat df = new DecimalFormat("0.00");
        float simply = 1 - (float) dif[len1][len2] / Math.max(str1.length(), str2.length());
        df.format(simply);
        return (int) (simply * 100);

    }

    //得到最小值
    private static int min(int... is) {
        int min = Integer.MAX_VALUE;
        for (int i : is) {
            if (min > i) {
                min = i;
            }
        }
        return min;
    }

    //得出最大值
    private static int max(Set<Integer> set) {

        int max = Integer.MIN_VALUE;
        for (int f : set) {
            if (max < f) {
                max = f;
            }
        }
        return max;
    }

    public static void main(String[] args) {
        String va = "SOS,A,15648451625,164646551656#";
        if (va.startsWith("SOS,A,")) {
            System.out.println("asdghasda ");
        }

        int mn = min(2, 5, 4, 86, 45, 0, 1);
        System.out.println(mn);

    }
}
