package com.swd.ljdw.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.ProfitSharingConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.constant.RealNameStatusEnum;
import com.swd.ljdw.user.constant.ServiceProviderConstant;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.dto.mid.MachineTypeDto;
import com.swd.ljdw.user.entity.pojo.ProfitSharingSettingDTO;
import com.swd.ljdw.user.entity.pojo.ServiceProviderCarInfo;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.profit.*;
import com.swd.ljdw.user.enums.CurrencyEnum;
import com.swd.ljdw.user.enums.PackClassfyEnum;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.*;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.service.mq.MQProducer;
import com.swd.ljdw.user.service.tree.TreeRestructionService;
import com.swd.ljdw.user.util.BeanUtil;
import com.swd.ljdw.user.util.StringUtil;
import com.swd.ljdw.user.util.validator.ValidatorUtils;
//import com.zzc.treecache.pojo.inner.Group;
//import com.zzc.treecache.pojo.inner.Node;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author hugc
 */
@Slf4j
@Service
public class ServiceProviderServiceImpl implements IServiceProviderService {

    @Autowired
    private ServiceProviderMapper serviceProviderMapper;

    @Autowired
    private ProfitSharingConfigMapper profitSharingConfigMapper;

    @Autowired
    private ProfitSharingConfigVersionMapper profitSharingConfigVersionMapper;

    @Autowired
    private ProfitSharingConfigLogMapper profitSharingConfigLogMapper;

    @Autowired
    private IAccountInfoService accountInfoService;

    @Autowired
    @Lazy
    private UserService userService;

    @Autowired
    private AccountInfoMapper accountInfoMapper;

    @Autowired
    private CarService carService;

    @Autowired
    private TreeRestructionService treeService;

    @Autowired
    private IProfitSharingConfigService profitSharingConfigService;

    @Autowired
    private MQProducer mQProducer;

    @Autowired
    private IRealNameAuthService iRealNameAuthService;
    @Autowired
    private MachineTypeService machineTypeService;

    /**
     * 转移后，不可用标记
     */
    private long afterTransferDisableFlag = -99L;

    /**
     * 雪花算法
     *
     * @return the string
     */
    private Long snowflakeId() {
        return IdUtil.getSnowflake(0L, 0L).nextId();
    }

    @Override
    public ServiceProviderDTO selectByBisUserId(Long bisUserId) {
        if (bisUserId == null) {
            return null;
        }
        return serviceProviderMapper.selectByBisUserId(bisUserId);
    }
    @Override
    public ServiceProviderDTO selectByBisUserIdEnable(Long bisUserId) {
        if (bisUserId == null) {
            return null;
        }
        return serviceProviderMapper.selectByBisUserIdEnable(bisUserId);
    }


    @Override
    public Long selectNearServiceProviderIdByBisUserId(Long bisUserId) {
        if (Objects.isNull(bisUserId)) {
            return null;
        }
        // 查询直接关联的设备服务商id
        ServiceProviderDTO serviceProviderDTO = this.selectByBisUserId(bisUserId);
        if (Objects.nonNull(serviceProviderDTO)) {
            return serviceProviderDTO.getId();
        }
        // 查询用户的所有下级
        List<User> subUserList = userService.getSubByParentLink(bisUserId);
        List<Long> subUserIds = subUserList.stream().map(User::getUserId).collect(Collectors.toList());
        // 查询最小的level值（对应的服务商树层级最高）
        Integer level = serviceProviderMapper.selectMinLevelByBisUserIds(subUserIds);
        // 查询最高层级的设备服务商信息
        List<ServiceProviderDTO> serviceProviderDTOList = serviceProviderMapper.selectServiceProviderIdsByBisUserIds(subUserIds, level);
        if (CollectionUtils.isEmpty(serviceProviderDTOList)) {
            return null;
        }
        Map<Long, Long> serviceProviderIdAndUserIdMap = serviceProviderDTOList.stream()
                .collect(Collectors.toMap(ServiceProviderDTO::getBisUserId, ServiceProviderDTO::getId, (k, v) -> k));
        // 查询对应的用户信息
        List<User> targetUserList = userService.getByUserIdBatch(new ArrayList<>(serviceProviderIdAndUserIdMap.keySet()));
        // index_parent_link最短的用户即为最接近原用户的下级用户
        int linkLen = -1;
        Long nearUserId = null;
        for (User user : targetUserList) {
            int length = user.getIndexParentLink().length();
            if (-1 == linkLen || length < linkLen) {
                linkLen = length;
                nearUserId = user.getUserId();
            }
        }
        return serviceProviderIdAndUserIdMap.get(nearUserId);
    }

    @Override
    public PageVO<ServiceProviderVO> selectPage(int pageNo, int pageSize, Long searchServiceProviderId,Long userId,
                                                String currency, boolean showSub) {
        PageVO<ServiceProviderVO> pageVO = new PageVO<>();
        List<ServiceProviderVO> serviceProviderList = getServiceProviderList(searchServiceProviderId, userId, currency, showSub);
        pageVO.setData(serviceProviderList);
        pageVO.setTotal(serviceProviderList.size());
        return pageVO;
    }

    private List<ServiceProviderVO> getServiceProviderList(Long searchServiceProviderId,Long userId,
                                                           String currency, boolean showSub){
        ServiceProviderDTO serviceProviderDTO = serviceProviderMapper.selectByBisUserId(userId);
        //20230818 修改成第一级别都显示当前登录服务商或者选择的服务商
        if (searchServiceProviderId == null) {
            searchServiceProviderId = serviceProviderDTO.getId();
        }
        //记录查询出来的所有服务商id,方便查询账号余额
        List<Long> allId = new ArrayList<>();
        Map<Long, ServiceProviderVO> userIdProviderMap = new HashMap<>(16);
        Map<Long, ServiceProviderVO> serviceIdProviderMap = new HashMap<>(16);

        List<ServiceProviderVO> list = serviceProviderMapper.selectPagePyServiceProviderId(searchServiceProviderId, currency);
        if(CollUtil.isEmpty(list)){
            return Collections.emptyList();
        }
        //管理员有多条记录，需要做切分
        if(searchServiceProviderId == 1){
            list = list.subList(0,1);
        }else{
            //首个服务商填充父级
            Long parentId = list.get(0).getParentId();
            ServiceProviderDTO parentserviceProviderDTO = serviceProviderMapper.selectById(parentId);
            User byUserId = userService.getByUserId(parentserviceProviderDTO.getBisUserId());
            list.get(0).setParentName(buildUserShowName(byUserId));
        }
        serviceIdProviderMap.put(list.get(0).getId(),list.get(0));
        //包含下级
        if (showSub) {
            childrenListHandler(list, currency, userIdProviderMap, serviceIdProviderMap,allId);
        }
        Map<Long, BigDecimal> idBalanceMap = balanceHandler(allId, currency);
        //服务商id和余额的map
        Map<String, BigDecimal> idClassifyProportionMap = profitSharingHandler(allId, currency);
        // 获取实名表所有已经实名的数据
        List<RealNameAuth> listByServiceProviderIdList = iRealNameAuthService.listAuthedByServiceProviderIds(allId);
        Map<Long, Integer> personalAuthMap = new HashMap<>();
        Map<Long, Integer> enterpriseAuthMap = new HashMap<>();
        if (CollUtil.isNotEmpty(listByServiceProviderIdList)) {
            for (RealNameAuth item : listByServiceProviderIdList) {
                if (item.getType() == 0) {
                    personalAuthMap.put(item.getServiceProviderId(), 1);
                } else if (item.getType() == 1) {
                    enterpriseAuthMap.put(item.getServiceProviderId(), 1);
                }
            }
        }
        fillMsg(userId,serviceProviderDTO.getId(),list, currency, userIdProviderMap, serviceIdProviderMap,idBalanceMap,personalAuthMap, enterpriseAuthMap,idClassifyProportionMap);
        return list;
    }

    private String buildUserShowName(@NonNull User user){
        String userName = user.getUserName();
        String name = user.getName();
        return name+"（"+userName+"）";
    }

    @Override
    public List<ServiceProviderVO> selectList(Long searchServiceProviderId,Long userId,
                                              String currency, boolean showSub) {
        List<ServiceProviderVO> outputList = new ArrayList<>();
        List<ServiceProviderVO> list = getServiceProviderList(searchServiceProviderId, userId, currency, showSub);
        //展开树结构
        expandTree(list, outputList);
        return outputList;
    }

    /**
     * 展开树，导出没有树状结构
     *
     * @param inputList  输入
     * @param outputList 输出
     */
    private void expandTree(List<ServiceProviderVO> inputList, List<ServiceProviderVO> outputList) {
        if (CollUtil.isEmpty(inputList)) {
            return;
        }
        for (ServiceProviderVO vo : inputList) {
            outputList.add(vo);
            List<ServiceProviderVO> children = vo.getChildren();
            expandTree(children, outputList);
        }
    }

    /**
     * 查询处理下级
     *
     * @param list      当前查询列表
     * @param currency  币种
     * @param userIdProviderMap 用户id跟服务商的映射
     * @param allId     查询出来的所有服务商id
     */
    private void childrenListHandler(List<ServiceProviderVO> list, String currency,  Map<Long, ServiceProviderVO> userIdProviderMap,
                                     Map<Long, ServiceProviderVO> serviceIdProviderMap,List<Long> allId) {
        for (ServiceProviderVO vo : list) {
            allId.add(vo.getId());
            userIdProviderMap.put(vo.getBisUserId(),vo);
            serviceIdProviderMap.put(vo.getId(),vo);
            List<ServiceProviderVO> childrenList = serviceProviderMapper.selectListPyParent(vo.getId(), currency);
            if (CollUtil.isNotEmpty(childrenList)) {
                vo.setChildren(childrenList);
                childrenListHandler(childrenList, currency, userIdProviderMap,serviceIdProviderMap, allId);
            }
        }
    }

    /**
     * 查询所有服务商的余额信息
     *
     * @param allId    服务商id列表
     * @param currency 币种
     * @return 服务商id和余额map
     */
    private Map<Long, BigDecimal> balanceHandler(List<Long> allId, String currency) {
        Map<Long, BigDecimal> map = new HashMap<>();
        if (CollUtil.isEmpty(allId)) {
            return map;
        }
        Map<Long, BigDecimal> dbMap = new HashMap<>();
        List<AccountBalanceVO> accountBalanceVOS = accountInfoService.selectBalanceSum(allId, currency);
        if (CollUtil.isNotEmpty(accountBalanceVOS)) {
            for (AccountBalanceVO vo : accountBalanceVOS) {
                dbMap.put(vo.getEntId(), vo.getBalance());
            }
        }
        for (Long id : allId) {
            BigDecimal bigDecimal = dbMap.get(id);
            if (bigDecimal == null) {
                map.put(id, BigDecimal.valueOf(0));
            } else {
                map.put(id, bigDecimal);
            }
        }
        return map;
    }

