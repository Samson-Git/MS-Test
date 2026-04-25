# Docker Setup Guide

This project uses Docker and Docker Compose to containerize the Angular frontend and Spring Boot backend applications.

## Prerequisites

- Docker (version 20.10 or higher)
- Docker Compose (version 1.29 or higher)
- Git

## Project Structure

```
MS-Test/
├── backend/               # Spring Boot Java application
│   ├── Dockerfile        # Backend Docker configuration
│   ├── mvnw
│   ├── pom.xml
│   └── src/
├── frontend/             # Angular application
│   ├── Dockerfile        # Frontend Docker configuration
│   ├── package.json
│   └── src/
├── docker-compose.yml    # Docker Compose orchestration
├── .env.example          # Environment variables template
└── DOCKER_SETUP.md       # This file
```

## Quick Start

### 1. Clone or navigate to the project directory

```bash
cd MS-Test
```

### 2. (Optional) Create a .env file

```bash
cp .env.example .env
```

You can modify `.env` to customize the environment variables.

### 3. Build and run the containers

```bash
docker-compose up --build
```

The `--build` flag will rebuild the images based on your source code.

### 4. Access the applications

- **Frontend**: http://localhost:4200
- **Backend**: http://localhost:8080
- **Backend Actuator**: http://localhost:8080/actuator/health

### 5. Stop the containers

```bash
docker-compose down
```

## Available Commands

### Start services in the background

```bash
docker-compose up -d
```

### View logs

```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f backend
docker-compose logs -f frontend
```

### Rebuild images

```bash
docker-compose build --no-cache
```

### Stop services

```bash
docker-compose stop
```

### Remove containers, networks, and volumes

```bash
docker-compose down
```

### Remove everything including images

```bash
docker-compose down -v --rmi all
```

## Services

### PostgreSQL Database Service

- **Port**: 5432
- **Username**: root
- **Password**: pwd2change
- **Database**: ms_test_db
- **Container Name**: ms-test-db
- **Image**: postgres:16-alpine

**Features**:
- Health checks enabled
- Persistent data volume (`postgres-data`)
- Alpine Linux for minimal footprint
- Restart policy: unless-stopped

### Backend Service

- **Port**: 8080
- **Health Check**: `/actuator/health`
- **Stack**: Spring Boot 4.0.6, Java 21, Maven
- **Container Name**: ms-test-backend
- **Database Connection**: PostgreSQL at `db:5432`

**Features**:
- Multi-stage Docker build for optimized image size
- Alpine Linux for minimal footprint
- Automatic health checks
- Waits for PostgreSQL to be healthy before starting
- Restart policy: unless-stopped
- Log volume for persistence

### Frontend Service

- **Port**: 4200
- **Stack**: Angular 21, Node.js
- **Container Name**: ms-test-frontend

**Features**:
- Multi-stage Docker build
- Node.js Alpine image
- Server-Side Rendering (SSR) support
- Automatic health checks
- Waits for backend to be healthy before starting
- Restart policy: unless-stopped
- Log volume for persistence

## Networking

Services communicate via a bridge network named `ms-network`. This allows:
- Frontend to reach backend at `http://backend:8080`
- Backend to reach frontend at `http://frontend:4200`

## Volumes

The compose file creates persistent volumes for:
- `postgres-data`: PostgreSQL database persistence
- `backend-logs`: Backend application logs
- `frontend-logs`: Frontend application logs

These volumes ensure data persistence across container restarts.

## Environment Variables

### Database

- `DB_HOST`: Database hostname (default: db)
- `DB_PORT`: Database port (default: 5432)
- `DB_NAME`: Database name (default: ms_test_db)
- `DB_USERNAME`: Database username (default: root)
- `DB_PASSWORD`: Database password (default: pwd2change)

### Backend

- `SPRING_APPLICATION_NAME`: Application name (default: backend)
- `SPRING_PROFILES_ACTIVE`: Active Spring profile (default: docker)
- `SERVER_PORT`: Port the backend runs on (default: 8080)

### Frontend

- `NODE_ENV`: Node environment (default: production)

## Customization

### Modifying Ports

Edit `docker-compose.yml`:
```yaml
services:
  backend:
    ports:
      - "8080:8080"  # Change first number to use a different host port

  frontend:
    ports:
      - "4200:4200"  # Change first number to use a different host port
```

### Adding Environment Variables

Add to `docker-compose.yml` under the service's `environment` section:
```yaml
services:
  backend:
    environment:
      - SPRING_APPLICATION_NAME=backend
      - NEW_VARIABLE=value
```

### Customizing Database Credentials

Edit the `db` service in `docker-compose.yml`:
```yaml
services:
  db:
    environment:
      - POSTGRES_USER=your_username
      - POSTGRES_PASSWORD=your_password
      - POSTGRES_DB=your_database
```

And update the backend environment variables to match:
```yaml
services:
  backend:
    environment:
      - DB_HOST=db
      - DB_PORT=5432
      - DB_NAME=your_database
      - DB_USERNAME=your_username
      - DB_PASSWORD=your_password
```

## Troubleshooting

### Containers won't start

1. Check logs:
   ```bash
   docker-compose logs -f
   ```

2. Ensure ports are not already in use:
   ```bash
   # Windows
   netstat -ano | findstr :8080
   netstat -ano | findstr :4200
   
   # Mac/Linux
   lsof -i :8080
   lsof -i :4200
   ```

### Frontend can't reach backend

Ensure the frontend is using the correct backend URL. In development, use:
- Within containers: `http://backend:8080`
- From host machine: `http://localhost:8080`

### Build fails

1. Clear Docker cache and rebuild:
   ```bash
   docker-compose build --no-cache
   ```

2. Check that all source files are in place:
   - Backend: Verify `pom.xml` and `src/` directory exist
   - Frontend: Verify `package.json` and `src/` directory exist

### Container exits immediately

Check the logs:
```bash
docker-compose logs backend
docker-compose logs frontend
```

Common causes:
- Missing dependencies
- Build errors
- Port already in use
- Health check failing

## Production Considerations

For production deployments:

1. **Use specific image tags** instead of `latest`
2. **Implement proper environment variable management** using `.env` files or secrets management
3. **Enable HTTPS** with proper SSL certificates
4. **Configure proper logging** and monitoring
5. **Use environment-specific Dockerfiles** or build arguments
6. **Optimize image sizes** further using Alpine or distroless images
7. **Implement proper restart policies** and health checks
8. **Use orchestration platforms** like Kubernetes for scalability

## Additional Resources

- [Docker Documentation](https://docs.docker.com/)
- [Docker Compose Documentation](https://docs.docker.com/compose/)
- [Spring Boot Docker Guide](https://spring.io/guides/topicals/spring-boot-docker)
- [Angular Docker Guide](https://angular.io/guide/build)
