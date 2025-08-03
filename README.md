# Workforce Management API

A **Spring Boot-based backend service** built as part of a take-home assignment for a logistics super-app. This API allows managers to **create, assign, prioritize, and track tasks** for employees, with features like **activity history**, **priority management**, and **comments**.

---

## Features

### **Bug Fixes**
- **Task Re-assignment:** Fixed issue where re-assigning a task created duplicates; previous tasks are now correctly marked as `CANCELLED`.
- **Cancelled Task Filtering:** Enhanced task-fetching endpoints to exclude `CANCELLED` tasks for cleaner employee views.

### **New Functionalities**
- **Smart Daily Task View:** Fetches all active tasks within a date range and includes ongoing tasks started earlier.
- **Task Priority Management:**
    - Added `priority` field (`HIGH`, `MEDIUM`, `LOW`) for tasks.
    - New endpoints to **update** and **fetch tasks by priority**.
- **Task Comments & Activity History:**
    - Logs creation, status changes, priority updates, and user comments.
    - Comments can be added via API and are included in single-task responses.

---

## Tech Stack

- **Java 17**
- **Spring Boot**
- **Gradle**
- **REST APIs**

---

## Setup Instructions

### **Prerequisites**
- Java 17 installed
- Gradle installed
- IDE (IntelliJ IDEA recommended)

### **Steps to Run**
1. Clone this repository:
   ```bash
   git clone <repo-url>
   cd workforce-management-api

# API Endpoints
## Get a Single Task
curl --location 'http://localhost:8080/task-mgmt/1'


## Create a New Task

curl --location 'http://localhost:8080/task-mgmt/create' \
--header 'Content-Type: application/json' \
--data '{
"requests": [
{
"reference_id": 105,
"reference_type": "ORDER",
"task": "CREATE_INVOICE",
"assignee_id": 1,
"priority": "HIGH",
"task_deadline_time": 1728192000000
}
]
}'
## Fetch Tasks by Date

curl --location 'http://localhost:8080/task-mgmt/fetch-by-date/v2' \
--header 'Content-Type: application/json' \
--data '{
"start_date": 1672531200000,
"end_date": 1735689599000,
"assignee_ids": [1, 2]
}'

## Change a Task's Priority

curl --location --request PUT 'http://localhost:8080/task-mgmt/1/priority' \
--header 'Content-Type: application/json' \
--data '{
"priority": "HIGH"
}'

## Get Tasks by Priority
curl --location 'http://localhost:8080/task-mgmt/priority/HIGH'

## Add a Comment to a Task

curl --location 'http://localhost:8080/task-mgmt/1/comments' \
--header 'Content-Type: application/json' \
--data '{
"text": "Please verify the invoice details with the client before sending.",
"user_id": 99
}'

## Author
Developed by Prajwal H K as part of a backend engineer take-home assignment.


