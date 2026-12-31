package edu.lab;

import jakarta.validation.constraints.*;

public record UserForm(
    @NotBlank @Size(max = 50) String username,
    @NotBlank @Size(max = 60) String nickname,
    @NotBlank @Email @Size(max = 150) String email
) {
    // 写入时只接受三个业务字段，主键由数据库或路径决定。
    public User toUser() {
        User user = new User();
        user.setUsername(username.strip());
        user.setNickname(nickname.strip());
        user.setEmail(email);
        return user;
    }
}
