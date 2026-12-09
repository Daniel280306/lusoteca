#!/bin/sh
# "down" primeiro para a base de dados ser recriada com o schema.sql e o data.sql atuais
docker compose down
docker compose up --build
