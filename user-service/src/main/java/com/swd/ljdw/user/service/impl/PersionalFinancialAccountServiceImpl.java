package com.swd.ljdw.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.entity.pojo.profit.PersionalFinancialAccount;
import com.swd.ljdw.user.entity.pojo.profit.PersionalFinancialAccountDTO;
import com.swd.ljdw.user.mapper.core.PersionalFinancialAccountMapper;
import com.swd.ljdw.user.service.IPersionalFinancialAccountService;
import com.swd.ljdw.user.service.withdraw.YunZhangHuWithdrawImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * PersionalFinancialAccountServiceImpl : 个人金融账号表（银行卡、支付宝） 服务接口实现
 * <p>
 * ps：代码生成器默认使用实例类，根据实际需要修改成dto或者其他：PersionalFinancialAccountDTO persionalFinancialAccountDTO
 *
 * @author : icxx
 * @since 2023-07-20
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PersionalFinancialAccountServiceImpl extends ServiceImpl<PersionalFinancialAccountMapper,PersionalFinancialAccount> implements IPersionalFinancialAccountService {
	/**
	 * mapper接口
	 */
	private final PersionalFinancialAccountMapper persionalFinancialAccountMapper;

//	@Autowired
//	private IPersonalAccountExtService iPersonalAccountExtService;

//	@Autowired
//	private ImagePrivateService imagePrivateService;

	@Autowired
	private YunZhangHuWithdrawImpl yunZhangHuWithdrawImpl;

	/**
	* 雪花算法
	*
	* @return the string
	*/
	private  Long snowflakeId(){
		return IdUtil.getSnowflake(0L, 0L).nextId();
	}

	public PersionalFinancialAccount convert2Po(PersionalFinancialAccountDTO persionalFinancialAccountDTO) {
		if (ObjectUtil.isEmpty(persionalFinancialAccountDTO)) {
			return null;
		}
		//拷贝属性
		PersionalFinancialAccount po = BeanUtil.copyProperties(persionalFinancialAccountDTO, PersionalFinancialAccount.class);
		//todo 展示字段需要自行转换
		return po;
	}

	public List<PersionalFinancialAccount> convert2PoList(List<PersionalFinancialAccountDTO> persionalFinancialAccountDTOList) {
		if (CollUtil.isEmpty(persionalFinancialAccountDTOList)) {
			return Collections.emptyList();
		}
		List<PersionalFinancialAccount> results = new ArrayList<>();
		persionalFinancialAccountDTOList.forEach(e -> {
			PersionalFinancialAccount po = convert2Po(e);
			if (ObjectUtil.isNotNull(po)) {
				results.add(po);
			}
		});

		return results;
	}

	public PersionalFinancialAccountDTO convert2DTO(PersionalFinancialAccount persionalFinancialAccount) {
		if (ObjectUtil.isEmpty(persionalFinancialAccount)) {
			return null;
		}
		//拷贝属性
		PersionalFinancialAccountDTO dto = BeanUtil.copyProperties(persionalFinancialAccount, PersionalFinancialAccountDTO.class);
		//todo 展示字段需要自行转换
		return dto;
	}

	public List<PersionalFinancialAccountDTO> convert2DTOList(List<PersionalFinancialAccount> persionalFinancialAccountList) {
		if (CollUtil.isEmpty(persionalFinancialAccountList)) {
			return Collections.emptyList();
		}
		List<PersionalFinancialAccountDTO> results = new ArrayList<>();
		persionalFinancialAccountList.forEach(e -> {
			PersionalFinancialAccountDTO dto = convert2DTO(e);
			if (ObjectUtil.isNotNull(dto)) {
				results.add(dto);
			}
		});

		return results;
	}

	@Override
	public PersionalFinancialAccount selectById(String id) {
		PersionalFinancialAccount persionalFinancialAccount = persionalFinancialAccountMapper.selectById(id);
		if (ObjectUtil.isNotEmpty(persionalFinancialAccount)) {
			return persionalFinancialAccount;
		}
		return null;
	}
	
	@Override
	public PersionalFinancialAccount selectOne(PersionalFinancialAccount persionalFinancialAccount) {
		QueryWrapper<PersionalFinancialAccount> queryWrapper = new QueryWrapper<>();
		queryWrapper.setEntity(persionalFinancialAccount);
		PersionalFinancialAccount persionalFinancialAccountDo = persionalFinancialAccountMapper.selectOne(queryWrapper);
		if (ObjectUtil.isNotEmpty(persionalFinancialAccountDo)) {
			return persionalFinancialAccountDo;
		}
		return null;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int insert(PersionalFinancialAccountDTO persionalFinancialAccountDTO) {
		// 类型转换
		PersionalFinancialAccount persionalFinancialAccount = convert2Po(persionalFinancialAccountDTO);
		Date nowDate = DateTimeUtil.getUTCDate();
		persionalFinancialAccount.setId(snowflakeId());
		persionalFinancialAccount.setUpdateTime(nowDate);
		persionalFinancialAccount.setCreateTime(nowDate);
		// 插入到个人金融账号表（银行卡、支付宝）client_persional_financial_account
		return persionalFinancialAccountMapper.insert(persionalFinancialAccount);
	}



	@Override
	@Transactional(rollbackFor = Exception.class)
	public int update(PersionalFinancialAccountDTO persionalFinancialAccountDTO) {
		PersionalFinancialAccount persionalFinancialAccount = convert2Po(persionalFinancialAccountDTO);
		LambdaUpdateWrapper<PersionalFinancialAccount> updateWrapper = new LambdaUpdateWrapper<>();
		updateWrapper.eq(PersionalFinancialAccount::getId,persionalFinancialAccount.getId());
	    persionalFinancialAccount.setUpdateTime(DateTimeUtil.getUTCDate());
		// 更新到个人金融账号表（银行卡、支付宝）client_persional_financial_account
		return persionalFinancialAccountMapper.update(persionalFinancialAccount, updateWrapper);
	}

	@Override
	public List<PersionalFinancialAccount> selectByPersionalAccountId(Long persionalAccountId) {
		LambdaQueryWrapper<PersionalFinancialAccount> query = new LambdaQueryWrapper<>();
		query.eq(PersionalFinancialAccount::getPersionalAccountId, persionalAccountId)
				.eq(PersionalFinancialAccount::getDeleted,0);
		return persionalFinancialAccountMapper.selectList(query);
	}

	@Override
	public List<PersionalFinancialAccount> selectChangeRecords(Long persionalAccountId) {
		LambdaQueryWrapper<PersionalFinancialAccount> query = new LambdaQueryWrapper<>();
		query.eq(PersionalFinancialAccount::getPersionalAccountId, persionalAccountId);
		return persionalFinancialAccountMapper.selectList(query);
	}


}