    /**
     * 查询分账信息，
     * @param allId 服务商id
     * @param currency 币种
     * @return 服务商id-分类->分账比例
     */
    private Map<String, BigDecimal> profitSharingHandler(List<Long> allId, String currency) {
        Map<String, BigDecimal> dbMap = new HashMap<>();
        List<ProfitSharingConfigDTO> profitSharingConfigDTOS = profitSharingConfigService.selectConfigsByServiceProviderIds(allId);
        if (CollUtil.isNotEmpty(profitSharingConfigDTOS)) {
            for (ProfitSharingConfigDTO dto : profitSharingConfigDTOS) {
                dbMap.put(dto.getEntId()+"-"+dto.getPackClassify(), dto.getProportion());
            }
        }
        return dbMap;
    }


    /**
     * 填充VO展示的信息
     *
     * @param list         当前查询列表
     * @param currency     币种
     * @param idBalanceMap 服务商id和余额map
     */
    private void fillMsg(Long opsUserId,Long currentServiceProviderId,List<ServiceProviderVO> list, String currency, Map<Long, ServiceProviderVO> userIdProviderMap,
                         Map<Long, ServiceProviderVO> serviceIdProviderMap,Map<Long, BigDecimal> idBalanceMap,
                         Map<Long, Integer> personalAuthMap,Map<Long, Integer> enterpriseAuthMap,
                         Map<String, BigDecimal> idClassifyProportionMap) {

        //填充 账号和名称
        List<User> byUserIdBatch = userService.getByUserIdBatch(new ArrayList<>(userIdProviderMap.keySet()));
        Map<Long,User> userMap =new HashMap<>();
        for (User user : byUserIdBatch) {
            Long userId = user.getUserId();
            ServiceProviderVO vo = userIdProviderMap.get(userId);
            vo.setName(user.getName());
            vo.setServiceProviderAccount(user.getUserName());
            userMap.put(user.getUserId(),user);
        }

        //余额和显示转换
        for (ServiceProviderVO vo : list) {

            Long id = vo.getId();
            BigDecimal balance = idBalanceMap.get(id);
            String balanceStr = transferBigDecimal(balance, currency);
            vo.setBalanceStr(balanceStr);
            Integer level = vo.getLevel();
            //todo 缺翻译
            String levelStr = "";
            if (level == 1) {
                levelStr = "一级服务商";
            } else if (level == 2) {
                levelStr = "二级服务商";
            } else if (level == 3) {
                levelStr = "三级服务商";
            }
            vo.setLevelStr(levelStr);




            BigDecimal accruingAmount = vo.getAccruingAmount();
            String accruingAmountStr = transferBigDecimal(accruingAmount, currency);
            vo.setAccruingAmountStr(accruingAmountStr);
            // 设置实名字段
            if (null != personalAuthMap.get(vo.getId()) && null != enterpriseAuthMap.get(vo.getId())){
                vo.setRealNameCheck(RealNameStatusEnum.ENTERPRISEANDPERSONALAUTH.getStatus());
                vo.setRealNameCheckString(RealNameStatusEnum.ENTERPRISEANDPERSONALAUTH.getDesc());
            }else if (null != personalAuthMap.get(vo.getId())){
                vo.setRealNameCheck(RealNameStatusEnum.PERSONALAUTH.getStatus());
                vo.setRealNameCheckString(RealNameStatusEnum.PERSONALAUTH.getDesc());
            }else if (null != enterpriseAuthMap.get(vo.getId())){
                vo.setRealNameCheck(RealNameStatusEnum.ENTERPRISEAUTH.getStatus());
                vo.setRealNameCheckString(RealNameStatusEnum.ENTERPRISEAUTH.getDesc());
            }else {
                vo.setRealNameCheck(RealNameStatusEnum.NO.getStatus());
                vo.setRealNameCheckString(RealNameStatusEnum.NO.getDesc());
            }
            //填充上级服务商
            Long parentId = vo.getParentId();
            ServiceProviderVO serviceProviderVO = serviceIdProviderMap.get(parentId);
            if(serviceProviderVO !=null){
                Long bisUserId = serviceProviderVO.getBisUserId();
                User user = userMap.get(bisUserId);
                if(user!=null){
                    vo.setParentName(buildUserShowName(user));
                }
            }
            //填充分账信息
            BigDecimal deviceServiceProportion = idClassifyProportionMap.get(id + "-" + PackClassfyEnum.DEVICE_SERVICE.getType());
            if(deviceServiceProportion==null){
                deviceServiceProportion = BigDecimal.ZERO;
            }
            vo.setDeviceServiceProportion(deviceServiceProportion);
            vo.setDeviceServiceProportionStr(deviceServiceProportion + "%");

            BigDecimal softwareServiceProportion = idClassifyProportionMap.get(id + "-" + PackClassfyEnum.SOFTWARE_SERVICE.getType());
            if(softwareServiceProportion==null){
                softwareServiceProportion = BigDecimal.ZERO;
            }
            vo.setSoftwareServiceProportion(softwareServiceProportion);
            vo.setSoftwareServiceProportionStr(softwareServiceProportion + "%");

            BigDecimal deviceActiveProportion = idClassifyProportionMap.get(id + "-" + PackClassfyEnum.DEVICE_ACTIVE.getType());
            if(deviceActiveProportion==null){
                deviceActiveProportion = BigDecimal.ZERO;
            }
            vo.setDeviceActiveProportion(deviceActiveProportion);
            vo.setDeviceActiveProportionStr(deviceActiveProportion + "%");

            BigDecimal otherProportion = idClassifyProportionMap.get(id + "-" + PackClassfyEnum.OTHER.getType());
            if(otherProportion==null){
                otherProportion = BigDecimal.ZERO;
            }
            vo.setProportion(otherProportion);
            vo.setProportionStr(otherProportion + "%");
            vo.setEdit(false);
            //是否可以编辑
            if(Objects.equals(opsUserId, UserConstant.SUPER_ADMIN_NUM)){
                vo.setEdit(true);
            }
            if(Objects.equals(vo.getBisUserId(), UserConstant.SUPER_ADMIN_NUM)){
                vo.setEdit(false);
            }
            if(Objects.equals(currentServiceProviderId, vo.getParentId())){
                vo.setEdit(true);
            }

            List<ServiceProviderVO> children = vo.getChildren();
            if (CollUtil.isNotEmpty(children)) {
                fillMsg(opsUserId,currentServiceProviderId,children, currency, userIdProviderMap,serviceIdProviderMap, idBalanceMap,personalAuthMap, enterpriseAuthMap,idClassifyProportionMap);
            }
        }
    }

    private String transferBigDecimal(BigDecimal bigDecimal, String currency) {
        if (ProfitSharingConstant.CURRENCY_TYPE_CNY.equals(currency)) {
            return "￥" + bigDecimal.setScale(2, BigDecimal.ROUND_DOWN);
        } else {
            return "$" + bigDecimal.setScale(2, BigDecimal.ROUND_DOWN);
        }
    }

    @Override
    public ServiceProviderDTO selectById(Long id) {
        return serviceProviderMapper.selectById(id);
    }

    @Override
    public ServiceProviderDTO selectByIdEnable(Long id) {
        return serviceProviderMapper.selectById(id);
    }

    @Override
    public int insert(ServiceProvider serviceProvider) {
        if (serviceProvider.getId() == null) {
            serviceProvider.setId(snowflakeId());
        }
        Date date = DateTimeUtil.getUTCDate();
        serviceProvider.setCreateTime(date);
        serviceProvider.setUpdateTime(date);
        return serviceProviderMapper.insert(serviceProvider);
    }

    @Override
    public void insertBatch(List<ServiceProvider> serviceProviderList) {
        if (CollUtil.isEmpty(serviceProviderList)) {
            return;
        }
        Date date = DateTimeUtil.getUTCDate();
        for (ServiceProvider serviceProvider : serviceProviderList) {
            serviceProvider.setId(snowflakeId());
            serviceProvider.setCreateTime(date);
            serviceProvider.setUpdateTime(date);
        }
        serviceProviderMapper.insertBatch(serviceProviderList);
    }


    private List<ServiceProviderDTO> getServiceProviderListByBisUserParentLink(String targetLink) {
        //分割字段得出所有用户id
        String[] targetSplit = targetLink.split("\\.");
        List<Long> targetList = new ArrayList<>();
        for (int i = 0; i < targetSplit.length; i++) {
            String s = targetSplit[i];
            if (CharSequenceUtil.isNotBlank(s)) {
                targetList.add(Long.parseLong(s));
            }
        }

        return serviceProviderMapper.selectByBisUserIds(targetList);
    }


    @Override
    public List<ServiceProviderDTO> selectByParentId(Long parentId) {
        return serviceProviderMapper.selectByParentId(parentId);
    }

    @Override
    public ServiceProviderDTO selectTopServiceProvider(long id) {
        List<ServiceProviderDTO> output = new ArrayList<>();
        selectAllParentService(id, output);
        if (CollUtil.isEmpty(output)) {
            return null;
        }
        for (ServiceProviderDTO dto : output) {
            if (dto.getLevel() == 1) {
                return dto;
            }
        }
        return null;
    }

    private void selectAllParentService(long id, List<ServiceProviderDTO> output) {
        ServiceProviderDTO serviceProviderDTO = serviceProviderMapper.selectById(id);
        if (serviceProviderDTO != null && serviceProviderDTO.getLevel() > 0) {
            output.add(serviceProviderDTO);
            selectAllParentService(serviceProviderDTO.getParentId(), output);
        }
    }

    @Override
    public boolean checkHasChild(ServiceProviderDTO dto) {
        if (Objects.isNull(dto) || ProfitSharingConstant.Tier_3_Service_Provider.equals(dto.getLevel())) {
            return false;
        }
        ServiceProviderDTO serviceProviderDTO = serviceProviderMapper.selectOneByParentId(dto.getId());
        return Objects.nonNull(serviceProviderDTO) && Objects.nonNull(serviceProviderDTO.getId());
    }

