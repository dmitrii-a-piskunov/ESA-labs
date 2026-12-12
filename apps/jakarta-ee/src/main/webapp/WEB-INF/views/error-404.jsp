<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>404 — Не найдено</title>
</head>
<body>
    <h1>404 — Не найдено</h1>
    <p><c:out value="${requestScope.errorMessage}" default="Запрошенная страница или запись не найдена."/></p>
</body>
</html>
