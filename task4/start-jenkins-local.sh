#!/usr/bin/env bash
set -euo pipefail

# Run Jenkins locally on port 9090 (Spring Boot Task 2 uses 8080).
JENKINS_WAR="/opt/homebrew/opt/jenkins-lts/libexec/jenkins.war"
JAVA_BIN="/opt/homebrew/opt/openjdk@21/bin/java"
JENKINS_PORT="${JENKINS_PORT:-9090}"

if [[ ! -f "$JENKINS_WAR" ]]; then
  echo "Install Jenkins first: brew install jenkins-lts"
  exit 1
fi

brew services stop jenkins-lts >/dev/null 2>&1 || true

echo "Starting local Jenkins on http://localhost:${JENKINS_PORT}"
echo "Initial password: cat ~/.jenkins/secrets/initialAdminPassword"

exec "$JAVA_BIN" -Dmail.smtp.starttls.enable=true \
  -jar "$JENKINS_WAR" \
  --httpListenAddress=127.0.0.1 \
  --httpPort="$JENKINS_PORT"
