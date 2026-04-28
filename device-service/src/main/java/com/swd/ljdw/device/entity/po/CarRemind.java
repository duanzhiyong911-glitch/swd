package com.swd.ljdw.device.entity.po;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * @author admin
 */
@Data
@EqualsAndHashCode
public class CarRemind {
	private Long carRemindId;
	private String itemName;
	private String remindTime;
	private String remindTimeLocal;
	private String remark;
	private Long carId;
	private Long fkId;
	private Integer fkIdType;
	private String createTime;
	private String updateTime;
	private String oldRemindTime;
	private String imei;


	public void checkField(CarRemind carRemind){
		if (Objects.isNull(carRemind.getCarId())){
			throw new BaseException(ErrorTranslateCode.CAR_ID_ISNULL);
		}

		if (StringUtils.isBlank(carRemind.getItemName())){
			throw new BaseException(ErrorTranslateCode.REMIND_NAME_NULL);
		}

		if (carRemind.getItemName().length() > 50){
			throw new BaseException(ErrorTranslateCode.EMIND_NAME_LENGTH_ERROR);
		}

		if (StringUtils.isBlank(carRemind.getRemindTime())){
			throw new BaseException(ErrorTranslateCode.EMIND_TIME_NULL_ERROR);
		}

		if (StringUtils.isNotBlank(carRemind.getRemark()) && carRemind.getRemark().length() > 200){
			throw new BaseException(ErrorTranslateCode.REMARK_LENGTH_ERROR);
		}
	}

}
