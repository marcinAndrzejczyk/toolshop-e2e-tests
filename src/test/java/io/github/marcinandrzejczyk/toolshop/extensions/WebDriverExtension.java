package io.github.marcinandrzejczyk.toolshop.extensions;

import io.github.marcinandrzejczyk.toolshop.driver.DriverFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;

public class WebDriverExtension
        implements BeforeEachCallback, AfterTestExecutionCallback, AfterEachCallback, ParameterResolver {

    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(WebDriverExtension.class);
    private static final String DRIVER_KEY = "driver";
    private static final Path SCREENSHOT_DIR = Path.of("target", "screenshots");

    @Override
    public void beforeEach(ExtensionContext context) {
        context.getStore(NAMESPACE).put(DRIVER_KEY, DriverFactory.create());
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        if (context.getExecutionException().isPresent()) {
            saveScreenshot(context);
        }
    }

    @Override
    public void afterEach(ExtensionContext context) {
        WebDriver driver = context.getStore(NAMESPACE).remove(DRIVER_KEY, WebDriver.class);
        if (driver != null) {
            driver.quit();
        }
    }

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        return parameterContext.getParameter().getType() == WebDriver.class;
    }

    @Override
    public Object resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        return extensionContext.getStore(NAMESPACE).get(DRIVER_KEY, WebDriver.class);
    }

    private void saveScreenshot(ExtensionContext context) {
        WebDriver driver = context.getStore(NAMESPACE).get(DRIVER_KEY, WebDriver.class);
        if (!(driver instanceof TakesScreenshot camera)) {
            return;
        }
        String fileName = context.getRequiredTestClass().getSimpleName() + "-"
                + context.getRequiredTestMethod().getName() + "-"
                + context.getDisplayName().replaceAll("[^a-zA-Z0-9_-]", "_") + ".png";
        try {
            Files.createDirectories(SCREENSHOT_DIR);
            Path file = SCREENSHOT_DIR.resolve(fileName);
            Files.write(file, camera.getScreenshotAs(OutputType.BYTES));
            System.out.println("Screenshot: " + file.toAbsolutePath() + " | URL: " + driver.getCurrentUrl());
        } catch (IOException | WebDriverException e) {
            System.err.println("Could not save screenshot: " + e.getMessage());
        }
    }
}
