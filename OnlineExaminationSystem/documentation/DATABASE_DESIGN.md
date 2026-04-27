# Online Examination System - ER Diagram & Data Models

## Entity-Relationship Diagram (Conceptual Model)

```
┌─────────────────────┐        ┌──────────────────┐
│      admin          │        │      users       │
├─────────────────────┤        ├──────────────────┤
│ admin_id (PK)       │        │ user_id (PK)     │
│ username (UNIQUE)   │        │ username (UNIQUE)│
│ password            │        │ password         │
│ email               │        │ email (UNIQUE)   │
│ full_name           │        │ full_name        │
│ created_at          │        │ phone            │
└─────────────────────┘        │ date_of_birth    │
                               │ gender           │
                               │ enrollment_number│
                               │ branch           │
                               │ semester         │
                               │ status           │
                               │ created_at       │
                               └──────────────────┘
                                       │
                                       │ enrolls in
                                       ↓
                    ┌──────────────────────────────┐
                    │   exam_registrations         │
                    ├──────────────────────────────┤
                    │ registration_id (PK)         │
                    │ exam_id (FK)                 │
                    │ user_id (FK)                 │
                    │ registration_date            │
                    │ attended                     │
                    │ started_at                   │
                    │ completed_at                 │
                    │ status                       │
                    └──────────────────────────────┘
                            │         │
                            │         │
            ┌───────────────┘         └───────────────┐
            │                                         │
            ↓                                         ↓
    ┌──────────────────┐               ┌──────────────────────┐
    │     answers      │               │     results          │
    ├──────────────────┤               ├──────────────────────┤
    │ answer_id (PK)   │               │ result_id (PK)       │
    │ registration_id  │               │ registration_id (FK) │
    │ (FK)             │               │ exam_id (FK)         │
    │ question_id (FK) │               │ user_id (FK)         │
    │ selected_option_ │               │ total_questions      │
    │   id (FK)        │               │ attempted_questions  │
    │ answered_at      │               │ correct_answers      │
    │ time_spent_      │               │ incorrect_answers    │
    │   seconds        │               │ unanswered           │
    └──────────────────┘               │ obtained_marks       │
            │                          │ total_marks          │
            │                          │ percentage           │
            └──────────────────────────┤ passing_marks        │
                                       │ status               │
                                       │ generated_at         │
                                       └──────────────────────┘


    ┌──────────────────┐
    │     subjects     │
    ├──────────────────┤
    │ subject_id (PK)  │
    │ subject_code     │
    │ subject_name     │
    │ description      │
    │ credits          │
    │ total_questions  │
    │ created_at       │
    └──────────────────┘
            ↑
            │ has
            │
    ┌──────────────────────┐
    │       exams          │
    ├──────────────────────┤
    │ exam_id (PK)         │
    │ exam_name            │
    │ subject_id (FK)      │
    │ total_questions      │
    │ total_marks          │
    │ duration_minutes     │
    │ passing_marks        │
    │ exam_date            │
    │ start_time           │
    │ end_time             │
    │ status               │
    │ instructions         │
    │ shuffle_questions    │
    │ show_results_        │
    │   immediately        │
    │ created_at           │
    └──────────────────────┘
            │
            │ contains
            ↓
    ┌──────────────────────┐
    │     questions        │
    ├──────────────────────┤
    │ question_id (PK)     │
    │ exam_id (FK)         │
    │ subject_id (FK)      │
    │ question_text        │
    │ question_type        │
    │ marks                │
    │ difficulty_level     │
    │ image_url            │
    │ created_at           │
    └──────────────────────┘
            │
            │ has
            ↓
    ┌──────────────────────┐
    │  question_options    │
    ├──────────────────────┤
    │ option_id (PK)       │
    │ question_id (FK)     │
    │ option_text          │
    │ option_letter        │
    │ is_correct           │
    │ created_at           │
    └──────────────────────┘


    ┌──────────────────┐
    │     sessions     │
    ├──────────────────┤
    │ session_id (PK)  │
    │ user_id (FK)     │
    │ user_type        │
    │ login_time       │
    │ last_activity    │
    │ ip_address       │
    │ logout_time      │
    └──────────────────┘

    ┌──────────────────┐
    │    audit_log     │
    ├──────────────────┤
    │ log_id (PK)      │
    │ user_id (FK)     │
    │ user_type        │
    │ action           │
    │ details          │
    │ timestamp        │
    └──────────────────┘
```

