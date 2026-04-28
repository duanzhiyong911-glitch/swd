package com.swd.ljdw.user.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.StopWatch;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserEnterpriseSimpleDto;
import com.swd.ljdw.user.constant.EnterpriseConstant;
import com.swd.ljdw.user.constant.StatisticalAccountConstants;
import com.swd.ljdw.user.mapper.core.EmployeeDao;
import com.swd.ljdw.user.service.MauUserQueryService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @description: MAU查询用户
 * @author: yanliang
 * @create: 2025-09-25 17:35
 **/
@Slf4j
@Service
public class MauUserQueryServiceImpl implements MauUserQueryService {


	@Autowired
	private EmployeeDao employeeDao;

	@Resource
	private ThreadPoolTaskExecutor mauUserThreadPool;

	public static final List<Integer> entTypes = Arrays.asList(EnterpriseConstant.EntTypeBit.DISTRIBUTOR.getBit(), EnterpriseConstant.EntTypeBit.GOVERNMENT_ENTERPRISE.getBit(), 3);

	/**
	 * getUserByAccounts 升级版本
	 * @param entIds 客户企业id
	 * @param queryMaxLevel 查询层级
	 * @param queryType 查询类型 1查询经销商用户 2查询普通客户
	 */
	@Override
	public List<RemoteUserEnterpriseSimpleDto> queryUserByEntIdsWithQueryLevelAndType (List<String> entIds, Integer queryMaxLevel,Integer queryType) {

		if (CollectionUtils.isEmpty(entIds)) {
			return Collections.emptyList();
		}

		StopWatch stopWatch = new StopWatch();
		stopWatch.start();

		try {
			//1.查询配置账号信息
			List<RemoteUserEnterpriseSimpleDto> userEnterpriseSimpleList = employeeDao.getUserEnterpriseByEntIds(entIds, entTypes);
			//2.构建用户树
			List<RemoteUserEnterpriseSimpleDto> userTrees = buildMultiTrees(userEnterpriseSimpleList);
			//3.批量预加载所有需要的数据，避免多次查询
			//这里经销商与普通用户的查询层级 范围不一致
			Map<String, List<RemoteUserEnterpriseSimpleDto>> preloadedDataMap = preloadUserData(userTrees, queryMaxLevel,queryType);

			List<CompletableFuture<List<RemoteUserEnterpriseSimpleDto>>> allFutures = new ArrayList<>();
			for (RemoteUserEnterpriseSimpleDto parent : userTrees) {
				// 处理当前节点
				StatisticalAccountConstants account = StatisticalAccountConstants.getAccount(parent.getEntId());
				if (Objects.isNull(account)) {
					account = StatisticalAccountConstants.getAccount(parent.getUserId());
				}

				StatisticalAccountConstants finalAccount = account;
				CompletableFuture<List<RemoteUserEnterpriseSimpleDto>> future = CompletableFuture.supplyAsync(() ->
						processNodeWithRecursion(parent, preloadedDataMap, finalAccount,1, 5), mauUserThreadPool);
				allFutures.add(future);
			}
			//4.等待所有异步任务完成（阻塞当前线程，直到全部执行完毕）
			CompletableFuture.allOf(allFutures.toArray(new CompletableFuture[0])).join();

			//5.提取所有结果并合并为一个List
			List<RemoteUserEnterpriseSimpleDto> mergedList= allFutures.stream().map(future -> {
				try {
					// 获取单个任务的结果，若为null则用空列表替代（避免NPE）
					List<RemoteUserEnterpriseSimpleDto> result = future.join();
					return CollectionUtil.isNotEmpty(result) ? result : Collections.<RemoteUserEnterpriseSimpleDto>emptyList();
				}
				catch (CompletionException e) {
					return Collections.<RemoteUserEnterpriseSimpleDto>emptyList();
				}
			}).flatMap(Collection::stream).collect(Collectors.toList());

			//6.去重
			return new ArrayList<>(mergedList
					.stream()
					.collect(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(RemoteUserEnterpriseSimpleDto::getUserId)))));
		}finally {
			stopWatch.stop();
			log.info("优化后getUserByAccounts执行时间: {}", stopWatch.getTotalTimeSeconds());
		}
	}

	private List<RemoteUserEnterpriseSimpleDto> processNodeWithRecursion(RemoteUserEnterpriseSimpleDto node, Map<String,
			List<RemoteUserEnterpriseSimpleDto>> preloadedDataMap, StatisticalAccountConstants account, int currentLevel, int maxLevel) {
		// 从预加载的数据中获取用户列表
		List<RemoteUserEnterpriseSimpleDto> users = preloadedDataMap.getOrDefault(node.getParentLink(), Collections.emptyList());
		// 设置销售信息
		users.forEach(u -> Optional.ofNullable(account).ifPresent(a -> {
			u.setSalesPerson(a.getSalesperson());
			u.setSalesPersonAccount(a.getAccount());
		}));

		List<RemoteUserEnterpriseSimpleDto> resultList = new ArrayList<>(users);

		// 处理子节点（如果有）
		if (!CollectionUtils.isEmpty(node.getChildren()) && currentLevel < maxLevel) {
			for (RemoteUserEnterpriseSimpleDto child : node.getChildren()) {
				resultList.addAll(processNodeWithRecursion(child, preloadedDataMap, account,currentLevel + 1, maxLevel));
			}
		}
		return resultList;
	}

	/**
	 * 批量预加载所有需要的数据，避免多次查询
	 * @param userTrees 用户树
	 * @param queryMaxLevel 最大查询层级
	 * @return 预加载数据映射，key为parentLink，value为用户列表
	 */
	private Map<String, List<RemoteUserEnterpriseSimpleDto>> preloadUserData (List<RemoteUserEnterpriseSimpleDto> userTrees, Integer queryMaxLevel,Integer queryType) {

		//所有需要查询的parentLink
		Set<String> allParentLinks = new HashSet<>();
		collectAllParentLinks(userTrees, allParentLinks, 1, 5);

		// 批量查询所有数据
		Map<String, List<RemoteUserEnterpriseSimpleDto>> resultMap = new ConcurrentHashMap<>();

		//并行查询
		List<CompletableFuture<Void>> futures = new ArrayList<>();
		for (String parentLink : allParentLinks) {
			CompletableFuture<List<RemoteUserEnterpriseSimpleDto>> future = CompletableFuture.supplyAsync(() -> {
				try {
					if (queryType == 1) {
						//经销商只查询 <=queryMaxLevel 层级
						return searchUser(parentLink, queryMaxLevel);
					} else if (queryType == 2) {
						// 普通用户只查询 >=queryMaxLevel 层级
						return searchOrdinaryUser(parentLink, queryMaxLevel);
					}
				}
				catch (Exception e) {
					log.error("查询用户数据失败，parentLink:{}", parentLink, e);
					return Collections.emptyList();
				}
				return Collections.emptyList();
			}, mauUserThreadPool);

			// 处理查询结果
			CompletableFuture<Void> handleFuture = future.thenAccept(users -> {
				try {
					resultMap.put(parentLink, ! users.isEmpty() ? users : Collections.emptyList());
				}
				catch (Exception e) {
					log.info("handleFuture 处理结果异常{}", e.getMessage(), e);
				}
			});
			futures.add(handleFuture);
		}
		// 等待所有查询完成
		CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
		return resultMap;
	}

	/**
	 * 查询普通用户
	 */
	private List<RemoteUserEnterpriseSimpleDto> searchOrdinaryUser (String parentLink, Integer queryMinLevel) {

		return employeeDao.getUserEnterpriseByParentLink(parentLink, entTypes)
		                  .stream()
		                  .filter(f -> filterMinLinkLength(f, parentLink, queryMinLevel))
		                  .collect(Collectors.toList());
	}


	/**
	 * 过滤符合条件的普通用户（基于层级深度和用户类型）
	 *
	 * @param child 待过滤的子用户节点
	 * @param parentLink 父节点的层级索引链接（用于计算层级深度）
	 * @param queryMinLevel 最小层级差要求（子节点需至少比父节点深该层级数）
	 * @return true：子用户满足层级深度要求且属于普通用户类型；false：不满足
	 */
	private boolean filterMinLinkLength (RemoteUserEnterpriseSimpleDto child, String parentLink, Integer queryMinLevel) {
		// 计算父节点的层级深度（通过统计分隔符"."数量确定）
		int minLinkNode = StringUtils.countMatches(parentLink, ".");
		// 计算子节点需满足的最小层级深度（父节点深度 + 最小层级差）
		int maxLinkNode = minLinkNode + queryMinLevel;

		// 计算子节点的实际层级深度（统计其索引链接中的分隔符"."数量）
		int indexParentLinkSeparatorCount = StringUtils.countMatches(child.getParentLink(), ".");

		// 过滤条件：
		// 1. 子节点层级深度 >= 最小要求层级深度（maxLinkNode）
		return indexParentLinkSeparatorCount >= maxLinkNode;
	}


	/**
	 * 查询经销商用户
	 * @param parentLink 当前节点父链
	 * @param level 往下查询几级
	 * @return 下级经销商用户
	 */
	private List<RemoteUserEnterpriseSimpleDto> searchUser (String parentLink, Integer level) {
		return employeeDao.getUserEnterpriseByParentLink(parentLink, entTypes)
		                  .stream()
		                  .filter(f -> filterLinkLength(f.getParentLink(), parentLink, level))
		                  .collect(Collectors.toList());
	}

	/**
	 * 筛选出符合条件的链接用户
	 */
	private boolean filterLinkLength (String indexParentLink, String parentLink, Integer level) {
		//父节点分隔符
		int minLinkNode = StringUtils.countMatches(parentLink, ".");
		int maxLinkNode = minLinkNode + level;

		int indexParentLinkSeparatorCount = StringUtils.countMatches(indexParentLink, ".");
		return indexParentLinkSeparatorCount >= minLinkNode && indexParentLinkSeparatorCount <= maxLinkNode;
	}


	/**
	 * 递归收集所有节点的parentLink
	 * @param nodes 节点列表（列表本身由 平级客户组成 一般不存在上下级关系，防止死递归 限制最多递归3次）
	 * @param parentLinks 所有需要查询的parentLink
	 * @param currentLevel 当前递归层级
	 * @param maxLevel 最大递归层级
	 */
	private void collectAllParentLinks(List<RemoteUserEnterpriseSimpleDto> nodes, Set<String> parentLinks, int currentLevel, int maxLevel) {
		if (currentLevel > maxLevel) {
			return;
		}
		for (RemoteUserEnterpriseSimpleDto node : nodes) {
			parentLinks.add(node.getParentLink());
			if (!CollectionUtils.isEmpty(node.getChildren())) {
				collectAllParentLinks(node.getChildren(), parentLinks, currentLevel + 1, maxLevel);
			}
		}
	}

	/**
	 * 将扁平列表转换为多个父子关系的树形结构
	 */
	public static List<RemoteUserEnterpriseSimpleDto> buildMultiTrees(List<RemoteUserEnterpriseSimpleDto> nodeList) {
		// 用于快速查找节点的哈希表
		Map<Long, RemoteUserEnterpriseSimpleDto> nodeMap = new HashMap<>();
		// 根节点列表（父节点ID为null或0的节点）
		List<RemoteUserEnterpriseSimpleDto> rootNodes = new ArrayList<>();

		// 第一步：将所有节点放入哈希表
		for (RemoteUserEnterpriseSimpleDto node : nodeList) {
			nodeMap.put(node.getUserId(), node);
		}

		// 第二步：构建树结构
		for (RemoteUserEnterpriseSimpleDto node : nodeList) {
			Long parentId = node.getParentId();
			// 如果父节点ID为null或0，表示该节点是根节点
			if (parentId == null || parentId == 0) {
				rootNodes.add(node);
			} else {
				// 从哈希表中查找父节点
				RemoteUserEnterpriseSimpleDto parentNode = nodeMap.get(parentId);
				if (parentNode != null) {
					parentNode.addChild(node);
				} else {
					// 父节点不存在，处理方式根据需求决定
					log.info("父节点不存在，ID: " + parentId + "，子节点: " + node.getUserId());
					// 作为根节点处理
					rootNodes.add(node);
				}
			}
		}
		return rootNodes;
	}


}
