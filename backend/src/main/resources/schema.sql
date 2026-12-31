CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    nickname VARCHAR(60) NOT NULL,
    email VARCHAR(150) NOT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS lab_role (
    code VARCHAR(32) PRIMARY KEY
);
CREATE TABLE IF NOT EXISTS lab_permission (
    code VARCHAR(50) PRIMARY KEY
);
CREATE TABLE IF NOT EXISTS lab_role_permission (
    role_code VARCHAR(32) NOT NULL,
    permission_code VARCHAR(50) NOT NULL,
    PRIMARY KEY(role_code,permission_code),
    FOREIGN KEY(role_code) REFERENCES lab_role(code),
    FOREIGN KEY(permission_code) REFERENCES lab_permission(code)
);
CREATE TABLE IF NOT EXISTS lab_account (
    username VARCHAR(50) PRIMARY KEY,
    display_name VARCHAR(60) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role_code VARCHAR(32) NOT NULL,
    FOREIGN KEY(role_code) REFERENCES lab_role(code)
);
INSERT INTO lab_role(code) SELECT 'ADMIN' WHERE NOT EXISTS (SELECT 1 FROM lab_role WHERE code='ADMIN');
INSERT INTO lab_role(code) SELECT 'USER' WHERE NOT EXISTS (SELECT 1 FROM lab_role WHERE code='USER');
INSERT INTO lab_permission(code) SELECT 'users:manage' WHERE NOT EXISTS (SELECT 1 FROM lab_permission WHERE code='users:manage');
INSERT INTO lab_permission(code) SELECT 'ai:preview' WHERE NOT EXISTS (SELECT 1 FROM lab_permission WHERE code='ai:preview');
INSERT INTO lab_role_permission(role_code,permission_code)
SELECT r.code,p.code FROM lab_role r CROSS JOIN lab_permission p
WHERE (r.code='ADMIN' OR (r.code='USER' AND p.code='ai:preview'))
AND NOT EXISTS (SELECT 1 FROM lab_role_permission rp WHERE rp.role_code=r.code AND rp.permission_code=p.code);
