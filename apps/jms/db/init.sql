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
    ('Личное', 'Личные и бытовые дела', false),
    ('Спорт', 'Тренировки и активность', false),
    ('Учеба', 'Магистратура, лекции и практики', false),
    ('Работа', 'Рабочие задачи и проекты', false),
    ('Список покупок', 'Продукты и мелочи для дома', false)
RETURNING id, name;

INSERT INTO tasks (name, description, completed, project_id)
SELECT sample.name, sample.description, sample.completed, project.id
FROM (VALUES
    ('Входящие', 'Разобрать заметки за неделю', 'Перенести актуальные дела в нужные проекты', false),
    ('Входящие', 'Попробовать новый редактор заметок', NULL, false),
    ('Личное', 'Записаться к стоматологу', 'Выбрать удобное время на следующей неделе', false),
    ('Личное', 'Разобрать рабочий стол', NULL, true),
    ('Спорт', 'Пробежка 5 км', 'Вечером в парке', true),
    ('Спорт', 'Сходить в тренажёрный зал', 'Силовая тренировка', false),
    ('Учеба', 'Сдать практики по архитектуре корпоративных систем', 'Проверить все четыре приложения и README', false),
    ('Учеба', 'Подготовить конспект к экзамену', 'Повторить основные темы по лекциям', true),
    ('Учеба', 'Подготовить презентацию по НИР', NULL, false),
    ('Список покупок', 'Молоко', NULL, false),
    ('Список покупок', 'Хлеб', NULL, true),
    ('Список покупок', 'Яйца', NULL, false),
    ('Список покупок', 'Овсянка', NULL, true)
) AS sample(project_name, name, description, completed)
JOIN projects AS project ON project.name = sample.project_name
RETURNING id, name, description, completed, project_id;

SELECT * FROM projects;
SELECT * FROM tasks;

COMMIT;
