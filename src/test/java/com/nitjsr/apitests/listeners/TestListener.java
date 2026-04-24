package com.nitjsr.apitests.listeners;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestNG listener for logging test execution events
 */
public class TestListener implements ITestListener {

    @Override
    public void onStart(ITestContext context) {
        System.out.println("=".repeat(60));
        System.out.println("Starting Test Suite: " + context.getName());
        System.out.println("=".repeat(60));
    }

    @Override
    public void onFinish(ITestContext context) {
        System.out.println("=".repeat(60));
        System.out.println("Test Suite Finished: " + context.getName());
        System.out.println("Passed: " + context.getPassedTests().size());
        System.out.println("Failed: " + context.getFailedTests().size());
        System.out.println("Skipped: " + context.getSkippedTests().size());
        System.out.println("=".repeat(60));
    }

    @Override
    public void onTestStart(ITestResult result) {
        System.out.println("\n>>> Starting Test: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.println("<<< PASSED: " + result.getMethod().getMethodName() +
                " (Time: " + (result.getEndMillis() - result.getStartMillis()) + "ms)");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        System.out.println("<<< FAILED: " + result.getMethod().getMethodName());
        System.out.println("Reason: " + result.getThrowable().getMessage());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.println("<<< SKIPPED: " + result.getMethod().getMethodName());
    }
}

