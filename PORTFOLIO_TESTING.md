# Portfolio Service - Testing Guide

## Overview

The Portfolio service fetches and parses data from portfolio websites using HTML scraping with JSoup. It extracts structured information including profile details, projects, skills, and social links.

## Default Portfolio

Default URL: **https://www.biplaba.me**

Configure via environment variable: `PORTFOLIO_URL`

## Testing with cURL

### 1. Fetch Default Portfolio

```bash
curl http://localhost:8080/api/v1/portfolio | jq '.'
```

### 2. View Basic Profile Info

```bash
curl -s http://localhost:8080/api/v1/portfolio | jq '{
  name,
  title,
  about,
  yearsOfExperience,
  projectsCount,
  email
}'
```

### 3. View Projects

```bash
curl -s http://localhost:8080/api/v1/portfolio | jq '.projects[] | {
  name,
  description,
  category
}'
```

### 4. View Technologies Used

```bash
curl -s http://localhost:8080/api/v1/portfolio | jq '.projects[].technologies[]' | sort -u
```

### 5. View Skills by Category

#### Languages
```bash
curl -s http://localhost:8080/api/v1/portfolio | jq '.skills.languages[] | "\(.name): \(.proficiency)"'
```

#### Frameworks
```bash
curl -s http://localhost:8080/api/v1/portfolio | jq '.skills.frameworks[] | "\(.name): \(.proficiency)"'
```

#### Infrastructure
```bash
curl -s http://localhost:8080/api/v1/portfolio | jq '.skills.infrastructure[] | "\(.name): \(.proficiency)"'
```

#### Databases
```bash
curl -s http://localhost:8080/api/v1/portfolio | jq '.skills.databases[] | "\(.name): \(.proficiency)"'
```

### 6. View All Skills

```bash
curl -s http://localhost:8080/api/v1/portfolio | jq '
  [
    .skills.languages[],
    .skills.frameworks[],
    .skills.infrastructure[],
    .skills.databases[]
  ] | sort_by(.name) | .[] | "\(.name): \(.proficiency)"'
```

### 7. View Social Links

```bash
curl -s http://localhost:8080/api/v1/portfolio | jq '.socialLinks[]'
```

### 8. Count Statistics

```bash
curl -s http://localhost:8080/api/v1/portfolio | jq '{
  totalProjects: (.projects | length),
  totalLanguages: (.skills.languages | length),
  totalFrameworks: (.skills.frameworks | length),
  totalInfrastructure: (.skills.infrastructure | length),
  totalDatabases: (.skills.databases | length),
  totalSocialLinks: (.socialLinks | length)
}'
```

## Custom Portfolio URL

### Fetch from Custom URL

```bash
curl -s "http://localhost:8080/api/v1/portfolio/custom?url=https://example.com" | jq '.'
```

### URL Encoding

If your URL has special characters, encode them:

```bash
curl -s "http://localhost:8080/api/v1/portfolio/custom?url=$(echo 'https://example.com/~user' | jq -sRr @uri)" | jq '.'
```

## Response Format

```json
{
  "name": "Biplaba Samantaray",
  "title": "Software Engineer",
  "about": "Software engineer passionate about building impactful solutions",
  "yearsOfExperience": "4+",
  "projectsCount": "15+",
  "email": "samantaraybiplaba@gmail.com",
  "projects": [
    {
      "name": "Newton Classroom",
      "description": "Educational management system...",
      "technologies": ["Java", "Spring Boot", "Node.js", "Postgres", "Docker", "AWS"],
      "category": "Professional"
    }
  ],
  "skills": {
    "languages": [
      {"name": "Java", "proficiency": "90%"},
      {"name": "JavaScript", "proficiency": "80%"}
    ],
    "frameworks": [
      {"name": "Spring Boot", "proficiency": "90%"},
      {"name": "NodeJS", "proficiency": "85%"}
    ],
    "infrastructure": [
      {"name": "Docker", "proficiency": "90%"},
      {"name": "AWS", "proficiency": "60%"}
    ],
    "databases": [
      {"name": "PostgreSQL", "proficiency": "90%"},
      {"name": "MongoDB", "proficiency": "60%"}
    ]
  },
  "socialLinks": [
    "https://github.com/bips1996",
    "https://www.linkedin.com/in/bips96/"
  ],
  "source": "portfolio"
}
```

## Project Categories

The service automatically categorizes projects:
- **Professional**: Work-related projects
- **Academic**: University/educational projects
- **Server**: Network/server implementations
- **Optimized**: Algorithm optimizations
- **E-commerce**: Commerce platforms
- **Personal**: Other personal projects

## Error Handling

### Connection Timeout

```json
{
  "timestamp": "2026-04-08T10:00:00",
  "message": "Failed to fetch portfolio data: Read timed out",
  "path": "/api/v1/portfolio"
}
```

**Solution**: Check internet connection or increase timeout in service

### Invalid URL

```json
{
  "timestamp": "2026-04-08T10:00:00",
  "message": "Failed to fetch portfolio data: Malformed URL",
  "path": "/api/v1/portfolio/custom"
}
```

**Solution**: Ensure URL is properly formatted with protocol (http:// or https://)

### HTML Parsing Error

```json
{
  "timestamp": "2026-04-08T10:00:00",
  "message": "Failed to parse portfolio data: Element not found",
  "path": "/api/v1/portfolio"
}
```

**Solution**: The target website structure may have changed

## Configuration

### Environment Variables

Add to `.env` file:

```bash
# Portfolio Configuration
PORTFOLIO_URL=https://www.biplaba.me
```

### Custom Timeout

To modify timeout (default: 10 seconds), update `PortfolioServiceImpl`:

```java
private static final int TIMEOUT_MILLISECONDS = 15000; // 15 seconds
```

## Advanced Usage

### Compare Multiple Portfolios

```bash
#!/bin/bash
echo "Portfolio 1:"
curl -s "http://localhost:8080/api/v1/portfolio/custom?url=https://portfolio1.com" | jq '.projects | length'

echo "Portfolio 2:"
curl -s "http://localhost:8080/api/v1/portfolio/custom?url=https://portfolio2.com" | jq '.projects | length'
```

### Extract Technology Stack

```bash
curl -s http://localhost:8080/api/v1/portfolio | jq '
  {
    languages: [.skills.languages[].name],
    frameworks: [.skills.frameworks[].name],
    databases: [.skills.databases[].name],
    cloud: [.skills.infrastructure[] | select(.name | test("AWS|GCP|Azure")).name]
  }'
```

### Generate Skills Summary

```bash
curl -s http://localhost:8080/api/v1/portfolio | jq -r '
  "# Skills Summary\n\n" +
  "## Languages (\(.skills.languages | length))\n" +
  ([.skills.languages[] | "- \(.name): \(.proficiency)"] | join("\n")) +
  "\n\n## Frameworks (\(.skills.frameworks | length))\n" +
  ([.skills.frameworks[] | "- \(.name): \(.proficiency)"] | join("\n"))'
```

## Performance

- **Typical Response Time**: 2-5 seconds
- **Timeout**: 10 seconds
- **Caching**: Not implemented (fetches fresh data each request)

## See Also

- [API Testing Guide](../API_TESTING.md) - Testing all endpoints
- [Postman Collection](../postman/README.md) - Testing with Postman
- [README](../README.md) - Main documentation
