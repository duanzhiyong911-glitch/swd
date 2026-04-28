package com.swd.ljdw.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.entity.pojo.YzhCallBack;
import com.swd.ljdw.user.entity.pojo.profit.*;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.WithdrawalsDetailMapper;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.service.withdraw.WithdrawalCommonServiceImpl;
import com.swd.ljdw.user.util.DesUtils;
import com.swd.ljdw.user.util.RedissonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

/**
 * WithdrawalsDetailServiceImpl : 提现明细表 服务接口实现
 * <p>
 * ps：代码生成器默认使用实例类，根据实际需要修改成dto或者其他：WithdrawalsDetailDTO withdrawalsDetailDTO
 *
 * @author : icxx
 * @version 1.0
 * @since 2023-07-20
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WithdrawalsDetailServiceImpl extends ServiceImpl<WithdrawalsDetailMapper, WithdrawalsDetail> implements IWithdrawalsDetailService {
    /**
     * mapper接口
     */
    private final WithdrawalsDetailMapper withdrawalsDetailMapper;

    @Autowired
    private IAccountInoutDetailService accountInoutDetailServiceImpl;

    @Autowired
    private IAccountInoutDetailService accountInoutDetailService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private IAccountInfoService iAccountInfoService;

    @Autowired
    private IServiceProviderService iServiceProviderService;

    @Autowired
    private RedissonUtils redissonUtils;

    @Autowired
    private WithdrawalCommonServiceImpl withdrawalCommonServiceImpl;

    @Autowired
    private IEnterpriseAccountExtService iEnterpriseAccountExtService;

    @Autowired
    private IPersonalAccountExtService iPersonalAccountExtService;

    /**
     * 雪花算法
     *
     * @return the string
     */
    private Long snowflakeId() {
        return IdUtil.getSnowflake(0L, 0L).nextId();
    }

    @Override
    public WithdrawalsDetail convert2Po(WithdrawalsDetailDTO withdrawalsDetailDTO) {
        if (ObjectUtil.isEmpty(withdrawalsDetailDTO)) {
            return null;
        }
        //拷贝属性
        WithdrawalsDetail po = BeanUtil.copyProperties(withdrawalsDetailDTO, WithdrawalsDetail.class);
        //todo 展示字段需要自行转换
        return po;
    }

    @Override
    public List<WithdrawalsDetail> convert2PoList(List<WithdrawalsDetailDTO> withdrawalsDetailDTOList) {
        if (CollUtil.isEmpty(withdrawalsDetailDTOList)) {
            return Collections.emptyList();
        }
        List<WithdrawalsDetail> results = new ArrayList<>();
        withdrawalsDetailDTOList.forEach(e -> {
            WithdrawalsDetail po = convert2Po(e);
            if (ObjectUtil.isNotNull(po)) {
                results.add(po);
            }
        });

        return results;
    }

    @Override
    public WithdrawalsDetailDTO convert2DTO(WithdrawalsDetail withdrawalsDetail) {
        if (ObjectUtil.isEmpty(withdrawalsDetail)) {
            return null;
        }
        //拷贝属性
        WithdrawalsDetailDTO dto = BeanUtil.copyProperties(withdrawalsDetail, WithdrawalsDetailDTO.class);
        //todo 展示字段需要自行转换
        return dto;
    }

    @Override
    public List<WithdrawalsDetailDTO> convert2DTOList(List<WithdrawalsDetail> withdrawalsDetailList) {
        if (CollUtil.isEmpty(withdrawalsDetailList)) {
            return Collections.emptyList();
        }
        List<WithdrawalsDetailDTO> results = new ArrayList<>();
        withdrawalsDetailList.forEach(e -> {
            WithdrawalsDetailDTO dto = convert2DTO(e);
            if (ObjectUtil.isNotNull(dto)) {
                results.add(dto);
            }
        });

        return results;
    }


    @Override
    public PageVO<WithdrawalsDetailListDTO> selectPage(WithdrawalsDetailQueryDTO queryDTO) {
        int pageNo = queryDTO.getPageNo();
        int pageSize = queryDTO.getPageSize();
        int offset = (pageNo - 1) * pageSize;
        queryDTO.setOffset(offset);
        // 提现明细表查询数据client_withdrawals_detail
        List<WithdrawalsDetailListDTO> list = withdrawalsDetailMapper.selectPage(queryDTO);
        // 获取总数
        Long total = withdrawalsDetailMapper.selectPageCount(queryDTO);
        PageVO<WithdrawalsDetailListDTO> pageVO = new PageVO<>();
        pageVO.setData(list);
        pageVO.setTotal(total);
        return pageVO;
    }

    @Override
    public PageVO<WithdrawalsDetailListDTO> selectReviewPage(WithdrawalsDetailQueryDTO queryDTO) {
        int pageNo = queryDTO.getPageNo();
        int pageSize = queryDTO.getPageSize();
        int offset = (pageNo - 1) * pageSize;
        queryDTO.setOffset(offset);
        //在提现审核中，类型只有企业账户
        queryDTO.setType(1);
        // 设置审核状态（0.审核中，1.审核完成）为0
        queryDTO.setReviewType(0);
        // 提现明细表查询数据client_withdrawals_detail
        List<WithdrawalsDetailListDTO> list = withdrawalsDetailMapper.selectPage(queryDTO);
        // 获取总数
        Long total = withdrawalsDetailMapper.selectPageCount(queryDTO);
        PageVO<WithdrawalsDetailListDTO> pageVO = new PageVO<>();
        pageVO.setData(list);
        pageVO.setTotal(total);
        return pageVO;
    }

    @Override
    public List<WithdrawalsDetailListDTO> selectList(WithdrawalsDetailQueryDTO withdrawalsDetailQueryDTO) {
        // 提现明细表查询数据client_withdrawals_detail
        return withdrawalsDetailMapper.selectList(withdrawalsDetailQueryDTO);
    }

    @Override
    public WithdrawalsDetail selectById(String id) {
        WithdrawalsDetail withdrawalsDetail = withdrawalsDetailMapper.selectById(id);
        if (ObjectUtil.isEmpty(withdrawalsDetail)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        return withdrawalsDetail;
    }

    @Override
    public WithdrawalsDetail selectOne(WithdrawalsDetail withdrawalsDetail) {
        QueryWrapper<WithdrawalsDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.setEntity(withdrawalsDetail);
        WithdrawalsDetail withdrawalsDetailDo = withdrawalsDetailMapper.selectOne(queryWrapper);
        if (ObjectUtil.isNotEmpty(withdrawalsDetailDo)) {
            return withdrawalsDetailDo;
        }
        return null;
    }

    @Override
    public BigDecimal getWithdrawalsTotalAmount(Long accountId, String startTime, String endTime,Integer type, String busTradeNo) {
        // 获取合计提现金额：当前账户所有提现成功的总额，不包括提现中、提现失败和退汇的金额。
        BigDecimal withdrawalAmount = withdrawalsDetailMapper.getWithdrawalsTotalAmount(accountId, startTime, endTime, type, busTradeNo);
        return withdrawalAmount;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insert(WithdrawalsDetailDTO withdrawalsDetailDTO) {
        WithdrawalsDetail withdrawalsDetail = convert2Po(withdrawalsDetailDTO);
        Date nowDate = DateTimeUtil.getUTCDate();
        withdrawalsDetail.setId(snowflakeId());
        withdrawalsDetail.setUpdateTime(nowDate);
        withdrawalsDetail.setCreateTime(nowDate);
        // todo 验证码校验
        // todo 收款账号是否存在校验
        // todo 校验每笔最少提现100元，每日和每月提现限额9.8万元
        // todo 金额计算校验，金额超出可用余额等
        // todo 银行卡三要素校验
        // 插入数据到提现明细表client_withdrawals_detail
        int insert = withdrawalsDetailMapper.insert(withdrawalsDetail);
        // todo 账户收入明细表生成两笔收支明细，一个是提现冻结，另外一个是手续费冻结（client_account_inout_detail）
        AccountInoutDetail withdrawalFreezeDetails = new AccountInoutDetail();
        accountInoutDetailServiceImpl.save(withdrawalFreezeDetails);

        AccountInoutDetail detailsOfWithdrawalFees = new AccountInoutDetail();
        accountInoutDetailServiceImpl.save(detailsOfWithdrawalFees);
        // todo 调用支付中心提现接口
        String result = HttpUtil.post("", new HashMap<>());

        return 0;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(WithdrawalsDetailUpdateDTO withdrawalsDetailUpdateDTO) {
        // 提现状态(0提现中，1提现成功，2提现失败，3退汇）
        Integer status = withdrawalsDetailUpdateDTO.getStatus();
        // 提现成功回单（状态为1提现成功使用）
        String withdrawalsSuccessReceiptUrl = withdrawalsDetailUpdateDTO.getWithdrawalsSuccessReceiptUrl();
        // 打款失败原因（状态为2提现失败使用）
        String withdrawalsFailureReason = withdrawalsDetailUpdateDTO.getWithdrawalsFailureReason();
        // 退汇原因（状态为3退汇使用）
        String returnRemittanceReason = withdrawalsDetailUpdateDTO.getReturnRemittanceReason();
        // 创建新的WithdrawalsDetail实例，并设置其属性
        WithdrawalsDetail withdrawalsDetail = new WithdrawalsDetail();
        withdrawalsDetail.setId(withdrawalsDetailUpdateDTO.getId());
        // 设置状态
        withdrawalsDetail.setStatus(status);
        // 设置审核账号为当前登录用户id
        withdrawalsDetail.setReviewAccountId(withdrawalsDetailUpdateDTO.getReviewAccountId());
        // 根据提现状态(status)设置相应的附加属性
        switch (status) {
            case 1:
                // 当status为1（提现成功）时，设置提现成功回单的URL路径。
                withdrawalsDetail.setWithdrawalsSuccessReceiptUrl(withdrawalsSuccessReceiptUrl);
                // 设置打款时间
                withdrawalsDetail.setWithdrawalsTime(DateTimeUtil.getUTCDate());
                break;
            case 2:
                // 当status为2（提现失败）时，设置打款失败的原因描述。
                withdrawalsDetail.setWithdrawalsFailureReason(withdrawalsFailureReason);
                // 设置打款失败备注
                withdrawalsDetail.setRemarks(withdrawalsDetailUpdateDTO.getRemarks());
                // 设置打款时间
                withdrawalsDetail.setWithdrawalsTime(DateTimeUtil.getUTCDate());
                // 设置审核状态为完成
                withdrawalsDetail.setReviewType(1);
                break;
            case 3:
                // 当status为3（退汇）时，设置退汇的原因描述。
                withdrawalsDetail.setReturnRemittanceReason(returnRemittanceReason);
                // 设置退汇时间
                withdrawalsDetail.setReturnRemittanceTime(DateTimeUtil.getUTCDate());
                // 设置审核状态为完成
                withdrawalsDetail.setReviewType(1);
                break;
            case 4:
                // 不退汇
                // 设置状态为提现成功
                withdrawalsDetail.setStatus(1);
                // 设置审核状态为完成
                withdrawalsDetail.setReviewType(1);
                break;
            default:
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        // 创建更新包装器updateWrapper，用于指定更新的条件
        LambdaUpdateWrapper<WithdrawalsDetail> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(WithdrawalsDetail::getId, withdrawalsDetail.getId());
        // 将更新时间设置为当前的UTC日期和时间
        withdrawalsDetail.setUpdateTime(DateTimeUtil.getUTCDate());
        // 执行更新操作，并返回更新结果
        return withdrawalsDetailMapper.update(withdrawalsDetail, updateWrapper);
    }



    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertBatch(List<WithdrawalsDetail> withdrawalsDetailList) {
        if (CollUtil.isNotEmpty(withdrawalsDetailList)) {
            Date nowDate = DateTimeUtil.getUTCDate();
            for (WithdrawalsDetail withdrawalsDetail : withdrawalsDetailList) {
                withdrawalsDetail.setId(snowflakeId());
                withdrawalsDetail.setCreateTime(nowDate);
                withdrawalsDetail.setUpdateTime(nowDate);
            }
            saveBatch(withdrawalsDetailList);
        }
    }


    @Override
    public YzhCallBack decode(String param) {
        String secretKey = "seeworld";
        String iv = "54b2d34e";
        try {
            String paramString = DesUtils.decrypt(param, secretKey, iv);
            log.info("云账户解码后的参数 ：{}", paramString);
            YzhCallBack yzhCallBack = JSONObject.parseObject(paramString, YzhCallBack.class);
            return yzhCallBack;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public WithdrawalsDetail selectByOrderId(String orderId) {
        return baseMapper.selectByOrderId(orderId);
    }

    @Override
    public WithdrawalsDetail selectBybusTradeNo(String busTradeNo) {
        return baseMapper.selectBybusTradeNo(busTradeNo);
    }

    @Override
    public WithdrawalsDetail selectByOrderIdAndStatus(String orderId,Integer status) {
        return baseMapper.selectByOrderIdAndStatus(orderId,status);
    }

    @Override
    public List<WithdrawalsDetail> listWithdrawalsDetailByTimeRange(String startTime, String endTime, Integer status) {
        return baseMapper.listWithdrawalsDetailByTimeRange(startTime,endTime,status);
    }

}
