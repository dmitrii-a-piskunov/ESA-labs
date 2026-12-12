BEGIN;

CREATE TABLE projects (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name text NOT NULL,
    description text,
    is_inbox boolean NOT NULL DEFAULT false
);

CREATE TABLE tasks (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name text NOT NULL,
    description text,
    status text NOT NULL CHECK (status IN ('В процессе', 'Выполнена')) DEFAULT 'В процессе',
    project_id integer NOT NULL REFERENCES projects(id) ON DELETE CASCADE
);

INSERT INTO projects (name, description, is_inbox)
VALUES
    ('Входящие', 'Задачи без выбранного проекта', true),
    ('Учеба', '', false)
RETURNING id, name;

INSERT INTO tasks (name, project_id)
VALUES
    ('Посмотреть лекцию', 2),
    ('Сделать конспект по лекции', 2)
RETURNING id, name, description, status, project_id;

SELECT * FROM projects;
SELECT * FROM tasks;

COMMIT;
