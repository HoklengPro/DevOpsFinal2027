FROM eclipse-temurin:23-jdk
ENV DEBIAN_FRONTEND=noninteractive \
    APP_DIR=/opt/terrain-rental-api \
    JAVA_HOME=/opt/java/openjdk \
    PATH="/opt/java/openjdk/bin:${PATH}"
RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        ca-certificates \
        curl \
        git \
        mysql-client \
        nginx \
        keepalived \
        openssh-server \
        php-cli \
        rsync \
        supervisor \
    && apt-get clean \
    && rm -rf /var/lib/apt/lists/* \
    && mkdir -p /var/run/sshd /etc/nginx/conf.d /etc/keepalived \
    && sed -i 's/#PermitRootLogin prohibit-password/PermitRootLogin yes/' /etc/ssh/sshd_config \
    && sed -i 's/#PasswordAuthentication yes/PasswordAuthentication yes/' /etc/ssh/sshd_config \
    && echo 'root:Hello@123' | chpasswd \
    && rm -f /etc/nginx/sites-enabled/default

COPY nginx/default.conf /etc/nginx/conf.d/default.conf
COPY nginx/lb.conf /etc/nginx/lb.conf.template
COPY keepalived.conf.template /etc/keepalived/keepalived.conf.template
COPY supervisord.conf /etc/supervisor/conf.d/supervisord.conf
COPY supervisord-lb.conf /etc/supervisor/conf.d/supervisord-lb.conf

RUN cat > /usr/local/bin/entrypoint.sh <<'EOF'
#!/usr/bin/env bash
set -euo pipefail

APP_DIR="${APP_DIR:-/opt/terrain-rental-api}"
REPO_URL="${SPRINGBOOT_REPO_URL:-https://github.com/HoklengPro/DevOpsFinal2027.git}"
LOCAL_SOURCE="${LOCAL_SOURCE:-/workspace/terrain-rental-api}"
DB_HOST="${DB_HOST:-mysql}"
DB_NAME="${DB_NAME:-HoklengPro-db}"
DB_USER="${DB_USER:-root}"
DB_PASSWORD="${DB_PASSWORD:-Hello@123}"

cat > /usr/local/bin/run-springboot.sh <<RUNSCRIPT
#!/usr/bin/env bash
set -euo pipefail

APP_DIR="${APP_DIR}"
DB_HOST="${DB_HOST}"
DB_NAME="${DB_NAME}"
DB_USER="${DB_USER}"
DB_PASSWORD="${DB_PASSWORD}"

echo "Waiting for MySQL at \${DB_HOST}..."
until mysqladmin ping -h "\${DB_HOST}" -u "\${DB_USER}" -p"\${DB_PASSWORD}" --silent; do
  sleep 2
done

if [[ -f "${LOCAL_SOURCE}/build.gradle" ]]; then
  echo "Using mounted Spring Boot source from ${LOCAL_SOURCE}"
  rsync -a --exclude '.gradle' --exclude 'build' --exclude '.git' "${LOCAL_SOURCE}/" "\${APP_DIR}/"
else
  if [[ ! -d "\${APP_DIR}/.git" ]]; then
    echo "Cloning Spring Boot project from ${REPO_URL}"
    rm -rf "\${APP_DIR}"
    git clone "${REPO_URL}" "\${APP_DIR}"
  fi
fi

cd "\${APP_DIR}"

if grep -q 'JavaLanguageVersion.of(21)' build.gradle; then
  sed -i 's/JavaLanguageVersion.of(21)/JavaLanguageVersion.of(23)/' build.gradle
fi

cat > src/main/resources/application-local.properties <<LOCALPROPS
spring.datasource.username=\${DB_USER}
spring.datasource.password=\${DB_PASSWORD}
LOCALPROPS

export DB_USERNAME="\${DB_USER}"
export DB_PASSWORD="\${DB_PASSWORD}"
export SPRING_DATASOURCE_URL="jdbc:mysql://\${DB_HOST}:3306/\${DB_NAME}?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"

./gradlew bootRun --no-daemon
RUNSCRIPT

chmod +x /usr/local/bin/run-springboot.sh
mkdir -p /var/log/supervisor

SERVER_ROLE="${SERVER_ROLE:-web}"
VIRTUAL_IP="${VIRTUAL_IP:-172.28.0.100}"
KEEPALIVED_STATE="${KEEPALIVED_STATE:-BACKUP}"
KEEPALIVED_PRIORITY="${KEEPALIVED_PRIORITY:-100}"
WEB_BACKEND_HOST="${WEB_BACKEND_HOST:-web-server}"

sed \
  -e "s/__VIRTUAL_IP__/${VIRTUAL_IP}/g" \
  -e "s/__KEEPALIVED_STATE__/${KEEPALIVED_STATE}/g" \
  -e "s/__KEEPALIVED_PRIORITY__/${KEEPALIVED_PRIORITY}/g" \
  /etc/keepalived/keepalived.conf.template > /etc/keepalived/keepalived.conf

if [[ "${SERVER_ROLE}" == "lb" ]]; then
  sed "s/__WEB_BACKEND_HOST__/${WEB_BACKEND_HOST}/g" \
    /etc/nginx/lb.conf.template > /etc/nginx/conf.d/default.conf
  cp /etc/supervisor/conf.d/supervisord-lb.conf /etc/supervisor/conf.d/supervisord.conf
else
  cat >> /etc/supervisor/conf.d/supervisord.conf <<'SUPERVISOR_KEEPALIVED'

[program:keepalived]
command=/usr/sbin/keepalived -n -l
autostart=true
autorestart=true
priority=40
SUPERVISOR_KEEPALIVED
fi

exec /usr/bin/supervisord -c /etc/supervisor/conf.d/supervisord.conf
EOF

RUN chmod +x /usr/local/bin/entrypoint.sh

EXPOSE 22 80 8080

ENTRYPOINT ["/usr/local/bin/entrypoint.sh"]
