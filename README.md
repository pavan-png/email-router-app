# 📧 Email Router AI Application

> Intelligent Email Processing & Routing System using **Spring Boot +
> Groq AI + Oracle DB**

------------------------------------------------------------------------

## 🚀 Overview

**Email Router AI** is a smart email automation system built using
**Spring Boot**.

It reads incoming emails, analyzes them using **Groq AI (LLM)**,
classifies the content, and automatically routes or responds based on
the detected intent.

This project demonstrates:

-   AI Integration in Real-Time Applications\
-   Clean Layered Architecture\
-   Enterprise Database Integration (Oracle)\
-   REST + Web Integration\
-   Scalable Backend Design

------------------------------------------------------------------------

## 🧠 What This Project Does

-   📥 Reads Incoming Emails\
-   🤖 Sends Email Content to Groq AI\
-   🏷 Classifies Email Category (Support / Sales / Complaint / General
    etc.)\
-   📤 Routes Email to Appropriate Department\
-   💾 Stores Email Details in Oracle Database\
-   🌐 Displays Processed Emails in Web Dashboard

------------------------------------------------------------------------

## 🏗 Architecture Flow

Client / Email Inbox\
↓\
EmailReaderService\
↓\
EmailProcessingService\
↓\
GroqAIService (AI Classification)\
↓\
EmailSenderService\
↓\
Oracle Database (JPA Repository)\
↓\
Web Dashboard

------------------------------------------------------------------------

## 🛠 Tech Stack

  Layer            Technology
  ---------------- -----------------------------
  Backend          Spring Boot
  Language         Java
  AI Integration   Groq API
  Database         Oracle Database
  ORM              Spring Data JPA + Hibernate
  Frontend         HTML + CSS + JS
  Build Tool       Maven

------------------------------------------------------------------------

## 📂 Project Structure

in.orcas\
│\
├── controller\
│ ├── EmailController.java\
│ └── WebController.java\
│\
├── service\
│ ├── EmailProcessingService.java\
│ ├── EmailReaderService.java\
│ ├── EmailSenderService.java\
│ └── GroqAIService.java\
│\
├── entity\
│ └── Email.java\
│\
├── repository\
│ └── EmailRepository.java\
│\
└── EmailRouterAppApplication.java

------------------------------------------------------------------------

## 🖼 Application Output

![Application Output](docs/images/output.png)

------------------------------------------------------------------------

## ⚙️ Configuration (Oracle Setup)

Update your `application.properties`:

    # Server Port
    server.port=8080

    # Oracle Database Configuration
    spring.datasource.url=jdbc:oracle:thin:@localhost:1521:XE
    spring.datasource.username=your_username
    spring.datasource.password=your_password
    spring.datasource.driver-class-name=oracle.jdbc.OracleDriver

    # JPA / Hibernate
    spring.jpa.database-platform=org.hibernate.dialect.OracleDialect
    spring.jpa.hibernate.ddl-auto=update
    spring.jpa.show-sql=true

    # Groq API Key
    groq.api.key=YOUR_GROQ_API_KEY

------------------------------------------------------------------------

## ▶️ How to Run

### 1️⃣ Clone Repository

    git clone https://github.com/your-username/email-router-app.git
    cd email-router-app

### 2️⃣ Build Project

    mvn clean install

### 3️⃣ Run Application

    mvn spring-boot:run

OR

    java -jar target/email-router-app.jar

------------------------------------------------------------------------

## 🌐 Access Application

Open in browser:

http://localhost:8080

------------------------------------------------------------------------

## 📌 Key Features

-   AI-Powered Email Classification\
-   Oracle Database Integration\
-   Clean Layered Architecture\
-   REST + Web Interface\
-   Enterprise-Style Service Design\
-   Real-Time Processing Flow

------------------------------------------------------------------------

## 🧪 Testing

Run tests using:

    mvn test

------------------------------------------------------------------------

## 📈 Why This Project Is Interview-Impacting

-   Real-time AI integration with enterprise backend\
-   Production-grade database (Oracle)\
-   Proper service separation\
-   Clean architecture implementation\
-   AI + Backend system design knowledge

------------------------------------------------------------------------

## 🔮 Future Enhancements

-   IMAP Integration for Live Email Reading\
-   Role-Based Authentication\
-   Email Analytics Dashboard\
-   Docker Deployment\
-   Cloud Deployment (AWS)\
-   Multi-Model AI Support

------------------------------------------------------------------------

## 👨‍💻 Author

**Ch. Mohan Pavan Kalyan**

Developed following:

-   Clean Code Principles\
-   Layered Architecture\
-   Enterprise Backend Standards\
-   AI-Driven Workflow Design
