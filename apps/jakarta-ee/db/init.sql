BEGIN;

CREATE TABLE projects (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name text NOT NULL,
    description text
);

CREATE TABLE tasks (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name text NOT NULL,
    description text,
    status text NOT NULL CHECK (status IN ('В процессе', 'Выполнена')) DEFAULT 'В процессе',
    project_id integer NOT NULL REFERENCES projects(id) 
);

INSERT INTO projects (name, description)
VALUES
    ('Входящие', 'Задачи без выбранного проекта'),
    ('Учеба', '')
RETURNING id, name;

INSERT INTO tasks (name, project_id)
VALUES
    ('Посмотреть лекцию', 2),
    ('Сделать конспект по лекции', 2)
RETURNING id, name, description, status, project_id;

SELECT * FROM projects;
SELECT * FROM tasks;

COMMIT;