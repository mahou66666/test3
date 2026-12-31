package edu.lab;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@org.springframework.security.access.prepost.PreAuthorize("hasAuthority('SCOPE_users:manage')")
@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping
    public Result<List<User>> list() {
        return Result.ok(service.list());
    }

    @GetMapping("/{id}")
    public Result<User> get(@PathVariable Long id) {
        return Result.ok(service.get(id));
    }

    @PostMapping
    public Result<User> create(@Valid @RequestBody UserForm form) {
        return Result.ok(service.create(form));
    }

    @PutMapping("/{id}")
    public Result<User> update(@PathVariable Long id, @Valid @RequestBody UserForm form) {
        return Result.ok(service.update(id, form));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return Result.ok(null);
    }
}

