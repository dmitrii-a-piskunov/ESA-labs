<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="<c:url value='/css/app.css'/>">
    <title>Удаление задачи</title>
</head>
<body>
    <main class="form-card">
        <c:url var="tasksUrl" value="/tasks">
            <c:param name="projectId" value="${projectId}"/>
        </c:url>
        <a class="form-back" href="${tasksUrl}" aria-label="Отмена" title="Отмена">
            <span aria-hidden="true">←</span>
        </a>
        <h1>Удаление задачи</h1>
        <p>Задача «<c:out value="${task.name}"/>» будет удалена безвозвратно. Это действие невозможно отменить.</p>
        <form method="post">
            <button type="submit" class="button-danger">Удалить задачу</button>
        </form>
    </main>
</body>
</html>
