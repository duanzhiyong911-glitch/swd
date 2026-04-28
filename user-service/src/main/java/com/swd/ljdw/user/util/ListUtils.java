package com.swd.ljdw.user.util;

import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
//import com.swd.ljdw.user.entity.pojo.Car;

import java.util.*;
import java.util.stream.Collectors;

/**
 *  @author gsb
 *
 * @date 2020年1月15日  
 */
public class ListUtils {

	 public List<List<CarDto>> subListByContion(List<CarDto> data, int count){

		 List<List<CarDto>> result = new ArrayList<>();
		 //获取长度
		 int size = data.size();
		 if (size >0 && count >0) {

			List<CarDto> subList = null;
			  int semgent = size / count;
			  semgent = size % count == 0 ? semgent : semgent+1;
			for (int i = 0; i <semgent ; i++) {
				if (i == semgent -1) {
					subList = data.subList(count*i, size);
				}else {
					subList = data.subList(count * i, count * (i+1));
				}
				result.add(subList);
			}
		}else {
			result.add(data);
		}
		 return result;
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
	 * 获取正确且不重复的Long List
	 * @param params
	 * @return split with ","
	 */
	public static List<Long> getNonRepeatLongList(String params) {
		return getNonRepeatLongList(params, ",");
	}
	/**
	 * 获取正确且不重复的Long List
	 * @param params
	 * @param regex the delimiting regular expression
	 * @return
	 */
	public static List<Long> getNonRepeatLongList(String params, String regex) {
		if (com.swd.ljdw.user.util.StringUtil.isBlank(params)) {
			return Collections.emptyList();
		}
		String[] split = params.trim().split(regex);
		List<Long> collect = Arrays.stream(split)
				.filter(f -> com.swd.ljdw.user.util.StringUtil.isNotBlank(f) && com.swd.ljdw.user.util.NumberUtils.isInteger(f.trim()))
				.distinct()
				.map(s -> Long.valueOf(s.trim()))
				.collect(Collectors.toList());
		return collect;
	}
	 
	public static void main(String[] args) {
		List<Integer> list = new ArrayList<>();
		for (int i = 1; i <= 100; i++) {
			list.add((int) i);
		}
//		ListUtils sUtil = new ListUtils();
//		List<List<Integer>> AllCars = subList(list, 20);
//		System.out.println(AllCars.toString());
//		System.out.println("个数" + AllCars.size());
		List<Integer> page = getPage(list, 2, 20);
		System.out.println(list.size());


		List<Long> nonRepeatLongList = getNonRepeatLongList("");
		System.out.println(Arrays.toString(nonRepeatLongList.toArray()));
	}

}
