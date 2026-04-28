/**
 * 
 */
package com.swd.ljdw.protocol.protoS288.entity.request;

import com.swd.ljdw.protocol.protoS288.entity.PackageData;

/**
 *  @author gsb
 *
 * @date 2020年4月16日  
 */
public class TerSettingMsg {
	
    private int b1;
    private int b2;
    private int subCmd;
    private int speed;
    private int pilao;
    private int stop;
    private int oilHigh;
    private int oilLow;
    private int temHigh;
    private int temLow;
    private String imei;
    private PackageData pkg;
    private String data;
	
	public int getB1() {
		return b1;
	}
	public void setB1(int b1) {
		this.b1 = b1;
	}
	public int getB2() {
		return b2;
	}
	public void setB2(int b2) {
		this.b2 = b2;
	}
	public int getSubCmd() {
		return subCmd;
	}
	public void setSubCmd(int subCmd) {
		this.subCmd = subCmd;
	}
	public int getSpeed() {
		return speed;
	}
	public void setSpeed(int speed) {
		this.speed = speed;
	}
	public int getPilao() {
		return pilao;
	}
	public void setPilao(int pilao) {
		this.pilao = pilao;
	}
	public int getStop() {
		return stop;
	}
	public void setStop(int stop) {
		this.stop = stop;
	}
	public int getOilHigh() {
		return oilHigh;
	}
	public void setOilHigh(int oilHigh) {
		this.oilHigh = oilHigh;
	}
	public int getOilLow() {
		return oilLow;
	}
	public void setOilLow(int oilLow) {
		this.oilLow = oilLow;
	}
	public int getTemHigh() {
		return temHigh;
	}
	public void setTemHigh(int temHigh) {
		this.temHigh = temHigh;
	}
	public int getTemLow() {
		return temLow;
	}
	public void setTemLow(int temLow) {
		this.temLow = temLow;
	}
	
	public String getImei() {
		return imei;
	}
	public void setImei(String imei) {
		this.imei = imei;
	}
	public PackageData getPkg() {
		return pkg;
	}
	public void setPkg(PackageData pkg) {
		this.pkg = pkg;
	}
	
	public String getData() {
		return data;
	}
	public void setData(String data) {
		this.data = data;
	}
	@Override
	public String toString() {
		return "TerSettingMsg [b1=" + b1 + ", b2=" + b2 + ", subCmd=" + subCmd + ", speed=" + speed + ", pilao=" + pilao
				+ ", stop=" + stop + ", oilHigh=" + oilHigh + ", oilLow=" + oilLow + ", temHigh=" + temHigh
				+ ", temLow=" + temLow + ", imei=" + imei + ", pkg=" + pkg + ", data=" + data + "]";
	}
	
	
	
}
