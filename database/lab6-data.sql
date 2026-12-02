-- Run after deploying lab 6 and loading the sample user from lab4-data.sql.
-- Initialize the local tutorial account only if its password is still unset.
USE parkinglot;

START TRANSACTION;

UPDATE users
SET password = SHA2('admin', 256)
WHERE username = 'admin' AND password IS NULL;

INSERT INTO usergroups (username, usergroup)
SELECT u.username, lab_roles.role_name
FROM users u
CROSS JOIN (
    SELECT 'READ_CARS' AS role_name
    UNION ALL SELECT 'WRITE_CARS'
    UNION ALL SELECT 'READ_USERS'
    UNION ALL SELECT 'WRITE_USERS'
) AS lab_roles
WHERE u.username = 'admin'
  AND NOT EXISTS (
      SELECT 1 FROM usergroups g
      WHERE g.username = u.username AND g.usergroup = lab_roles.role_name
  );

COMMIT;
