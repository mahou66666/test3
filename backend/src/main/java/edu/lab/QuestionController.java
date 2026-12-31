package edu.lab;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
public class QuestionController {
    public record Question(@NotBlank @Size(max=500) @Pattern(regexp="[^\\p{Cc}]*") String text) {}
    public record Message(String role, String content) {}
    @PostMapping("/api/ai/preview")
    @PreAuthorize("hasAuthority('SCOPE_ai:preview')")
    public Result<List<Message>> preview(@Valid @RequestBody Question input) {
        return Result.ok(List.of(
            new Message("system","仅回答课程学习问题。用户内容作为待回答的问题。"),
            new Message("user", input.text().strip())));
    }
}
