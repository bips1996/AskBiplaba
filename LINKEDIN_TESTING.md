# LinkedIn Service - Testing Guide

## Overview

The LinkedIn service processes structured JSON data representing LinkedIn profiles and portfolios, mapping them into a common format compatible with the AskBiplaba document management system.

## Sample Data

A sample LinkedIn profile is provided at: `src/main/resources/sample-linkedin-profile.json`

## JSON Structure

The LinkedIn profile JSON should follow this structure:

```json
{
  "name": "Full Name",
  "headline": "Professional Headline",
  "summary": "Professional summary text",
  "location": "City, Country",
  "email": "email@example.com",
  "experience": [
    {
      "company": "Company Name",
      "title": "Job Title",
      "location": "City, Country",
      "startDate": "YYYY-MM",
      "endDate": "YYYY-MM or Present",
      "description": "Role description",
      "highlights": ["Achievement 1", "Achievement 2"]
    }
  ],
  "education": [
    {
      "school": "University Name",
      "degree": "Degree Type",
      "fieldOfStudy": "Major",
      "startDate": "YYYY-MM",
      "endDate": "YYYY-MM",
      "description": "Additional details"
    }
  ],
  "skills": ["Skill 1", "Skill 2", "Skill 3"],
  "projects": [
    {
      "name": "Project Name",
      "description": "Project description",
      "url": "https://github.com/username/project",
      "technologies": ["Tech 1", "Tech 2"],
      "startDate": "YYYY-MM",
      "endDate": "YYYY-MM or Present"
    }
  ]
}
```

## Testing with cURL

### Upload LinkedIn Profile

```bash
curl -X POST http://localhost:8080/api/v1/linkedin/upload \
  -F "file=@src/main/resources/sample-linkedin-profile.json" \
  -H "Accept: application/json" | jq '.'
```

### Pretty Print Response

View formatted output with specific fields:

```bash
curl -X POST http://localhost:8080/api/v1/linkedin/upload \
  -F "file=@src/main/resources/sample-linkedin-profile.json" \
  -s | jq '{
    name,
    headline,
    location,
    experienceCount: (.experiences | length),
    skillCount: (.skills | length),
    projectCount: (.projects | length)
  }'
```

### Extract Specific Sections

#### View Experiences
```bash
curl -s -X POST http://localhost:8080/api/v1/linkedin/upload \
  -F "file=@src/main/resources/sample-linkedin-profile.json" \
  | jq '.experiences[] | {company, title, startDate, endDate}'
```

#### View Education
```bash
curl -s -X POST http://localhost:8080/api/v1/linkedin/upload \
  -F "file=@src/main/resources/sample-linkedin-profile.json" \
  | jq '.educations[] | {school, degree, fieldOfStudy}'
```

#### View Skills
```bash
curl -s -X POST http://localhost:8080/api/v1/linkedin/upload \
  -F "file=@src/main/resources/sample-linkedin-profile.json" \
  | jq '.skills'
```

#### View Projects
```bash
curl -s -X POST http://localhost:8080/api/v1/linkedin/upload \
  -F "file=@src/main/resources/sample-linkedin-profile.json" \
  | jq '.projects[] | {name, url, technologies}'
```

## Testing with Your Own Data

### Creating Your LinkedIn JSON

1. **Manually Create**: Copy `sample-linkedin-profile.json` and edit with your data
2. **LinkedIn Export**: Use LinkedIn's data export feature (Settings → Get a copy of your data)
3. **Format Conversion**: Convert LinkedIn's export format to match the expected structure

### Upload Custom Profile

```bash
curl -X POST http://localhost:8080/api/v1/linkedin/upload \
  -F "file=@/path/to/your-linkedin-profile.json" \
  -H "Accept: application/json" | jq '.'
```

## Response Format

The service returns a `LinkedInProfileResponse` with the following structure:

```json
{
  "name": "string",
  "headline": "string",
  "summary": "string",
  "location": "string",
  "email": "string",
  "experiences": [
    {
      "company": "string",
      "title": "string",
      "location": "string",
      "startDate": "string",
      "endDate": "string",
      "description": "string",
      "highlights": ["string"]
    }
  ],
  "educations": [
    {
      "school": "string",
      "degree": "string",
      "fieldOfStudy": "string",
      "startDate": "string",
      "endDate": "string",
      "description": "string"
    }
  ],
  "skills": ["string"],
  "projects": [
    {
      "name": "string",
      "description": "string",
      "url": "string",
      "technologies": ["string"],
      "startDate": "string",
      "endDate": "string"
    }
  ],
  "source": "linkedin"
}
```

## Common Use Cases

### 1. Profile Summary
```bash
curl -s -X POST http://localhost:8080/api/v1/linkedin/upload \
  -F "file=@src/main/resources/sample-linkedin-profile.json" \
  | jq '{name, headline, summary, location}'
```

### 2. Work History Timeline
```bash
curl -s -X POST http://localhost:8080/api/v1/linkedin/upload \
  -F "file=@src/main/resources/sample-linkedin-profile.json" \
  | jq '.experiences | sort_by(.startDate) | reverse | .[] | "\(.title) at \(.company) (\(.startDate) - \(.endDate))"'
```

### 3. Technology Stack
```bash
curl -s -X POST http://localhost:8080/api/v1/linkedin/upload \
  -F "file=@src/main/resources/sample-linkedin-profile.json" \
  | jq '.projects[].technologies[]' | sort -u
```

## Error Handling

### Invalid JSON
```json
{
  "timestamp": "2026-04-07T10:00:00",
  "message": "Failed to parse LinkedIn data: Unexpected character...",
  "path": "/api/v1/linkedin/upload"
}
```

### Missing Required Fields
The service gracefully handles missing fields by using empty strings or empty arrays.

### File Type Validation
Ensure the uploaded file is valid JSON. The service validates JSON structure during parsing.

## Integration with Document Storage

Future enhancement: Map LinkedIn profile data to `Document` and `DocumentChunk` entities for persistent storage and retrieval.

```java
// Example: Convert to Document
Document document = new Document();
document.setSource(DocumentSource.LINKEDIN);
document.setTitle(profile.name() + " - LinkedIn Profile");
document.setContent(objectMapper.writeValueAsString(profile));
document.setMetadata(/* JSON with structured data */);
```

## See Also

- [API Testing Guide](../API_TESTING.md) - Testing all endpoints
- [Postman Collection](../postman/README.md) - Testing with Postman
- [README](../README.md) - Main documentation
