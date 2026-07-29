# AI-Powered Self-Healing Selenium Test Automation 🚀🤖

> **Hackathon-Winning Production-Ready Test Automation Platform** built with **Java 21**, **Spring Boot 3**, **Selenium WebDriver 4**, **OpenAI API / Google Gemini API**, and **Bootstrap 5 Glassmorphism UI**.

---

## 🌟 Overview

Flaky Selenium automated UI tests caused by broken or updated HTML locators (`id`, `xpath`, `css`, `class`) cost software development teams thousands of maintenance hours. 

**AI-Powered Self-Healing Selenium** completely eliminates test fragility. When a Selenium test encounters a modified, missing, or refactored element locator:
1. 🛡️ **Failure Interception**: The framework intercepts `NoSuchElementException` and `TimeoutException`.
2. 📸 **Before Screenshot**: Captures screenshot of current application state before repair.
3. 🔍 **DOM Extraction**: Captures the active HTML page DOM and context surrounding target interactions.
4. 🧠 **AI Locator Repair Engine**: Sends the broken selector, action intent, and DOM snapshot to an AI model (**OpenAI GPT-4o** or **Google Gemini 1.5 Flash** or **Smart Heuristic Fallback Engine**).
5. ⚡ **Dynamic Auto-Retry**: Receives the newly generated, resilient XPath/CSS selector and automatically retries execution (up to 3 attempts).
6. 💾 **Database Persistence**: Stores the healed locator history in an **H2 Database** with confidence score, execution time, and AI reasoning.
7. 📊 **Executive Dashboard**: Displays real-time metrics, live log streaming (SSE), Chart.js analytics, and exportable **PDF, Excel, and HTML reports**.

---

## 🏗️ Architecture & Workflow

```mermaid
sequenceDiagram
    autonumber
    actor Tester as QA / CI-CD Pipeline
    participant Driver as SelfHealingDriver
    participant Target as Target Web App
    participant AI as AI Engine (OpenAI/Gemini)
    participant DB as H2 Database
    participant UI as Bootstrap Dashboard

    Tester->>Driver: Execute Automated Test Step
    Driver->>Target: Find Element (Original Locator)
    alt Locator Valid
        Target-->>Driver: Return Element & Continue Test
    else Locator Broken / Changed
        Target-->>Driver: Throw NoSuchElementException
        Driver->>Target: Capture DOM & Page Screenshot
        Driver->>AI: Request Healed Locator (Broken Selector + Action Intent + DOM)
        AI-->>Driver: Return Healed Locator + Confidence Score
        Driver->>Target: Retry Test Step with Healed Locator
        Target-->>Driver: Element Found & Test Passed
        Driver->>DB: Persist Healed Locator Record & Before/After Screenshots
        Driver->>UI: Stream Live Execution Logs & Update Metrics
    end
```

---

## 🛠️ Technology Stack

| Category | Technology |
| :--- | :--- |
| **Core Framework** | Java 21, Spring Boot 3.3.2 |
| **Build & Dependency** | Apache Maven 3.9+ |
| **Test Automation** | Selenium Java 4.22.0, io.github.bonigarcia:webdrivermanager 5.9.1 |
| **AI Integration** | OpenAI REST API (GPT-4o), Google Gemini API (gemini-1.5-flash), Smart Heuristic AI Fallback |
| **Frontend Dashboard** | Thymeleaf, HTML5, CSS3, Bootstrap 5.3, Chart.js, Server-Sent Events (SSE) |
| **Database** | Embedded H2 Database (H2 Console enabled at `/h2-console`) |
| **Report Generation** | OpenPDF (PDF Export), Apache POI (Excel `.xlsx`), Thymeleaf HTML |
| **Logging** | Logback with structured appender |
| **Containerization** | Docker, Docker Compose |

---

## 📁 Project Structure

```
SelfHealingSelenium/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── Procfile
├── .gitignore
├── .dockerignore
├── README.md
└── src/
    ├── main/
    │   ├── java/com/selfhealing/selenium/
    │   │   ├── SelfHealingSeleniumApplication.java
    │   │   ├── config/             # Selenium, AI, Async, & WebMvc Config
    │   │   ├── controller/         # Web Dashboard, REST APIs & SSE Controllers
    │   │   ├── exception/          # Exception Handlers & Custom Exceptions
    │   │   ├── model/              # JPA Entities, DTOs, & Enums
    │   │   ├── repository/         # Spring Data JPA Repositories
    │   │   └── service/            # Core Self-Healing, AI, & Report Services
    │   └── resources/
    │       ├── application.properties
    │       ├── logback-spring.xml
    │       ├── static/             # CSS, JS, Screenshots
    │       └── templates/          # Thymeleaf Dashboard & Target Demo Pages
    └── test/java/com/selfhealing/selenium/ # JUnit 5 Integration Tests
```

