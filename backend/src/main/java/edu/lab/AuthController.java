package edu.lab;

import java.util.*;
import java.time.Instant;
import java.nio.charset.StandardCharsets;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final JdbcTemplate db;
    private final BCryptPasswordEncoder passwords;
    private final JwtEncoder encoder;
    private final String dummyHash;
    public AuthController(JdbcTemplate db, BCryptPasswordEncoder passwords, JwtEncoder encoder) {
        this.db = db; this.passwords = passwords; this.encoder = encoder;
        this.dummyHash = passwords.encode(UUID.randomUUID().toString());
    }
    public record Login(@NotBlank @Size(max=50) String username, @NotBlank @Size(max=72) String password) {}
    public record Session(String accessToken, String username, String role, long expiresIn) {}
    public record Profile(String username, String displayName, String role) {}
    public record Edit(@NotBlank @Size(max=60) String displayName) {}
    private record Account(String username, String role, String hash) {}

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody Login form) {
        List<Account> found = db.query("SELECT username,role_code,password_hash FROM lab_account WHERE username=?",
            (rs,i) -> new Account(rs.getString(1), rs.getString(2), rs.getString(3)), form.username());
        Account account = found.isEmpty() ? null : found.get(0);
        boolean valid = form.password().getBytes(StandardCharsets.UTF_8).length <= 72
            && passwords.matches(form.password(), account == null ? dummyHash : account.hash());
        if (!valid || account == null) return ResponseEntity.status(401).body(new Result<>(401,"用户名或密码错误",null));
        List<String> scopes = db.queryForList("SELECT permission_code FROM lab_role_permission WHERE role_code=?",
            String.class, account.role());
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder().issuer(AccessConfig.ISSUER).subject(account.username()).issuedAt(now)
            .expiresAt(now.plusSeconds(900)).claim("scope", String.join(" ", scopes)).build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Result.ok(new Session(token,account.username(),account.role(),900)));
    }

    @GetMapping("/me")
    public Result<Profile> me(@AuthenticationPrincipal Jwt jwt) {
        return Result.ok(db.queryForObject("SELECT username,display_name,role_code FROM lab_account WHERE username=?",
            (rs,i) -> new Profile(rs.getString(1),rs.getString(2),rs.getString(3)),jwt.getSubject()));
    }

    @PutMapping("/me")
    public Result<Profile> edit(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Edit form) {
        db.update("UPDATE lab_account SET display_name=? WHERE username=?",form.displayName().strip(),jwt.getSubject());
        return me(jwt);
    }
}
