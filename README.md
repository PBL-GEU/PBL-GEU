# Smart Placement and Skill Matching Platform

An Advanced Java (Spring Boot) web application that connects students with job
openings using a transparent, weighted skill-matching algorithm — instead of
plain keyword search or manual shortlisting.

---

## 1. Tech Stack

| Layer           | Technology                                        |
|---------------- |-------------------------------------------------- |
| Language        | Java 17                                          |
| Framework       | Spring Boot 3.3 (Spring MVC, Spring Data JPA)    |
| View            | Thymeleaf + Bootstrap 5 (CDN)                    |
| Database        | MySQL                                            |
| Build tool      | Maven                                            |
| Security        | BCrypt password hashing (spring-security-crypto) |

---

## 2. How to Run

```bash
cd smart-placement-platform
mysql -u root -p -e "CREATE DATABASE placementdb;"
mvn spring-boot:run
```

Set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` in the environment if your
MySQL connection differs from the defaults (`jdbc:mysql://localhost:3306/placementdb`,
`root`, and an empty password). Then open **http://localhost:8080** in a browser.

On first startup, Hibernate creates the tables and the app seeds sample
students, recruiters, and jobs if the database has no students (see
`DataSeeder.java`).

**Demo logins** (pre-seeded):
- Student: `aarav@student.edu` / `password`
- Recruiter: `hr@technova.com` / `password`
- Admin: `admin@campus.edu` / `admin123`

Connect to MySQL directly to inspect the database. Hibernate manages schema
updates automatically (`ddl-auto=update`).

---

## 3. Actors and Features

**Student**
- Register / log in
- Build a profile: branch, CGPA, graduation year, resume link, skill list
- View a personalized, ranked list of recommended jobs (dashboard)
- Browse all open jobs sorted by match percentage
- Apply to a job (one application per job)
- Track application status (Applied → Shortlisted → Selected/Rejected)

**Recruiter**
- Register / log in (with company profile)
- Post job openings with required skills, minimum CGPA, and preferred branch
- View a **ranked candidate list** for a job — every registered student,
  scored against that job, best-fit first (even students who haven't applied)
- View actual applicants and update their status
- Close a job once hiring is done

**Admin / Placement Cell**
- Read-only dashboard: total students, recruiters, jobs, applications, and
  students placed, plus a feed of recent applications

---

## 4. Database Design (ER Overview)

Student (1) ──< Application >── (1) Job (M) ──── (1) Recruiter
   |                                  |
   └──< student_skills >── Skill ──< job_required_skills >


**Tables**
- `students` (id, full_name, email, password, branch, cgpa, graduation_year, resume_link)
- `recruiters` (id, contact_person_name, email, password, company_name, company_description)
- `skills` (id, name — unique, lower-cased)
- `jobs` (id, title, description, recruiter_id FK, min_cgpa, preferred_branch, location, posted_date, active)
- `applications` (id, student_id FK, job_id FK, status, match_score, applied_date) — unique on (student_id, job_id)
- `student_skills` — join table (student_id, skill_id)
- `job_required_skills` — join table (job_id, skill_id)
- 
---

## 5. The Matching Algorithm (the core of the project)

Implemented in `service/MatchingService.java`. For a given (student, job)
pair, the match score is a weighted sum out of 100:

| Signal              | Weight | Logic                                                                 |
|---------------------|--------|------------------------------------------------------------------------|
| Skill overlap        | 60%    | `(skills student has ∩ skills job needs) / (skills job needs)`        |
| CGPA fit             | 20%    | Full marks if CGPA ≥ job minimum; else proportional partial credit    |
| Branch match          | 10%    | Full marks if job is "Any" branch or matches student's branch exactly |
| Bonus (extra skills)  | 10%    | Reward for relevant skills beyond the minimum ask (capped at 5 extra) |

This weighted-sum approach was chosen over a plain "same/different" filter
because it produces a *continuous* score, which lets both sides rank options
rather than getting a binary yes/no — much closer to how a real placement
cell or recruiter actually evaluates fit.

---

## 6. Project Structure

src/main/java/com/smartplacement/
  ├── model/        JPA entities (Student, Recruiter, Job, Skill, Application, ApplicationStatus)
  ├── repository/   Spring Data JPA repositories
  ├── service/      Business logic (MatchingService is the core algorithm)
  ├── controller/   Spring MVC controllers (session-based auth, one per actor)
  ├── dto/          Immutable result records (JobMatch, StudentMatch)
  └── config/       DataSeeder (demo data on startup)
src/main/resources/
  ├── templates/    Thymeleaf views
  ├── static/css/   Stylesheet
  └── application.properties




