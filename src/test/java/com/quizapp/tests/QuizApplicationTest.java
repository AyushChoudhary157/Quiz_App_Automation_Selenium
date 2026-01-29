package com.quizapp.tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class QuizApplicationTest {

    private WebDriver driver;
    private WebDriverWait wait;
    private ExtentReports extent;
    private ExtentTest test;
    private Logger logger;
    private FileHandler fileHandler;
    
    // ⚠️ UPDATE THIS URL WITH YOUR QUIZ PATH
    private static final String QUIZ_URL = "file:///C:/Users/hp/OneDrive/Desktop/AutomationFT/QuizApp/index.html";
    
    // Screenshot directory
    private static final String SCREENSHOT_DIR = "test-results/screenshots/";
    private static final String LOG_DIR = "test-results/logs/";
    private static final String REPORT_DIR = "test-results/reports/";

    @BeforeClass
    public void setupClass() throws IOException {
        // Create directories
        new File(SCREENSHOT_DIR).mkdirs();
        new File(LOG_DIR).mkdirs();
        new File(REPORT_DIR).mkdirs();

        // Setup logging
        logger = Logger.getLogger(QuizApplicationTest.class.getName());
        fileHandler = new FileHandler(LOG_DIR + "quiz-test-" + 
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")) + ".log");
        SimpleFormatter formatter = new SimpleFormatter();
        fileHandler.setFormatter(formatter);
        logger.addHandler(fileHandler);

        // Setup ExtentReports
        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(
            REPORT_DIR + "QuizTestReport_" + 
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")) + ".html"
        );
        extent = new ExtentReports();
        extent.attachReporter(sparkReporter);

        // Add system information
        extent.setSystemInfo("OS", System.getProperty("os.name"));
        extent.setSystemInfo("Browser", "Chrome");
        extent.setSystemInfo("Tester", "Automation Engineer");
    }

    @BeforeMethod
    public void setup() {
        // Setup WebDriver
        WebDriverManager.chromedriver().setup();
        
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        
        logger.info("Browser initialized successfully");
    }

    @Test(priority = 1, description = "Verify Landing Page Load")
    public void testLandingPageLoad() throws IOException {
        test = extent.createTest("Test Landing Page Load", "Verify that the quiz landing page loads correctly");
        
        try {
            logger.info("Starting test: Landing Page Load");
            
            // Navigate to quiz URL
            driver.get(QUIZ_URL);
            test.log(Status.INFO, "Navigated to Quiz URL: " + QUIZ_URL);
            logger.info("Navigated to URL: " + QUIZ_URL);
            
            // Wait for page to load
            wait.until(ExpectedConditions.presenceOfElementLocated(By.id("landingPage")));
            
            // Verify URL
            String currentUrl = driver.getCurrentUrl();
            test.log(Status.INFO, "Current URL: " + currentUrl);
            logger.info("Current URL: " + currentUrl);
            System.out.println("✓ Current URL: " + currentUrl);
            
            // Verify Title
            String pageTitle = driver.getTitle();
            test.log(Status.INFO, "Page Title: " + pageTitle);
            logger.info("Page Title: " + pageTitle);
            System.out.println("✓ Page Title: " + pageTitle);
            
            Assert.assertEquals(pageTitle, "Dynamic Quiz Application", "Page title verification failed");
            
            // Verify main heading
            WebElement heading = driver.findElement(By.tagName("h1"));
            String headingText = heading.getText();
            test.log(Status.INFO, "Page Heading: " + headingText);
            System.out.println("✓ Page Heading: " + headingText);
            
            // Verify Start Quiz button is present
            WebElement startButton = driver.findElement(By.id("startQuizBtn"));
            Assert.assertTrue(startButton.isDisplayed(), "Start Quiz button not displayed");
            test.log(Status.PASS, "Start Quiz button is displayed");
            System.out.println("✓ Start Quiz button is visible");
            
            // Take screenshot
            takeScreenshot("01_LandingPage");
            test.log(Status.INFO, "Screenshot captured: Landing Page");
            
            test.pass("Landing Page loaded successfully");
            logger.info("Landing page test passed");
            
        } catch (Exception e) {
            test.fail("Landing Page test failed: " + e.getMessage());
            logger.severe("Landing page test failed: " + e.getMessage());
            takeScreenshot("01_LandingPage_Error");
            throw e;
        }
    }

    @Test(priority = 2, description = "Start Quiz and Verify First Question")
    public void testStartQuiz() throws IOException, InterruptedException {
        test = extent.createTest("Test Start Quiz", "Verify quiz starts and first question displays");
        
        try {
            logger.info("Starting test: Start Quiz");
            
            // Navigate to quiz
            driver.get(QUIZ_URL);
            wait.until(ExpectedConditions.presenceOfElementLocated(By.id("landingPage")));
            
            // Select difficulty
            Select difficultySelect = new Select(driver.findElement(By.id("difficulty")));
            difficultySelect.selectByValue("easy");
            test.log(Status.INFO, "Selected difficulty: Easy");
            logger.info("Selected difficulty level: Easy");
            System.out.println("✓ Selected Difficulty: Easy");
            
            takeScreenshot("02_DifficultySelected");
            
            // Click Start Quiz button
            WebElement startButton = driver.findElement(By.id("startQuizBtn"));
            startButton.click();
            test.log(Status.INFO, "Clicked Start Quiz button");
            logger.info("Clicked Start Quiz button");
            System.out.println("✓ Clicked Start Quiz button");
            
            // Wait for quiz page to load
            Thread.sleep(1000);
            wait.until(ExpectedConditions.presenceOfElementLocated(By.id("quizPage")));
            
            // Verify first question is displayed
            WebElement questionText = driver.findElement(By.id("questionText"));
            Assert.assertTrue(questionText.isDisplayed(), "First question not displayed");
            String firstQuestion = questionText.getText();
            test.log(Status.INFO, "First Question: " + firstQuestion);
            logger.info("First question displayed: " + firstQuestion);
            System.out.println("✓ First Question: " + firstQuestion);
            
            // Verify timer is running
            WebElement timer = driver.findElement(By.id("timer"));
            Assert.assertTrue(timer.isDisplayed(), "Timer not displayed");
            test.log(Status.INFO, "Timer is running: " + timer.getText() + " seconds");
            System.out.println("✓ Timer: " + timer.getText() + " seconds");
            
            // Verify options are displayed
            WebElement optionsContainer = driver.findElement(By.id("optionsContainer"));
            Assert.assertTrue(optionsContainer.isDisplayed(), "Options not displayed");
            test.log(Status.PASS, "Options are displayed");
            System.out.println("✓ Answer options are visible");
            
            takeScreenshot("03_FirstQuestion");
            
            test.pass("Quiz started successfully and first question displayed");
            logger.info("Start quiz test passed");
            
        } catch (Exception e) {
            test.fail("Start quiz test failed: " + e.getMessage());
            logger.severe("Start quiz test failed: " + e.getMessage());
            takeScreenshot("03_StartQuiz_Error");
            throw e;
        }
    }

    @Test(priority = 3, description = "Answer All Questions and Submit Quiz")
    public void testAnswerQuestionsAndSubmit() throws IOException, InterruptedException {
        test = extent.createTest("Test Answer Questions", "Answer all 10 questions and submit quiz");
        
        try {
            logger.info("Starting test: Answer Questions");
            
            // Navigate and start quiz
            driver.get(QUIZ_URL);
            wait.until(ExpectedConditions.presenceOfElementLocated(By.id("landingPage")));
            
            // Select Easy difficulty
            Select difficultySelect = new Select(driver.findElement(By.id("difficulty")));
            difficultySelect.selectByValue("easy");
            
            // Start quiz
            driver.findElement(By.id("startQuizBtn")).click();
            Thread.sleep(1000);
            wait.until(ExpectedConditions.presenceOfElementLocated(By.id("quizPage")));
            
            // Define answers for each question (index-based: 0, 1, 2, or 3)
            int[] answers = {0, 1, 1, 1, 2, 2, 2, 1, 0, 1}; // Correct answers for easy level
            
            // Answer all 10 questions
            for (int i = 0; i < 10; i++) {
                // Get current question
                WebElement questionText = driver.findElement(By.id("questionText"));
                String question = questionText.getText();
                
                test.log(Status.INFO, "Question " + (i + 1) + ": " + question);
                logger.info("Answering question " + (i + 1) + ": " + question);
                System.out.println("\n✓ Question " + (i + 1) + ": " + question);
                
                // Select answer
                WebElement optionsContainer = driver.findElement(By.id("optionsContainer"));
                var options = optionsContainer.findElements(By.className("option"));
                
                int answerIndex = answers[i];
                WebElement selectedOption = options.get(answerIndex);
                String selectedAnswer = selectedOption.getText().replace(String.valueOf(answerIndex), "").trim();
                
                selectedOption.click();
                Thread.sleep(500);
                
                test.log(Status.INFO, "Selected answer " + (answerIndex + 1) + ": " + selectedAnswer);
                logger.info("Selected answer: " + selectedAnswer);
                System.out.println("  ✓ Selected Answer: " + selectedAnswer);
                
                // Take screenshot
                takeScreenshot(String.format("04_Question_%02d_Answered", i + 1));
                
                // Click Next button (or Submit for last question)
                if (i < 9) {
                    WebElement nextButton = driver.findElement(By.id("nextBtn"));
                    nextButton.click();
                    test.log(Status.INFO, "Clicked Next button");
                    System.out.println("  ✓ Clicked Next");
                    Thread.sleep(800);
                } else {
                    WebElement submitButton = driver.findElement(By.id("submitBtn"));
                    Assert.assertTrue(submitButton.isDisplayed(), "Submit button not displayed on last question");
                    test.log(Status.INFO, "Submit button is displayed");
                    System.out.println("  ✓ Submit button visible");
                    
                    takeScreenshot("05_BeforeSubmit");
                    
                    submitButton.click();
                    test.log(Status.INFO, "Clicked Submit button");
                    logger.info("Clicked Submit button");
                    System.out.println("  ✓ Clicked Submit");
                }
            }
            
            test.pass("All questions answered and quiz submitted successfully");
            logger.info("Answer questions test passed");
            
        } catch (Exception e) {
            test.fail("Answer questions test failed: " + e.getMessage());
            logger.severe("Answer questions test failed: " + e.getMessage());
            takeScreenshot("04_AnswerQuestions_Error");
            throw e;
        }
    }

    @Test(priority = 4, description = "Verify Quiz Results")
    public void testVerifyResults() throws IOException, InterruptedException {
        test = extent.createTest("Test Verify Results", "Verify result analysis page displays correct information");
        
        try {
            logger.info("Starting test: Verify Results");
            
            // Navigate and complete quiz
            driver.get(QUIZ_URL);
            wait.until(ExpectedConditions.presenceOfElementLocated(By.id("landingPage")));
            
            // Select Easy difficulty
            Select difficultySelect = new Select(driver.findElement(By.id("difficulty")));
            difficultySelect.selectByValue("easy");
            
            // Start quiz
            driver.findElement(By.id("startQuizBtn")).click();
            Thread.sleep(1000);
            
            // Answer all questions quickly
            int[] answers = {0, 1, 1, 1, 2, 2, 2, 1, 0, 1};
            for (int i = 0; i < 10; i++) {
                WebElement optionsContainer = driver.findElement(By.id("optionsContainer"));
                var options = optionsContainer.findElements(By.className("option"));
                options.get(answers[i]).click();
                Thread.sleep(500);
                
                if (i < 9) {
                    driver.findElement(By.id("nextBtn")).click();
                    Thread.sleep(800);
                } else {
                    driver.findElement(By.id("submitBtn")).click();
                }
            }
            
            // Wait for results page
            Thread.sleep(2000);
            wait.until(ExpectedConditions.presenceOfElementLocated(By.id("resultsPage")));
            
            // Verify results page elements
            WebElement scorePercentage = driver.findElement(By.id("scorePercentage"));
            Assert.assertTrue(scorePercentage.isDisplayed(), "Score percentage not displayed");
            String score = scorePercentage.getText();
            test.log(Status.INFO, "Score: " + score);
            logger.info("Score displayed: " + score);
            System.out.println("\n✓ Final Score: " + score);
            
            // Verify correct answers
            WebElement correctAnswers = driver.findElement(By.id("correctAnswers"));
            String correct = correctAnswers.getText();
            test.log(Status.INFO, "Correct Answers: " + correct);
            logger.info("Correct answers: " + correct);
            System.out.println("✓ Correct Answers: " + correct);
            
            // Verify incorrect answers
            WebElement incorrectAnswers = driver.findElement(By.id("incorrectAnswers"));
            String incorrect = incorrectAnswers.getText();
            test.log(Status.INFO, "Incorrect Answers: " + incorrect);
            logger.info("Incorrect answers: " + incorrect);
            System.out.println("✓ Incorrect Answers: " + incorrect);
            
            // Verify total time
            WebElement totalTime = driver.findElement(By.id("totalTime"));
            String time = totalTime.getText();
            test.log(Status.INFO, "Total Time: " + time);
            logger.info("Total time: " + time);
            System.out.println("✓ Total Time: " + time);
            
            // Verify detailed results are present
            WebElement detailedResults = driver.findElement(By.id("detailedResultsContainer"));
            Assert.assertTrue(detailedResults.isDisplayed(), "Detailed results not displayed");
            test.log(Status.PASS, "Detailed results are displayed");
            System.out.println("✓ Detailed breakdown is visible");
            
            // Verify chart is present
            WebElement chart = driver.findElement(By.id("timeChart"));
            Assert.assertTrue(chart.isDisplayed(), "Time chart not displayed");
            test.log(Status.PASS, "Time chart is displayed");
            System.out.println("✓ Time chart is displayed");
            
            // Take final screenshot
            takeScreenshot("06_ResultsPage");
            
            // Verify score is valid (between 0 and 100)
            int scoreValue = Integer.parseInt(score.replace("%", ""));
            Assert.assertTrue(scoreValue >= 0 && scoreValue <= 100, "Invalid score value");
            test.log(Status.PASS, "Score value is valid: " + scoreValue + "%");
            
            test.pass("Results page verified successfully with score: " + score);
            logger.info("Verify results test passed with score: " + score);
            
        } catch (Exception e) {
            test.fail("Verify results test failed: " + e.getMessage());
            logger.severe("Verify results test failed: " + e.getMessage());
            takeScreenshot("06_Results_Error");
            throw e;
        }
    }

    @Test(priority = 5, description = "Test Complete Quiz Flow - End to End")
    public void testCompleteQuizFlow() throws IOException, InterruptedException {
        test = extent.createTest("Complete Quiz Flow Test", "End-to-end test of entire quiz application");
        
        try {
            logger.info("Starting test: Complete Quiz Flow");
            System.out.println("\n========== COMPLETE QUIZ FLOW TEST ==========\n");
            
            // Step 1: Load Landing Page
            test.log(Status.INFO, "Step 1: Loading landing page");
            driver.get(QUIZ_URL);
            wait.until(ExpectedConditions.presenceOfElementLocated(By.id("landingPage")));
            System.out.println("Step 1: ✓ Landing page loaded");
            takeScreenshot("07_Flow_Step1_Landing");
            
            // Step 2: Select Difficulty
            test.log(Status.INFO, "Step 2: Selecting difficulty level");
            Select difficultySelect = new Select(driver.findElement(By.id("difficulty")));
            difficultySelect.selectByValue("medium");
            System.out.println("Step 2: ✓ Selected Medium difficulty");
            takeScreenshot("07_Flow_Step2_Difficulty");
            
            // Step 3: Start Quiz
            test.log(Status.INFO, "Step 3: Starting quiz");
            driver.findElement(By.id("startQuizBtn")).click();
            Thread.sleep(1000);
            System.out.println("Step 3: ✓ Quiz started");
            takeScreenshot("07_Flow_Step3_QuizStart");
            
            // Step 4: Answer Questions
            test.log(Status.INFO, "Step 4: Answering all questions");
            System.out.println("Step 4: Answering questions...");
            
            int[] answers = {1, 2, 1, 3, 1, 1, 0, 1, 2, 1}; // Medium difficulty answers
            
            for (int i = 0; i < 10; i++) {
                WebElement questionText = driver.findElement(By.id("questionText"));
                System.out.println("  Question " + (i + 1) + ": " + questionText.getText().substring(0, Math.min(50, questionText.getText().length())) + "...");
                
                WebElement optionsContainer = driver.findElement(By.id("optionsContainer"));
                var options = optionsContainer.findElements(By.className("option"));
                options.get(answers[i]).click();
                Thread.sleep(500);
                
                System.out.println("  ✓ Answered");
                
                if (i < 9) {
                    driver.findElement(By.id("nextBtn")).click();
                    Thread.sleep(800);
                }
            }
            
            takeScreenshot("07_Flow_Step4_AllAnswered");
            
            // Step 5: Submit Quiz
            test.log(Status.INFO, "Step 5: Submitting quiz");
            driver.findElement(By.id("submitBtn")).click();
            Thread.sleep(2000);
            System.out.println("Step 5: ✓ Quiz submitted");
            
            // Step 6: Verify Results
            test.log(Status.INFO, "Step 6: Verifying results");
            wait.until(ExpectedConditions.presenceOfElementLocated(By.id("resultsPage")));
            
            String finalScore = driver.findElement(By.id("scorePercentage")).getText();
            String correctCount = driver.findElement(By.id("correctAnswers")).getText();
            String incorrectCount = driver.findElement(By.id("incorrectAnswers")).getText();
            String totalTimeSpent = driver.findElement(By.id("totalTime")).getText();
            
            System.out.println("Step 6: ✓ Results displayed");
            System.out.println("\n========== FINAL RESULTS ==========");
            System.out.println("Score: " + finalScore);
            System.out.println("Correct: " + correctCount);
            System.out.println("Incorrect: " + incorrectCount);
            System.out.println("Total Time: " + totalTimeSpent);
            System.out.println("===================================\n");
            
            takeScreenshot("07_Flow_Step6_FinalResults");
            
            test.pass("Complete quiz flow executed successfully. Final Score: " + finalScore);
            logger.info("Complete quiz flow test passed with score: " + finalScore);
            
        } catch (Exception e) {
            test.fail("Complete quiz flow test failed: " + e.getMessage());
            logger.severe("Complete quiz flow test failed: " + e.getMessage());
            takeScreenshot("07_Flow_Error");
            throw e;
        }
    }

    /**
     * Take screenshot and save to file
     */
    private void takeScreenshot(String fileName) throws IOException {
        try {
            TakesScreenshot screenshot = (TakesScreenshot) driver;
            File srcFile = screenshot.getScreenshotAs(OutputType.FILE);
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
            File destFile = new File(SCREENSHOT_DIR + fileName + "_" + timestamp + ".png");
            FileUtils.copyFile(srcFile, destFile);
            logger.info("Screenshot saved: " + destFile.getAbsolutePath());
            
            // Add screenshot to extent report
            test.addScreenCaptureFromPath(destFile.getAbsolutePath());
        } catch (Exception e) {
            logger.warning("Failed to capture screenshot: " + e.getMessage());
        }
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            logger.info("Browser closed");
        }
    }

    @AfterClass
    public void tearDownClass() {
        if (extent != null) {
            extent.flush();
        }
        if (fileHandler != null) {
            fileHandler.close();
        }
        
        System.out.println("\n========================================");
        System.out.println("Test execution completed!");
        System.out.println("Reports saved in: " + REPORT_DIR);
        System.out.println("Screenshots saved in: " + SCREENSHOT_DIR);
        System.out.println("Logs saved in: " + LOG_DIR);
        System.out.println("========================================\n");
    }
}