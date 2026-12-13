<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="<c:url value='/css/app.css'/>">
    <title>Проекты</title>
</head>
<body>
    <main class="list-page">
        <h1>Проекты</h1>
        <a href="<c:url value='/project-new.html'/>" class="list-create">Новый проект</a>

        <ul class="item-list">
            <c:forEach var="project" items="${projects}">
                <li>
                    <c:url var="tasksUrl" value="/tasks">
                        <c:param name="projectId" value="${project.id}"/>
                    </c:url>
                    <a href="${tasksUrl}"><c:out value="${project.name}"/></a>

                    <div class="list-actions">
                        <c:url var="editUrl" value="/projects/edit">
                            <c:param name="id" value="${project.id}"/>
                        </c:url>
                        <a href="${editUrl}">Редактировать</a>

                        <c:if test="${not project.inbox}">
                            <c:url var="deleteUrl" value="/projects/delete">
                                <c:param name="id" value="${project.id}"/>
                            </c:url>
                            <a href="${deleteUrl}">Удалить</a>
                        </c:if>
                    </div>
                </li>
            </c:forEach>
        </ul>
    </main>
</body>
</html>
