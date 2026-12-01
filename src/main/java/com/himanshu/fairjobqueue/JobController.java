package com.himanshu.fairjobqueue;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
public class JobController {

    private final JdbcTemplate jdbcTemplate;

    public JobController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public record CreateJobRequest(String userId) {}
    public record CreatedJob(long id, String status) {}

    @PostMapping("/jobs")
    @ResponseStatus(HttpStatus.CREATED)
    public CreatedJob createJob(@RequestBody CreateJobRequest request) {
        String userId = request.userId();

        if (userId == null || userId.isBlank() || userId.length() > 100) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "userId must contain 1 to 100 characters"
            );
        }

        String sql = """
            INSERT INTO jobs (user_id, job_type)
            VALUES (?, 'GENERATE_REPORT')
            RETURNING id, status
            """;

        return jdbcTemplate.queryForObject(
            sql,
            (row, rowNumber) -> new CreatedJob(
                row.getLong("id"),
                row.getString("status")
            ),
            userId.strip()
        );
    }
    public record JobDetails(
        long id,
        String userId,
        String jobType,
        String status,
        Long reportJobCount
    ) {}

@GetMapping("/jobs/{id}")
public JobDetails getJob(@PathVariable("id") long id) {
    String sql = """
        SELECT id, user_id, job_type, status, report_job_count
        FROM jobs
        WHERE id = ?
        """;

    return jdbcTemplate.query(
        sql,
        (row, rowNumber) -> new JobDetails(
            row.getLong("id"),
            row.getString("user_id"),
            row.getString("job_type"),
            row.getString("status"),
            row.getObject("report_job_count", Long.class)
        ),
        id
    ).stream().findFirst().orElseThrow(
        () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found")
    );
}
}