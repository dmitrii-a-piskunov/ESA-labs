<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="<c:url value='/css/app.css'/>">
    <title>Редактировать задачу</title>
</head>
<body>
    <main class="form-card">
        <c:url var="tasksUrl" value="/tasks">
            <c:param name="projectId" value="${task.project.id}"/>
        </c:url>
        <a class="form-back" href="${tasksUrl}" aria-label="Отмена" title="Отмена">
            <span aria-hidden="true">←</span>
        </a>
        <h1>Редактировать задачу</h1>
        <form method="post">
            <label for="task-name">Название:</label>
            <input id="task-name" type="text" name="name"
                value="<c:out value='${task.name}'/>" required>
            <label for="task-description">Описание:</label>
            <textarea id="task-description" name="description"><c:out value='${task.description}'/></textarea>
            <div class="checkbox-row">
                <input id="task-completed" type="checkbox" name="completed" value="true"
                    aria-label="Задача выполнена"
                    <c:if test="${task.completed}">checked</c:if>>
                <label for="task-completed">
                    <span class="status-incomplete">Не выполнена</span>
                    <span class="status-complete">Выполнена</span>
                </label>
            </div>
            <button type="submit">Сохранить</button>
        </form>
    </main>
</body>
</html>
