# DevConnect API - Lab 01

## Student Details

- Name: Hrishita Tatikar
- Group: B
- Assignment: Complete the DevConnect API
- Modules: Developer and Project

## Project Overview

DevConnect is a REST API built using Spring Boot and PostgreSQL.
It allows developers to create and manage their profiles, associate
skills with their profiles, create and manage projects, and search
for developers and projects based on skills.

The implementation follows a layered architecture using controllers,
services, repositories, entities and request/response DTOs.

## Technologies Used

- Java 17 or higher
- Spring Boot
- Spring Data JPA
- Hibernate
- PostgreSQL
- Maven
- Postman
- Git and GitHub

## Project Architecture

- Controller: Handles HTTP requests and responses.
- Service: Implements business logic, validation and DTO mapping.
- Repository: Handles database operations using JPA.
- Model: Contains persistence entities and relationships.
- DTO: Defines request and response contracts.

## Database Setup

1. Install PostgreSQL.
2. Create a PostgreSQL user named `devconnect_b` with login permission.
3. Create a database named `devconnectB` owned by that user.
4. Ensure PostgreSQL is running on port 5432.

The application uses the following database configuration:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/devconnectB
spring.datasource.username=devconnect_b
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
server.port=8080
```

Database credentials are not hardcoded in the source code.

## Running the Application

Open a terminal in the project root directory.

Set the database password environment variable in Windows PowerShell:

```powershell
$env:DB_PASSWORD = Read-Host "Enter database user password"
```

Compile the application:

```powershell
.\mvnw.cmd clean compile
```

Start the application:

```powershell
.\mvnw.cmd spring-boot:run
```

The application runs at:

http://localhost:8080

Hibernate creates or updates the database tables automatically.

## Sample Skills

After starting the application for the first time, sample skills
can be inserted into an empty skills table using pgAdmin:

```sql
INSERT INTO skills (name, category)
VALUES
('Java', 'Programming Language'),
('Python', 'Programming Language'),
('Spring Boot', 'Framework'),
('PostgreSQL', 'Database');
```

Check the generated skill IDs:

```sql
SELECT * FROM skills;
```

Use the actual generated IDs when creating or updating developers.
Do not repeatedly insert the same sample skills.

## Developer API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/v1/developers | Create a developer |
| GET | /api/v1/developers | Retrieve all developers |
| GET | /api/v1/developers/{id} | Retrieve developer by ID |
| PUT | /api/v1/developers/{id} | Fully update a developer |
| PATCH | /api/v1/developers/{id} | Partially update a developer |
| GET | /api/v1/developers/search?skill=Java | Search developers by skill |

## Project API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/v1/projects | Create a project |
| GET | /api/v1/projects | Retrieve all projects |
| GET | /api/v1/projects/{id} | Retrieve project by ID |
| PUT | /api/v1/projects/{id} | Fully update a project |
| PATCH | /api/v1/projects/{id} | Partially update a project |
| GET | /api/v1/projects/search?skill=Java | Search projects by skill |
| GET | /api/v1/projects/developer/{id} | Retrieve projects associated with a developer |

## Developer Request DTO

The create and full-update operations accept the following fields:

| Field | Type | Description |
|-------|------|-------------|
| name | String | Developer name |
| email | String | Unique email address |
| phoneNumber | String | Unique phone number |
| bio | String | Developer biography |
| city | String | Developer location |
| yearsOfExperience | Number | Years of experience |
| gitHubUrl | String | Optional unique GitHub URL |
| linkedInUrl | String | Optional unique LinkedIn URL |
| skillIds | Array of numbers | IDs of existing skills |

### Example Developer Request

```json
{
    "name": "Test Developer",
    "email": "developer@example.com",
    "phoneNumber": "9876543210",
    "bio": "Experienced full stack developer",
    "city": "Bangalore",
    "yearsOfExperience": 5,
    "gitHubUrl": "https://github.com/testdeveloper",
    "linkedInUrl": "https://linkedin.com/in/testdeveloper",
    "skillIds": [1, 3]
}
```

The example assumes that skill IDs 1 and 3 exist.

## Developer Response DTO

The response includes:

- id
- name
- email
- phoneNumber
- bio
- city
- yearsOfExperience
- githubUrl
- linkedinUrl
- skillIds
- skills
- createdAt
- updatedAt

The skills field contains skill names rather than nested entities.

## Project Request DTO

| Field | Type | Description |
|-------|------|-------------|
| title | String | Project title |
| description | String | Project description |
| status | Enum | Current project status |
| ownerId | Number | ID of an existing developer |

Supported project statuses:

- OPEN
- IN_PROGRESS
- COMPLETED
- CANCELLED

### Example Project Request

```json
{
    "title": "DevConnect Web Application",
    "description": "A platform for developer collaboration",
    "status": "OPEN",
    "ownerId": 1
}
```

The owner ID must refer to an existing developer.

## Project Response DTO

The response includes:

- id
- title
- description
- status
- ownerId
- ownerName
- createdAt
- updatedAt

Related developers are represented using bounded owner information
instead of nested persistence entities.

## PUT and PATCH Behavior

### PUT

PUT performs a full update of editable fields.

The existing record ID and creation timestamp are preserved.
The modification timestamp is updated.

For developers, the supplied skill IDs replace existing skill
associations. An omitted or null skillIds field in a full update
is treated as an empty skill list.

### PATCH

PATCH updates only the supplied non-null fields.

Omitted fields and explicitly null fields remain unchanged.
An empty skillIds array removes existing skill associations.

For optional developer profile URLs, a blank string clears the
stored URL.

Generated IDs and creation timestamps are server-controlled.

## Validation and Error Handling

- Duplicate developer emails, phone numbers, GitHub URLs and
  LinkedIn URLs are rejected.
- Duplicate validation is applied during creation and updates.
- Related skill IDs and project owner IDs are resolved using
  repositories before assigning relationships.
- Missing records return an appropriate HTTP error.
- Invalid skill IDs and owner IDs return 400 Bad Request.
- Skill searches are case-insensitive.
- Nonmatching searches return an empty list.
- DISTINCT is used in relationship queries to avoid duplicate results.

Project skill searches include skills associated with project
owners and project members.

Projects-by-developer searches include projects owned by the
developer or associated through project membership.

## HTTP Status Codes

| Status | Meaning |
|--------|---------|
| 200 OK | Successful retrieval or update |
| 201 Created | Successful record creation |
| 400 Bad Request | Invalid request or relationship ID |
| 404 Not Found | Requested resource does not exist |
| 409 Conflict | Duplicate or conflicting developer data |

## Testing Performed

The APIs were manually tested using Postman.

| Test | Result |
|------|--------|
| Create developer | Passed |
| List developers | Passed |
| Retrieve developer by ID | Passed |
| Full developer update | Passed |
| Partial developer update | Passed |
| Developer skill search | Passed |
| Duplicate developer creation | Passed |
| Duplicate email during PUT | Passed |
| Duplicate email during PATCH | Passed |
| Invalid developer ID | Passed |
| Invalid skill ID | Passed |
| Create project | Passed |
| List projects | Passed |
| Retrieve project by ID | Passed |
| Full project update | Passed |
| Partial project update | Passed |
| Matching project skill search | Passed |
| Nonmatching project skill search | Passed |
| Projects by developer ID | Passed |
| Invalid project owner | Passed |
| Invalid project ID | Passed |
| Developer persistence after restart | Passed |
| Project persistence after restart | Passed |
| Preservation of IDs and creation timestamps | Passed |
| Successful PUT and PATCH regression tests | Passed |

All 13 required endpoints were implemented and manually tested.

## Scope and Limitations

The required Developer and Project API operations are implemented.

Project member relationships are included in repository queries,
but member-only search and lookup scenarios have not been
independently tested.

Testing was performed manually and is not exhaustive.

Authentication, pagination and dedicated project membership
management endpoints are outside the scope of this lab.

## Conclusion

The DevConnect API implements the required Developer and Project
operations using DTO-based controller contracts, service-layer
business logic, JPA repository queries and PostgreSQL persistence.