package com.himanshu.fairjobqueue;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class NoteSearchController {

    private final JdbcTemplate jdbcTemplate;

    public NoteSearchController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public record Note(long id, String text) {}

    @GetMapping("/notes/search")
    public List<Note> search(@RequestParam("userId") String userId,
                             @RequestParam("q") String query) {
        String sql = """
            SELECT id, note_text
            FROM practice_notes
            WHERE user_id = ?
              AND to_tsvector('english', note_text) @@ plainto_tsquery('english', ?)
            ORDER BY id
            """;

        return jdbcTemplate.query(
            sql,
            (row, rowNumber) -> new Note(
                row.getLong("id"),
                row.getString("note_text")
            ),
            userId, query
        );
    }
}