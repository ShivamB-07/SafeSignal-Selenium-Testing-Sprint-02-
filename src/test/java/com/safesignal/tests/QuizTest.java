package com.safesignal.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Automated tests for SafeSignal interactive 6-scenario Cyber-Safety Quiz.
 */
public class QuizTest extends BaseTest {

    @Test(priority = 1)
    @TestMeta(
            id = "TC-030",
            module = "Cyber-Safety Quiz",
            title = "Verify Quiz page loading, Scenario 1 display, and initial button state",
            steps = "1. Navigate to /quiz. 2. Check progress indicator, question text, answer options, and disabled Next button.",
            expected = "Quiz displays 'Scenario 1 of 6', 2 answer options, hidden explanation, and disabled Next button."
    )
    public void verifyQuizInitialState() {
        navigateTo("/quiz");
        Assert.assertEquals(driver.getTitle(), "Cyber-Safety Quiz — SafeSignal");
        Assert.assertEquals(waitForVisible(By.id("quizProgress")).getText().trim(), "Scenario 1 of 6");
        Assert.assertFalse(waitForVisible(By.id("questionText")).getText().isBlank());

        List<WebElement> options = driver.findElements(By.cssSelector("#answers .answer-option"));
        Assert.assertEquals(options.size(), 2, "Expected 2 answer options on Scenario 1");
        Assert.assertFalse(driver.findElement(By.id("nextQuestion")).isEnabled(),
                "Next scenario button should be disabled before answering");
        Assert.assertFalse(driver.findElement(By.id("explanation")).isDisplayed(),
                "Explanation should be hidden before answering");
    }

    @Test(priority = 2)
    @TestMeta(
            id = "TC-031",
            module = "Cyber-Safety Quiz",
            title = "Verify correct and incorrect answer selection feedback and button states",
            steps = "1. On Scenario 1 select correct option ('Pause and verify...'). 2. Assert 'Correct.' feedback & enabled Next. 3. On Scenario 2 select incorrect option and assert 'Not quite.'.",
            expected = "Correct answer adds .correct and shows 'Correct.'; wrong answer adds .incorrect and shows 'Not quite.'."
    )
    public void verifyCorrectAndIncorrectAnswerFeedback() {
        navigateTo("/quiz");
        List<WebElement> q1Options = driver.findElements(By.cssSelector("#answers .answer-option"));
        clickElement(q1Options.get(0)); // Correct on Q1

        WebElement explanation = waitForVisible(By.id("explanation"));
        Assert.assertTrue(explanation.getText().startsWith("Correct."),
                "Expected 'Correct.' prefix on Q1 explanation, got: " + explanation.getText());
        Assert.assertTrue(q1Options.get(0).getAttribute("class").contains("correct"));
        Assert.assertFalse(q1Options.get(0).isEnabled(), "Options should lock after selection");
        Assert.assertTrue(driver.findElement(By.id("nextQuestion")).isEnabled(),
                "Next button should enable after answering");

        clickElement(By.id("nextQuestion"));
        Assert.assertEquals(waitForVisible(By.id("quizProgress")).getText().trim(), "Scenario 2 of 6");

        List<WebElement> q2Options = driver.findElements(By.cssSelector("#answers .answer-option"));
        clickElement(q2Options.get(0)); // Incorrect on Q2 ("Pay through the link immediately")
        explanation = waitForVisible(By.id("explanation"));
        Assert.assertTrue(explanation.getText().startsWith("Not quite."),
                "Expected 'Not quite.' prefix on Q2 explanation, got: " + explanation.getText());
        Assert.assertTrue(q2Options.get(0).getAttribute("class").contains("incorrect"));
        Assert.assertTrue(q2Options.get(1).getAttribute("class").contains("correct"));
    }

    @Test(priority = 3)
    @TestMeta(
            id = "TC-032",
            module = "Cyber-Safety Quiz",
            title = "Verify full 6-scenario quiz completion, score display, and Try again restart",
            steps = "1. Answer all 6 scenarios correctly. 2. Verify score card shows 'You scored 6 / 6' and 'Cyber Safe.'. 3. Click Try again.",
            expected = "Quiz completes with 6 / 6 score and Try again resets quiz back to Scenario 1 of 6."
    )
    public void verifyQuizCompletionAndRestart() {
        navigateTo("/quiz");
        int[] correctOptionIndices = {0, 1, 1, 0, 1, 1};

        for (int i = 0; i < correctOptionIndices.length; i++) {
            Assert.assertEquals(waitForVisible(By.id("quizProgress")).getText().trim(),
                    "Scenario " + (i + 1) + " of 6");
            List<WebElement> options = driver.findElements(By.cssSelector("#answers .answer-option"));
            clickElement(options.get(correctOptionIndices[i]));
            Assert.assertTrue(waitForVisible(By.id("explanation")).getText().startsWith("Correct."));
            clickElement(By.id("nextQuestion"));
        }

        WebElement resultCard = waitForVisible(By.id("quizResult"));
        Assert.assertTrue(resultCard.isDisplayed(), "Quiz result panel should be visible after Q6");
        Assert.assertEquals(waitForVisible(By.id("scoreTitle")).getText().trim(), "You scored 6 / 6");
        Assert.assertTrue(waitForVisible(By.id("scoreMessage")).getText().contains("Cyber Safe."),
                "Expected 'Cyber Safe.' tier message");

        clickElement(By.id("tryAgain"));
        Assert.assertTrue(waitForVisible(By.id("quizApp")).isDisplayed());
        Assert.assertEquals(waitForVisible(By.id("quizProgress")).getText().trim(), "Scenario 1 of 6");
        Assert.assertFalse(driver.findElement(By.id("quizResult")).isDisplayed());
    }
}
