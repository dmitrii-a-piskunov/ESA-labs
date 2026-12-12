<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Новая задача</title>
</head>
<body>
    <p>Проект: <c:out value="${project.name}"/></p>
    <form method="post">
        <label for="task-name">Название:</label>
        <input id="task-name" type="text" name="name" required>
        <label for="task-description">Описание:</label>
        <textarea id="task-description" name="description"></textarea>
        <button type="submit">Создать задачу</button>
    </form>
</body>
</html>
