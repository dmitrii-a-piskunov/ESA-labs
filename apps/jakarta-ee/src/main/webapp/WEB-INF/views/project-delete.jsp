<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Удаление проекта</title>
</head>
<body>
    <p>Проект «<c:out value='${project.name}'/>» и все его задачи будут удалены безвозвратно. Это действие невозможно отменить.</p>
    <form method="post">
        <button type="submit">Удалить проект и задачи</button>
    </form>
    <a href="<c:url value='/projects'/>">Отмена</a>
</body>
</html>
