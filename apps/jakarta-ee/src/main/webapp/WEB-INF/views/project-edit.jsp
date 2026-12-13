<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="<c:url value='/css/app.css'/>">
    <title>Редактировать проект</title>
</head>
<body>
    <main class="form-card">
        <a class="form-back" href="<c:url value='/projects'/>" aria-label="Отмена" title="Отмена">
            <span aria-hidden="true">←</span>
        </a>
        <h1>Редактировать проект</h1>
        <form method="post">
            <label for="project-name">Название:</label>
            <input id="project-name" type="text" name="name"
                value="<c:out value='${project.name}'/>" required>
            <label for="project-description">Описание:</label>
            <textarea id="project-description" name="description"><c:out value='${project.description}'/></textarea>
            <button type="submit">Сохранить</button>
        </form>
    </main>
</body>
</html>