## Relationship Types

### One-to-Many (1:M)
- **subjects** (1) → **exams** (M)
- **exams** (1) → **questions** (M)
- **questions** (1) → **question_options** (M)
- **users** (1) → **exam_registrations** (M)
- **exams** (1) → **exam_registrations** (M)
- **exam_registrations** (1) → **answers** (M)
- **exam_registrations** (1) → **results** (1)

### Many-to-Many (M:M)
- **users** (M) ↔ **exams** (M) through **exam_registrations**
- **questions** (M) ↔ **question_options** (M)

## Cardinality Constraints

```
users ──────┐(1)   (M)┌──────── exam_registrations
            └────────┘
                              │
                    (1)┌───────┘
                       │
                  answers (M)
                       
                       
exams ──────┐(1)   (M)┌──────── exam_registrations
            └────────┘
                    (1)│
                       ├───────┐
                      (M)│     (1)│
                       answers  results
```

## Key Constraints

### Primary Keys
- All tables have unique, auto-incremented primary keys
- admin_id: unique identifier for admins
- user_id: unique identifier for students
- exam_id: unique identifier for exams
- question_id: unique identifier for questions

### Foreign Keys
- exam_registrations.user_id → users.user_id
- exam_registrations.exam_id → exams.exam_id
- exams.subject_id → subjects.subject_id
- questions.exam_id → exams.exam_id
- questions.subject_id → subjects.subject_id
- question_options.question_id → questions.question_id
- answers.registration_id → exam_registrations.registration_id
- answers.question_id → questions.question_id
- answers.selected_option_id → question_options.option_id
- results.registration_id → exam_registrations.registration_id
- results.exam_id → exams.exam_id
- results.user_id → users.user_id

### Unique Constraints
- admin.username (UNIQUE)
- users.username (UNIQUE)
- users.email (UNIQUE)
- users.enrollment_number (UNIQUE)
- subjects.subject_code (UNIQUE)
- exam_registrations (exam_id, user_id) → UNIQUE combination
- question_options (question_id, option_letter) → UNIQUE combination

## Index Strategy

```sql
-- Frequently searched columns
CREATE INDEX idx_username ON users(username);
CREATE INDEX idx_email ON users(email);
CREATE INDEX idx_exam_date ON exams(exam_date);
CREATE INDEX idx_exam_status ON exams(status);
CREATE INDEX idx_user_id ON results(user_id);
CREATE INDEX idx_exam_id ON results(exam_id);
CREATE INDEX idx_result_status ON results(status);
```

## Normalization

### 1st Normal Form (1NF)
✅ All attributes are atomic (single value)
✅ No repeating groups
✅ Each relation has a primary key

### 2nd Normal Form (2NF)
✅ Already in 1NF
✅ All non-key attributes are fully dependent on primary key
✅ No partial dependencies

### 3rd Normal Form (3NF)
✅ Already in 2NF
✅ No transitive dependencies
✅ Non-key attributes depend only on primary key

## Data Integrity Constraints

### Entity Integrity
- Every table has a primary key
- No NULL values in primary key columns

### Referential Integrity
- Foreign keys reference valid primary keys
- CASCADE DELETE for related records
- ON UPDATE CASCADE for updates

### Domain Integrity
- Valid data types for each column
- CHECK constraints for status values
- NOT NULL constraints on required fields

## Scalability Considerations

1. **Partitioning Strategy**
   - Partition results by exam_id for faster queries
   - Archive old records to separate tables

2. **Indexing Strategy**
   - Composite indexes for frequent joins
   - Partial indexes for filtered queries

3. **Query Optimization**
   - Use prepared statements
   - Connection pooling
   - Query result caching

4. **Backup Strategy**
   - Regular automated backups
   - Incremental backups for large tables
   - Test restore procedures
