# E-Bookstore Capstone Project — AI-Augmented FullStack Platform

Welcome to the **E-Bookstore FullStack Platform**. This application has been designed, architected, and fully implemented using **IBM BOB** as part of the AI Specialist - Cloud FullStack Capstone Project.

The project features a robust, ready-to-run **Spring Boot REST API** coupled with an interactive, modern **Vibe-Coded Storefront Website (`index.html`)** that allows users to register/log in, browse categorized book catalogs, manage a shopping cart, redeem and earn loyalty gift points, estimate tentative delivery dates, checkout orders, cancel purchases within 48 hours, and receive smart, personalized recommendations based on past purchase history.

---

## 🖥️ Interactive Vibe-Coded Storefront (`index.html`)
To fulfill the **"UI Vibe Coding"** requirement detailed on **Slide 11**, a highly responsive, modern single-page-app storefront is available in [**`index.html`**](index.html).

### Key Features of the Website:
1.  **Dual Operating Modes (Switchable at the top):**
    *   **Demo Simulator (Default):** Runs entirely client-side using encapsulated Mock Data and virtual controllers. **This allows you to double-click and run the entire storefront website instantly in any browser without needing to start the Spring Boot or PostgreSQL servers!**
    *   **Live Connection Mode:** Connects in real-time to your running Spring Boot API at `http://localhost:8080` to read, modify, and checkout data.
2.  **Visual Core Journeys:**
    *   **Interactive Search & Genre Filtering:** Search books in real-time or click on categories (Fiction, Science, Tech, etc.) to watch the catalog render instantly.
    *   **Dynamic Delivery Estimates:** Open a book to view its calculated shipping arrival date based on its delivery duration.
    *   **Slide-Over Shopping Basket:** Modify item quantities, remove books, view real-time subtotal changes, and toggle a checkbox to redeem gift points (saving $0.01 per point).
    *   **Past Order History & Receipts:** Review past purchases, cancel them if within 48 hours (instantly restoring book stock and refunding points), or hit **"Buy It Again"** to reload past items back into the cart.
    *   **Smart Recommendation Carousel:** Recommends in-stock books belonging to the genres you buy most often.

---

## 🛠️ Technology Stack
*   **Language:** Java 17
*   **Framework:** Spring Boot 3.2.5 (Spring MVC, Spring Data JPA)
*   **Primary Database:** PostgreSQL (Community Edition)
*   **Development Fallback/Testing Database:** H2 In-Memory Database
*   **Build Automation Tool:** Maven 3.x
*   **API Standard:** OpenAPI 3.0.3 Spec (fully compliant)
*   **Testing Framework:** JUnit 5, Spring Boot Test, MockMvc

---

## 🏗️ Architecture & Database Design
The application follows a clean, decoupled **controller-service-repository** enterprise architecture pattern:

```mermaid
graph TD
    UI[Client / Frontend Application] -->|HTTP REST Requests| C[REST Controllers]
    C -->|API Mapping & Input Validation| S[Business Services]
    S -->|Transactional Business Logic| R[JPA Repositories]
    R -->|Object-Relational Mapping| DB[(PostgreSQL Database)]
```

### Relational Entity Schema
The database models are mapped via JPA as follows:

1.  **`User`**: Manages user accounts, credentials, and their active loyalty `giftPoints` balance.
2.  **`Category`**: Book genres (e.g., Fiction, Technology, Science, History, Self-Help).
3.  **`Book`**: Book details (title, author representing the brand, publisher, price, stock, and estimated delivery days).
4.  **`CartItem`**: Active products placed in the basket before checkout.
5.  **`Order`**: Captures checkout timestamps, delivery addresses, applied gift point discounts, total final amounts, calculated tentative delivery dates, and order status (`PLACED` on checkout, `CANCELLED` after a cancellation).
6.  **`OrderItem`**: Line items for completed orders logging historical purchase price and quantities.
7.  **`Payment`**: Transaction details mapped 1-to-1 with orders (`COMPLETED`, `REFUNDED`).

---

## 🚀 Key Features Implemented

