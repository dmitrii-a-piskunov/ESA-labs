<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="<c:url value='/css/app.css'/>">
    <title>404 — Не найдено</title>
</head>
<body>
    <main class="form-card">
        <a class="form-back" href="<c:url value='/projects'/>" aria-label="К списку проектов" title="К списку проектов">
            <span aria-hidden="true">←</span>
        </a>
        <h1>404 — Не найдено</h1>
        <p><c:out value="${requestScope.errorMessage}" default="Запрошенная страница или запись не найдена."/></p>
    </main>
</body>
</html>
