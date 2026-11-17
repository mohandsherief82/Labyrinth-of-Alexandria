# Project Setup & Prerequisites Guide

Welcome to the team! To get this project up and running locally on your machine, you will need to install the following tools and follow the steps below.

---

## 🛠️ Required Tools to Download & Install

### 1. Java Development Kit (JDK)
* **Why it's needed:** Required to compile and run the backend code and execute Maven commands.
* **Recommended Version:** Java 17 or Java 21 (Ensure your `JAVA_HOME` environment variable is set).
* **Where to get it:** [Adoptium Temurin](https://adoptium.net/) or [Oracle JDK](https://www.oracle.com/java/technologies/downloads/).

### 2. Apache Maven
* **Why it's needed:** Build automation tool for managing Java project dependencies.
* **Where to get it:** [Official Apache Maven Download](https://maven.apache.org/download.cgi) (Don't forget to add it to your system's `PATH`).

### 3. Node.js & npm
* **Why it's needed:** Required to run the Angular frontend (`client` folder) and manage packages.
* **Recommended Version:** Node.js LTS (v18 or v20+).
* **Where to get it:** [Official Node.js Website](https://nodejs.org/) (npm is installed automatically with Node.js).

### 4. Git
* **Why it's needed:** For version control and cloning the repository.
* **Where to get it:** [Git SCM](https://git-scm.com/)

### 5. Recommended IDEs
* **Backend:** IntelliJ IDEA (Community or Ultimate) or Eclipse.
* **Frontend / Full-stack:** Visual Studio Code (VS Code) or WebStorm.

---

## 🚀 Step-by-Step Local Setup

1. **Clone the Repository:**
```bash
git clone <your-repository-url>
cd <project-folder>
```

2. Verify Environment Tools:

Open your terminal and verify that your tools are installed correctly:
```bash
java -version
mvn -version
node -version
npm -version
```

3. Run the backend:

Navigate to the root directory containing the `pom.xml` file and run:
```bash
mvn clean install
mvn spring-boot:run
```

4. Run the Frontend:
Open a new terminal window, navigate to the client directory, install packages, and start the app:
```bash
cd client
npm install
ng serve
```

- Open your browser and go to http://localhost:4200 to view the application.
