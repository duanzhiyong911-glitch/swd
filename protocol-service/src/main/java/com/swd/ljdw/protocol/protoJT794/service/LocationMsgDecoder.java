package com.swd.ljdw.protocol.protoJT794.service;

import com.swd.ljdw.protocol.constant.AlarmTypeConstant;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.protoJT794.common.PacketConstant;
import com.swd.ljdw.protocol.protoJT794.entity.AttachInfo;
import com.swd.ljdw.protocol.protoJT794.entity.request.LocationMsg;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

@Component("locationMsgDecoderJT794")
public class LocationMsgDecoder {
	
	//定数数据包解析：解析的数据类型；解析的设备型号
	public void parseLocationByMachineType(LocationMsg locationMsg, int machineTypeId, Map<Integer,AttachInfo> attachExtMap) {
		parserLBSLocationExt(locationMsg, machineTypeId, attachExtMap);

 		parserLocateType(locationMsg, machineTypeId, attachExtMap);
		
		parserVoltage(locationMsg, machineTypeId, attachExtMap);

		parseAlarm(locationMsg, machineTypeId, attachExtMap);

		parserIccid(locationMsg, machineTypeId, attachExtMap);
	}

	private static void parserLBSLocationExt(LocationMsg locationMsg, int machineTypeId, Map<Integer,AttachInfo> attachExtMap) {
		// 20211206 W15L新增LBS定位
		if (MachineTypeEnum.W15L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G40.equalByMachineId(machineTypeId)) {
			AttachInfo attachInfo = attachExtMap.get(PacketConstant.ATTACH_ID_LBS_LOCATION_EXT);
			if (Objects.isNull(attachInfo)) {
				return;
			}
			byte[] infoData = attachInfo.getInfoData();
			//基站定位信息 目前只支持单基站，取第一个基站信息
			byte[] cellData = BitOperator.getByteRange(infoData, 0, 9);
			locationMsg.setLocateType(LocationEumDef.POINT_TYPE_CELL);
			locationMsg.setMcc(BitOperator.parseIntFromBytes(cellData, 0, 2));
			locationMsg.setMnc(BitOperator.parseIntFromBytes(cellData, 2, 1));
			locationMsg.setLac(BitOperator.parseIntFromBytes(cellData, 3, 2));
			locationMsg.setCellid(BitOperator.parseIntFromBytes(cellData, 5, 4));
		}
	}
	
	//定位方式
	private static void parserLocateType(LocationMsg locationMsg, int machineTypeId, Map<Integer,AttachInfo> attachExtMap) {
		if (BitOperator.getBitAt(locationMsg.getStatusFlag(),1)==1) {
			locationMsg.setLocateType(LocationEumDef.POINT_TYPE_GPS);
		}
		
		//S102L,S13,S102(808协议版),S102T(808协议版),S13B(跟S13一样),S15L(跟S13一样),W15L,S706L S716L(跟S13一样)
		//未定位是，标识基站定位，WiFi定位；该种定位方式的处理暂不支持
		if (MachineTypeEnum.S13.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S706L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S716L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S102L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S106.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S102.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S102T.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S105L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S13B.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S15L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W15L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R12L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.BD02A.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.BD02B.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.BD02.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R16L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S718L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S708L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.V8S.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R12LS.equalByMachineId(machineTypeId)
			    || MachineTypeEnum.C8.equalByMachineId(machineTypeId)){
			AttachInfo attachInfo = attachExtMap.get(PacketConstant.ATTACH_EXT_FLAG_C5);
			if (attachInfo != null) {
				int pointType = BitOperator.getBitRange(attachInfo.getInfoData(), 3, 4);
				//0b00 未定位;0b01 gps;0b10 wifi
				if (pointType == 0b01) {
					locationMsg.setLocateType(LocationEumDef.POINT_TYPE_GPS);
				}
				if (pointType == 0b10) {
					locationMsg.setLocateType(LocationEumDef.POINT_TYPE_WIFI);
				}
			}
		}

		if (Objects.isNull(locationMsg.getLocateType())) {
			locationMsg.setLocateType(LocationEumDef.POINT_TYPE_UNKNOWN);
		}
	}
	
	//电压，电量百分比
	private static void parserVoltage(LocationMsg locationMsg, int machineTypeId, Map<Integer,AttachInfo> attachExtMap) {
		AttachInfo voltageInfo = attachExtMap.get(PacketConstant.ATTACH_EXT_ID_VOLTAGE);
		if(voltageInfo!=null) {
			Integer volt = BitOperator.byteToInteger(voltageInfo.getInfoData());
			locationMsg.getExDataMap().put(LocationEumDef.Ext_Voltage, volt.toString());
			
			Integer percent = getPowerPercent(volt, machineTypeId);
			if(percent!=null && !MachineTypeEnum.R12LC.equalByMachineId(machineTypeId)) {
				locationMsg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, percent.toString());
			}
		}