### 1. Automated Delivery Date Calculations
When a user views book details (`GET /api/books/{id}`), the service dynamically computes a `tentativeDeliveryDate` as:
$$\text{Delivery Date} = \text{Current Timestamp} + \text{Book's Tentative Delivery Days}$$
During checkout, the order's tentative delivery date is calculated based on the **maximum** delivery days among all books in the basket, guaranteeing a single, accurate shipment arrival estimate.

### 2. Gamified Gift Points System
*   **Welcome Bonus:** Newly seeded accounts start with a loyalty bonus (e.g., `john_doe` has `250` points).
*   **Point Redemption:** At checkout, users can toggle `redeemGiftPoints: true`. Every **1 gift point** equals **$0.01** in discount. The system calculates the maximum available discount up to the order subtotal, deducts the points, and applies the savings.
*   **Point Earning:** Users earn **10 gift points** for every full **$10.00** spent on the final checkout total.

### 3. 48-Hour Order Cancellation Policy
Users can cancel any order within **48 hours** of purchase:
*   Sets order status to `CANCELLED` and payment status to `REFUNDED`.
*   Restores the original stock quantities for all books in that order.
*   Restores the user's redeemed gift points and reverses any points earned from that order, maintaining strict transaction consistency.

### 4. "Buy It Again" Order Recovery
An endpoint (`POST /api/orders/{id}/buy-again`) allows users to recover past orders. It reads all items from a past order and automatically loads them back into the user's active shopping cart, with real-time stock checks.

### 5. Smart Recommendation Engine
Provides personalized recommendations (`GET /api/recommendations`):
*   Analyzes the user's order history and identifies their preferred genres.
*   Recommends in-stock books from those preferred categories that the user has **never purchased before**.
*   Returns at most 5 books. If there are fewer matches, it fills the list with other in-stock books the user has not purchased.
*   If no history exists, it falls back to the 5 highest-stocked books in the store.

---

## 📖 API Endpoints Dictionary

The full contract is documented in [**`openapi.yaml`**](openapi.yaml). Here is a quick reference:

| Category | HTTP Method | Path | Description | Query/Body Parameters |
|---|---|---|---|---|
| **Auth** | `POST` | `/api/auth/login` | Authenticate user & return the user profile (demo auth, no tokens) | `{"username", "password"}` |
| **Category** | `GET` | `/api/categories` | Retrieve all book genres | None |
| **Books** | `GET` | `/api/books` | List, search, & filter books | `categoryId`, `author`, `search` |
| | `GET` | `/api/books/{id}` | Detailed book info + delivery date | Path: `id` |
| | `GET` | `/api/books/{id}/related` | Get related books (same category) | Path: `id` |
| **Cart** | `GET` | `/api/cart` | View current cart & computed totals | `userId` |
| | `POST` | `/api/cart/items` | Add book to cart with stock validation | `{"userId", "bookId", "quantity"}` |
| | `PUT` | `/api/cart/items/{id}` | Modify cart item quantity | `{"quantity"}` |
| | `DELETE` | `/api/cart/items/{id}`| Delete cart item | None |
| | `POST` | `/api/cart/clear` | Clear the cart | `userId` |
| **Orders** | `GET` | `/api/orders` | View order history | `userId` |
| | `POST` | `/api/orders` | Checkout cart, deduct stock, redeem points| `{"userId", "shippingAddress", "paymentMethod", "redeemGiftPoints"}` |
| | `POST` | `/api/orders/{id}/cancel` | Cancel order within 48h & refund pts | Path: `id` |
| | `POST` | `/api/orders/{id}/buy-again`| Add past order items to cart | Path: `id` |
| **AI Recs** | `GET` | `/api/recommendations` | Get history-based recommendations | `userId` |

---

## ☁️ Live Deployment & CI

*   **Live storefront:** https://ebookstore-capstone.onrender.com (served by the Spring Boot app) — REST API example: https://ebookstore-capstone.onrender.com/api/books
*   **Hosting:** Deployed on [Render](https://render.com) directly from this GitHub repository, built from the multi-stage [`Dockerfile`](Dockerfile). Every push to `main` triggers a redeploy.
*   **Runtime configuration (environment variables):**
    ```
    PORT=8080
    SPRING_DATASOURCE_URL=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL
    SPRING_DATASOURCE_DRIVER_CLASS_NAME=org.h2.Driver
    SPRING_DATASOURCE_USERNAME=sa
    SPRING_DATASOURCE_PASSWORD=
    SPRING_JPA_DATABASE_PLATFORM=org.hibernate.dialect.H2Dialect
    SPRING_SQL_INIT_DATA_LOCATIONS=classpath:data-h2.sql
    ```
    The live demo uses an in-memory H2 database, so data resets whenever the free instance restarts. The free instance also sleeps when idle, so the first request can take ~50 seconds. [`data-h2.sql`](src/main/resources/data-h2.sql) is an H2-compatible copy of the seed data, because `data.sql` uses PostgreSQL-only syntax (`ON CONFLICT`, `setval`).
    For a persistent production database, point `SPRING_DATASOURCE_URL` at PostgreSQL instead (see [`docker-compose.yml`](docker-compose.yml) and [`DEPLOYMENT.md`](DEPLOYMENT.md)).
*   **CI:** [`.github/workflows/ci.yml`](.github/workflows/ci.yml) runs `mvn clean verify` (the JUnit/MockMvc suite on H2) and builds the Docker image on every push and pull request.
*   **Other targets:** Docker Compose, Kubernetes and OpenShift manifests are in [`docker-compose.yml`](docker-compose.yml) and [`k8s/`](k8s/).

---

## ⚙️ Setting Up & Running the Application

### Prerequisites
1.  **Java JDK 17** installed and configured in your environment path.
2.  **Maven 3.x** installed (or use standard IDE-integrated Maven).
3.  **PostgreSQL Community Edition** running locally on port `5432`.

---

### Step 1: Configure PostgreSQL Database
Log into your PostgreSQL instance (via pgAdmin, psql, or Terminal) and run:
```sql
CREATE DATABASE ebookstore;
```

---

### Step 2: Configure connection parameters
Open [**`src/main/resources/application.properties`**](src/main/resources/application.properties) and update the database username and password if they differ from the defaults:
```properties
spring.datasource.username=postgres
spring.datasource.password=your_postgres_password
```

---

### Step 3: Run the Application
In your project directory terminal (where the `pom.xml` resides), execute:

1.  **Clean & Compile the project:**
    ```bash
    mvn clean install
    ```
2.  **Start the Spring Boot Application server:**
    ```bash
    mvn spring-boot:run
    ```
The server will start up on **`http://localhost:8080`**. Upon starting, Spring Boot will automatically run `schema.sql` and `data.sql` to initialize the database tables and populate them with beautiful seed books, categories, and users.

---

### Alternative: H2 In-Memory Instant Mode (No PostgreSQL required)
If you want to run the project instantly without installing or configuring PostgreSQL, simply swap the active datasource profile in `application.properties` to the H2 database configurations:
```properties
# H2 In-Memory Dialect Settings
spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=update
# data.sql uses PostgreSQL-only syntax, so use the H2-compatible seed file
spring.sql.init.data-locations=classpath:data-h2.sql
```

---

## 🧪 Testing the APIs

### 1. Running Automated Test Suite
A comprehensive JUnit integration test suite is included in [**`src/test/java/com/ebookstore/BookstoreApplicationTests.java`**](src/test/java/com/ebookstore/BookstoreApplicationTests.java). It boots the web application context and executes mock requests to validate every single end-to-end user story.

To run the automated tests, execute:
```bash
mvn test
```

### 2. Manual Testing Guide (Seeded Accounts)
You can use any API client (Postman, Insomnia, or a browser extension) to test endpoints manually. The database is pre-populated with the following testing credentials:

*   **User 1:**
    *   **Username:** `john_doe`
    *   **Password:** `password123`
    *   **Gift Points:** `250` (worth `$2.50` discount)
*   **User 2:**
    *   **Username:** `jane_smith`
    *   **Password:** `admin456`
    *   **Gift Points:** `500` (worth `$5.00` discount)

#### Manual Walkthrough Example (Using Curl):
1.  **Authenticate (Login):**
    ```bash
    curl -X POST http://localhost:8080/api/auth/login \
         -H "Content-Type: application/json" \
         -d '{"username": "john_doe", "password": "password123"}'
    ```
2.  **Browse Tech Catalog:**
    ```bash
    curl -X GET http://localhost:8080/api/books?categoryId=2
    ```
3.  **Add "Clean Code" (ID: 4) to Shopping Cart:**
    ```bash
    curl -X POST http://localhost:8080/api/cart/items \
         -H "Content-Type: application/json" \
         -d '{"userId": 1, "bookId": 4, "quantity": 1}'
    ```
4.  **Checkout with Gift Points Discount enabled:**
    ```bash
    curl -X POST http://localhost:8080/api/orders \
         -H "Content-Type: application/json" \
         -d '{"userId": 1, "shippingAddress": "123 Dev Lane, NY", "paymentMethod": "CREDIT_CARD", "redeemGiftPoints": true}'
    ```
    *Notice that "Clean Code" costing $42.99 gets discounted by $2.50 (redeeming john's 250 points) resulting in a final total of $40.49. John also earns 40 new gift points on this order!*

5.  **Get AI-driven Book Recommendations:**
    ```bash
    curl -X GET http://localhost:8080/api/recommendations?userId=1
    ```
    *Since you just bought a Technology book, the engine recommends Joshua Bloch's "Effective Java" (same category, in-stock, unpurchased)!*
