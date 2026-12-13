#!/bin/sh
set -eu

asadmin=/opt/glassfish8/bin/asadmin
configured=/opt/glassfish8/glassfish/domains/domain1/.task-tracker-configured

if [ ! -f "$configured" ]; then
    "$asadmin" start-domain domain1

    umask 077
    password_file=$(mktemp)
    trap 'rm -f "$password_file"' EXIT
    printf 'AS_ADMIN_ALIASPASSWORD=%s\n' "${TASK_TRACKER_APP_PASSWORD:?Missing application database password}" > "$password_file"
    "$asadmin" --passwordfile "$password_file" create-password-alias task-tracker-db
    rm -f "$password_file"
    trap - EXIT

    "$asadmin" create-jdbc-connection-pool \
        --datasourceclassname org.postgresql.ds.PGSimpleDataSource \
        --restype javax.sql.DataSource \
        --property 'serverName=db:portNumber=5432:databaseName=task_tracker:user=task_tracker_app:password=${ALIAS\=task-tracker-db}' \
        TaskTrackerPool
    "$asadmin" create-jdbc-resource --connectionpoolid TaskTrackerPool jdbc/TaskTracker
    "$asadmin" ping-connection-pool TaskTrackerPool
    "$asadmin" deploy --contextroot task-tracker /opt/task-tracker.war
    "$asadmin" stop-domain domain1
    touch "$configured"
fi

exec "$asadmin" start-domain --verbose domain1
