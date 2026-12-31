package petstore.report;

import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;
import org.testng.SkipException;

/** Turns the result of a test around when it has the {@link KnownIssue} mark. */
public final class KnownIssueListener implements IInvokedMethodListener {

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        KnownIssue issue =
                method.getTestMethod().getConstructorOrMethod().getMethod().getAnnotation(KnownIssue.class);
        if (issue == null) {
            return;
        }
        if (result.getStatus() == ITestResult.SUCCESS) {
            result.setStatus(ITestResult.FAILURE);
            result.setThrowable(new AssertionError(issue.value() + " looks fixed. Remove @KnownIssue from this test."));
        } else if (result.getThrowable() instanceof AssertionError fault) {
            // Only a failed check is the known fault. A timeout or an unreadable answer is a new problem and stays red.
            result.setStatus(ITestResult.SKIP);
            result.setThrowable(new SkipException("Known issue " + issue.value() + ": " + fault.getMessage()));
        }
    }
}
