package com.swd.ljdw.api.pojo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * @description:
 * @author: yanliang
 * @create: 2025-05-06 10:28
 **/
@Data
@Accessors(chain = true)
public class RemoteCarUserReqDto implements Serializable {

	private List<String> imeiList;
}
