package com.commheatmanage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.commheatmanage.entity.HealthReport;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface HealthReportMapper extends BaseMapper<HealthReport> {

	@Select("SELECT " +
			"SUM(CASE WHEN content LIKE '%血压异常%' OR content LIKE '%血压偏高%' OR content LIKE '%高血压%' THEN 1 ELSE 0 END) as hypertension, "
			+
			"SUM(CASE WHEN content LIKE '%血糖异常%' OR content LIKE '%血糖偏高%' OR content LIKE '%糖尿病%' THEN 1 ELSE 0 END) as diabetes, "
			+
			"SUM(CASE WHEN content LIKE '%胆固醇异常%' OR content LIKE '%血脂%' OR content LIKE '%高血脂%' THEN 1 ELSE 0 END) as cholesterol, "
			+
			"SUM(CASE WHEN content LIKE '%贫血%' OR content LIKE '%血红蛋白低%' THEN 1 ELSE 0 END) as anemia " +
			"FROM health_report")
	Map<String, Object> getAbnormalStats();
}
