package com.swd.ljdw.multimedia.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author admin
 */
@Data
@AllArgsConstructor
public class PointDto {
    /**
     * 经度
     */
    public Double lon;
    /**
     * 纬度
     */
    public Double lat;
}
