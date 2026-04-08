# API Testing with cURL

## Prerequisites

1. **Start the application:**
   ```bash
   # Load environment variables
   export $(cat .env | xargs)
   
   # Start the app
   mvn spring-boot:run
   ```

2. **Application should be running on:** `http://localhost:8080`

---

## 1. Health Check

Test if the application is running:

```bash
curl -X GET http://localhost:8080/api/v1/health
```

**Expected Response:**
```json
{
  "status": "UP",
  "timestamp": "2026-04-07T08:00:00",
  "service": "AskBiplaba"
}
```

---

## 2. GitHub Repositories Fetcher

Fetch all your GitHub repositories (requires `GITHUB_TOKEN` in environment, optionally `GITHUB_USERNAME`):

```bash
curl -X GET http://localhost:8080/api/v1/github/repositories
```

**Expected Response:**
```json
[
  {
    "name": "my-repo",
    "description": "Repository description",
    "content": "# README content here...",
    "language": "Java",
    "source": "github"
  },
  {
    "name": "another-repo",
    "description": "Another repo",
    "content": "# README for another repo...",
    "language": "Python",
    "source": "github"
  }
]
```

**Pretty Print with jq:**
```bash
curl -s http://localhost:8080/api/v1/github/repositories | jq '.'
```

**Get just repository names:**
```bash
curl -s http://localhost:8080/api/v1/github/repositories | jq -r '.[].name'
```

**Count repositories:**
```bash
curl -s http://localhost:8080/api/v1/github/repositories | jq 'length'
```

---

## 3. PDF Resume Parser

Upload and extract text from a PDF file:

### Using a local PDF file:

```bash
curl -X POST http://localhost:8080/api/v1/pdf/extract \
  -F "file=@/path/to/your/resume.pdf"
```

**Example with actual file path:**
```bash
# Replace with your actual PDF path
curl -X POST http://localhost:8080/api/v1/pdf/extract \
  -F "file=@$HOME/Downloads/resume.pdf"
```

**Expected Response:**
```json
{
  "filename": "resume.pdf",
  "extractedText": "Full text content extracted from PDF...",
  "characterCount": 1234
}
```

### Pretty print the response:

```bash
curl -s -X POST http://localhost:8080/api/v1/pdf/extract \
  -F "file=@$HOME/Downloads/resume.pdf" | jq '.'
```

### Save extracted text to file:

```bash
curl -s -X POST http://localhost:8080/api/v1/pdf/extract \
  -F "file=@$HOME/Downloads/resume.pdf" \
  | jq -r '.extractedText' > extracted_text.txt
```

### Check character count only:

```bash
curl -s -X POST http://localhost:8080/api/v1/pdf/extract \
  -F "file=@$HOME/Downloads/resume.pdf" \
  | jq '.characterCount'
```

---

## Creating a Test PDF

If you don't have a PDF file, create a simple one:

### Option 1: Using macOS (TextEdit)

1. Open TextEdit
2. Type some content: "This is a test resume. Name: John Doe. Skills: Java, Python"
3. File → Print → Save as PDF
4. Save as `test-resume.pdf`

### Option 2: Using online tool

1. Go to https://www.sejda.com/text-to-pdf
2. Paste your resume text
3. Download the generated PDF

### Option 3: Use curl with the generated PDF

```bash
curl -X POST http://localhost:8080/api/v1/pdf/extract \
  -F "file=@$HOME/Downloads/test-resume.pdf"
```

---

## Error Cases

### Test with non-PDF file:

```bash
echo "not a pdf" > test.txt
curl -X POST http://localhost:8080/api/v1/pdf/extract \
  -F "file=@test.txt"
```

**Expected:** HTTP 400 Bad Request

### Test with empty file:

```bash
touch empty.pdf
curl -X POST http://localhost:8080/api/v1/pdf/extract \
  -F "file=@empty.pdf"
```

**Expected:** HTTP 400 Bad Request

### Test GitHub without token:

```bash
# Unset token temporarily
unset GITHUB_TOKEN
mvn spring-boot:run

# This will fail with rate limit or authentication error
curl -X GET http://localhost:8080/api/v1/github/repositories
```

---

## Troubleshooting

### Issue: "Connection refused"
**Solution:** Make sure the app is running on port 8080

```bash
# Check if port 8080 is in use
lsof -i :8080
```

### Issue: "GITHUB_TOKEN not set" warning
**Solution:** Export environment variables before running

```bash
export $(cat .env | xargs)
mvn spring-boot:run
```

### Issue: "file not found" for PDF
**Solution:** Use absolute path or check file exists

```bash
# Check file exists
ls -lh $HOME/Downloads/resume.pdf

# Use absolute path
curl -X POST http://localhost:8080/api/v1/pdf/extract \
  -F "file=@$(pwd)/resume.pdf"
```

### Issue: GitHub API returns empty array
**Solutions:**
- Check that your GitHub account has repositories
- Verify token has correct scopes (`repo` or `public_repo`)
- Check token is not expired
- Repositories might all be forks or archived (filtered out)

---

## Download Sample Resume PDF for Testing

```bash
# Download a sample PDF
curl -o sample-resume.pdf https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf

# Test with it
curl -X POST http://localhost:8080/api/v1/pdf/extract \
  -F "file=@sample-resume.pdf"
```