---

## 🚀 Quick Start (Running Locally)

### Prerequisites
- **JDK 21** or later installed
- **Maven 3.8+** installed
- **Google Chrome** browser installed (WebDriverManager handles driver binary automatically)

### 1. Clone & Build Project
```bash
cd SelfHealingSelenium
mvn clean package -DskipTests
```

### 2. Configure AI API Keys (Optional)
The application includes a **Smart Heuristic AI Engine** that works out of the box without any external API keys! 

To enable live OpenAI or Gemini API healing, set environment variables or edit `src/main/resources/application.properties`:

**For OpenAI:**
```properties
ai.provider=OPENAI
ai.openai.api-key=your_openai_api_key_here
ai.openai.model=gpt-4o
```

**For Google Gemini:**
```properties
ai.provider=GEMINI
ai.gemini.api-key=your_gemini_api_key_here
ai.gemini.model=gemini-1.5-flash
```

Or set via command line environment variables:
```bash
# Windows PowerShell
$env:OPENAI_API_KEY="sk-..."
$env:AI_PROVIDER="OPENAI"

# Linux / Mac
export GEMINI_API_KEY="AIzaSy..."
export AI_PROVIDER="GEMINI"
```

### 3. Run the Application
```bash
mvn spring-boot:run
```
Or run the packaged JAR:
```bash
java -jar target/self-healing-selenium-1.0.0.jar
```

### 4. Open the Web Application
Navigate to `http://localhost:8080` in your web browser.

---

## 🎪 Hackathon Demo Walkthrough (5-Minute Presentation)

Follow these steps to demonstrate the AI Self-Healing capability to hackathon judges:

1. **Launch App & Open Dashboard**: Go to `http://localhost:8080`. Point out the live metrics, pass rate, dark mode toggle, and Chart.js graphs.
2. **Explain Broken Locator Problem**: Open `http://localhost:8080/demo/broken-login` in a new tab. Show that the standard `#username` and `#login-btn` element IDs have been refactored into `name="user_identifier_v2"` and `#submit-auth-btn-new-id`.
3. **Trigger AI Self-Healing Demo**: Click the **"Run AI Self-Healing Demo"** button on the top right of the dashboard.
4. **Observe Live Log Output**: Watch the real-time execution log terminal as:
   - Selenium attempts login with legacy broken locator `#username-old-id`.
   - `NoSuchElementException` is intercepted.
   - Page DOM is captured and passed to AI Engine.
   - AI analyzes DOM semantics and returns healed locator `//input[@name='user_identifier_v2']` with 95% confidence score.
   - Selenium automatically retries, finds the input field, completes login, and passes the test!
5. **Inspect Healed Locators Table**: Click on **"Healed Locators"** in the sidebar. Show the record displaying original vs. healed code diff, AI reasoning, and duration.
6. **Export Reports**: Go to **"Reports & Export"** tab and download the **PDF Executive Report** and **Excel Spreadsheet** to show enterprise readiness.

---

## 🐳 Docker Deployment

### Run with Docker Compose
```bash
docker-compose up --build -d
```
The application will start at `http://localhost:8080`.

---

## ☁️ Cloud Deployment Instructions

### 1. Render / Railway / Koyeb
- Connect your GitHub repository.
- Docker deployment is auto-detected via `Dockerfile`.
- Set environment variables (`OPENAI_API_KEY`, `GEMINI_API_KEY`, `AI_PROVIDER`) in the platform dashboard.

### 2. Azure App Service
```bash
az webapp up --name self-healing-selenium-app --resource-group myResourceGroup --runtime "JAVA:21-java21"
```

---

## 📡 REST API Documentation

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/v1/tests/run` | Trigger full automated Selenium test suite execution |
| `POST` | `/api/v1/tests/run-broken-locator-demo` | Trigger AI self-healing broken locator demo |
| `GET` | `/api/v1/tests/runs` | Fetch all historical test run executions |
| `GET` | `/api/v1/healed-locators` | Fetch all saved AI healed locator records |
| `GET` | `/api/v1/reports/pdf` | Download PDF test execution report |
| `GET` | `/api/v1/reports/excel` | Download Excel (.xlsx) dataset report |
| `GET` | `/api/v1/reports/html?runId=1` | View standalone HTML report page |
| `GET` | `/api/v1/logs/recent` | Fetch latest execution log entries |

---

## 🔮 Future Enhancements

- 🌐 **Multi-Browser Grid**: Support for CrossBrowserTesting on Selenium Grid / SauceLabs.
- 📱 **Appium Integration**: Extend self-healing locators to iOS & Android mobile test automation.
- 🧠 **Auto PR Generator**: Automatically create GitHub Pull Requests updating broken element locators directly in page object repository code!

---

## 📄 License

Distributed under the MIT License. See `LICENSE` for more information.
