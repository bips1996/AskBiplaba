# AskBiplaba Spring Boot Application

A Spring Boot application built with Java 17 and Maven.

## Features

- **Document Management**: JPA entities for storing documents and document chunks with UUID primary keys
- **PDF Text Extraction**: Extract text from PDF files using Apache PDFBox
- **GitHub Integration**: Fetch all user repositories with README content via GitHub API
- **LinkedIn Profile Processing**: Load and map LinkedIn profile JSON data to common format
- **Portfolio Web Scraping**: Fetch and parse portfolio website data using JSoup HTML parser
- **Health Monitoring**: Built-in health check endpoint
- **REST API**: Clean layered architecture with DTOs, services, and repositories

## Technologies

- **Java**: 17
- **Spring Boot**: 3.2.4
- **Build Tool**: Maven
- **Database**: PostgreSQL
- **ORM**: Spring Data JPA
- **Reactive**: Spring WebFlux
- **HTML Parser**: JSoup 1.17.2
- **Utilities**: Lombok

## Dependencies

- Spring Web
- Spring WebFlux (for GitHub API integration)
- Spring Data JPA
- Spring Boot Validation
- PostgreSQL Driver
- Apache PDFBox 3.0.2
- JSoup 1.17.2 (HTML Parser)
- Lombok
- H2 Database (test scope)

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       └── askbiplaba/
│   │           ├── config/          # Configuration classes
│   │           ├── controller/      # REST controllers
│   │           ├── model/           # JPA entities
│   │           ├── repository/      # Spring Data repositories
│   │           ├── service/         # Business logic
│   │           ├── dto/             # Data Transfer Objects
│   │           ├── exception/       # Custom exceptions & handlers
│   │           └── AskBiplabaApplication.java
│   └── resources/
│       └── application.yml          # Application configuration
└── test/
    └── java/
        └── com/
            └── askbiplaba/
```

## Setup

### Prerequisites

- Java 17
- Maven 3.6+
- PostgreSQL 12+ (or use Docker Compose)
- GitHub Personal Access Token (for GitHub API features)

### Environment Variables

1. Copy the example environment file:
   ```bash
   cp .env.example .env
   ```

2. Edit `.env` and add your GitHub credentials:
   ```bash
   GITHUB_TOKEN=ghp_your_actual_token_here
   GITHUB_USERNAME=your_github_username
   ```

   To create a GitHub token:
   - Go to https://github.com/settings/tokens
   - Click "Generate new token (classic)"
   - Select scopes: `repo` (for private repos) or `public_repo` (for public only)
   - Copy the token and add it to your `.env` file

3. Load environment variables before running:
   ```bash
   export $(cat .env | xargs)
   ```

### Database Configuration

#### Option 1: Using Docker Compose (Recommended)

```bash
docker-compose up -d
```

This starts PostgreSQL on port 5433.

#### Option 2: Local PostgreSQL

1. Create a PostgreSQL database:
   ```sql
   CREATE DATABASE askbiplaba;
   ```

2. Update `application.yml` with your database credentials:
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5432/askbiplaba
       username: your_username
       password: your_password
   ```

## Running the Application

### Using Maven

```bash
# Load environment variables first
export $(cat .env | xargs)

# Run the application
mvn spring-boot:run
```

### Using Java

```bash
# Load environment variables first
export $(cat .env | xargs)

# Build and run
mvn clean package
java -jar target/askbiplaba-0.0.1-SNAPSHOT.jar
```

### Using Docker Compose

```bash
# Start database
docker-compose up -d

# Load env vars and run app
export $(cat .env | xargs)
mvn spring-boot:run
```

## Testing

Run tests using Maven:

```bash
mvn test
```

## API Endpoints

### Health Check

```
GET /api/v1/health
```

Response:
```json
{
  "status": "UP",
  "timestamp": "2026-04-04T12:00:00",
  "service": "AskBiplaba"
}
```

### GitHub Repositories

```
GET /api/v1/github/repositories
```

Fetches all repositories for the authenticated GitHub user (non-archived, non-forked).
Requires `GITHUB_TOKEN` environment variable. Optionally uses `GITHUB_USERNAME` to fetch from specific user.

Response:
```json
[
  {
    "name": "repository-name",
    "description": "Repository description",
    "content": "README content here...",
    "language": "Java",
    "source": "github"
  }
]
```

### PDF Text Extraction

```
POST /api/v1/pdf/extract
```

Uploads a PDF file and extracts text content.

Request: `multipart/form-data` with file parameter

Response:
```json
{
  "filename": "resume.pdf",
  "extractedText": "Full text content from PDF...",
  "characterCount": 4424
}
```

### LinkedIn Profile Upload

```
POST /api/v1/linkedin/upload
```

Uploads a LinkedIn profile JSON file and maps it to a common format.

Request: `multipart/form-data` with file parameter

Response:
```json
{
  "name": "John Doe",
  "headline": "Senior Software Engineer",
  "summary": "Experienced developer...",
  "location": "San Francisco, CA",
  "email": "john@example.com",
  "experiences": [
    {
      "company": "Tech Corp",
      "title": "Senior Engineer",
      "location": "San Francisco",
      "startDate": "2022-01",
      "endDate": "Present",
      "description": "Leading development...",
      "highlights": ["Architected APIs", "Reduced latency by 40%"]
    }
  ],
  "educations": [...],
  "skills": ["Java", "Spring Boot", "AWS"],
  "projects": [...],
  "source": "linkedin"
}
```

Sample LinkedIn JSON format: See [sample-linkedin-profile.json](src/main/resources/sample-linkedin-profile.json)

### Portfolio Website Data

```
GET /api/v1/portfolio
```

Fetches and parses portfolio website data using HTML scraping.
Uses `PORTFOLIO_URL` environment variable (default: https://www.biplaba.me).

Response:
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
      "description": "Educational management system serving thousands of students",
      "technologies": ["Java", "Spring Boot", "Node.js", "Postgres", "Docker", "AWS"],
      "category": "Professional"
    }
  ],
  "skills": {
    "languages": [{"name": "Java", "proficiency": "90%"}],
    "frameworks": [{"name": "Spring Boot", "proficiency": "90%"}],
    "infrastructure": [{"name": "Docker", "proficiency": "90%"}],
    "databases": [{"name": "PostgreSQL", "proficiency": "90%"}]
  },
  "socialLinks": ["https://github.com/bips1996", "https://linkedin.com/in/bips96/"],
  "source": "portfolio"
}
```

#### Custom Portfolio URL

```
GET /api/v1/portfolio/custom?url=https://example.com
```

Fetch portfolio data from a custom URL.

## Development

### Building the Project

```bash
mvn clean install
```

### Running Tests

```bash
mvn test
```

## Best Practices Implemented

1. **Package Structure**: Organized by layer (controller, service, repository, model)
2. **Base Entity**: Common entity fields with JPA auditing
3. **Exception Handling**: Global exception handler with custom exceptions
4. **Configuration**: Separate configuration classes
5. **Lombok**: Reduces boilerplate code
6. **Application Properties**: YAML format for better readability
7. **Testing**: JUnit 5 test structure included

## License

This project is licensed under the MIT License.
