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
    <main class="list-page tasks-layout">
        <%@ include file="project-sidebar.jspf" %>
        <section class="tasks-content">
            <h1>Задачи проекта <c:out value="${project.name}"/></h1>

            <div class="list-actions">

                <c:url var="newTaskUrl" value="/tasks/new">
                    <c:param name="projectId" value="${project.id}"/>
                </c:url>
                <a href="${newTaskUrl}" class="list-create">Новая задача</a>
            </div>

            <c:if test="${empty tasks}">
                <p class="empty-task-list">В этом проекте пока нет задач</p>
            </c:if>
            <c:url var="completedUrl" value="/tasks/completed"/>
            <ul class="item-list">
                <c:forEach var="task" items="${tasks}">
                    <li class="task-item">
                        <form class="checkbox-row" method="post" action="${completedUrl}">
                            <input type="hidden" name="id" value="${task.id}">
                            <input type="hidden" name="completed" value="${task.completed}">
                            <input id="task-completed-${task.id}" type="checkbox"
                                aria-label="Задача выполнена: <c:out value='${task.name}'/>"
                                onchange="this.form.elements.namedItem('completed').value = String(this.checked); this.form.requestSubmit();"
                                <c:if test="${task.completed}">checked</c:if>>
                        </form>
                        <div class="item-summary">
                            <label class="task-toggle" for="task-completed-${task.id}">
                                <c:out value="${task.name}"/>
                            </label>
                        </div>

                        <div class="item-actions">
                            <c:url var="editUrl" value="/tasks/edit">
                                <c:param name="id" value="${task.id}"/>
                            </c:url>
                            <a class="icon-action" href="${editUrl}"
                                aria-label="Редактировать" title="Редактировать">
                                <span aria-hidden="true">✎</span>
                            </a>

                            <c:url var="deleteUrl" value="/tasks/delete">
                                <c:param name="id" value="${task.id}"/>
                            </c:url>
                            <a class="icon-action icon-action-danger" href="${deleteUrl}"
                                aria-label="Удалить" title="Удалить">
                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                    stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"
                                    aria-hidden="true">
                                    <path d="M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13M10 11v5m4-5v5"/>
                                </svg>
                            </a>
                        </div>
                    </li>
                </c:forEach>
            </ul>
        </section>
    </main>
</body>
</html>
