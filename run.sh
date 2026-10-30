#!/bin/sh
# "down -v" primeiro para a base de dados ser recriada a partir das anotacoes JPA e do data.sql
docker compose down -v
docker compose up --build
