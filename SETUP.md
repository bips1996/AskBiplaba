# Quick Start Guide

## 1. Setup Environment Variables

```bash
# Copy the example file
cp .env.example .env

# Edit .env and add your GitHub token
nano .env  # or use your preferred editor
```

Your `.env` file should look like:
```
GITHUB_TOKEN=ghp_xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
GITHUB_USERNAME=your_github_username
```

## 2. Get GitHub Token

1. Go to https://github.com/settings/tokens
2. Click "Generate new token (classic)"
3. Give it a name (e.g., "AskBiplaba App")
4. Select scopes:
   - ✅ `repo` (for private repositories)
   - OR ✅ `public_repo` (for public repositories only)
5. Click "Generate token"
6. Copy the token (starts with `ghp_`)
7. Paste it in your `.env` file

## 3. Start Database

```bash
docker-compose up -d
```

## 4. Load Environment & Run

```bash
# Load environment variables
export $(cat .env | xargs)

# Run the application
mvn spring-boot:run
```

## 5. Test the API

```bash
# Health check
curl http://localhost:8080/api/v1/health

# Fetch GitHub repositories
curl http://localhost:8080/api/v1/github/repositories
```

## Troubleshooting

**Problem**: `GITHUB_TOKEN not set` warning
- **Solution**: Make sure you exported environment variables: `export $(cat .env | xargs)`

**Problem**: Database connection refused
- **Solution**: Start PostgreSQL: `docker-compose up -d`

**Problem**: Port 5432 already in use
- **Solution**: The app uses port 5433 by default. Check `docker-compose.yml`

**Problem**: GitHub API rate limit
- **Solution**: Make sure your `GITHUB_TOKEN` is valid and properly set
