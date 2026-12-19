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
    completed boolean NOT NULL DEFAULT false,
    project_id integer NOT NULL REFERENCES projects(id) ON DELETE CASCADE
);

CREATE TABLE audit_log (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    change_type text NOT NULL,
    entity_type text NOT NULL,
    entity_id integer NOT NULL,
    details text NOT NULL,
    changed_at timestamptz NOT NULL DEFAULT now()
);

INSERT INTO projects (name, description, is_inbox)
VALUES
    ('Входящие', 'Задачи без выбранного проекта', true),
    ('Учеба', 'Лекции и практические занятия', false),
    ('Дом', 'Бытовые дела на неделю', false),
    ('Поездка', 'Подготовка к поездке на выходные', false),
    ('Идеи', 'Пустой проект для новых задач', false)
RETURNING id, name;

INSERT INTO tasks (name, description, completed, project_id)
SELECT sample.name, sample.description, sample.completed, project.id
FROM (VALUES
    ('Входящие', 'Разобрать заметки', 'Решить, какие заметки перенести в проекты', false),
    ('Учеба', 'Посмотреть лекцию', 'Раздел об архитектуре Jakarta EE', true),
    ('Учеба', 'Законспектировать лекцию', NULL, false),
    ('Учеба', 'Подготовиться к практическому занятию', 'Повторить работу с JPA', false),
    ('Дом', 'Составить список покупок', NULL, true),
    ('Дом', 'Разобрать рабочий стол', NULL, false),
    ('Поездка', 'Проверить расписание поездов', NULL, true),
    ('Поездка', 'Выбрать маршрут прогулки', 'Отметить места на карте', false),
    ('Поездка', 'Собрать рюкзак', NULL, false)
) AS sample(project_name, name, description, completed)
JOIN projects AS project ON project.name = sample.project_name
RETURNING id, name, description, completed, project_id;

SELECT * FROM projects;
SELECT * FROM tasks;

COMMIT;
