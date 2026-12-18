-- Run in task_tracker_spring after init.sql, as the schema owner or an administrator.
-- The task_tracker_app login role must already exist.
BEGIN;

GRANT USAGE ON SCHEMA public TO task_tracker_app;

GRANT SELECT, INSERT, UPDATE, DELETE
ON TABLE public.projects, public.tasks
TO task_tracker_app;

GRANT USAGE
ON SEQUENCE public.projects_id_seq, public.tasks_id_seq
TO task_tracker_app;

COMMIT;
