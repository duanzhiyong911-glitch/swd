package com.swd.ljdw.api.pojo.alarm;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * @description:
 * @author: yanliang
 * @create: 2025-05-07 16:16
 **/
@Data
@Accessors(chain = true)
public class CarFenceRemoteQueryVo implements Serializable {

	private List<Long> carFenceIds;
}
