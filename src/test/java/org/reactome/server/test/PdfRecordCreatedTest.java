package org.reactome.server.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.reactome.server.domain.AnalysisReportRecord;
import org.reactome.server.domain.EventPDF;
import org.reactome.server.repository.AnalysisReportRecordRepository;
import org.reactome.server.repository.EventPDFRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * The PDF records must carry their creation time when they are inserted.
 * Hibernate writes every mapped column, so a null {@code created} is sent as
 * an explicit NULL and the column's DEFAULT CURRENT_TIMESTAMP never applies.
 * Where the column is NOT NULL, as it is made here, the database refuses the
 * row ("Column 'created' cannot be null").
 */
@SpringBootTest
@TestPropertySource("classpath:application-test.properties")
@Transactional
public class PdfRecordCreatedTest {

    @Autowired private AnalysisReportRecordRepository analysisReportRecordRepository;
    @Autowired private EventPDFRepository eventPDFRepository;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private EntityManager entityManager;

    @BeforeEach
    public void createdIsRequired() {
        jdbc.execute("ALTER TABLE analysis_report ALTER COLUMN created SET NOT NULL");
        jdbc.execute("ALTER TABLE event_pdf ALTER COLUMN created SET NOT NULL");
    }

    @Test
    public void analysisReportRecordGetsCreated() {
        Long id = analysisReportRecordRepository.saveAndFlush(
                new AnalysisReportRecord("192.0.2.1", 0L, 1200L, 25, "test-agent", null)).getId();
        entityManager.clear();
        assertNotNull(analysisReportRecordRepository.findById(id).orElseThrow().getCreated(),
                "analysis_report.created must be stored on insert");
    }

    @Test
    public void eventPdfGetsCreated() {
        Long id = eventPDFRepository.saveAndFlush(
                new EventPDF("192.0.2.1", 0L, 1200L, 3, "test-agent", null)).getId();
        entityManager.clear();
        assertNotNull(eventPDFRepository.findById(id).orElseThrow().getCreated(),
                "event_pdf.created must be stored on insert");
    }
}
