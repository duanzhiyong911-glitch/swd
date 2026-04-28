package com.swd.ljdw.location.entity.dto.business;

import java.util.List;

/***
 * 通用副油箱
 */
public class AuxiliaryTank {
    //加油集合
    private List<RefuelSta> refuelStas;

    //偷油集合
    private List<RefuelSta> resultSteals;

    /**加油总量 (pc= 油耗)*/
    private Double oilConsumption;

    /**平均油耗L/100km*/
    private Double fuelAvg;

    /**加油总时间*/
    private Long totalRefuelTimes;

    public AuxiliaryTank() {
        this.oilConsumption = 0D;
        this.totalRefuelTimes = 0L;
    }


    public List<RefuelSta> getRefuleStas() {
        return refuelStas;
    }

    public void setRefuleStas(List<RefuelSta> refuelStas) {
        this.refuelStas = refuelStas;
    }

    public List<RefuelSta> getResultSteals() {
        return resultSteals;
    }

    public void setResultSteals(List<RefuelSta> resultSteals) {
        this.resultSteals = resultSteals;
    }

    public Double getOilConsumption() {
        return oilConsumption == null ? 0D : oilConsumption;
    }

    public void setOilConsumption(Double oilConsumption) {
        this.oilConsumption = oilConsumption;
    }

    public Double getFuelAvg() {
        return fuelAvg;
    }

    public void setFuelAvg(Double fuelAvg) {
        this.fuelAvg = fuelAvg;
    }

    public Long getTotalRefuelTimes() {
        return totalRefuelTimes;
    }

    public void setTotalRefuelTimes(Long totalRefuelTimes) {
        this.totalRefuelTimes = totalRefuelTimes;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("AuxiliaryTank{");
        sb.append("refuleStas=").append(refuelStas);
        sb.append(", resultSteals=").append(resultSteals);
        sb.append(", oilConsumption=").append(oilConsumption);
        sb.append(", fuelAvg=").append(fuelAvg);
        sb.append(", totalRefuelTimes=").append(totalRefuelTimes);
        sb.append('}');
        return sb.toString();
    }
}