    @Override
    public List<TreeServiceProvider> selectChildStructureByBisUserId(Long targetUserId, User user) {
        if (Objects.isNull(user)) {
            return Collections.emptyList();
        }
        // targetUserId为空，返回当前登录用户关联的服务商信息
        if (Objects.isNull(targetUserId)) {
            ServiceProviderDTO providerDTO = this.selectByBisUserId(user.getUserId());
            List<TreeServiceProvider> treeServiceProviderList = new ArrayList<>();
            TreeServiceProvider treeServiceProvider = new TreeServiceProvider();
            BeanUtil.copyPropertiesIgnoreNull(providerDTO, treeServiceProvider);
            treeServiceProvider.setName(buildUserShowName(user));
//            Group group = treeService.getGroupInfo(user.getUserId());
//            Node[] nodes = group.nodes == null ? new Node[0] : group.nodes;
//            treeServiceProvider.setUnderNum(nodes.length);
//            treeServiceProvider.setTotalNum(group.totalNode);
            // 检查是否含有下级
            boolean hasChild = this.checkHasChild(providerDTO);
            treeServiceProvider.setHasChild(hasChild);
            treeServiceProvider.setUserId(providerDTO.getBisUserId());
            treeServiceProviderList.add(treeServiceProvider);
            return treeServiceProviderList;
        }
        String indexParentLink = user.getIndexParentLink();
        // 默认为当前用户
        if (targetUserId.equals(user.getUserId())
                || (StringUtil.isNotBlank(indexParentLink) && indexParentLink.contains(String.valueOf(targetUserId)))) {
            targetUserId = user.getUserId();
        }
        // 查询用户关联的服务商信息
        ServiceProviderDTO serviceProviderDTO = this.selectByBisUserId(targetUserId);
        if (Objects.isNull(serviceProviderDTO)) {
            return Collections.emptyList();
        }
        // 通过服务商id查询下级服务商信息
        return this.getTreeServiceProvidersById(serviceProviderDTO.getId());
    }

    @Override
    public List<TreeServiceProvider> selectChildStructureById(Long targetServiceProviderId, User user) {
        // 入参校验
        if (Objects.isNull(targetServiceProviderId) || Objects.isNull(user)) {
            return Collections.emptyList();
        }
        // 鉴权，默认为当前服务商
        ServiceProviderDTO providerDTO = serviceProviderMapper.selectById(targetServiceProviderId);
        if (Objects.isNull(providerDTO) || Objects.isNull(providerDTO.getBisUserId())) return Collections.emptyList();
        String indexParentLink = user.getIndexParentLink();
        Long targetUserId = providerDTO.getBisUserId();
        if (targetUserId.equals(user.getUserId())
                || (StringUtil.isNotBlank(indexParentLink) && indexParentLink.contains(String.valueOf(targetUserId)))) {
            ServiceProviderDTO dto = this.selectByBisUserId(user.getUserId());
            targetServiceProviderId = dto.getId();
        }
        return this.getTreeServiceProvidersById(targetServiceProviderId);
    }

    private List<TreeServiceProvider> getTreeServiceProvidersById(Long targetServiceProviderId) {
        if (Objects.isNull(targetServiceProviderId)) {
            return Collections.emptyList();
        }
        List<ServiceProviderDTO> serviceProviderDTOS = this.selectByParentId(targetServiceProviderId);
        if (CollectionUtils.isEmpty(serviceProviderDTOS)) {
            return Collections.emptyList();
        }
        Map<Long,TreeServiceProvider> userIdTreeServiceProviderMap =new HashMap<>();
        List<TreeServiceProvider> treeServiceProviders = new ArrayList<>(serviceProviderDTOS.size() + 1);
        for (ServiceProviderDTO dto : serviceProviderDTOS) {
            TreeServiceProvider tree = new TreeServiceProvider();
            BeanUtil.copyPropertiesIgnoreNull(dto, tree);
            // 检查是否含有下级
            boolean hasChild = this.checkHasChild(dto);
            tree.setHasChild(hasChild);
            tree.setUserId(dto.getBisUserId());
//            Group group = treeService.getGroupInfo(dto.getBisUserId());
//            Node[] nodes = group.nodes == null ? new Node[0] : group.nodes;
//            tree.setUnderNum(nodes.length);
//            tree.setTotalNum(group.totalNode);
            userIdTreeServiceProviderMap.put(dto.getBisUserId(),tree);
            treeServiceProviders.add(tree);
        }
        //填充账号和名称
        if(userIdTreeServiceProviderMap.size()>0){
            List<Long> userIds = new ArrayList<>(userIdTreeServiceProviderMap.keySet());
            List<User> byUserIdBatch = userService.getByUserIdBatch(userIds);
            for (User user : byUserIdBatch) {
                Long userId = user.getUserId();
                TreeServiceProvider dto = userIdTreeServiceProviderMap.get(userId);
                if(dto!=null){
                    dto.setName(buildUserShowName(user));
                }
            }
        }


        return treeServiceProviders;
    }

