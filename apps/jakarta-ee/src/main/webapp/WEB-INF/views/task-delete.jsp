<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Удаление задачи</title>
</head>
<body>
    <p>Задача «<c:out value="${task.name}"/>» будет удалена безвозвратно. Это действие невозможно отменить.</p>
    <form method="post">
        <button type="submit">Удалить задачу</button>
    </form>
    <c:url var="tasksUrl" value="/tasks">
        <c:param name="projectId" value="${projectId}"/>
    </c:url>
    <a href="${tasksUrl}">Отмена</a>
</body>
</html>
