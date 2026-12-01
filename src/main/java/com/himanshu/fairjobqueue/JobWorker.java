package com.himanshu.fairjobqueue;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class JobWorker {

    private final JdbcTemplate jdbcTemplate;

    public JobWorker(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private record ClaimedJob(long id, String userId) {}

    @Scheduled(fixedDelay = 3000)
    @Transactional
    public void processNextJob() {
        String claimSql = """
            UPDATE jobs
            SET status = 'RUNNING'
            WHERE id = (
                SELECT id
                FROM jobs
                WHERE status = 'PENDING'
                  AND job_type = 'GENERATE_REPORT'
                ORDER BY created_at, id
                LIMIT 1
                FOR UPDATE SKIP LOCKED
            )
            RETURNING id, user_id
            """;

        List<ClaimedJob> jobs = jdbcTemplate.query(
            claimSql,
            (row, rowNumber) -> new ClaimedJob(
                row.getLong("id"),
                row.getString("user_id")
            )
        );

        if (jobs.isEmpty()) {
            return;
        }

        ClaimedJob job = jobs.getFirst();

        String completeSql = """
            UPDATE jobs
            SET report_job_count = (
                SELECT COUNT(*) FROM jobs WHERE user_id = ?
            ),
            status = 'COMPLETED'
            WHERE id = ?
            """;

        jdbcTemplate.update(completeSql, job.userId(), job.id());
    }
}