		if (MachineTypeEnum.S13.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S13B.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S15L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W15L.equalByMachineId(machineTypeId)) {
			AttachInfo powerInfo = attachExtMap.get(PacketConstant.ATTACH_EXT_ID_POWER_PERCENT);
			if(powerInfo!=null) {
				Integer percent = BitOperator.byteToInteger(powerInfo.getInfoData());
				locationMsg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, percent.toString());
			}
		}

		if (MachineTypeEnum.S310L.equalByMachineId(machineTypeId) ||
			MachineTypeEnum.S312L.equalByMachineId(machineTypeId) ||
			MachineTypeEnum.D80L.equalByMachineId(machineTypeId)) {
			// 电量
			AttachInfo powerPercentInfo = attachExtMap.get(com.swd.ljdw.protocol.protoJT794To8617.common.PacketConstant.ATTACH_ID_POWER_PERCENT);
			if (Objects.isNull(powerPercentInfo)) {
				return;
			}
			int percent = BitOperator.byteToInteger(powerPercentInfo.getInfoData());
			locationMsg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, Objects.toString(percent));
		}
	}
	
	private static Integer getPowerPercent(int volt, int machineTypeId) {
		Integer percent = null;
		boolean calcPercent = false;
		int min = 0;
		int max = 0;
		if(MachineTypeEnum.S09.equalByMachineId(machineTypeId)) {
			calcPercent = true;
			min = 3600;
			max = 4200;
		} else if (MachineTypeEnum.S15L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W15L.equalByMachineId(machineTypeId)) {
			calcPercent = true;
			min = 3100;
			max = 4100;
		}
		
		if(!calcPercent) {
			return percent;
		}
		
		if (volt <= min) {
			percent = 0;
		} else if (volt >= max) {
			percent = 100;
		} else {
			int len = max - min;
			int currLen = volt - min;
			percent = currLen * 100 / len;
		}
		return percent;
	}

	//终端产生的报警
	private static void parseAlarm(LocationMsg locationMsg, int machineTypeId, Map<Integer,AttachInfo> attachExtMap) {
		Integer alarmFlag = locationMsg.getAlarmFlag();
		// R12L-C
		if (MachineTypeEnum.R12LC.equalByMachineId(machineTypeId)){
			// 外电低电报警
			if(BitOperator.getBitAt(alarmFlag,7)==1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK_EX);
			}
			// 震动报警
			if (BitOperator.getBitAt(alarmFlag,15)==1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
			}
			// 急加速
			if (BitOperator.getBitAt(alarmFlag,12)==1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_ACCELERATION);
			}
			// 急减速
			if (BitOperator.getBitAt(alarmFlag,13)==1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN);
			}
			// 急转弯
			if (BitOperator.getBitAt(alarmFlag,14)==1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
			}
			// 碰撞报警
			if (BitOperator.getBitAt(alarmFlag,29)==1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_CRASH);
			}
			// 位移报警
			if (BitOperator.getBitAt(alarmFlag,28)==1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
			}

		}

		// S28L
		if (MachineTypeEnum.S28L.equalByMachineId(machineTypeId)){
			// 外电低电报警
			if(BitOperator.getBitAt(alarmFlag,7)==1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK_EX);
			}
			// 位移报警
			if (BitOperator.getBitAt(alarmFlag,28)==1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
			}
		}


		// S08L、W18L-U
		if (
				MachineTypeEnum.S08L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W18LU.equalByMachineId(machineTypeId)
		){
			// 低电报警
			if (BitOperator.getBitAt(alarmFlag, 15) == 1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
			}
			if (BitOperator.getBitAt(alarmFlag, 10) == 1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_TEAR_DOWN);
			}
		}

		//获取报警信息，目前只用于S13设备协议:低压报警,震动报警,光感报警
		if (MachineTypeEnum.S13.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S706L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S716L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S13B.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S15L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W15L.equalByMachineId(machineTypeId)) {
			//低电量报警
            if (BitOperator.getBitAt(alarmFlag,7)==1) {
            	locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
            }
            //震动报警
            AttachInfo shakingAlarmInfo = attachExtMap.get(PacketConstant.ATTACH_EXT_FLAG_C5);
            if(shakingAlarmInfo!=null) {
    			if (BitOperator.getBitAt(shakingAlarmInfo.getInfoData(),6)==0) {
    				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
    			}
            }
            //光感报警
            AttachInfo lightAlarmInfo = attachExtMap.get(PacketConstant.ATTACH_EXT_FLAG_89);
            if(lightAlarmInfo!=null) {
                if (BitOperator.getBitAt(lightAlarmInfo.getInfoData(), 12)==0) {
                	locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_LIGHT);
                }
            }
		}

		//碰撞报警，目前只用于S102T部标协议
		if(MachineTypeEnum.S102T1.equalByMachineId(machineTypeId)) {
            AttachInfo crashAlarmInfo = attachExtMap.get(PacketConstant.ATTACH_EXT_FLAG_89);
            if(crashAlarmInfo!=null) {
    			if(BitOperator.getBitAt(crashAlarmInfo.getInfoData(), 4) == 0) {
    				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_CRASH);
    			}
            }
		}

		//G40
		if(MachineTypeEnum.G40.equalByMachineId(machineTypeId)) {
			AttachInfo alarmInfoC5 = attachExtMap.get(PacketConstant.ATTACH_EXT_FLAG_C5);
			if(Objects.nonNull(alarmInfoC5)) {
				if (BitOperator.getBitAt(alarmInfoC5.getInfoData(),6)==0) {
					locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
				}
				if (BitOperator.getBitAt(alarmInfoC5.getInfoData(),14)==0) {
					locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_LIGHT);
				}
			}
			AttachInfo alarmInfo89 = attachExtMap.get(PacketConstant.ATTACH_EXT_FLAG_89);
			if (Objects.nonNull(alarmInfo89)) {
				if (BitOperator.getBitAt(alarmInfo89.getInfoData(),4)==0) {
					locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_CRASH);
				}
				if (BitOperator.getBitAt(alarmInfo89.getInfoData(),8)==0) {
					locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_ACCELERATION);
				}
				if (BitOperator.getBitAt(alarmInfo89.getInfoData(),9)==0) {
					locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN);
				}
				if (BitOperator.getBitAt(alarmInfo89.getInfoData(),12)==0) {
					locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_TEAR_DOWN);
				}
				if (BitOperator.getBitAt(alarmInfo89.getInfoData(),25)==0) {
					locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
				}
				if (BitOperator.getBitAt(alarmInfo89.getInfoData(),31)==0) {
					locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_WEI_CELL);
				}
			}
		}

		if (MachineTypeEnum.S102L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S106.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S708L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S108L.equalByMachineId(machineTypeId)) {
			if(BitOperator.getBitAt(alarmFlag,7)==1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK_EX);
			}
		}


		//增加s24L低电和震动报警
		if (MachineTypeEnum.S102L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S106.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S708L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S108L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S24L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S25L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S26L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.P1.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.P3.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.P2.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.P5.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S21L.equalByMachineId(machineTypeId)
		) {
			if (BitOperator.getBitAt(alarmFlag, 15) == 1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
			}
			if (BitOperator.getBitAt(alarmFlag, 16) == 1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
			}
		}


		if (MachineTypeEnum.S105L.equalByMachineId(machineTypeId)
				||MachineTypeEnum.R12L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.BD02A.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.BD02B.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.BD02.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R16L.equalByMachineId(machineTypeId)
				||MachineTypeEnum.S718L.equalByMachineId(machineTypeId)
				||MachineTypeEnum.V8S.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R12LS.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.C8.equalByMachineId(machineTypeId)) {
			if(BitOperator.getBitAt(alarmFlag,7)==1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK_EX);
			}
			if (BitOperator.getBitAt(locationMsg.getAlarmFlag(), 15) == 1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
			}
		}

		if (MachineTypeEnum.XYR_JT808_2013_LIST.contains(machineTypeId)) {
			// 震动报警
			if (BitOperator.getBitAt(locationMsg.getAlarmFlag(), 15) == 1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
			}
			// 低电报警
			if (BitOperator.getBitAt(locationMsg.getAlarmFlag(), 16) == 1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
			}
		}
		//G480系列震动和低电报警解析
		G480VibrationAlarm(locationMsg, machineTypeId, alarmFlag);

		//XM-V8低电/低压/震动/位移/断电 报警
		XMV8VibrationAlarm(locationMsg, machineTypeId, alarmFlag);
		//D80L 跌落报警
		D80LVibrationAlarm(locationMsg, machineTypeId, alarmFlag);
		//MH40 报警
		MH40VibrationAlarm(locationMsg, machineTypeId, alarmFlag);
		//MH100 报警
		MH100VibrationAlarm(locationMsg, machineTypeId, alarmFlag);
		// 求救报警
		if (BitOperator.getBitAt(alarmFlag, 0) == 1) {
			locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SOS);
		}
		// 超速报警
		if (BitOperator.getBitAt(alarmFlag, 1) == 1) {
			locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_OVER_SPEED);
		}
		// 终端主电源欠压报警
		if (BitOperator.getBitAt(alarmFlag, 7) == 1) {
			// CX11 低电报警
			if(MachineTypeEnum.CX11.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.IX106.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.IX608.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.IX609.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.iX103.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.CX601.equalByMachineId(machineTypeId)
			) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
			}// S21L 外电低电
			else if(MachineTypeEnum.S21L.equalByMachineId(machineTypeId)) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK_EX);
			}else {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_UNDERVOLTAGE);
			}
		}
		// 断电报警
		if (BitOperator.getBitAt(alarmFlag, 8) == 1) {
			locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		}
		if (
				!MachineTypeEnum.S08L.equalByMachineId(machineTypeId)
						|| !MachineTypeEnum.W18LU.equalByMachineId(machineTypeId)
		){
			// 拆机报警
			if (BitOperator.getBitAt(alarmFlag, 17) == 1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_TEAR_DOWN);
			}
		}
	}

	private static void D80LVibrationAlarm(LocationMsg locationMsg, int machineTypeId, Integer alarmFlag) {
		if (MachineTypeEnum.D80L.equalByMachineId(machineTypeId)
		) {
			//跌落报警
			if (BitOperator.getBitAt(alarmFlag, 29) == 1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_FALLING_ALERT);
			}
		}
	}

	private static void XMV8VibrationAlarm(LocationMsg locationMsg, int machineTypeId, Integer alarmFlag) {
		if (MachineTypeEnum.XMV8.equalByMachineId(machineTypeId)
		) {
			//低电报警
			if (BitOperator.getBitAt(alarmFlag, 15) == 1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK_EX);
			}
			//低压报警
//			if (BitOperator.getBitAt(alarmFlag, 7) == 1) {
//				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_UNDERVOLTAGE);
//			}
			//震动报警
			if (BitOperator.getBitAt(alarmFlag, 16) == 1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
			}
			// 位移报警
			if (BitOperator.getBitAt(alarmFlag,28)==1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
			}
			// 断电报警
			if (BitOperator.getBitAt(alarmFlag, 8) == 1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
			}
		}
	}

	private static void MH40VibrationAlarm(LocationMsg locationMsg, int machineTypeId, Integer alarmFlag) {
		if (MachineTypeEnum.MH40.equalByMachineId(machineTypeId)
		) {
			//震动报警
			if (BitOperator.getBitAt(alarmFlag, 16) == 1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
			}
			// 断电报警
			if (BitOperator.getBitAt(alarmFlag, 8) == 1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
			}
		}
	}

	private static void MH100VibrationAlarm(LocationMsg locationMsg, int machineTypeId, Integer alarmFlag) {
		if (MachineTypeEnum.MH100.equalByMachineId(machineTypeId)
		) {
			//震动报警
			if (BitOperator.getBitAt(alarmFlag, 16) == 1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
			}
			//sos报警
			if (BitOperator.getBitAt(alarmFlag, 0) == 1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SOS);
			}
			// 拆机报警
			if (BitOperator.getBitAt(alarmFlag, 17) == 1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_TEAR_DOWN);
			}
			// 低电报警
			if (BitOperator.getBitAt(alarmFlag, 15) == 1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK_EX);
			}
		}
	}

	private static void G480VibrationAlarm(LocationMsg locationMsg, int machineTypeId, Integer alarmFlag) {
		if (MachineTypeEnum.G480P.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G480Z.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G480X.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G480D.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G480Q.equalByMachineId(machineTypeId)){

			//G480系列震动报警
			if (BitOperator.getBitAt(alarmFlag,15)==1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
			}

			if (BitOperator.getBitAt(alarmFlag,7)==1) {
				locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
			}

		}
	}

	//ICCID
	private static void parserIccid(LocationMsg locationMsg, int machineTypeId, Map<Integer, AttachInfo> attachExtMap) {
		AttachInfo iccidInfo = null;
		if (MachineTypeEnum.S105L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R12L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.BD02A.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.BD02B.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.BD02.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R16L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S718L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S708L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.V8S.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R12LS.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G40.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.C8.equalByMachineId(machineTypeId)
				||MachineTypeEnum.W15L.equalByMachineId(machineTypeId)) {
			iccidInfo = attachExtMap.get(PacketConstant.ATTACH_EXT_ID_ICCID);
		} else if (MachineTypeEnum.S310L.equalByMachineId(machineTypeId) ||
					MachineTypeEnum.S312L.equalByMachineId(machineTypeId)||
					MachineTypeEnum.D80L.equalByMachineId(machineTypeId)) {
			iccidInfo = attachExtMap.get(com.swd.ljdw.protocol.protoJT794To8617.common.PacketConstant.ATTACH_ID_ICCID);
		}

		if (Objects.nonNull(iccidInfo)) {
			locationMsg.setIccid(HexStringUtils.toHexString(iccidInfo.getInfoData()));
		}
	}
}
