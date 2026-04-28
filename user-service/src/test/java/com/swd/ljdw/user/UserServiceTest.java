package com.swd.ljdw.user;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserEnterpriseSimpleDto;
import com.swd.ljdw.user.service.MauUserQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

/**
 * @description:
 * @author: yanliang
 * @create: 2025-09-25 16:12
 **/
@SpringBootTest (classes = UserApplication.class)
public class UserServiceTest {


	@Resource
	private MauUserQueryService queryService;


	@Test
	public void getUserByAccounts2() {

		List<RemoteUserEnterpriseSimpleDto> userByAccounts2 = queryService.queryUserByEntIdsWithQueryLevelAndType(Arrays.asList("14060"), 1,1);
		System.out.println(JSON.toJSONString(userByAccounts2));

		List<RemoteUserEnterpriseSimpleDto> ordinaryUser = queryService.queryUserByEntIdsWithQueryLevelAndType(Arrays.asList("14060"), 2,2);
		System.out.println(JSON.toJSONString(ordinaryUser));
	}
}
