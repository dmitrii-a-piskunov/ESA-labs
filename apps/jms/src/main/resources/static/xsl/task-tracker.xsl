<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="html" encoding="UTF-8" indent="yes"/>

    <xsl:template match="/">
        <html lang="ru">
            <head>
                <meta charset="UTF-8"/>
                <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
                <link rel="stylesheet" href="/css/app.css"/>
                <title>Task Tracker — REST XML/XSL</title>
            </head>
            <body>
                <main class="list-page">
                    <div class="list-actions" style="margin-bottom: 1rem;">
                        <a class="list-create" href="/projects">Веб-интерфейс</a>
                        <xsl:if test="not(projects)">
                            <a class="list-create" href="/api/projects">Все проекты (API)</a>
                        </xsl:if>
                    </div>
                    <xsl:apply-templates/>
                </main>
            </body>
        </html>
    </xsl:template>

    <xsl:template match="projects">
        <h1>Проекты (REST XML)</h1>
        <xsl:choose>
            <xsl:when test="count(project) = 0">
                <p class="empty-task-list">Список проектов пуст</p>
            </xsl:when>
            <xsl:otherwise>
                <ul class="item-list">
                    <xsl:for-each select="project">
                        <li>
                            <div class="item-summary">
                                <div>
                                    <strong>
                                        <xsl:value-of select="name"/>
                                    </strong>
                                    <xsl:if test="inbox = 'true'">
                                        <span> (системный)</span>
                                    </xsl:if>
                                </div>
                                <xsl:if test="string-length(normalize-space(description)) &gt; 0">
                                    <div style="color: #586579; margin-top: 0.25rem;">
                                        <xsl:value-of select="description"/>
                                    </div>
                                </xsl:if>
                            </div>
                            <div class="item-actions">
                                <a class="list-create" href="/api/projects/{id}">Проект #<xsl:value-of select="id"/></a>
                                <a class="list-create" href="/api/projects/{id}/tasks">Задачи</a>
                            </div>
                        </li>
                    </xsl:for-each>
                </ul>
            </xsl:otherwise>
        </xsl:choose>
    </xsl:template>

    <xsl:template match="project">
        <div class="form-card" style="margin: 0; max-width: none;">
            <h1>Проект: <xsl:value-of select="name"/></h1>
            <p><strong>ID:</strong> <xsl:value-of select="id"/></p>
            <p>
                <strong>Описание:</strong>
                <xsl:choose>
                    <xsl:when test="string-length(normalize-space(description)) &gt; 0">
                        <xsl:text> </xsl:text><xsl:value-of select="description"/>
                    </xsl:when>
                    <xsl:otherwise> —</xsl:otherwise>
                </xsl:choose>
            </p>
            <p>
                <strong>Входящие (защищён от удаления):</strong>
                <xsl:choose>
                    <xsl:when test="inbox = 'true'"> да</xsl:when>
                    <xsl:otherwise> нет</xsl:otherwise>
                </xsl:choose>
            </p>
            <div class="list-actions">
                <a class="list-create" href="/api/projects/{id}/tasks">Открыть задачи проекта</a>
                <a class="list-create" href="/api/projects">← К списку проектов</a>
            </div>
        </div>
    </xsl:template>

    <xsl:template match="tasks">
        <h1>Задачи проекта: <xsl:value-of select="projectName"/></h1>
        <div class="list-actions">
            <a class="list-create" href="/api/projects/{projectId}">← Карточка проекта #<xsl:value-of select="projectId"/></a>
        </div>
        <xsl:choose>
            <xsl:when test="count(task) = 0">
                <p class="empty-task-list">В этом проекте пока нет задач</p>
            </xsl:when>
            <xsl:otherwise>
                <ul class="item-list">
                    <xsl:for-each select="task">
                        <li>
                            <div class="item-summary">
                                <div>
                                    <strong>
                                        <xsl:value-of select="name"/>
                                    </strong>
                                    <span>
                                        <xsl:choose>
                                            <xsl:when test="completed = 'true'"> — Выполнена</xsl:when>
                                            <xsl:otherwise> — Не выполнена</xsl:otherwise>
                                        </xsl:choose>
                                    </span>
                                </div>
                                <xsl:if test="string-length(normalize-space(description)) &gt; 0">
                                    <div style="color: #586579; margin-top: 0.25rem;">
                                        <xsl:value-of select="description"/>
                                    </div>
                                </xsl:if>
                            </div>
                            <div class="item-actions">
                                <a class="list-create" href="/api/tasks/{id}">Задача #<xsl:value-of select="id"/></a>
                            </div>
                        </li>
                    </xsl:for-each>
                </ul>
            </xsl:otherwise>
        </xsl:choose>
    </xsl:template>

    <xsl:template match="task">
        <div class="form-card" style="margin: 0; max-width: none;">
            <h1>Задача: <xsl:value-of select="name"/></h1>
            <p><strong>ID:</strong> <xsl:value-of select="id"/></p>
            <p>
                <strong>Описание:</strong>
                <xsl:choose>
                    <xsl:when test="string-length(normalize-space(description)) &gt; 0">
                        <xsl:text> </xsl:text><xsl:value-of select="description"/>
                    </xsl:when>
                    <xsl:otherwise> —</xsl:otherwise>
                </xsl:choose>
            </p>
            <p>
                <strong>Статус:</strong>
                <xsl:choose>
                    <xsl:when test="completed = 'true'"> Выполнена</xsl:when>
                    <xsl:otherwise> Не выполнена</xsl:otherwise>
                </xsl:choose>
            </p>
            <p>
                <strong>Проект:</strong>
                <xsl:text> </xsl:text>
                <a href="/api/projects/{projectId}">
                    <xsl:value-of select="projectName"/> (#<xsl:value-of select="projectId"/>)
                </a>
            </p>
            <div class="list-actions">
                <a class="list-create" href="/api/projects/{projectId}/tasks">← К задачам проекта</a>
                <a class="list-create" href="/api/projects/{projectId}">Карточка проекта</a>
            </div>
        </div>
    </xsl:template>

    <xsl:template match="error">
        <div class="form-card" style="margin: 0; max-width: none;">
            <h1><xsl:value-of select="status"/> — <xsl:value-of select="error"/></h1>
            <p><xsl:value-of select="message"/></p>
            <a class="list-create" href="/api/projects">← К списку проектов</a>
        </div>
    </xsl:template>
</xsl:stylesheet>
