# Java Quiz Application - Automated Testing

A dynamic quiz application with Selenium WebDriver automation testing.

## 🎯 Features

- **Interactive Quiz**: 10 Java questions across 3 difficulty levels (Easy, Medium, Hard)
- **Timer**: 30-second countdown per question with auto-submit
- **Result Analysis**: Detailed score breakdown with charts
- **Responsive Design**: Works on desktop, tablet, and mobile
- **Automated Testing**: Complete Selenium test suite with TestNG

## 🛠️ Technologies

**Frontend**: HTML5, CSS3, JavaScript, Chart.js  
**Testing**: Java, Selenium WebDriver, TestNG, Maven, ExtentReports

## 📁 Project Structure

```
├── QuizApp.zip          # Frontend files (index.html, quiz.js)
├── src/test/java/       # Selenium test automation
├── pom.xml              # Maven dependencies
└── testng.xml           # TestNG configuration
```

## 🚀 Quick Start

### Frontend
1. Extract `QuizApp.zip`
2. Open `index.html` in browser

### Automation Testing
1. Import as Maven project in Eclipse
2. Update `QUIZ_URL` in `QuizAutomationTest.java` (line 56)
3. Right-click `testng.xml` → Run As → TestNG Suite

## 📊 Test Coverage

- ✅ Landing page verification
- ✅ Easy quiz automation (10 questions)
- ✅ Medium quiz automation (10 questions)
- ✅ Hard quiz automation (10 questions)
- ✅ Result validation with screenshots

## 📈 Test Reports

Reports generated in: `test-reports/[timestamp]/TestReport.html`
- HTML report with embedded screenshots
- Console logs
- Detailed execution logs

## ⚙️ Prerequisites

- Java JDK 11+
- Eclipse IDE
- Maven
- Google Chrome

## 📝 Configuration

Update quiz URL before running tests:
```java
private static final String QUIZ_URL = "file:///YOUR_PATH/QuizApp/index.html";
```

## 🎓 Quiz Topics

- Java syntax and basics
- Data types and variables
- OOP concepts
- Collections framework
- Advanced Java features

## 📸 Screenshots

Test execution automatically captures 25+ screenshots at each step.

## 👤 Author

Ayush Choudhary
