package com.swd.ljdw.commons.pojo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2024/2/1
 */
@Data
@ApiModel("树实体")
public abstract class AbstractTree<T> {
    @ApiModelProperty("下级列表")
    private List<T> subList;

    public void addSub(T sub) {
        if (CollectionUtils.isEmpty(subList)) {
            subList = new LinkedList<>();
        }
        subList.add(sub);
    }

    public static <T extends AbstractTree<T>, U extends Comparable<? super U>, I> T asTree(List<T> nodeList,
                                                                                           Function<T, U> levelGetter, Function<T, I> idGetter, Function<T, I> parentIdGetter, Function<T, List<I>> parentLinkIdListGetter,
                                                                                           I rootParentId) {
        if (CollectionUtils.isEmpty(nodeList)) {
            return null;
        }
        nodeList = sortByLevel(nodeList, levelGetter);
        return doAsTree(nodeList, idGetter, parentIdGetter, parentLinkIdListGetter, rootParentId);
    }

    private static <T extends AbstractTree<T>, I> T doAsTree(List<T> nodeList, Function<T, I> idGetter, Function<T, I> parentIdGetter, Function<T, List<I>> parentLinkIdListGetter, I rootParentId) {
        T top = null;
        Map<I, T> idMap = new HashMap<>(nodeList.size());
        for (T node : nodeList) {
            I id = idGetter.apply(node);
            I parentId = parentIdGetter.apply(node);
            idMap.put(id, node);
            if (isTopNode(rootParentId, parentId)) {
                top = node;
                continue;
            }
            getParent(parentLinkIdListGetter, node, idMap, id, parentId).addSub(node);
        }

        return top;
    }

    private static <T extends AbstractTree<T>, I> T getParent(Function<T, List<I>> parentLinkIdListGetter, T node, Map<I, T> idMap, I id, I parentId) {
        T parent = idMap.get(parentId);
        if (Objects.isNull(parent)) {
            List<I> parentLinkIdList = parentLinkIdListGetter.apply(node);
            Collections.reverse(parentLinkIdList);
            for (I parentLinkId : parentLinkIdList) {
                if (Objects.equals(parentId, parentLinkId) || Objects.equals(id, parentLinkId)) {
                    continue;
                }
                parent = idMap.get(parentLinkId);
                if (Objects.nonNull(parent)) {
                    break;
                }
            }
        }
        if (Objects.isNull(parent)) {
            throw new RuntimeException();
        }
        return parent;
    }

    private static <I> boolean isTopNode(I rootParentId, I parentId) {
        return Objects.equals(rootParentId, parentId);
    }

    private static <T, U extends Comparable<? super U>> List<T> sortByLevel(List<T> nodeList, Function<T, U> levelGetter) {
        nodeList = nodeList.stream()
                .sorted(Comparator.comparing(levelGetter))
                .collect(Collectors.toList());
        return nodeList;
    }
}
