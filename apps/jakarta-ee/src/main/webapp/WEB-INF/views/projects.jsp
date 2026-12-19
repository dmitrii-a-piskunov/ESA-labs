<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="<c:url value='/css/app.css'/>">
    <title>Все проекты</title>
</head>
<body>
    <main class="list-page tasks-layout">
        <%@ include file="project-sidebar.jspf" %>
        <section class="tasks-content">
            <h1>Все проекты</h1>
            <a href="<c:url value='/project-new.html'/>" class="list-create">Новый проект</a>

            <ul class="item-list">
                <c:forEach var="project" items="${projects}">
                    <li class="project-card">
                        <div class="item-summary">
                            <c:url var="tasksUrl" value="/tasks">
                                <c:param name="projectId" value="${project.id}"/>
                            </c:url>
                            <a class="project-link" href="${tasksUrl}">
                                <c:out value="${project.name}"/>
                            </a>
                        </div>

                        <div class="item-actions">
                            <c:url var="editUrl" value="/projects/edit">
                                <c:param name="id" value="${project.id}"/>
                            </c:url>
                            <a class="icon-action" href="${editUrl}"
                                aria-label="Редактировать" title="Редактировать">
                                <span aria-hidden="true">✎</span>
                            </a>

                            <c:if test="${not project.inbox}">
                                <c:url var="deleteUrl" value="/projects/delete">
                                    <c:param name="id" value="${project.id}"/>
                                </c:url>
                                <a class="icon-action icon-action-danger" href="${deleteUrl}"
                                    aria-label="Удалить" title="Удалить">
                                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                        stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"
                                        aria-hidden="true">
                                        <path d="M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13M10 11v5m4-5v5"/>
                                    </svg>
                                </a>
                            </c:if>
                        </div>
                    </li>
                </c:forEach>
            </ul>
        </section>
    </main>
</body>
</html>
