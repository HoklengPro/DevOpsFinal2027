FROM jenkins/jenkins:lts-jdk21

USER root

RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        ansible \
        git \
        openssh-client \
        sshpass \
    && apt-get clean \
    && rm -rf /var/lib/apt/lists/*

USER jenkins
