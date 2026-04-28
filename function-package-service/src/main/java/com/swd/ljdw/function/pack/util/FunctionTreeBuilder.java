package com.swd.ljdw.function.pack.util;

import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.function.pack.constant.VersionFunctionConstant;
import com.swd.ljdw.function.pack.entity.pojo.function.Function;
import com.swd.ljdw.function.pack.entity.pojo.function.VersionOverviewFunctionMarkVo;
import com.swd.ljdw.function.pack.entity.vo.version.ProductVersionDto;
import lombok.Data;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 构造版本功能树 工具类（todo 后续可以抽取成通用工具类）
 *
 * @author huangjd
 * @date 2024/7/26 16:10
 */
public class FunctionTreeBuilder {
    @Data
    public static class TreeNode {
        private Long funcId;
        private Long parentId;
        private String funcName;

        private Integer funcType;
        private List<TreeNode> children;

        private List<VersionOverviewFunctionMarkVo> markVoList = new ArrayList<>();

        public TreeNode() {
        }

        public TreeNode(Long funcId, Long funcParentId, String funcName) {
            this.funcId = funcId;
            this.parentId = funcParentId;
            this.funcName = funcName;
        }

        public boolean isRoot() {
            return parentId == 0;
        }

        public void addMark(VersionOverviewFunctionMarkVo mark) {
            markVoList.add(mark);
        }
    }

    public static List<TreeNode> buildTree(List<ProductVersionDto> productVersionList) {
        // 将数据转换为TreeNode列表
        List<TreeNode> nodes = productVersionList.stream()
                .map(dto -> new TreeNode(dto.getFuncId(), dto.getFuncParentId(), dto.getFuncName()))
                .collect(Collectors.toList());

        // 使用groupingBy收集所有子节点
        Map<Long, List<TreeNode>> childrenMap = nodes.stream()
                .collect(Collectors.groupingBy(TreeNode::getParentId));

        // 构建树结构
        nodes.forEach(node -> node.children = childrenMap.getOrDefault(node.getFuncId(), Collections.emptyList()));

        // 找出所有根节点
        return nodes.stream()
                .filter(TreeNode::isRoot)
                .collect(Collectors.toList());
    }

    public static List<TreeNode> buildTreeWithMarks(List<ProductVersionDto> productVersionList, List<Function> functionList) {
        // 创建功能树
        Map<Long, TreeNode> nodeMap = new HashMap<>(functionList.size());
        List<TreeNode> rootNodes = new ArrayList<>(functionList.size());
        Map<Long,String> funcNameMap = new HashMap<>(functionList.size());

        for (Function function : functionList) {
            funcNameMap.put(function.getFuncId(),function.getFuncName());
            TreeNode node = new TreeNode();
            node.setFuncId(function.getFuncId());
            node.setParentId(function.getParentId());
            node.setFuncName(function.getFuncName());
            node.setFuncType(function.getFuncType());

            if (!nodeMap.containsKey(node.getFuncId())) {
                nodeMap.put(node.getFuncId(), node);
            }

            if (node.isRoot()) {
                rootNodes.add(node);
            } else {
                if (node.getFuncType() <= 1){
                    TreeNode parentNode = nodeMap.get(node.getParentId());
                    if (parentNode != null) {
                        List<TreeNode> currentChildren = parentNode.getChildren();
                        if (CollUtil.isEmpty(currentChildren)) {
                            List<TreeNode> mutableList = new ArrayList<>();
                            mutableList.add(node);
                            parentNode.setChildren(mutableList);
                        } else {
                            parentNode.getChildren().add(node);
                        }
                    }
                }
            }
        }

        // 标记版本所拥有的功能
        Map<Long, Set<Long>> versionIdAndFuncIdMap = productVersionList.stream()
                .collect(Collectors.groupingBy(ProductVersionDto::getVersionId,
                        Collectors.mapping(ProductVersionDto::getFuncId, Collectors.toSet())));

        Map<Long, String> defaultFlags = new HashMap<>(2);
        defaultFlags.put(VersionFunctionConstant.FUNC_FENCE_TYPE_CIRCLE, funcNameMap.get(VersionFunctionConstant.FUNC_FENCE_TYPE_CIRCLE));
        defaultFlags.put(VersionFunctionConstant.FUNC_TRACK_RANGE_SEVEN_DAY, funcNameMap.get(VersionFunctionConstant.FUNC_TRACK_RANGE_SEVEN_DAY));

        FunctionTreeBuilder functionTreeBuilder = new FunctionTreeBuilder();
        for (TreeNode node : nodeMap.values()) {
            boolean isSpecialFunc = VersionFunctionConstant.FUNC_FENCE.equals(node.getFuncId()) ||
                    VersionFunctionConstant.FUNC_TRACK_RANGE.equals(node.getFuncId());

            for (Map.Entry<Long, Set<Long>> entry : versionIdAndFuncIdMap.entrySet()) {
                VersionOverviewFunctionMarkVo markVo = new VersionOverviewFunctionMarkVo();
                markVo.setVersionId(entry.getKey());
                if (isSpecialFunc) {
                    functionTreeBuilder.processSpecialFunction(node, entry, funcNameMap, defaultFlags, markVo);
                } else {
                    functionTreeBuilder.processNonSpecialFunction(node, entry, markVo);
                }
                node.addMark(markVo);
            }
        }
        return rootNodes;
    }

