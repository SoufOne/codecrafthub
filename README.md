# CodeCraftHub

CodeCraftHub is a small REST API for tracking the courses you want to learn. It is built with Java and Spring Boot, and it stores everything in a plain JSON file, so there is no database to set up. It is meant as a beginner-friendly project for learning REST API basics.

## Features

- Create, read, update and delete courses
- Track each course's target date and status: `Not Started`, `In Progress` or `Completed`
- See how many courses you have in total and in each status
- Data saved in `courses.json`, which is created automatically
- Clear JSON error messages for missing fields, invalid values and unknown courses
- Comments throughout the code for beginners

There is no login or user management: anyone who can reach the API can change the data. Use it for learning, not on a public server.

## Installation

You need **Java 21 or newer**. Check your version with:

```bash
java -version
```

If you don't have it, install a JDK such as [Eclipse Temurin](https://adoptium.net/).

You don't need to install Maven. The project includes the Maven wrapper (`mvnw`), which downloads Maven the first time you use it.

From the project folder (the one containing `pom.xml`), build the app:

```bash
./mvnw clean package
```

On Windows, use `mvnw.cmd` instead of `./mvnw` in every command. The first build needs an internet connection and takes longer, because it downloads the dependencies.

## Running the application

```bash
./mvnw spring-boot:run
```

The API is ready when the log shows `Started CodeCraftHubApplication`. It listens on <http://localhost:8080>. Press `Ctrl+C` to stop it.

**Other ways to run it**

- **IntelliJ IDEA:** open the project folder, open `CodeCraftHubApplication.java`, and click the green Run arrow.
- **As a jar**, after building:

  ```bash
  java -jar target/codecrafthub-0.0.1-SNAPSHOT.jar
  ```

### Configuration

Settings are in `src/main/resources/application.properties`:

| Setting | Default | Meaning |
|---|---|---|
| `server.port` | `8080` | Port the API listens on |
| `app.data-file` | `courses.json` | Where courses are stored. A relative path starts from the folder you run the app in |

## API documentation

### Endpoints

| Method | URL | Purpose | Success | Possible errors |
|---|---|---|---|---|
| POST | `/api/courses` | Add a course | 201 | 400 |
| GET | `/api/courses` | Get all courses | 200 | – |
| GET | `/api/courses/stats` | Get course statistics | 200 | – |
| GET | `/api/courses/{id}` | Get one course | 200 | 400, 404 |
| PUT | `/api/courses/{id}` | Update a course | 200 | 400, 404 |
| DELETE | `/api/courses/{id}` | Delete a course | 204 | 400, 404 |

Any endpoint can also return 500 if `courses.json` can't be read or written.

### Course fields

| Field | Type | Sent by you? | Notes |
|---|---|---|---|
| `id` | number | No | Generated, starting from 1 |
| `name` | text | Required | Can't be blank |
| `description` | text | Required | Can't be blank |
| `target_date` | date | Required | Format `YYYY-MM-DD` |
| `status` | text | Required | Exactly `Not Started`, `In Progress` or `Completed` |
| `created_at` | timestamp | No | Generated, in UTC |

If you send `id` or `created_at`, they are ignored.

### Examples

The commands below work in macOS and Linux terminals, and in Git Bash on Windows.

#### Add a course

```bash
curl -i -X POST http://localhost:8080/api/courses \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Spring Boot Basics",
    "description": "Build a first REST API",
    "target_date": "2027-03-31",
    "status": "Not Started"
  }'
```

Response: `201 Created`, with a `Location: /api/courses/1` header

```json
{
  "id": 1,
  "name": "Spring Boot Basics",
  "description": "Build a first REST API",
  "target_date": "2027-03-31",
  "status": "Not Started",
  "created_at": "2027-01-15T09:30:00Z"
}
```

#### Get all courses

```bash
curl -i http://localhost:8080/api/courses
```

Response: `200 OK` with a list of courses, or `[]` if there are none.

#### Get course statistics

```bash
curl -i http://localhost:8080/api/courses/stats
```

Response: `200 OK`. Statuses without courses are shown as 0.

```json
{
  "total": 3,
  "by_status": {
    "Not Started": 2,
    "In Progress": 1,
    "Completed": 0
  }
}
```

#### Get one course

```bash
curl -i http://localhost:8080/api/courses/1
```

Response: `200 OK` with the course.

#### Update a course

PUT replaces the whole course, so send all four required fields, even the ones that aren't changing.

```bash
curl -i -X PUT http://localhost:8080/api/courses/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Spring Boot Basics",
    "description": "Build a first REST API",
    "target_date": "2027-04-30",
    "status": "In Progress"
  }'
```

Response: `200 OK` with the updated course. Its `id` and `created_at` stay the same.

#### Delete a course

```bash
curl -i -X DELETE http://localhost:8080/api/courses/1
```

Response: `204 No Content`, with an empty body.

### Error responses

The errors listed above all have the same shape. `messages` lists what went wrong:

```json
{
  "status": 400,
  "error": "Bad Request",
  "messages": [
    "description is required",
    "target_date is required"
  ]
}
```

| Status | When it happens |
|---|---|
| 400 Bad Request | A field is missing or invalid, the JSON is malformed, or the id isn't a number |
| 404 Not Found | No course has that id |
| 500 Internal Server Error | `courses.json` can't be read or written |

## Troubleshooting

### `Port 8080 was already in use`

Another program is using the port. Stop it, or run CodeCraftHub on a different one:

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

### `release version 21 not supported`, or `UnsupportedClassVersionError`

You are using a Java version older than 21. Check `java -version`, and make sure `JAVA_HOME` points to a JDK 21 or newer. In IntelliJ, check **File → Project Structure → Project → SDK**.

### `Permission denied` when running `./mvnw`

Make the script executable:

```bash
chmod +x mvnw
```

### `Connection refused` from curl

The app isn't running, or it is using another port. Look for `Started CodeCraftHubApplication` in its log.

### `415 Unsupported Media Type`

Your request is missing the `Content-Type: application/json` header.

### `status must be exactly one of...`

The value is case-sensitive: `"Not Started"` works, but `"not started"` and `"NOT_STARTED"` don't.

### `Request body is missing or is not valid JSON`

Look for a missing comma or quote. In Windows Command Prompt and PowerShell, the quotes in the curl examples may not work as written; use Git Bash or a tool such as Postman.

### `Could not read the courses file`

`courses.json` probably contains invalid JSON, often after editing it by hand. The app log shows the exact problem. Fix the file, or, if you don't need the data, delete it and the app will create a new empty one.

### `Could not write to the courses file`

Check that you have permission to write to the folder containing `courses.json`, and that the disk isn't full.

### My courses have disappeared

You may have started the app from a different folder, which creates a new `courses.json` there. Run it from the project folder, or set `app.data-file` to an absolute path.

## Project structure

```
codecrafthub/
├── pom.xml                              Dependencies and build settings
├── mvnw, mvnw.cmd                       Maven wrapper
├── courses.json                         Your data (created when the app starts)
└── src/main/
    ├── java/com/codecrafthub/
    │   ├── CodeCraftHubApplication.java Starts the app
    │   ├── controller/                  Receives HTTP requests
    │   ├── service/                     Course logic and file reading/writing
    │   ├── model/                       Course, its allowed statuses, and statistics
    │   └── exception/                   Error types and error responses
    └── resources/application.properties Settings
```

A request goes from the **controller** to the **service**, which reads or writes `courses.json`.
