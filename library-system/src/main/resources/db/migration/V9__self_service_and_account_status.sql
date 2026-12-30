-- Existing deployments gain scoped self-service permissions and administrator status.

ALTER TABLE admin ADD COLUMN status TINYINT DEFAULT 1 NOT NULL;

INSERT IGNORE INTO sys_permission (perm_key, perm_name, module, description) VALUES
    ('reader:self:update', '修改本人资料', 'reader', 'Reader-owned profile update'),
    ('borrow:return:self', '归还本人借阅', 'borrow', 'Reader-owned return');

INSERT IGNORE INTO sys_role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM sys_role r, sys_permission p
WHERE r.role_key = 'READER'
AND p.perm_key IN ('reader:self:update', 'borrow:return:self');

INSERT IGNORE INTO sys_user_role (user_type, user_id, role_id)
SELECT 'READER', rd.id, r.id
FROM reader rd, sys_role r
WHERE r.role_key = 'READER';

INSERT IGNORE INTO sys_user_role (user_type, user_id, role_id)
SELECT 'ADMIN', a.id, r.id
FROM admin a, sys_role r
WHERE r.role_key = 'SUPER_ADMIN';

INSERT IGNORE INTO sys_user_role (user_type, user_id, role_id)
SELECT 'LIBRARIAN', l.id, r.id
FROM librarian l, sys_role r
WHERE r.role_key = 'LIBRARIAN';
