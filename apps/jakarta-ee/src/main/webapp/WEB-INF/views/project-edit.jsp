<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Редактировать проект</title>
</head>
<body>
    <form method="post">
        <label for="project-name">Название:</label>
        <input id="project-name" type="text" name="name"
            value="<c:out value='${project.name}'/>" required>
        <label for="project-description">Описание:</label>
        <textarea id="project-description" name="description"><c:out value='${project.description}'/></textarea>
        <button type="submit">Сохранить</button>
    </form>
</body>
</html>