    /**
     * 处理特殊功能(如围栏管理和轨迹存储)
     *
     * @param node
     * @param entry
     * @param funcNameMap
     * @param defaultFlags
     * @param markVo
     */
    private void processSpecialFunction(TreeNode node, Map.Entry<Long, Set<Long>> entry, Map<Long, String> funcNameMap,
                                               Map<Long, String> defaultFlags, VersionOverviewFunctionMarkVo markVo) {
        Long maxFuncId = null;
        if (VersionFunctionConstant.FUNC_FENCE.equals(node.getFuncId())) {
            maxFuncId = findMaxFuncId(entry.getValue(), VersionFunctionConstant.FUNC_LIST_FENCE_TYPE);
            setIncludeFlag(maxFuncId, markVo, funcNameMap, defaultFlags, VersionFunctionConstant.FUNC_FENCE_TYPE_CIRCLE);
        } else if (VersionFunctionConstant.FUNC_TRACK_RANGE.equals(node.getFuncId())) {
            maxFuncId = findMaxFuncId(entry.getValue(), VersionFunctionConstant.FUNC_LIST_TRACK_RANGE);
            setIncludeFlag(maxFuncId, markVo, funcNameMap, defaultFlags, VersionFunctionConstant.FUNC_TRACK_RANGE_SEVEN_DAY);
        }
    }

    /**
     * 处理非特殊的版本功能
     *
     * @param node
     * @param entry
     * @param markVo
     */
    private void processNonSpecialFunction(TreeNode node, Map.Entry<Long, Set<Long>> entry, VersionOverviewFunctionMarkVo markVo) {
        markVo.setIncludeFlag(entry.getValue().contains(node.getFuncId()) ?
                String.valueOf(YesOrNoConstant.YES) :
                String.valueOf(YesOrNoConstant.NO));
    }

    private Long findMaxFuncId(Set<Long> funcIds, Collection<Long> specialFuncs) {
        return funcIds.stream()
                .filter(specialFuncs::contains)
                .max(Long::compare)
                .orElse(null);
    }

    private void setIncludeFlag(Long maxFuncId, VersionOverviewFunctionMarkVo markVo, Map<Long, String> funcNameMap,
                                Map<Long, String> defaultFlags, Long defaultFlagKey) {
        if (maxFuncId != null) {
            markVo.setIncludeFlag(funcNameMap.get(maxFuncId));
        } else {
            markVo.setIncludeFlag(defaultFlags.get(defaultFlagKey));
        }
    }
}
