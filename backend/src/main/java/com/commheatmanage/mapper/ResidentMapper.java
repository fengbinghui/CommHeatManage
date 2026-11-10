package com.commheatmanage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.commheatmanage.entity.Resident;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ResidentMapper extends BaseMapper<Resident> {

	@Select("SELECT COUNT(hr.id) FROM health_report hr " +
			"JOIN resident r ON hr.resident_id = r.id " +
			"WHERE r.age BETWEEN #{minAge} AND #{maxAge}")
	long countReportsByAgeRange(@Param("minAge") int minAge, @Param("maxAge") int maxAge);

	@Select("SELECT COUNT(hr.id) FROM health_report hr " +
			"JOIN resident r ON hr.resident_id = r.id " +
			"WHERE r.age >= #{minAge}")
	long countReportsByMinAge(@Param("minAge") int minAge);

	@Select("SELECT " +
			"LEFT(r.address, 4) as grid_name, " +
			"COUNT(r.id) as total_residents, " +
			"SUM(CASE WHEN r.status = 'NORMAL' THEN 1 ELSE 0 END) as normal_count, " +
			"SUM(CASE WHEN r.status = 'FROZEN' THEN 1 ELSE 0 END) as frozen_count, " +
			"SUM(CASE WHEN r.status = 'CANCELLED' THEN 1 ELSE 0 END) as cancelled_count, " +
			"COUNT(hr.id) as total_reports, " +
			"COUNT(DISTINCT hr.resident_id) as residents_with_reports " +
			"FROM resident r " +
			"LEFT JOIN health_report hr ON r.id = hr.resident_id " +
			"GROUP BY LEFT(r.address, 4)")
	List<Map<String, Object>> getGridStats();
}
