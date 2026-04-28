package com.swd.ljdw.function.pack.strategy.saas.order;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.constant.SaasOrderConstant;
import com.swd.ljdw.function.pack.entity.dto.mid.VersionRelationDTO;
import com.swd.ljdw.function.pack.entity.dto.order.BasePayOrderDTO;
import com.swd.ljdw.function.pack.entity.po.SaasCarBatchProcess;
import com.swd.ljdw.function.pack.entity.vo.order.BasePayOrderVO;

import java.util.List;

/**
 * @author zcone
 */
public interface SaasOrderStrategy {

    Integer getOperateType();

    BasePayOrderVO createOrder(BasePayOrderDTO basePayOrderDTO, VersionRelationDTO versionRelationDTO, TokenUser tokenUser, List<SaasCarBatchProcess> importProcessList);

    class DefaultSaasOrderHandler implements SaasOrderStrategy {

        private DefaultSaasOrderHandler() {
        }

        @Override
        public Integer getOperateType() {
            return SaasOrderConstant.OperateType.DEFAULT.getOperateType();
        }

        @Override
        public BasePayOrderVO createOrder(BasePayOrderDTO basePayOrderDTO, VersionRelationDTO versionRelationDTO, TokenUser tokenUser, List<SaasCarBatchProcess> importProcessList) {
            return new BasePayOrderVO();
        }

    }

}
