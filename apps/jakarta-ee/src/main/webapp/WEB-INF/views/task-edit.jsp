<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Редактировать задачу</title>
</head>
<body>
    <form method="post">
        <label for="task-name">Название:</label>
        <input id="task-name" type="text" name="name"
            value="<c:out value='${task.name}'/>" required>
        <label for="task-description">Описание:</label>
        <textarea id="task-description" name="description"><c:out value='${task.description}'/></textarea>
        <input id="task-completed" type="checkbox" name="completed" value="true"
            <c:if test="${task.completed}">checked</c:if>>
        <label for="task-completed">Выполнена</label>
        <button type="submit">Сохранить</button>
    </form>
</body>
</html>
