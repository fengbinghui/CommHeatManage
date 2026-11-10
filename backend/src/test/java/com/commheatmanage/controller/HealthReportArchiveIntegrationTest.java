package com.commheatmanage.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.commheatmanage.entity.HealthDataArchive;
import com.commheatmanage.entity.HealthReport;
import com.commheatmanage.entity.Resident;
import com.commheatmanage.mapper.HealthDataArchiveMapper;
import com.commheatmanage.mapper.HealthReportMapper;
import com.commheatmanage.mapper.ResidentMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 健康报告归档功能集成测试
 * 验证从健康报告归档到数据归档页面显示的完整流程
 */
@SpringBootTest
@AutoConfigureMockMvc
public class HealthReportArchiveIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private HealthReportMapper healthReportMapper;

    @Autowired
    private HealthDataArchiveMapper healthDataArchiveMapper;

    @Autowired
    private ResidentMapper residentMapper;

    private Long testResidentId;
    private Long testReportId;

    @BeforeEach
    void setUp() {
        // 清理测试数据
        healthReportMapper.delete(new QueryWrapper<>());
        healthDataArchiveMapper.delete(new QueryWrapper<>());
        residentMapper.delete(new QueryWrapper<>());

        // 创建测试居民（使用唯一的身份证号码）
        Resident resident = new Resident();
        resident.setName("测试居民");
        resident.setIdCard("110101199001011" + System.currentTimeMillis() % 10000);
        resident.setGender("男");
        resident.setAge(35);
        resident.setPhone("13800138000");
        resident.setAddress("测试地址");
        resident.setStatus("NORMAL");
        residentMapper.insert(resident);
        testResidentId = resident.getId();

        // 创建测试健康报告
        HealthReport report = new HealthReport();
        report.setResidentId(testResidentId);
        report.setTitle("测试健康报告");
        report.setContent("这是一份测试健康报告的内容");
        report.setReportType("GENERAL");
        report.setGeneratedBy("admin");
        report.setGeneratedAt(LocalDateTime.now());
        report.setViewed(false);
        report.setArchived(false);
        healthReportMapper.insert(report);
        testReportId = report.getId();
    }

    /**
     * 测试1：验证归档操作是否正确更新health_report表
     */
    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testArchiveReport_UpdatesHealthReportTable() throws Exception {
        // 执行归档操作
        mockMvc.perform(post("/health-report/" + testReportId + "/archive")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.archived").value(true))
                .andExpect(jsonPath("$.archivedBy").value("admin"))
                .andExpect(jsonPath("$.archivedAt").exists());

        // 验证数据库中的记录已更新
        HealthReport updatedReport = healthReportMapper.selectById(testReportId);
        assertNotNull(updatedReport);
        assertTrue(updatedReport.getArchived());
        assertEquals("admin", updatedReport.getArchivedBy());
        assertNotNull(updatedReport.getArchivedAt());
    }

    /**
     * 测试2：验证归档操作是否同时写入health_data_archive表
     */
    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testArchiveReport_WritesToHealthDataArchiveTable() throws Exception {
        // 归档前，health_data_archive表应该为空
        QueryWrapper<HealthDataArchive> beforeQuery = new QueryWrapper<>();
        beforeQuery.eq("table_name", "health_report").eq("record_id", testReportId);
        List<HealthDataArchive> beforeArchives = healthDataArchiveMapper.selectList(beforeQuery);
        assertEquals(0, beforeArchives.size(), "归档前health_data_archive表不应有记录");

        // 执行归档操作
        mockMvc.perform(post("/health-report/" + testReportId + "/archive")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        // 验证health_data_archive表中已有归档记录
        QueryWrapper<HealthDataArchive> afterQuery = new QueryWrapper<>();
        afterQuery.eq("table_name", "health_report").eq("record_id", testReportId).eq("action", "ARCHIVE");
        List<HealthDataArchive> afterArchives = healthDataArchiveMapper.selectList(afterQuery);
        
        assertEquals(1, afterArchives.size(), "归档后health_data_archive表应有1条记录");
        
        HealthDataArchive archive = afterArchives.get(0);
        assertEquals("health_report", archive.getTableName());
        assertEquals(testReportId, archive.getRecordId());
        assertEquals("ARCHIVE", archive.getAction());
        assertEquals("admin", archive.getPerformedBy());
        assertEquals("健康报告已归档", archive.getReason());
        assertNotNull(archive.getOriginalData());
        assertNotNull(archive.getPerformedAt());
    }

    /**
     * 测试3：验证归档数据API能否正确返回归档记录
     */
    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testGetArchivedData_ReturnsArchivedRecords() throws Exception {
        // 先执行归档操作
        mockMvc.perform(post("/health-report/" + testReportId + "/archive")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        // 调用归档数据查询API
        MvcResult result = mockMvc.perform(get("/health-data-archive/archived")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        assertTrue(content.contains("health_report"), "返回数据应包含health_report");
        assertTrue(content.contains(testReportId.toString()), "返回数据应包含归档的报告ID");
        assertTrue(content.contains("ARCHIVE"), "返回数据应包含ARCHIVE动作");
        assertTrue(content.contains("admin"), "返回数据应包含操作人");
    }

    /**
     * 测试4：验证按表名查询归档数据功能
     */
    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testGetArchivedDataByTable_FiltersCorrectly() throws Exception {
        // 归档报告
        mockMvc.perform(post("/health-report/" + testReportId + "/archive")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        // 查询health_report表的归档数据
        mockMvc.perform(get("/health-data-archive/by-table/health_report")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].tableName").value("health_report"))
                .andExpect(jsonPath("$[0].recordId").value(testReportId));
    }

    /**
     * 测试5：验证原始数据JSON格式正确性
     */
    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testArchiveReport_OriginalDataJsonFormat() throws Exception {
        // 执行归档操作
        mockMvc.perform(post("/health-report/" + testReportId + "/archive")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        // 查询归档记录
        QueryWrapper<HealthDataArchive> query = new QueryWrapper<>();
        query.eq("table_name", "health_report").eq("record_id", testReportId);
        HealthDataArchive archive = healthDataArchiveMapper.selectOne(query);

        assertNotNull(archive);
        String originalData = archive.getOriginalData();
        assertNotNull(originalData);
        
        // 验证JSON包含必要字段
        assertTrue(originalData.contains("\"id\""), "原始数据应包含id字段");
        assertTrue(originalData.contains("\"title\""), "原始数据应包含title字段");
        assertTrue(originalData.contains("\"content\""), "原始数据应包含content字段");
        assertTrue(originalData.contains("\"reportType\""), "原始数据应包含reportType字段");
        assertTrue(originalData.contains("\"residentId\""), "原始数据应包含residentId字段");
    }

    /**
     * 测试6：端到端流程测试 - 完整的归档和查询流程
     */
    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testEndToEndArchiveWorkflow() throws Exception {
        // 步骤1：创建报告
        String createPayload = String.format(
            "{\"residentId\":%d,\"title\":\"完整测试报告\",\"content\":\"测试内容\",\"reportType\":\"GENERAL\"}",
            testResidentId
        );
        
        MvcResult createResult = mockMvc.perform(post("/health-report/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createPayload))
                .andExpect(status().isOk())
                .andReturn();

        String createContent = createResult.getResponse().getContentAsString();
        Long newReportId = extractIdFromJson(createContent);
        assertNotNull(newReportId);

        // 步骤2：归档报告
        mockMvc.perform(post("/health-report/" + newReportId + "/archive")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.archived").value(true));

        // 步骤3：验证health_report表中报告状态已更新
        HealthReport archivedReport = healthReportMapper.selectById(newReportId);
        assertTrue(archivedReport.getArchived());

        // 步骤4：验证health_data_archive表中有归档记录
        QueryWrapper<HealthDataArchive> archiveQuery = new QueryWrapper<>();
        archiveQuery.eq("table_name", "health_report")
                   .eq("record_id", newReportId)
                   .eq("action", "ARCHIVE");
        List<HealthDataArchive> archives = healthDataArchiveMapper.selectList(archiveQuery);
        assertEquals(1, archives.size());

        // 步骤5：通过API查询归档数据，验证能够返回
        mockMvc.perform(get("/health-data-archive/archived")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.recordId == " + newReportId + ")]").exists());
    }

    /**
     * 辅助方法：从JSON响应中提取ID
     */
    private Long extractIdFromJson(String json) {
        try {
            int idIndex = json.indexOf("\"id\":");
            if (idIndex == -1) return null;
            
            int start = json.indexOf(":", idIndex) + 1;
            int end = json.indexOf(",", start);
            if (end == -1) {
                end = json.indexOf("}", start);
            }
            
            String idStr = json.substring(start, end).trim();
            return Long.parseLong(idStr);
        } catch (Exception e) {
            return null;
        }
    }
}
