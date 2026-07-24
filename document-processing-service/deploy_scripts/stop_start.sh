#!/bin/sh

set -e
mount_point=/opt/document-processing-service
service_name=document-processing-service
app_ver=@project.version@
image_name=${service_name}:${app_ver}

echo "Сборка образа ${image_name}."

docker build \
  --no-cache \
  --build-arg="JAR_FILE=${service_name}-${app_ver}.jar" \
  -t "${image_name}" .

echo "Сборка образа ${image_name} успешно завершена."

is_service_exist=$(docker ps -a -q  --no-trunc --filter="name=^/${service_name}$")

if [ "${#is_service_exist}" -gt 0 ]; then
    echo "Остановка сервиса ${service_name}."
    docker compose --project-directory="${mount_point}" rm --force --stop "${service_name}"
    echo "Сервис ${service_name} остановлен."
fi

echo "Запуск сервиса ${service_name}."

docker compose --project-directory="${mount_point}" up --detach --wait --wait-timeout 120 "${service_name}"

echo "Сервис ${service_name} версии ${app_ver} успешно запущен."