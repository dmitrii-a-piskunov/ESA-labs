<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="<c:url value='/css/app.css'/>">
    <title>Задачи проекта</title>
</head>
<body>
    <main class="list-page">
        <h1>Задачи проекта <c:out value="${project.name}"/></h1>
        
        <div class="list-actions">
            <a href="<c:url value='/projects'/>">К списку проектов</a>

            <c:url var="newTaskUrl" value="/tasks/new">
                <c:param name="projectId" value="${project.id}"/>
            </c:url>
            <a href="${newTaskUrl}" class="list-create">Новая задача</a>
        </div>

        <c:if test="${empty tasks}">В этом проекте пока нет задач</c:if>
        <ul class="item-list">
            <c:forEach var="task" items="${tasks}">
                <li>
                    <c:out value="${task.name}"/>
                    — <c:out value="${task.completed ? 'Выполнена' : 'Не завершена'}"/>

                    <div class="list-actions">
                        <c:url var="editUrl" value="/tasks/edit">
                            <c:param name="id" value="${task.id}"/>
                        </c:url>
                        <a href="${editUrl}">Редактировать</a>

                        <c:url var="deleteUrl" value="/tasks/delete">
                            <c:param name="id" value="${task.id}"/>
                        </c:url>
                        <a href="${deleteUrl}">Удалить</a>
                    </div>
                </li>
            </c:forEach>
        </ul>
    </main>
</body>
</html>
