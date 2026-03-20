#!/bin/sh

# Convierte DATABASE_URL de formato postgres:// a jdbc:postgresql://
# Render entrega: postgres://user:pass@host:port/dbname
# Spring necesita: jdbc:postgresql://host:port/dbname

if [ -n "$DATABASE_URL" ]; then
    echo "==> Convirtiendo DATABASE_URL al formato JDBC..."

    # Extraer componentes con Python (disponible en alpine)
    JDBC_INFO=$(python3 -c "
import sys, re
url = '$DATABASE_URL'
# Patron: postgres://user:pass@host:port/db o postgres://user:pass@host/db
m = re.match(r'postgres(?:ql)?://([^:]+):([^@]+)@([^/]+)/(.+)', url)
if m:
    user, pwd, host, db = m.groups()
    print('jdbc:postgresql://' + host + '/' + db)
    print(user)
    print(pwd)
else:
    print('ERROR')
    sys.exit(1)
")

    JDBC_URL=$(echo "$JDBC_INFO" | sed -n '1p')
    DB_USER=$(echo "$JDBC_INFO" | sed -n '2p')
    DB_PASS=$(echo "$JDBC_INFO" | sed -n '3p')

    export SPRING_DATASOURCE_URL="$JDBC_URL"
    export SPRING_DATASOURCE_USERNAME="$DB_USER"
    export SPRING_DATASOURCE_PASSWORD="$DB_PASS"

    echo "==> JDBC URL configurada: $JDBC_URL"
    echo "==> Usuario: $DB_USER"
else
    echo "==> ADVERTENCIA: DATABASE_URL no definida"
fi

exec java -jar /app/app.jar
