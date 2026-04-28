import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

@Slf4j
public class ExcelDeduplicationListener extends AnalysisEventListener<ExcelTest> {


	// 存储去重后的数据
	private final List<ExcelTest> deduplicatedData = new ArrayList<>();

	// 存储已存在的唯一键（去重核心）
	private final Set<String> uniqueKeySet = new HashSet<>();

	// 新增：存储唯一键到数据对象的映射，用于处理重复情况
	private final Map<String, ExcelTest> uniqueKeyToDataMap = new HashMap<>();

	// 新增：统计原始数据总行数（包括重复行）
	private long totalCount = 0L;

	@Override
	public void invoke (ExcelTest data, AnalysisContext analysisContext) {
		totalCount++;
		if (data == null) {
			return;
		}
		// 获取当前行的唯一键（客户账号）
//		String uniqueKey = data.getUniqueKey();
		String uniqueKey = data.getSecondUniqueKey();

		if (!uniqueKeySet.contains(uniqueKey)) {
			// 不存在则加入去重列表
			uniqueKeySet.add(uniqueKey);
			uniqueKeyToDataMap.put(uniqueKey, data);
			deduplicatedData.add(data);
		} else {
			// 存在重复，需要判断是否替换已存在的记录
			ExcelTest existingData = uniqueKeyToDataMap.get(uniqueKey);

			// 如果当前数据有内容，而已存在的数据没有内容，则替换
			if (data.dataIsNotEmpty() && !existingData.dataIsNotEmpty()) {
				// 从列表中移除旧数据，添加新数据
				deduplicatedData.remove(existingData);
				deduplicatedData.add(data);
				uniqueKeyToDataMap.put(uniqueKey, data);
				log.debug("替换无数据记录为有数据记录：{} -> {}", existingData, data);
			} else {
				log.debug("重复数据，跳过：{}", data);
			}
		}
	}

	@Override
	public void doAfterAllAnalysed (AnalysisContext analysisContext) {
		long duplicateCount = totalCount - deduplicatedData.size();
		log.info("Excel读取完成！原始数据总行数：{}，去重后行数：{}，重复行数：{}",
				totalCount, deduplicatedData.size(), duplicateCount);	}

	// 获取去重后的数据
	public List<ExcelTest> getDeduplicatedData() {
		return deduplicatedData;
	}
}
