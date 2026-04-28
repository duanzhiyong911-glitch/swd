package com.swd.ljdw.alarm.util;

import cn.hutool.core.collection.CollUtil;

import java.util.*;

/**
 *  @author gsb
 *
 * @date 2020年1月15日  
 */
public class ListUtils {

	/**
	 * 物理分页
	 * @param data
	 * @param pageIndex 页码 （下标 1开始）
	 * @param pageSize 页大小
	 * <br/>
	 *
	 * pageIndex and pageSize Must be greater than 0
	 */
	public static <T> List<T> getPage(List<T> data, int pageIndex, int pageSize) {
		if (CollUtil.isEmpty(data)) {
			return data;
		}
		if (pageIndex < 1) {
			pageIndex = 1;
		}
		if (pageSize < 1) {
			return Collections.emptyList();
		}
		int maxIndex = data.size() - 1;
		int startIndex = pageSize * (pageIndex - 1);
		int endIndex = pageSize * pageIndex;
		//边界处理
		if (startIndex > maxIndex) {
			return Collections.emptyList();
		}
		if(endIndex>maxIndex+1) {
			endIndex = maxIndex+1;
		}
		return data.subList(startIndex, endIndex);
	}


	/**
	 * 获取不重复的集合， 保持顺序
	 * @author saiuna
	 * @Date: 2021/4/6  16:49
	 */
	public static <T> List<T> getUniqueCollection(List<T> list) {
		if (CollUtil.isEmpty(list) || list.size() == 1) {
			return list;
		}
		Set<T> set = new HashSet<>();
		List<T> newList = new ArrayList<>(list.size());
		for (Iterator<T> iter = list.iterator(); iter.hasNext();) {
			T element = iter.next();
			if (set.add(element)) {
				newList.add(element);
			}
		}
		list.clear();
		list.addAll(newList);
		return list;
	}

	/**
	 * 通用集合分段
	 * @author saiuna
	 * @Date: 2021/2/23  10:20
	 */
	public static  <T> List<List<T>> subList(List<T> data, int count) {

		ArrayList<List<T>> result = new ArrayList<>();
		//获取长度
		int size = data.size();
		if (size > 0 && count > 0) {
			List<T> subList;
			int semgent = size / count;
			semgent = size % count == 0 ? semgent : semgent + 1;
			for (int i = 0; i < semgent; i++) {
				if (i == semgent - 1) {
					subList = data.subList(count * i, size);
				} else {
					subList = data.subList(count * i, count * (i + 1));
				}
				result.add(subList);
			}
		} else {
			result.add(data);
		}
		return result;
	}
}