    @Override
    public List<ServiceProviderDTO> fuzzyQueryByName(User user, String condition) {
        if (Objects.isNull(user)) {
            return Collections.emptyList();
        }

        // 查询用户关联的服务商信息
        ServiceProviderDTO serviceProviderDTO = this.selectByBisUserIdEnable(user.getUserId());
        if (Objects.isNull(serviceProviderDTO)) {
            return Collections.emptyList();
        }

        String name = serviceProviderDTO.getName();
        Integer level = serviceProviderDTO.getLevel();
        // 初始化服务商信息
        List<ServiceProviderDTO> serviceProviderDTOList = new ArrayList<>();
        if (Objects.nonNull(name) && name.contains(condition)) {
            serviceProviderDTOList.add(serviceProviderDTO);
        }
        if (ProfitSharingConstant.Tier_3_Service_Provider.equals(level)) {
            // 三级服务商，无下级
            return serviceProviderDTOList;
        }

        List<ServiceProviderDTO> subProviderDTOList = serviceProviderMapper.selectByFuzzyNameEnable(condition, level);
        // 剔除非当前服务商下级的服务商
        Map<Long, ServiceProviderDTO> subUserMap = subProviderDTOList.stream().collect(Collectors.toMap(ServiceProviderDTO::getBisUserId, Function.identity(), (k, v) -> k));
        if(CollUtil.isEmpty(subUserMap)){
            return serviceProviderDTOList;
        }
        List<User> subUserList = userService.getByUserIdBatch(new ArrayList<>(subUserMap.keySet()));
        for (User subUser : subUserList) {
            String indexParentLink = subUser.getIndexParentLink();
            if (StringUtil.isNotBlank(indexParentLink) && !indexParentLink.contains(String.valueOf(user.getUserId()))) {
                ServiceProviderDTO providerDTO = subUserMap.get(subUser.getUserId());
                subProviderDTOList.remove(providerDTO);
            }
        }

        if (!CollectionUtils.isEmpty(subProviderDTOList)) {
            // 只取30个
            int end = Math.min(subProviderDTOList.size(), 30);
            serviceProviderDTOList.addAll(subProviderDTOList.subList(0, end));
        }

        return serviceProviderDTOList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(Long userId,List<ServiceProviderAddVO> editVOS, ServiceProviderDTO opsServiceProvider, List<String> errorMsgList) {
        long parentId = opsServiceProvider.getId();
        int opsLevel = opsServiceProvider.getLevel();
        int level = opsLevel + 1;
        //层次判定，处理上下级关系正确
        List<ServiceProviderAddVO> checkLevelCheckResultList = checkParamsByLevel(editVOS, opsServiceProvider, errorMsgList);
        //查询是否有重复设置
        List<ServiceProviderAddVO> checkParamsList = checkParamsByAdded(checkLevelCheckResultList, errorMsgList);
        // 判定设置值是否在区间内
        List<ServiceProviderAddVO> addList = checkSettingRangeByAdded (opsServiceProvider,checkParamsList, errorMsgList);
        Date date = DateTimeUtil.getUTCDate();
        Long belongServiceId = null;
        // 如果不是一级经销商，查询一级经销商的id
        if (level > 1) {
            ServiceProviderDTO serviceProviderDTO = selectTopServiceProvider(parentId);
            if (serviceProviderDTO == null) {
                log.error(CharSequenceUtil.format("无法查询到一级经销商,数据有误,请检查!,查询id为{}", parentId));
            } else {
                belongServiceId = serviceProviderDTO.getId();
            }
        }
        for (ServiceProviderAddVO addVO : addList) {
            String currency = addVO.getCurrency();
            if (StrUtil.isBlankIfStr(currency)) {
                currency = ProfitSharingConstant.CURRENCY_TYPE_CNY;
            }
            Long bisUserId = addVO.getBisUserId();
            User byUserId = userService.getByUserId(bisUserId);
            //如果用户不是经销商，不处理
            if (!UserConstant.ACCOUNT_AGENT.equals(byUserId.getUserType()) && !UserConstant.ACCOUNT_CLIENT.equals(byUserId.getUserType())) {
                errorMsgList.add(CharSequenceUtil.format("用户【{}】不为经销商，无法添加为服务商！", byUserId.getName()));
                continue;
            }
            Long serviceProviderId = accountAndServiceProviderHandle(level, opsServiceProvider, date, addVO, currency, bisUserId);
            //添加分账配置
            if (level == 1) {
                belongServiceId = serviceProviderId;
            }
            profitSharingConfigHandle(level, date, belongServiceId, addVO, serviceProviderId, parentId);
            //更新角色为服务商角色
            userService.updateUserTypeToServiceProvider(bisUserId);


        }
    }

    /**
     * 参数检查，是否已经配置过
     *
     * @param params       编辑参数
     * @param errorMsgList 错误信息
     * @return 可添加的服务商列表
     */
    private List<ServiceProviderAddVO> checkParamsByAdded(List<ServiceProviderAddVO> params, List<String> errorMsgList) {
        List<ServiceProviderAddVO> result = new ArrayList<>();
        if (CollUtil.isEmpty(params)) {
            return result;
        }
        List<Long> bisUserIds = new ArrayList<>();
        Map<Long, String> idNameMap = new HashMap<>();
        for (ServiceProviderAddVO vo : params) {
            bisUserIds.add(vo.getBisUserId());
            idNameMap.put(vo.getBisUserId(), vo.getName());
        }
        //查询配置过的用户
        List<ProfitSharingConfigDTO> list = profitSharingConfigService.selectConfigByBisUserIds(bisUserIds);
        List<Long> errorList = new ArrayList<>();
        if (CollUtil.isEmpty(list)) {
            result.addAll(params);
            return result;
        } else {
            for (ProfitSharingConfigDTO dto : list) {
                //如果已经有配置记录,记录错误日志
                // todo 待定
//                if (bisUserIds.contains(dto.getBisUserId())) {
//                    Long serviceProviderId = dto.getEntId();
//                    String userName = idNameMap.get(dto.getBisUserId());
//                    ServiceProviderDTO parentDTO = selectParentById(serviceProviderId);
//                    String parentName = parentDTO.getName();
//                    errorMsgList.add(CharSequenceUtil.format("服务商【{}】已经存在分账配置，请联系该服务商的直属上级服务商【{}】", userName, parentName));
//                    errorList.add(dto.getBisUserId());
//                    break;
//                }
            }
        }
        for (ServiceProviderAddVO vo : params) {
            if (!errorList.contains(vo.getBisUserId())) {
                result.add(vo);
            }
        }
        return result;
    }

    private List<ServiceProviderAddVO> checkSettingRangeByAdded(ServiceProviderDTO opsServiceProvider,List<ServiceProviderAddVO> params, List<String> errorMsgList) {
        List<ServiceProviderAddVO> result = new ArrayList<>();
        if (CollUtil.isEmpty(params)) {
            return result;
        }
        Long userId =opsServiceProvider.getBisUserId();

        for (ServiceProviderAddVO param : params) {
            Long targetUserId = param.getBisUserId();
            // 需要编辑的服务商
            ServiceProviderDTO targetServiceProviderDTO = selectByBisUserIdEnable(targetUserId);
            ServiceProviderDTO parentServiceProviderDTO = null;
            if(targetServiceProviderDTO !=null){
                // 需要编辑的服务商的上级
                Long parentId = targetServiceProviderDTO.getParentId();
                parentServiceProviderDTO = selectById(parentId);
                Long bisUserId = parentServiceProviderDTO.getBisUserId();
                if(!Objects.equals(userId, UserConstant.SUPER_ADMIN_NUM) && !Objects.equals(userId, bisUserId)){
                    errorMsgList.add(CharSequenceUtil.format("设置的用户id：{} 对应的服务商上级的用户id【{}】跟当前登录用户id【{}】不一致",
                            targetUserId,bisUserId,userId));
                    continue;
                }
            }
            ProfitSharingSettingDTO settingRange = settingRangeHandlerByAdd(opsServiceProvider, targetUserId);
            BigDecimal minDeviceServiceProportion = settingRange.getMinDeviceServiceProportion();
            BigDecimal maxDeviceServiceProportion = settingRange.getMaxDeviceServiceProportion();
            BigDecimal deviceServiceProportion = param.getDeviceServiceProportion();
            if(deviceServiceProportion.compareTo(minDeviceServiceProportion) < 0
                    || deviceServiceProportion.compareTo(maxDeviceServiceProportion) > 0 ){
                errorMsgList.add(CharSequenceUtil.format("服务商【{}】中，设备服务类只能设置范围为：{} 到 {}，当前设置值为：{}",
                        param.getName(), minDeviceServiceProportion,maxDeviceServiceProportion,deviceServiceProportion));
                continue;
            }

            BigDecimal minSoftwareServiceProportion = settingRange.getMinSoftwareServiceProportion();
            BigDecimal maxSoftwareServiceProportion = settingRange.getMaxSoftwareServiceProportion();
            BigDecimal softwareServiceProportion = param.getSoftwareServiceProportion();
            if(softwareServiceProportion.compareTo(minSoftwareServiceProportion) < 0
                    || softwareServiceProportion.compareTo(maxSoftwareServiceProportion) > 0 ){
                errorMsgList.add(CharSequenceUtil.format("服务商【{}】中，软件服务类只能设置范围为：{} 到 {}，当前设置值为：{}",
                        param.getName(), minSoftwareServiceProportion,maxSoftwareServiceProportion,softwareServiceProportion));
                continue;
            }

            BigDecimal minDeviceActiveProportion = settingRange.getMinDeviceActiveProportion();
            BigDecimal maxDeviceActiveProportion = settingRange.getMaxDeviceActiveProportion();
            BigDecimal deviceActiveProportion = param.getDeviceActiveProportion();
            if(deviceActiveProportion.compareTo(minDeviceActiveProportion) < 0
                    || deviceActiveProportion.compareTo(maxDeviceActiveProportion) > 0 ){
                errorMsgList.add(CharSequenceUtil.format("服务商【{}】中，设备激活类只能设置范围为：{} 到 {}，当前设置值为：{}",
                        param.getName(), minDeviceActiveProportion,maxDeviceActiveProportion,deviceActiveProportion));
                continue;
            }
            result.add(param);
        }
        return result;
    }

    /**
     * 层次判定
     * @param params 参数
     * @param opsServiceProvider 当前服务商
     * @param errorMsgList 错误列表
     * @return
     */
    private List<ServiceProviderAddVO> checkParamsByLevel(List<ServiceProviderAddVO> params, ServiceProviderDTO opsServiceProvider, List<String> errorMsgList) {
        List<ServiceProviderAddVO> result = new ArrayList<>();
        Long opsUserId = opsServiceProvider.getBisUserId();
        Integer level = opsServiceProvider.getLevel();
        Integer targetLevel = level + 1;
        List<Long> removeList = new ArrayList<>();
        List<Long> bisUserIds = new ArrayList<>();
        for (ServiceProviderAddVO vo : params) {
            bisUserIds.add(vo.getBisUserId());
        }
        //参数中有上下级关系的
        for (ServiceProviderAddVO addVO : params) {
            Long bisUserId = addVO.getBisUserId();
            if (removeList.contains(bisUserId)) {
                continue;
            }
            User byUserId = userService.getByUserId(bisUserId);
            String parentLink = byUserId.getIndexParentLink();
            //获取上级的用户id列表，区间为：当前服务商到本人直属上级
            List<Long> longs = rangeByParent(parentLink, opsUserId, bisUserId);
            boolean checkNext = true;
            //判定当前的有没有上下级关系
            for (Long item : longs) {
                if (bisUserIds.contains(item)) {
                    User itemUser = userService.getByUserId(item);
                    removeList.add(item);
                    removeList.add(bisUserId);
                    String errorMsg = CharSequenceUtil.format("【{}】与【{}】存在上下级关系，无法设置成同级别的服务商！", itemUser.getName(), byUserId.getName());
                    errorMsgList.add(errorMsg);
                    checkNext = false;
                }
            }
            //判定上级（到当前用户）是否已经被设置过服务商
            if (checkNext && CollUtil.isNotEmpty(longs)) {
                List<ServiceProviderDTO> dtos = serviceProviderMapper.selectByBisUserIds(longs);
                List<ServiceProviderDTO> validateDtos = new ArrayList<>();
                for (ServiceProviderDTO dto : dtos) {
                    //如果停用和删除的不做判定
                    if (ProfitSharingConstant.SERVICE_PROVIDER_STATUS_ENABLE.equals(dto.getStatus())) {
                        validateDtos.add(dto);
                    }
                }
                if (CollUtil.isNotEmpty(validateDtos)) {
                    removeList.add(bisUserId);
                    String name = validateDtos.get(0).getName();
                    Integer level1 = validateDtos.get(0).getLevel();
                    String errorMsg = CharSequenceUtil.format("{}【{}】的上级【{}】已经配置成{}，无法配置！",
                            getServiceProviderLevelStr(targetLevel), byUserId.getName(), name, getServiceProviderLevelStr(level1));
                    errorMsgList.add(errorMsg);
                    checkNext = false;
                }
            }
            //判定子级是否已经被设置过服务商
            if (checkNext) {
                List<Long> allChildId = userService.getAllChildId(bisUserId);
                allChildId.remove(bisUserId);
                if (CollUtil.isNotEmpty(allChildId)) {
                    List<ServiceProviderDTO> dtos = serviceProviderMapper.selectByBisUserIds(allChildId);
                    List<ServiceProviderDTO> validateDtos = new ArrayList<>();
                    for (ServiceProviderDTO dto : dtos) {
                        //如果停用和删除的不做判定
                        if (ProfitSharingConstant.SERVICE_PROVIDER_STATUS_ENABLE.equals(dto.getStatus())) {
                            validateDtos.add(dto);
                        }
                    }
                    if (CollUtil.isNotEmpty(validateDtos)) {
                        removeList.add(bisUserId);
                        String name = validateDtos.get(0).getName();
                        Integer level1 = validateDtos.get(0).getLevel();
                        String errorMsg = CharSequenceUtil.format("{}【{}】的下级【{}】已经配置成{}，无法配置！",
                                getServiceProviderLevelStr(targetLevel), byUserId.getName(), name, getServiceProviderLevelStr(level1));
                        errorMsgList.add(errorMsg);
                    }
                }

            }
            //判定下级是否已经设置过服务商
        }

        for (ServiceProviderAddVO vo : params) {
            if (!removeList.contains(vo.getBisUserId())) {
                result.add(vo);
            }
        }
        return result;
    }

    private String getServiceProviderLevelStr(int level) {
        if (0 == level) {
            return "平台服务商";
        }
        if (1 == level) {
            return "一级服务商";
        }
        if (2 == level) {
            return "二级服务商";
        }
        if (3 == level) {
            return "三级服务商";
        }
        return "未知等级级服务商";
    }

    private List<Long> rangeByParent(String parentLink, Long opsUserId, Long userId) {
        List<Long> result = new ArrayList<>();
        String s = opsUserId.toString();
        String substring = parentLink.substring(parentLink.indexOf(s) + s.length());
        String[] parentSplit = substring.split("\\.");
        for (String item : parentSplit) {
            if (CharSequenceUtil.isBlank(item)) {
                continue;
            }
            long l = Long.parseLong(item);
            if (l != userId) {
                result.add(l);
            }
        }
        return result;
    }

    /**
     * 账号和服务商处理
     *
     * @param level     服务商级别
     * @param parentServiceProvider  上级服务商
     * @param date      创建时间
     * @param addVO    编辑对象
     * @param currency  币种
     * @param bisUserId b端id
     * @return 新增服务商的id
     */
    private Long accountAndServiceProviderHandle(int level, ServiceProviderDTO parentServiceProvider, Date date, ServiceProviderAddVO addVO, String currency, Long bisUserId) {
        Long serviceProviderId = null;
        //添加服务商
        ServiceProviderDTO exist = serviceProviderMapper.selectByBisUserIdWithDelete(bisUserId);
        long parentId = parentServiceProvider.getId();
        if (exist != null) {
            serviceProviderMapper.updateEnableByBisUserId(bisUserId, parentId, level, date);
            serviceProviderId = exist.getId();
        } else {
            ServiceProvider serviceProvider = toServiceProvider(addVO, level, parentId, date);
            serviceProviderId = snowflakeId();
            serviceProvider.setId(serviceProviderId);
            serviceProviderMapper.insert(serviceProvider);
            exist = new ServiceProviderDTO();
            BeanUtil.copyPropertiesIgnoreNull(serviceProvider,exist);
        }
        //添加账号
        List<AccountInfoDTO> accountInfos = accountInfoMapper.selectByServiceProviderIdAndCurrency(serviceProviderId, currency);
        if (CollUtil.isEmpty(accountInfos)) {
            // 新增可用账户
            AccountInfo accountInfo = toAccountInfo(addVO, serviceProviderId, date,ProfitSharingConstant.ACCOUNT_TYPE_ENABLE, bisUserId);
            accountInfoMapper.insert(accountInfo);
            // 新增冻结账户
            AccountInfo blockedAccount = toAccountInfo(addVO, serviceProviderId, date,ProfitSharingConstant.ACCOUNT_TYPE_FROZEN, bisUserId);
            accountInfoMapper.insert(blockedAccount);
        }
        //发送新增服务商的通知到client模块
        ServiceProviderHandleMsgDTO handleMsgDTO= new ServiceProviderHandleMsgDTO();
        handleMsgDTO.setBusinessType(ServiceProviderConstant.MQ_MSG_BIS_TYPE_ADD);
        handleMsgDTO.setCurrent(exist);
        //根据父级的id，填充服务商信息
        List<ServiceProviderDTO> linkByIdWithoutPlatform = getLinkByIdWithoutPlatform(parentServiceProvider.getId());
        if(CollUtil.isNotEmpty(linkByIdWithoutPlatform)){
            int size = linkByIdWithoutPlatform.size();
            if(size ==  1){
                handleMsgDTO.setLevelOne(linkByIdWithoutPlatform.get(0));
                handleMsgDTO.setLevelTwo(ObjectUtil.clone(exist));
            }else if(size == 2){
                handleMsgDTO.setLevelOne(linkByIdWithoutPlatform.get(0));
                handleMsgDTO.setLevelTwo(linkByIdWithoutPlatform.get(1));
                handleMsgDTO.setLevelThree(ObjectUtil.clone(exist));
            }
        }else {
            handleMsgDTO.setLevelOne(ObjectUtil.clone(exist));
        }
        String msg = JSON.toJSONString(handleMsgDTO);
        //发送消息
        mQProducer.sendServiceProviderMsg(RocketMQConstant.TOPIC_CLIENT_SERVICE_PROVIDER,msg);
        return serviceProviderId;
    }

    private List<ServiceProviderDTO> getLinkByIdWithoutPlatform (Long serviceProviderId){
        List<ServiceProviderDTO> list = new ArrayList<>();
        getLinkList(serviceProviderId, list,true);
        list.sort(Comparator.comparingInt(ServiceProviderDTO::getLevel));
        return list;
    }

    private void getLinkList(Long id, List<ServiceProviderDTO> output,boolean skipPlatform) {
        ServiceProviderDTO serviceProviderDTO = selectById(id);
        if(serviceProviderDTO == null){
            return;
        }

        if (skipPlatform && ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID.equals(serviceProviderDTO.getId())) {
            return;
        }
        output.add(serviceProviderDTO);
        getLinkList(serviceProviderDTO.getParentId(), output,skipPlatform);
    }
    /**
     * 分账配置处理
     *
     * @param level             服务商基本
     * @param date              添加时间
     * @param belongServiceId   所属链路
     * @param addVO            编辑对象
     * @param serviceProviderId 服务商id
     */
    private void profitSharingConfigHandle(int level, Date date, Long belongServiceId, ServiceProviderAddVO addVO, Long entId, Long parentEntId) {
        //记录分账修改日志
        String detail = "";
        String entName = addVO.getName();
        List<ProfitSharingConfigDTO> profitSharingConfigDTOS = profitSharingConfigMapper.selectByServiceProviderId(entId);
        if (CollUtil.isNotEmpty(profitSharingConfigDTOS)) {
            for (ProfitSharingConfigDTO profitSharingConfigDTO : profitSharingConfigDTOS) {
                // 更新占比
                if(PackClassfyEnum.DEVICE_SERVICE.getType().equals(profitSharingConfigDTO.getPackClassify())){
                    profitSharingConfigMapper.updateProportionById(addVO.getDeviceServiceProportion(), date, profitSharingConfigDTO.getId());
                    //记录版本信息，后续分账用
                    profitSharingVersionHandle(date, entId,
                            entName, parentEntId, level,
                            belongServiceId, addVO.getDeviceServiceProportion(),ProfitSharingConstant.TYPE_SERVICE,PackClassfyEnum.DEVICE_SERVICE);
                }
                if(PackClassfyEnum.SOFTWARE_SERVICE.getType().equals(profitSharingConfigDTO.getPackClassify())){
                    profitSharingConfigMapper.updateProportionById(addVO.getSoftwareServiceProportion(), date, profitSharingConfigDTO.getId());
                    //记录版本信息，后续分账用
                    profitSharingVersionHandle(date, entId,
                            entName, parentEntId, level,
                            belongServiceId, addVO.getSoftwareServiceProportion(),ProfitSharingConstant.TYPE_SERVICE,PackClassfyEnum.SOFTWARE_SERVICE);
                }
                if(PackClassfyEnum.DEVICE_ACTIVE.getType().equals(profitSharingConfigDTO.getPackClassify())){
                    profitSharingConfigMapper.updateProportionById(addVO.getDeviceActiveProportion(), date, profitSharingConfigDTO.getId());
                    //记录版本信息，后续分账用
                    profitSharingVersionHandle(date, entId,
                            entName, parentEntId, level,
                            belongServiceId, addVO.getDeviceActiveProportion(), ProfitSharingConstant.TYPE_SERVICE,PackClassfyEnum.DEVICE_ACTIVE);
                }
            }

            detail = JSON.toJSONString(addVO);
        } else {
            // 设备服务类
            ProfitSharingConfig config = toProfitSharingConfig(addVO.getBisUserId(),addVO.getDeviceServiceProportion(),
                    entId, belongServiceId, date,PackClassfyEnum.DEVICE_SERVICE);
            profitSharingConfigMapper.insert(config);
            profitSharingVersionHandle(config.getCreateTime(), config.getEntId(),
                    entName, parentEntId, level,
                    config.getBelongServiceId(), config.getProportion(), config.getType(),PackClassfyEnum.DEVICE_SERVICE);
            // 软件服务类
            ProfitSharingConfig config1 = toProfitSharingConfig(addVO.getBisUserId(),addVO.getSoftwareServiceProportion(),
                    entId, belongServiceId, date,PackClassfyEnum.SOFTWARE_SERVICE);
            profitSharingConfigMapper.insert(config1);
            profitSharingVersionHandle(config1.getCreateTime(), config1.getEntId(),
                    entName, parentEntId, level,
                    config1.getBelongServiceId(), config1.getProportion(), config1.getType(),PackClassfyEnum.SOFTWARE_SERVICE);
            // 设备激活类
            ProfitSharingConfig config2 = toProfitSharingConfig(addVO.getBisUserId(),addVO.getDeviceActiveProportion(),
                    entId, belongServiceId, date,PackClassfyEnum.DEVICE_ACTIVE);
            profitSharingConfigMapper.insert(config2);
            profitSharingVersionHandle(config2.getCreateTime(), config2.getEntId(),
                    entName, parentEntId, level,
                    config2.getBelongServiceId(), config2.getProportion(), config2.getType(),PackClassfyEnum.DEVICE_ACTIVE);

            detail = JSON.toJSONString(addVO);
        }
        ProfitSharingConfigLog profitSharingConfigLog = toProfitSharingConfigLog(entId, detail, ProfitSharingConstant.PROFIT_SHARING_CONFIG_CHANGE_TYPE_UPDATE, date);
        profitSharingConfigLogMapper.insert(profitSharingConfigLog);
        //如果是1级经销商，需要创建平台的配置
        if (level == 1) {
            // 设备服务类
            ProfitSharingConfig platformConfig = new ProfitSharingConfig();
            platformConfig.setId(snowflakeId());
//            platformConfig.setBisUserId(ProfitSharingConstant.CONFIG_DEFAULT_BIS_USER_ID);
            platformConfig.setProportion(BigDecimal.valueOf(100));
            platformConfig.setEntId(ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID);
            platformConfig.setType(ProfitSharingConstant.TYPE_PLATFORM);
            platformConfig.setBelongServiceId(entId);
            platformConfig.setCreateTime(date);
            platformConfig.setUpdateTime(date);
            platformConfig.setPackClassify(PackClassfyEnum.DEVICE_SERVICE.getType());
            profitSharingConfigMapper.insert(platformConfig);
            //记录版本信息，后续分账用
            profitSharingVersionHandle(platformConfig.getCreateTime(), platformConfig.getEntId(),
                    "swd", -1L, 0,
                    platformConfig.getBelongServiceId(), platformConfig.getProportion(), platformConfig.getType(),PackClassfyEnum.DEVICE_SERVICE);
            // 软件服务类
            ProfitSharingConfig platformConfig1 = new ProfitSharingConfig();
            platformConfig1.setId(snowflakeId());
//            platformConfig1.setBisUserId(ProfitSharingConstant.CONFIG_DEFAULT_BIS_USER_ID);
            platformConfig1.setProportion(BigDecimal.valueOf(100));
            platformConfig1.setEntId(ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID);
            platformConfig1.setType(ProfitSharingConstant.TYPE_PLATFORM);
            platformConfig1.setBelongServiceId(entId);
            platformConfig1.setCreateTime(date);
            platformConfig1.setUpdateTime(date);
            platformConfig1.setPackClassify(PackClassfyEnum.SOFTWARE_SERVICE.getType());
            profitSharingConfigMapper.insert(platformConfig1);
            //记录版本信息，后续分账用
            profitSharingVersionHandle(platformConfig.getCreateTime(), platformConfig.getEntId(),
                    "swd", -1L, 0,
                    platformConfig.getBelongServiceId(), platformConfig.getProportion(), platformConfig.getType(),PackClassfyEnum.SOFTWARE_SERVICE);
            // 设备激活类
            ProfitSharingConfig platformConfig2 = new ProfitSharingConfig();
            platformConfig2.setId(snowflakeId());
//            platformConfig2.setBisUserId(ProfitSharingConstant.CONFIG_DEFAULT_BIS_USER_ID);
            platformConfig2.setProportion(BigDecimal.valueOf(100));
            platformConfig2.setEntId(ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID);
            platformConfig2.setType(ProfitSharingConstant.TYPE_PLATFORM);
            platformConfig2.setBelongServiceId(entId);
            platformConfig2.setCreateTime(date);
            platformConfig2.setUpdateTime(date);
            platformConfig2.setPackClassify(PackClassfyEnum.DEVICE_SERVICE.getType());
            profitSharingConfigMapper.insert(platformConfig2);
            //记录版本信息，后续分账用
            profitSharingVersionHandle(platformConfig.getCreateTime(), platformConfig.getEntId(),
                    "swd", -1L, 0,
                    platformConfig.getBelongServiceId(), platformConfig.getProportion(), platformConfig.getType(),PackClassfyEnum.DEVICE_ACTIVE);

        }
    }

    private void profitSharingVersionHandle(Date date, Long entId, String entName, Long parentEntId,
                                            int level, Long belongServiceId, BigDecimal proportion, int type,PackClassfyEnum packClassifyEnum) {
        ProfitSharingConfigVersion version = new ProfitSharingConfigVersion();
        version.setId(snowflakeId());
        version.setType(type);
        version.setLevel(level);
        version.setBelongServiceId(belongServiceId);
        version.setEntId(entId);
        version.setEntName(entName);
        version.setParentEntId(parentEntId);
        version.setProportion(proportion);
        version.setPackClassify(packClassifyEnum.getType());
        version.setCreateTime(date);
        version.setUpdateTime(date);
        profitSharingConfigVersionMapper.insert(version);
    }

    private AccountInfo toAccountInfo(ServiceProviderAddVO addVO, long serviceProviderId, Date date,int accountType,Long bisUserId) {
        AccountInfo accountInfo = new AccountInfo();
//        accountInfo.setId(snowflakeId());
        accountInfo.setEntId(serviceProviderId);
        accountInfo.setName(addVO.getName());
        accountInfo.setBalance(BigDecimal.valueOf(0));
//        accountInfo.setBisUserId(bisUserId);
        String currency = addVO.getCurrency();
        if (StrUtil.isBlankIfStr(currency)) {
            currency = ProfitSharingConstant.CURRENCY_TYPE_CNY;
        }
        accountInfo.setCurrency(currency);
        accountInfo.setStatus(ProfitSharingConstant.ACCOUNT_STATUS_ENABLE);
        accountInfo.setAccountType(accountType);
//        accountInfo.setCreateTime(date);
//        accountInfo.setUpdateTime(date);
        return accountInfo;
    }

    private ServiceProvider toServiceProvider(ServiceProviderAddVO addVO, int level, long parentId, Date date) {
        ServiceProvider serviceProvider = new ServiceProvider();
        serviceProvider.setBisUserId(addVO.getBisUserId());
        serviceProvider.setName(addVO.getName());
        serviceProvider.setLevel(level);
        serviceProvider.setParentId(parentId);
        serviceProvider.setStatus(ProfitSharingConstant.ACCOUNT_STATUS_ENABLE);
        serviceProvider.setType(ProfitSharingConstant.TYPE_SERVICE);
        serviceProvider.setAccruingAmountUsd(BigDecimal.valueOf(0));
        serviceProvider.setAccruingAmountCny(BigDecimal.valueOf(0));
        serviceProvider.setCreateTime(date);
        serviceProvider.setUpdateTime(date);
        return serviceProvider;
    }

    private ProfitSharingConfig toProfitSharingConfig(Long userId,BigDecimal proportion, long entId, Long belongServiceId, Date date,PackClassfyEnum packClassifyEnum) {
        ProfitSharingConfig config = new ProfitSharingConfig();
        config.setId(snowflakeId());
//        config.setBisUserId(userId);
        config.setProportion(proportion);
        config.setEntId(entId);
        config.setType(ProfitSharingConstant.TYPE_SERVICE);
        config.setBelongServiceId(belongServiceId);
        config.setPackClassify(packClassifyEnum.getType());
        config.setCreateTime(date);
        config.setUpdateTime(date);
        return config;
    }

    private ProfitSharingConfigLog toProfitSharingConfigLog(Long entId, String detail, int type, Date date) {
        ProfitSharingConfigLog log = new ProfitSharingConfigLog();
        log.setId(snowflakeId());
        log.setEntId(entId);
        log.setType(type);
        log.setUpdateTime(date);
        log.setCreateTime(date);
        log.setDetail(detail);
        return log;
    }

    @Override
    public ServiceProviderDTO getServiceProviderByImei(String imei) {
        CarDto byImei = carService.getByImei(imei);
        if (byImei == null) {
            return null;
        }
        //获取用户
        Long entId = byImei.getEntId();
        //获取到上级的连接
        String indexParentLinkStr = userService.getIndexParentLinkStr(entId);
        //分割字段得出所有用户id
        List<ServiceProviderDTO> dtoList = getServiceProviderListByBisUserParentLink(indexParentLinkStr);
        if (CollUtil.isEmpty(dtoList)) {
            return null;
        }
        return dtoList.get(0);

    }

    @Override
    public List<Long> getServiceProviderSubordinate(Long userId) {
        List<Long> output = new ArrayList<>();
        output.add(userId);
        getServiceProviderSub(userId,output);
        return output;
    }

    private void getServiceProviderSub(Long serviceProviderId ,List<Long> output){
        List<ServiceProviderDTO> serviceProviderDTOS = serviceProviderMapper.selectByParentId(serviceProviderId);
        if(CollUtil.isEmpty(serviceProviderDTOS)){
            return;
        }
        //如果查询出来的是3级服务商，不需要再往下查询
        if(serviceProviderDTOS.get(0).getLevel() == 3 ){
            serviceProviderDTOS.forEach(e->{
                output.add(e.getId());
            });
            return;
        }
        for(ServiceProviderDTO dto : serviceProviderDTOS){
            output.add(dto.getId());
            getServiceProviderSub(dto.getId(),output);
        }
    }

    @Override
    public int addServiceProviderTotalBalance(List<ServiceProviderProfitDO> serviceProviderProfitDOs, String currency) {
        // 入参校验
        if (CollectionUtils.isEmpty(serviceProviderProfitDOs) || Boolean.FALSE.equals(ValidatorUtils.isValidCurrency(currency))) {
            return -1;
        }
        int alter = 0;
        for (ServiceProviderProfitDO profitDO : serviceProviderProfitDOs) {
            BigDecimal profit = profitDO.getProfit();
            Long serviceProviderId = profitDO.getServiceProviderId();
            int update = this.updateServiceProviderAccruingAmount(serviceProviderId, profit, currency);
            alter += update;
        }
        return alter;
    }

    @Override
    public int updateServiceProviderAccruingAmount(Long serviceProviderId, BigDecimal profit, String currency) {
        if (Objects.isNull(serviceProviderId) || Objects.isNull(profit)) {
            return -1;
        }
        Date utcDate = DateTimeUtil.getUTCDate();
        if (CurrencyEnum.CNY.getCurrency().equals(currency)) {
            return serviceProviderMapper.updateServiceProviderAccruingAmountCNY(serviceProviderId, profit, utcDate);
        } else if (CurrencyEnum.USD.getCurrency().equals(currency)) {
            return serviceProviderMapper.updateServiceProviderAccruingAmountUSD(serviceProviderId, profit, utcDate);
        }
        return -1;
    }

    @Override
    public ServiceProviderDTO selectParentById(Long serviceProviderId) {
        return serviceProviderMapper.selectParentById(serviceProviderId);
    }

    @Override
    public void updateVoiceShowType(Long id, int voiceShowType){
        ServiceProviderDTO dto = serviceProviderMapper.selectById(id);
        if(dto == null){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Date updateTime = DateTimeUtil.getUTCDate();
        serviceProviderMapper.updateVoiceShowType(id,voiceShowType,updateTime);
    }

    /**
     * 根据carId集合查询用户信息
     * @param carIds
     * @return
     */
    public List<ServiceProvider> getServiceProviderInfoByCarIds(List<Long> carIds){
        return serviceProviderMapper.getServiceProviderInfoByCarIds(carIds);
    }

    @Override
    public PageVO<AccountChangeRecordsVO> getAccountChangeRecords(AccountChangeRecordsDTO accountChangeRecordsDTO) {
        PageVO<AccountChangeRecordsVO> pageVO = new PageVO<>();
        List<AccountChangeRecordsVO> accountChangeRecords = serviceProviderMapper.getAccountChangeRecords(accountChangeRecordsDTO);
        Long total = serviceProviderMapper.countAccountChangeRecords(accountChangeRecordsDTO);
        pageVO.setTotal(total);
        pageVO.setData(accountChangeRecords);
        return pageVO;
    }

    @Override
    public ServiceProvider getServiceProviderInfoByCarId(Long carId) {
        CarDto byCarId = carService.getByCarId(carId);
        if(byCarId == null){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        User byUserId = userService.getByUserId(byCarId.getUserId());
        if(byUserId == null){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        String parentLink = byUserId.getIndexParentLink();
        String[] parentSplit = parentLink.split("\\.");
        List<Long> result = new ArrayList<>();
        for (String item : parentSplit) {
            if (CharSequenceUtil.isBlank(item)) {
                continue;
            }
            result.add(Long.parseLong(item));
        }
        List<ServiceProviderDTO> dtos = serviceProviderMapper.selectByBisUserIds(result);
        if(CollUtil.isNotEmpty(dtos)){
            ServiceProviderDTO serviceProviderDTO = dtos.get(0);
            return BeanUtil.copyToEntity(serviceProviderDTO,ServiceProvider.class);
        }
        return null;
    }

    @Override
    public int updateServiceProviderNameByBisUserId(Long bisUserId,String name) {
        return serviceProviderMapper.updateServiceProviderNameByBisUserId(bisUserId,name);
    }


    @Override
    public List<ServiceProviderCarInfo> getServiceProviderAndCarInfoByCarIds(List<Long> carIds) {

        List<ServiceProviderCarInfo> list = this.getServiceProviderCarInfoList(carIds);

        List<ServiceProviderCarInfo> res = new ArrayList<>();
        list.stream().forEach(car->{
            // 通过carId获取服务商信息,如果服务商信息为null，则为经销商，查询上级服务商
            ServiceProvider serviceProvider = serviceProviderMapper.getServiceProviderInfoByCarId(car.getCarId());
            if (Objects.isNull(serviceProvider)){
                if(!Objects.isNull(car)){
                    String[] userIds = car.getParentLink().split("\\.");
                    for (int i = 1; i < userIds.length; i++) {
                        String userId = userIds[i];
                        ServiceProviderDTO parentServiceInfoDTO = serviceProviderMapper.selectByBisUserId(Long.valueOf(userId));
                        if(!Objects.isNull(parentServiceInfoDTO)){
                            ServiceProvider parentServiceInfo = new ServiceProvider();
                            BeanUtils.copyProperties(parentServiceInfoDTO,parentServiceInfo);
                            serviceProvider = parentServiceInfo;
                            break;
                        }
                    }
                }
            }
            if (!Objects.isNull(serviceProvider)){
                MachineTypeDto byMachineTypeId = machineTypeService.getByMachineTypeId(Integer.valueOf(car.getMachineType()));
                ServiceProviderCarInfo serviceProviderCarInfo = new ServiceProviderCarInfo();
                serviceProviderCarInfo.setCarId(car.getCarId());
                serviceProviderCarInfo.setName(car.getName());
                serviceProviderCarInfo.setImei(car.getImei());
                serviceProviderCarInfo.setBisUserId(serviceProvider.getBisUserId());
                serviceProviderCarInfo.setMachineType(car.getMachineType());
                serviceProviderCarInfo.setMachineTypeName(byMachineTypeId.getMachineTypeName());
                serviceProviderCarInfo.setUserName(car.getUserName());
                serviceProviderCarInfo.setId(serviceProvider.getId());
                res.add(serviceProviderCarInfo);
            }
        });
        return res;
    }

    private List<ServiceProviderCarInfo> getServiceProviderCarInfoList(List<Long> carIds) {
        List<ServiceProviderCarInfo> list = new ArrayList<>();
        List<CarDto> carDtoList = carService.getBaseByCarIds(carIds);
        for (CarDto dto : carDtoList) {
            ServiceProviderCarInfo carInfo  = new ServiceProviderCarInfo();
            carInfo.setCarId(dto.getCarId());
            carInfo.setImei(dto.getImei());
            carInfo.setMachineType(String.valueOf(dto.getMachineType()));
            User user = userService.getByUserId(dto.getUserId());
            carInfo.setBisUserId(user.getUserId());
            carInfo.setUserName(user.getUserName());
            carInfo.setName(user.getName());
            carInfo.setParentLink(user.getParentLink());
            list.add(carInfo);
        }
        return list;
    }

    @Override
    public ProfitSharingSettingDTO getSettingRangeByServiceProviderId(Long opsUserId, Long targetServiceProviderId){
        // 需要编辑的服务商
        ServiceProviderDTO targetServiceProviderDTO = selectByIdEnable(targetServiceProviderId);
        ServiceProviderDTO parentServiceProviderDTO = null;
        if(targetServiceProviderDTO !=null){
            // 需要编辑的服务商的上级
            Long parentId = targetServiceProviderDTO.getParentId();
            parentServiceProviderDTO = selectById(parentId);
            Long bisUserId = parentServiceProviderDTO.getBisUserId();
            if(!Objects.equals(opsUserId, UserConstant.SUPER_ADMIN_NUM) && !Objects.equals(opsUserId, bisUserId)){
                log.error("设置的服务商id：{} 对应的服务商上级的用户id【{}】跟当前登录用户id【{}】不一致",targetServiceProviderId,bisUserId,opsUserId);
                throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
            }
        }
        return settingRangeHandler(parentServiceProviderDTO,targetServiceProviderDTO);
    }
    @Override
    public ProfitSharingSettingDTO getSettingRange(Long userId, Long targetUserId){
        ServiceProviderDTO parentServiceProviderDTO = null;

        // 需要编辑的服务商,如果为空，为新增，上级为操作的用户
        ServiceProviderDTO targetServiceProviderDTO = selectByBisUserIdEnable(targetUserId);
        if(targetServiceProviderDTO !=null){
            // 需要编辑的服务商的上级
            Long parentId = targetServiceProviderDTO.getParentId();
            parentServiceProviderDTO = selectById(parentId);
            Long bisUserId = parentServiceProviderDTO.getBisUserId();
            if(!Objects.equals(userId, UserConstant.SUPER_ADMIN_NUM) && !Objects.equals(userId, bisUserId)){
                log.error("设置的用户id：{} 对应的服务商上级的用户id【{}】跟当前登录用户id【{}】不一致",targetUserId,bisUserId,userId);
                throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
            }
        }
        if(parentServiceProviderDTO ==null && !UserConstant.SUPER_ADMIN_NUM.equals(userId)){
            parentServiceProviderDTO = selectByBisUserId(userId);
        }

        return settingRangeHandler(parentServiceProviderDTO,targetServiceProviderDTO);
    }

    private ProfitSharingSettingDTO settingRangeHandlerByAdd(ServiceProviderDTO posServiceProviderDTO, Long targetUserId){
        ProfitSharingSettingDTO dto = new ProfitSharingSettingDTO();
        dto.setType(ProfitSharingConstant.TYPE_SERVICE);
//        dto.setBisUserId(targetUserId);
        // 上级服务商的配置
        List<ProfitSharingConfigDTO> profitSharingConfigDTO = profitSharingConfigService.selectConfigsByServiceProviderId(posServiceProviderDTO.getId());
        fillMaxConfigVal(posServiceProviderDTO,profitSharingConfigDTO, dto);
        fillMixConfigVal(Collections.emptyList(),dto);
        return dto;
    }

    private ProfitSharingSettingDTO settingRangeHandler(ServiceProviderDTO parentServiceProviderDTO, ServiceProviderDTO currentServiceProviderDTO){
        ProfitSharingSettingDTO dto = new ProfitSharingSettingDTO();
        //如果上级服务商没有，只能为新增的一级服务商。
        if(parentServiceProviderDTO == null){
            dto.setMaxProportion(BigDecimal.valueOf(100));
            dto.setMaxDeviceServiceProportion(BigDecimal.valueOf(100));
            dto.setMaxSoftwareServiceProportion(BigDecimal.valueOf(100));
            dto.setMaxDeviceActiveProportion(BigDecimal.valueOf(100));
            dto.setMinProportion(BigDecimal.ZERO);
            dto.setMinDeviceServiceProportion(BigDecimal.ZERO);
            dto.setMinDeviceActiveProportion(BigDecimal.ZERO);
            dto.setMinSoftwareServiceProportion(BigDecimal.ZERO);
            return dto;
        }

        // 上级服务商的配置
        List<ProfitSharingConfigDTO> profitSharingConfigDTO = profitSharingConfigService.selectConfigsByServiceProviderId(parentServiceProviderDTO.getId());
        fillMaxConfigVal(parentServiceProviderDTO,profitSharingConfigDTO, dto);
        //编辑服务商的下级服务商列表
        List<ServiceProviderDTO> childrenServiceProvider = new ArrayList<>();
        if(currentServiceProviderDTO != null){
            childrenServiceProvider = selectByParentId(currentServiceProviderDTO.getId());
        }
        fillMixConfigVal(childrenServiceProvider,dto);
        return dto;
    }
    private void fillMaxConfigVal(ServiceProviderDTO parentServiceProvider,List<ProfitSharingConfigDTO> profitSharingConfigDTO, ProfitSharingSettingDTO dto) {
        if(parentServiceProvider.getLevel()==0){
            dto.setMaxProportion(BigDecimal.valueOf(100));
            dto.setMaxDeviceServiceProportion(BigDecimal.valueOf(100));
            dto.setMaxSoftwareServiceProportion(BigDecimal.valueOf(100));
            dto.setMaxDeviceActiveProportion(BigDecimal.valueOf(100));
            return;
        }
        for (ProfitSharingConfigDTO sharingConfigDTO : profitSharingConfigDTO) {
            Integer packClassify = sharingConfigDTO.getPackClassify();
            if (Objects.equals(PackClassfyEnum.OTHER.getType(), packClassify)) {
                dto.setMaxProportion(sharingConfigDTO.getProportion());
            }
            if (Objects.equals(PackClassfyEnum.DEVICE_SERVICE.getType(), packClassify)) {
                dto.setMaxDeviceServiceProportion(sharingConfigDTO.getProportion());
            }
            if (Objects.equals(PackClassfyEnum.SOFTWARE_SERVICE.getType(), packClassify)) {
                dto.setMaxSoftwareServiceProportion(sharingConfigDTO.getProportion());
            }
            if (Objects.equals(PackClassfyEnum.DEVICE_ACTIVE.getType(), packClassify)) {
                dto.setMaxDeviceActiveProportion(sharingConfigDTO.getProportion());
            }
        }
    }

    private void fillMixConfigVal(List<ServiceProviderDTO> childrenServiceProvider, ProfitSharingSettingDTO dto) {
        if (CollUtil.isEmpty(childrenServiceProvider)) {
            dto.setMinProportion(BigDecimal.ZERO);
            dto.setMinDeviceServiceProportion(BigDecimal.ZERO);
            dto.setMinDeviceActiveProportion(BigDecimal.ZERO);
            dto.setMinSoftwareServiceProportion(BigDecimal.ZERO);
            return;
        }
        List<Long> ids = new ArrayList<>();
        childrenServiceProvider.forEach(e -> {
            ids.add(e.getId());
        });
        List<ProfitSharingConfigDTO> profitSharingConfigDTOS = profitSharingConfigService.selectConfigsByServiceProviderIds(ids);
        Map<Integer,BigDecimal> classfyValMap = new HashMap<>();
        classfyValMap.put(PackClassfyEnum.DEVICE_SERVICE.getType(),BigDecimal.ZERO);
        classfyValMap.put(PackClassfyEnum.SOFTWARE_SERVICE.getType(),BigDecimal.ZERO);
        classfyValMap.put(PackClassfyEnum.DEVICE_ACTIVE.getType(),BigDecimal.ZERO);
        classfyValMap.put(PackClassfyEnum.OTHER.getType(),BigDecimal.ZERO);
        //循环获取子类配置中最大的
        for (ProfitSharingConfigDTO sharingConfigDTO : profitSharingConfigDTOS) {
            BigDecimal bigDecimal = classfyValMap.get(sharingConfigDTO.getPackClassify());
            if(sharingConfigDTO.getProportion().compareTo(bigDecimal)>0){
                classfyValMap.put(sharingConfigDTO.getPackClassify(),sharingConfigDTO.getProportion());
            }
        }
        dto.setMinProportion(classfyValMap.get(PackClassfyEnum.OTHER.getType()));
        dto.setMinDeviceServiceProportion(classfyValMap.get(PackClassfyEnum.DEVICE_SERVICE.getType()));
        dto.setMinDeviceActiveProportion(classfyValMap.get(PackClassfyEnum.DEVICE_ACTIVE.getType()));
        dto.setMinSoftwareServiceProportion(classfyValMap.get(PackClassfyEnum.SOFTWARE_SERVICE.getType()));
    }

    @Override
    public List<String> updateProportion(Long posUserId, ServiceProviderEditVO editVO){
        List<String> errorMsgList=new ArrayList<>();
        Long serviceProviderId = editVO.getServiceProviderId();
        ServiceProviderDTO serviceProviderDTO = serviceProviderMapper.selectById(serviceProviderId);
        ProfitSharingSettingDTO settingRange = getSettingRangeByServiceProviderId(posUserId, editVO.getServiceProviderId());
        BigDecimal minDeviceServiceProportion = settingRange.getMinDeviceServiceProportion();
        BigDecimal maxDeviceServiceProportion = settingRange.getMaxDeviceServiceProportion();
        BigDecimal deviceServiceProportion = editVO.getDeviceServiceProportion();
        if(deviceServiceProportion.compareTo(minDeviceServiceProportion)< 0
                || deviceServiceProportion.compareTo(maxDeviceServiceProportion)> 0 ){
            errorMsgList.add(CharSequenceUtil.format("服务商【{}】中，设备服务类只能设置范围为：{} 到 {}，当前设置值为：{}",
                    serviceProviderDTO.getName(), minDeviceServiceProportion,maxDeviceServiceProportion,deviceServiceProportion));
        }

        BigDecimal minSoftwareServiceProportion = settingRange.getMinSoftwareServiceProportion();
        BigDecimal maxSoftwareServiceProportion = settingRange.getMaxSoftwareServiceProportion();
        BigDecimal softwareServiceProportion = editVO.getSoftwareServiceProportion();
        if(softwareServiceProportion.compareTo(minSoftwareServiceProportion)< 0
                || softwareServiceProportion.compareTo(maxSoftwareServiceProportion)> 0 ){
            errorMsgList.add(CharSequenceUtil.format("服务商【{}】中，软件服务类只能设置范围为：{} 到 {}，当前设置值为：{}",
                    serviceProviderDTO.getName(), minSoftwareServiceProportion,maxSoftwareServiceProportion,softwareServiceProportion));
        }

        BigDecimal minDeviceActiveProportion = settingRange.getMinDeviceActiveProportion();
        BigDecimal maxDeviceActiveProportion = settingRange.getMaxDeviceActiveProportion();
        BigDecimal deviceActiveProportion = editVO.getDeviceActiveProportion();
        if(deviceActiveProportion.compareTo(minDeviceActiveProportion)< 0
                || deviceActiveProportion.compareTo(maxDeviceActiveProportion)> 0 ){
            errorMsgList.add(CharSequenceUtil.format("服务商【{}】中，设备激活类只能设置范围为：{} 到 {}，当前设置值为：{}",
                    serviceProviderDTO.getName(), minDeviceActiveProportion,maxDeviceActiveProportion,deviceActiveProportion));
        }
        profitSharingConfigService.updateProportion(deviceServiceProportion,serviceProviderDTO,PackClassfyEnum.DEVICE_SERVICE.getType());
        profitSharingConfigService.updateProportion(softwareServiceProportion,serviceProviderDTO,PackClassfyEnum.SOFTWARE_SERVICE.getType());
        profitSharingConfigService.updateProportion(deviceActiveProportion,serviceProviderDTO,PackClassfyEnum.DEVICE_ACTIVE.getType());
        return errorMsgList;
    }

    @Override
    public void addData(){
        //查询所有的服务商
        //https://alidocs.dingtalk.com/i/nodes/a9E05BDRVQNa2gx6HB9EB1vpJ63zgkYA?utm_scene=person_space
        List<ServiceProviderDTO> serviceProviderDTOS = serviceProviderMapper.selectAll();
        Date utcDate = DateTimeUtil.getUTCDate();
        List<Long> customer = new ArrayList<>();
        //14833 14877 14878 14879 14880 16249
        customer.add(14833L);
        customer.add(14877L);
        customer.add(14878L);
        customer.add(14879L);
        customer.add(14880L);
        customer.add(16249L);
        for (ServiceProviderDTO serviceProviderDTO : serviceProviderDTOS) {
            if(serviceProviderDTO.getStatus()!=0){
                continue;
            }
            if( serviceProviderDTO.getId()==1){
                List<ProfitSharingConfigDTO> list = profitSharingConfigMapper.selectByServiceProviderId(serviceProviderDTO.getId());
                List<Long> inserted = new ArrayList<>();
                for (ProfitSharingConfigDTO dto : list) {

                    if(inserted.contains(dto.getBelongServiceId())
                            || Objects.equals(PackClassfyEnum.DEVICE_SERVICE.getType(), dto.getPackClassify())
                            || Objects.equals(PackClassfyEnum.SOFTWARE_SERVICE.getType(), dto.getPackClassify())
                            || Objects.equals(PackClassfyEnum.DEVICE_ACTIVE.getType(), dto.getPackClassify())){
                        continue;
                    }

                    inserted.add(dto.getBelongServiceId());
                    ProfitSharingConfig config = toProfitSharingConfig(serviceProviderDTO.getBisUserId(), BigDecimal.valueOf(100),
                            serviceProviderDTO.getId(), dto.getBelongServiceId(), utcDate,
                            PackClassfyEnum.DEVICE_SERVICE);
                    profitSharingConfigMapper.insert(config);
                    profitSharingVersionHandle(utcDate, config.getEntId(),
                            serviceProviderDTO.getName(), serviceProviderDTO.getParentId(), serviceProviderDTO.getLevel(),
                            config.getBelongServiceId(), config.getProportion(), config.getType(), PackClassfyEnum.DEVICE_SERVICE);
                    // 软件服务类 一级服务商 60 ，二三级 50
                    ProfitSharingConfig config1 = toProfitSharingConfig(serviceProviderDTO.getBisUserId(),  BigDecimal.valueOf(100),
                            serviceProviderDTO.getId(), dto.getBelongServiceId(), utcDate,
                            PackClassfyEnum.SOFTWARE_SERVICE);
                    profitSharingConfigMapper.insert(config1);
                    profitSharingVersionHandle(utcDate, config1.getEntId(),
                            serviceProviderDTO.getName(), serviceProviderDTO.getParentId(), serviceProviderDTO.getLevel(),
                            config1.getBelongServiceId(), config1.getProportion(), config1.getType(), PackClassfyEnum.SOFTWARE_SERVICE);
                    // 设备激活类 一级服务商 95 ，二三级不变
                    ProfitSharingConfig config2 = toProfitSharingConfig(serviceProviderDTO.getBisUserId(), BigDecimal.valueOf(100),
                            serviceProviderDTO.getId(), dto.getBelongServiceId(), utcDate,
                            PackClassfyEnum.DEVICE_ACTIVE);
                    profitSharingConfigMapper.insert(config2);
                    profitSharingVersionHandle(utcDate, config2.getEntId(),
                            serviceProviderDTO.getName(), serviceProviderDTO.getParentId(), serviceProviderDTO.getLevel(),
                            config2.getBelongServiceId(), config2.getProportion(), config2.getType(), PackClassfyEnum.DEVICE_ACTIVE);
                }
                break;
            }
            //服务商分账配置信息
            ProfitSharingConfigDTO otherProfitSharingConfig = profitSharingConfigMapper.selectByServiceProviderIdAndPackClassify(serviceProviderDTO.getId(),
                    PackClassfyEnum.OTHER.getType());
            if(otherProfitSharingConfig == null){
                continue;
            }
            BigDecimal proportion = otherProfitSharingConfig.getProportion();

            //服务商分账配置信息
            ProfitSharingConfigDTO profitSharingConfig1 = profitSharingConfigMapper.selectByServiceProviderIdAndPackClassify(serviceProviderDTO.getId(),
                    PackClassfyEnum.DEVICE_SERVICE.getType());
            if(profitSharingConfig1 == null) {
                //插入分账比例和版本信息
                // 设备服务类 一级服务商 90 ，二三级不变
                BigDecimal deviceServiceNum = BigDecimal.valueOf(90);
                if (serviceProviderDTO.getLevel() > 1) {
                    deviceServiceNum = proportion;
                }
                if(customer.contains(serviceProviderDTO.getBisUserId())){
                    deviceServiceNum = BigDecimal.valueOf(90);
                }
                ProfitSharingConfig config = toProfitSharingConfig(serviceProviderDTO.getBisUserId(), deviceServiceNum,
                        serviceProviderDTO.getId(), otherProfitSharingConfig.getBelongServiceId(), utcDate,
                        PackClassfyEnum.DEVICE_SERVICE);
                profitSharingConfigMapper.insert(config);
                profitSharingVersionHandle(utcDate, config.getEntId(),
                        serviceProviderDTO.getName(), serviceProviderDTO.getParentId(), serviceProviderDTO.getLevel(),
                        config.getBelongServiceId(), config.getProportion(), config.getType(), PackClassfyEnum.DEVICE_SERVICE);
            }

            ProfitSharingConfigDTO profitSharingConfig2 = profitSharingConfigMapper.selectByServiceProviderIdAndPackClassify(serviceProviderDTO.getId(),
                    PackClassfyEnum.SOFTWARE_SERVICE.getType());
            if(profitSharingConfig2 == null){
                //插入分账比例和版本信息
                BigDecimal deviceServiceNum = BigDecimal.valueOf(60);
                if (serviceProviderDTO.getLevel() > 1) {
                    deviceServiceNum = BigDecimal.valueOf(50);
                }
                // 软件服务类 一级服务商 60 ，二三级 50
                ProfitSharingConfig config = toProfitSharingConfig(serviceProviderDTO.getBisUserId(), deviceServiceNum,
                        serviceProviderDTO.getId(), otherProfitSharingConfig.getBelongServiceId(), utcDate,
                        PackClassfyEnum.SOFTWARE_SERVICE);
                profitSharingConfigMapper.insert(config);
                profitSharingVersionHandle(utcDate, config.getEntId(),
                        serviceProviderDTO.getName(), serviceProviderDTO.getParentId(), serviceProviderDTO.getLevel(),
                        config.getBelongServiceId(), config.getProportion(), config.getType(), PackClassfyEnum.SOFTWARE_SERVICE);
            }
            ProfitSharingConfigDTO profitSharingConfig3 = profitSharingConfigMapper.selectByServiceProviderIdAndPackClassify(serviceProviderDTO.getId(),
                    PackClassfyEnum.DEVICE_ACTIVE.getType());
            if(profitSharingConfig3 == null){
                //插入分账比例和版本信息
                BigDecimal deviceServiceNum = BigDecimal.valueOf(95);
                if (serviceProviderDTO.getLevel() > 1) {
                    deviceServiceNum = proportion;
                }
                if(customer.contains(serviceProviderDTO.getBisUserId())){
                    deviceServiceNum = BigDecimal.valueOf(95);
                }
                // 设备激活类 一级服务商 95 ，二三级不变
                ProfitSharingConfig config = toProfitSharingConfig(serviceProviderDTO.getBisUserId(), deviceServiceNum,
                        serviceProviderDTO.getId(), otherProfitSharingConfig.getBelongServiceId(), utcDate,
                        PackClassfyEnum.DEVICE_ACTIVE);
                profitSharingConfigMapper.insert(config);
                profitSharingVersionHandle(utcDate, config.getEntId(),
                        serviceProviderDTO.getName(), serviceProviderDTO.getParentId(), serviceProviderDTO.getLevel(),
                        config.getBelongServiceId(), config.getProportion(), config.getType(), PackClassfyEnum.DEVICE_ACTIVE);
            }
        }
    }
}
