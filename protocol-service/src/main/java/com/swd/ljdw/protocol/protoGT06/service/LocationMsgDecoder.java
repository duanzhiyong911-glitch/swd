/**
 * 
 */
package com.swd.ljdw.protocol.protoGT06.service;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.constant.PositionStatus;
import com.swd.ljdw.protocol.protoGT06.entity.request.LocationMsg;
import com.swd.ljdw.protocol.util.BitOperator;
import org.springframework.stereotype.Component;

/**
 *  @author gsb
 *
 * @date 2020年3月17日  
 */
@Component("locationMsgDecoderGT06")
public class LocationMsgDecoder {

	//定位数据包解析，解析的数据类型 ，设备型号
	public void parseLocationByMachineType(LocationMsg locationMsg,int machineTypeId) {
						
		parseStatus(locationMsg, machineTypeId);
	}
	
	//状态解析
	private static void parseStatus(LocationMsg locationMsg,int machineTypeId) {
		
		if (MachineTypeEnum.S06A.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.DWS02.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S106.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R31.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.WE31.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R31L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R31L6X.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S5E.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S5L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.DWS04AD.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.DWS04SPY.equalByMachineId(machineTypeId)
				) {
			if (BitOperator.getBitAt(locationMsg.getTerInfo(), 0)==0) {
				locationMsg.getStatuSet().add(PositionStatus.STATUS_UNLOCK);
			}else {
				locationMsg.getStatuSet().add(PositionStatus.STATUS_LOCK);
			}
			locationMsg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off+"");
			if (BitOperator.getBitAt(locationMsg.getTerInfo(), 1)==1) {
				locationMsg.getStatuSet().add(PositionStatus.STATUS_ACCON);
				locationMsg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop+"");
			}else {
			}
			if (BitOperator.getBitAt(locationMsg.getTerInfo(), 2)==0) {
				locationMsg.getStatuSet().add(PositionStatus.STATUS_POWEROFF);
			}
			if (BitOperator.getBitAt(locationMsg.getTerInfo(), 7)==1) {
				locationMsg.getStatuSet().add(PositionStatus.STATUS_OILOFF);
			}			
		}
	}

	
}
