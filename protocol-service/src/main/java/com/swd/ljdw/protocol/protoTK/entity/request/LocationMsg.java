package com.swd.ljdw.protocol.protoTK.entity.request;

import com.swd.ljdw.protocol.pojo.Location;
import com.swd.ljdw.protocol.protoTK.entity.PackageData;

public class LocationMsg extends Location{
	
	private TerminalReplyMsg replyMsg;
	
	private PackageData pkgData;
	
	public PackageData getPkgData() {
		return pkgData;
	}

	public void setPkgData(PackageData pkgData) {
		this.pkgData = pkgData;
	}

	public TerminalReplyMsg getReplyMsg() {
		return replyMsg;
	}

	public void setReplyMsg(TerminalReplyMsg replyMsg) {
		this.replyMsg = replyMsg;
	}

	@Override
	public String toString() {
		return "LocationMsg [replyMsg=" + replyMsg + ", pkgData=" + pkgData + ", getLatitude()=" + getLatitude()
				+ ", getLongitude()=" + getLongitude() + ", getHigh()=" + getHigh() + ", getSpeed()=" + getSpeed()
				+ ", getDirection()=" + getDirection() + ", getLongTime()=" + getLongTime() + ", getImei()=" + getImei()
				+ ", getLocateType()=" + getLocateType() + ", getAlarmSet()=" + getAlarmSet() + ", getExDataMap()="
				+ getExDataMap() + ", getStatusSet()=" + getStatusSet() + ", toString()=" + super.toString()
				+ ", getClass()=" + getClass() + ", hashCode()=" + hashCode() + "]";
	}

}
