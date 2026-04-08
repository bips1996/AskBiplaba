# Postman Collection - AskBiplaba API

This directory contains Postman collections and environments for testing the AskBiplaba API.

## Files

- **AskBiplaba-API.postman_collection.json** - Main API collection with all endpoints
- **AskBiplaba-Local.postman_environment.json** - Local development environment configuration

## Quick Start

### 1. Import Collection

1. Open Postman
2. Click **Import** button (top left)
3. Drag and drop `AskBiplaba-API.postman_collection.json` or click to browse
4. Click **Import**

### 2. Import Environment (Optional but Recommended)

1. Click **Import** button again
2. Drag and drop `AskBiplaba-Local.postman_environment.json`
3. Click **Import**
4. Select **AskBiplaba - Local** from the environment dropdown (top right)

### 3. Test the API

Ensure your Spring Boot application is running:
```bash
mvn spring-boot:run
```

Or if already running, verify at: http://localhost:8080

## Collection Structure

### 📁 Health & Monitoring
- **Health Check** - `GET /api/v1/health`
  - Verifies application is running
  - Includes automated tests for response validation

### 📁 GitHub Integration
- **Fetch All Repositories** - `GET /api/v1/github/repositories`
  - Fetches all non-fork, non-archived repositories
  - Includes README content for each repo
  - Requires `GITHUB_TOKEN` in application's `.env` file
  - Optionally uses `GITHUB_USERNAME` for specific user repos
  - Automated tests validate response structure

### 📁 PDF Processing
- **Extract Text from PDF** - `POST /api/v1/pdf/extract`
  - Upload PDF file via form-data
  - Returns extracted text and character count
  - Automated tests validate extraction

### 📁 LinkedIn Integration
- **Upload LinkedIn Profile** - `POST /api/v1/linkedin/upload`
  - Upload LinkedIn profile JSON file
  - Maps to common format with experiences, education, skills, projects
  - Automated tests validate structure

### 📁 Portfolio Integration
- **Fetch Portfolio Data** - `GET /api/v1/portfolio`
  - Fetches and parses portfolio website using HTML scraping
  - Returns structured data: about, projects, skills, social links
  - Automated tests validate response structure
- **Fetch Custom Portfolio URL** - `GET /api/v1/portfolio/custom?url=...`
  - Fetch from any portfolio URL

## Environment Variables

The collection uses the following variables:

| Variable | Default Value | Description |
|----------|---------------|-------------|
| `base_url` | `http://localhost:8080` | Application base URL |

**Note:** The GitHub token is configured in the application's `.env` file, not in Postman.

## Automated Tests

Each request includes automated tests that:
- ✅ Verify HTTP status codes
- ✅ Validate response structure
- ✅ Check required fields
- ✅ Log useful information to console

View test results in the **Test Results** tab after running requests.

## Using the Collection

### Health Check
1. Select **Health Check** request
2. Click **Send**
3. Expected response:
```json
{
  "status": "UP",
  "timestamp": "2026-04-07T12:34:56.789",
  "service": "AskBiplaba"
}
```

### GitHub Repositories
1. Ensure `GITHUB_TOKEN` and `GITHUB_USERNAME` are set in `/Users/biplabasamantaray/Documents/AskBiplaba/.env`
2. Restart application if credentials were just added
3. Select **Fetch All Repositories** request
4. Click **Send**
5. Expected response: Array of repository objects

### PDF Extraction
1. Select **Extract Text from PDF** request
2. In **Body** tab, click **Select Files** for the `file` parameter
3. Choose a PDF file from your system
4. Click **Send**
5. Expected response:
```json
{
  "filename": "your-file.pdf",
  "extractedText": "Full text content...",
  "characterCount": 1234
}
```

### LinkedIn Profile Upload
1. Use the sample file: `src/main/resources/sample-linkedin-profile.json`
2. Select **Upload LinkedIn Profile** request
3. In **Body** tab, click **Select Files** for the `file` parameter
4. Choose `sample-linkedin-profile.json` (or your own LinkedIn JSON)
5. Click **Send**
6. Expected response:
```json
{
  "name": "Biplaba Samantaray",
  "headline": "Senior Software Engineer | Java, Spring Boot...",
  "summary": "Experienced software engineer...",
  "location": "Bangalore, India",
  "email": "biplaba@example.com",
  "experiences": [...],
  "educations": [...],
  "skills": ["Java", "Spring Boot", ...],
  "projects": [...],
  "source": "linkedin"
}
```

### Portfolio Data Fetching
1. Select **Fetch Portfolio Data** request
2. Click **Send**
3. Expected response: Portfolio data with projects, skills, and social links
4. To test custom URL:
   - Select **Fetch Custom Portfolio URL** request
   - Modify the `url` query parameter
   - Click **Send**

## Running All Requests

1. Click on collection name **AskBiplaba API**
2. Click **Run** button
3. Select requests to run
4. Click **Run AskBiplaba API**
5. View test results in the runner

## Troubleshooting

### Connection Refused
- Ensure Spring Boot application is running on port 8080
- Check with: `curl http://localhost:8080/api/v1/health`

### GitHub API Returns 502
- Verify `GITHUB_TOKEN` is set in `.env` file
- Restart application after adding token
- Check token has `repo` or `public_repo` scope

### PDF Upload Fails
- Ensure file is a valid PDF
- Check file size (large files may timeout)
- Verify multipart/form-data is selected in Body tab

## Alternative: cURL Commands

If you prefer command line testing, see [API_TESTING.md](../API_TESTING.md) for cURL examples.

## Support

For issues or questions, refer to the main [README.md](../README.md).
