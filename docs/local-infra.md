# Local Infra (Docker)

This project can run MySQL, Redis, Zookeeper, Kafka, and Kafka UI locally via Docker Compose.

## Prerequisites

- Docker Desktop (or Docker Engine + Compose plugin)

## Start

```bash
# macOS/Linux
cp .env.docker.example .env.docker

# Windows PowerShell
Copy-Item .env.docker.example .env.docker
```

```bash
docker compose --env-file .env.docker -f docker-compose.infra.yml up -d
```

## Stop

```bash
docker compose --env-file .env.docker -f docker-compose.infra.yml down
```

To delete all local data volumes:

```bash
docker compose --env-file .env.docker -f docker-compose.infra.yml down -v
```

## Check status

```bash
docker compose --env-file .env.docker -f docker-compose.infra.yml ps
docker compose --env-file .env.docker -f docker-compose.infra.yml logs -f kafka
```

## Default ports

- MySQL (host): `3307`
- Redis: `6379`
- Zookeeper: `2181`
- Kafka (internal listener): `9092`
- Kafka (host listener): `29092`
- Kafka UI: `28080`

## App env alignment

- Docker Compose variables come from `.env.docker`.
- Spring app variables come from `.env.local`.
- If Spring app runs on your host machine, set `KAFKA_BOOTSTRAP_SERVERS=localhost:29092`.
