# Project Backlog: Artly Platform

## 1. Project Overview
Artly is a specialized social media platform for digital artists and illustrators to showcase their work, manage collections, and interact with the community. It supports multi-page artworks (manga/comics), categories, tagging, and complex social interactions.

### Technology Stack
- **Backend**: Spring Boot 3.2.4, Java 17, PostgreSQL, Spring Security (JWT), Hibernate/JPA, Swagger/OpenAPI.
- **Frontend**: Next.js 16 (App Router), React 19, Tailwind CSS 4, TypeScript.
- **Infrastructure**: AWS S3 (for image storage), JWT for Auth.

---

## 2. Sprint 0: Planning & Design [CURRENT]

### 2.1 Software Requirements Specification (SRS)

#### Functional Requirements
- **FR1: User Management**: Registration, Login (OAuth2 & Email), Profile customization, Following/Followers.
- **FR2: Artwork Management**: Uploading (Single/Multi-page), Tagging, Categorization, Series management.
- **FR3: Social Interaction**: Liking, Commenting (nested replies), Bookmarking to Collections.
- **FR4: Discovery**: Search (by tag, title, author), Explore (Trending, New, Categories).
- **FR5: Notifications**: Real-time/In-app alerts for social actions.
- **FR6: Moderation**: Reporting system for inappropriate content.

#### Non-Functional Requirements
- **NFR1: Performance**: Initial page load < 2s. High-res image optimization.
- **NFR2: Scalability**: Support for large volume of image uploads and concurrent users.
- **NFR3: Security**: Secure image access, protection against XSS/CSRF, safe content filtering.
- **NFR4: Responsiveness**: Mobile-first design for artists on the go.

### 2.2 Use Case Diagram (High-Level)
| ID | Use Case | Actor | Description |
|---|---|---|---|
| UC01 | Register/Login | Guest | Create an account or authenticate via Google/Email. |
| UC02 | Upload Artwork | Artist | Upload images, set metadata (tags, series, rating). |
| UC03 | Follow Artist | User | Subscribe to an artist's updates. |
| UC04 | Like & Comment | User | Interact with artworks. |
| UC05 | Manage Collection | User | Create folders/collections and bookmark artworks. |
| UC06 | Moderate Content| Moderator| Review reports and take actions (suspend/delete). |

### 2.3 Entity Relationship Diagram (ERD) - Mermaid
```mermaid
erDiagram
    USER ||--o{ ARTWORK : authors
    USER ||--o{ COLLECTION : owns
    USER ||--o{ FOLLOW : "follows/followed by"
    USER ||--o{ COMMENT : writes
    USER ||--o{ NOTIFICATION : receives
    
    ARTWORK ||--o{ ARTWORK_PAGE : contains
    ARTWORK ||--o{ ARTWORK_TAG : has
    ARTWORK ||--o{ ARTWORK_LIKE : receives
    ARTWORK }|--|| CATEGORY : belongs_to
    ARTWORK }|--o| SERIES : part_of
    
    COLLECTION ||--o{ BOOKMARK : contains
    BOOKMARK }|--|| ARTWORK : references
    
    TAG ||--o{ ARTWORK_TAG : tags
    
    COMMENT ||--o{ COMMENT_LIKE : receives
    COMMENT ||--o{ COMMENT : "parent_of (replies)"
    
    REPORT }|--|| USER : reporter
    REPORT }|--|| ARTWORK : "targets (polymorphic)"
```

### 2.4 System Architecture
- **N-Layered Architecture (Backend)**:
  - `Controller`: REST Endpoints.
  - `Service`: Business Logic.
  - `Repository`: Data Access.
  - `Model (Entity/DTO)`: Data structures.
- **Component-Based (Frontend)**:
  - `app/`: Next.js Routes.
  - `components/`: Atomic UI components.
  - `hooks/`: Reusable logic.
  - `services/`: API integration.

---

## 3. Sprint 1: Core Implementation

### User & Auth (Priority: High)
- [ ] Implement JWT-based Auth (Login/Register).
- [ ] Profile Settings (Avatar, Bio, Banner).
- [ ] Basic User Page.

### Artwork Foundation (Priority: High)
- [ ] Artwork Upload API (Multi-part file).
- [ ] Image Storage integration (S3/Local).
- [ ] Artwork Detail Page (Display pages, metadata).
- [ ] Discovery Grid (Home & Explore).

---

## 4. Future Sprints (Backlog)

### Sprint 2: Social & Interactions
- [ ] Like/Unlike system.
- [ ] Nested Comment system.
- [ ] Follow/Unfollow with Activity Feed.
- [ ] Notification System (In-app).

### Sprint 3: Collections & Series
- [ ] Create/Edit Collections.
- [ ] Bookmark to specific collections.
- [ ] Series management (Volume/Chapter structure).

### Sprint 4: Moderation & Polish
- [ ] Report System.
- [ ] Admin/Moderator Dashboard.
- [ ] AI Content Tagging/Filtering.
- [ ] Search optimization (Elasticsearch/Full-text).
