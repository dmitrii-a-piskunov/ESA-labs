\set ON_ERROR_STOP on
\getenv app_password TASK_TRACKER_APP_PASSWORD

BEGIN;

SELECT 'CREATE ROLE task_tracker_app LOGIN'
WHERE NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'task_tracker_app')
\gexec

ALTER ROLE task_tracker_app LOGIN PASSWORD :'app_password';

COMMIT;

\i /opt/task-tracker/grant-app.sql
