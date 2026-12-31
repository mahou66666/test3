package edu.lab;

import java.nio.charset.StandardCharsets;
import org.springframework.boot.*;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AccountSetup implements ApplicationRunner {
    private final JdbcTemplate db;
    private final BCryptPasswordEncoder passwords;
    private final Environment env;
    public AccountSetup(JdbcTemplate db, BCryptPasswordEncoder passwords, Environment env) {
        this.db = db; this.passwords = passwords; this.env = env;
    }
    @Override @Transactional
    public void run(ApplicationArguments args) {
        seed("admin", "ADMIN", "LAB_ADMIN_PASSWORD");
        seed("student", "USER", "LAB_USER_PASSWORD");
    }
    private void seed(String username, String role, String variable) {
        if (db.queryForObject("SELECT COUNT(*) FROM lab_account WHERE username=?", Integer.class, username) > 0) return;
        String password = env.getRequiredProperty(variable);
        if (password.isBlank() || password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException(variable + " requires at least 8 characters and at most 72 UTF-8 bytes");
        db.update("INSERT INTO lab_account(username,display_name,password_hash,role_code) VALUES(?,?,?,?)",
            username, username, passwords.encode(password), role);
    }
}
