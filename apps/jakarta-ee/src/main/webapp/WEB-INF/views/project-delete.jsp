<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="<c:url value='/css/app.css'/>">
    <title>Удаление проекта</title>
</head>
<body>
    <main class="form-card">
        <a class="form-back" href="<c:url value='/projects'/>" aria-label="Отмена" title="Отмена">
            <span aria-hidden="true">←</span>
        </a>
        <h1>Удаление проекта</h1>
        <p>Проект «<c:out value='${project.name}'/>» и все его задачи будут удалены безвозвратно. Это действие невозможно отменить.</p>
        <form method="post">
            <button type="submit" class="button-danger">Удалить проект и задачи</button>
        </form>
    </main>
</body>
</html>
