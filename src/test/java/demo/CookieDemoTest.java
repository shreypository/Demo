package demo;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Set;

import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class CookieDemoTest {

    private WebDriver driver;

    @BeforeMethod
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
    }

    @AfterMethod
    public void teardown() {
        if (driver != null) driver.quit();
    }

    @Test
    public void addAndDelete() {
        driver.get("https://the-internet.herokuapp.com/");

        Cookie myCookie = new Cookie("trainerCookie", "Shreyas123");
        driver.manage().addCookie(myCookie);

        Cookie fetched = driver.manage().getCookieNamed("trainerCookie");
        Assert.assertNotNull(fetched, "Cookie was NOT added!");
        Assert.assertEquals(fetched.getValue(), "Shreyas123", "Cookie value mismatch!");

        System.out.println("Added cookie: " + fetched);

        Set<Cookie> all = driver.manage().getCookies();
        System.out.println("Total cookies now: " + all.size());
        for (Cookie c : all) {
            System.out.println("Cookie -> " + c.getName() + "=" + c.getValue());
        }

        driver.manage().deleteCookieNamed("trainerCookie");
        driver.manage().deleteAllCookies();
        Assert.assertEquals(driver.manage().getCookies().size(), 0, "All cookies were NOT deleted!");
        System.out.println("Deleted ALL cookies");
    }

    /**
     * Builds a cookie with explicit attributes and demonstrates
     * getName(), getValue(), getDomain(), getPath(), isSecure().
     */
    @Test
    public void buildCookieAndReadAttributes() {
        driver.get("https://the-internet.herokuapp.com/");

        String currentDomain = "the-internet.herokuapp.com";

        Cookie detailed = new Cookie.Builder("sessionTrainer", "MV-001")
                .domain(currentDomain)
                .path("/")
                .isSecure(true)
                .isHttpOnly(true)
                // .sameSite("Lax") // uncomment if your Selenium version supports it
                .build();

        driver.manage().addCookie(detailed);

        Cookie fetched = driver.manage().getCookieNamed("sessionTrainer");
        Assert.assertNotNull(fetched, "Detailed cookie was NOT added!");

        System.out.println("getName()   -> " + fetched.getName());
        System.out.println("getValue()  -> " + fetched.getValue());
        System.out.println("getDomain() -> " + fetched.getDomain());
        System.out.println("getPath()   -> " + fetched.getPath());
        System.out.println("isSecure()  -> " + fetched.isSecure());

        Assert.assertEquals(fetched.getName(), "sessionTrainer");
        Assert.assertEquals(fetched.getValue(), "MV-001");
        Assert.assertTrue(fetched.isSecure(), "Expected cookie to be marked secure");
        Assert.assertEquals(fetched.getPath(), "/");

        driver.manage().deleteCookie(fetched);
        System.out.println("Deleted cookie: " + fetched.getName());
    }

    /**
     * NEW: Demonstrates getExpiry() and isHttpOnly() with
     * a session cookie (no expiry) and a persistent cookie (has expiry).
     */
    @Test
    public void expiryAndHttpOnlyDemo() {
        driver.get("https://the-internet.herokuapp.com/");
        String currentDomain = "the-internet.herokuapp.com";

        // 1) Session cookie: no expiry -> getExpiry() should be null
        Cookie sessionCookie = new Cookie.Builder("sessNoExpiry", "S-123")
                .domain(currentDomain)
                .path("/")
                .isSecure(true)
                .isHttpOnly(true)
                .build(); // no expires set => session cookie
        driver.manage().addCookie(sessionCookie);

        // 2) Persistent cookie: has explicit expiry -> getExpiry() returns Date
        Date expiresIn5Min = dateFromNowMinutes(5);
        Cookie persistentCookie = new Cookie.Builder("persist5m", "P-456")
                .domain(currentDomain)
                .path("/")
                .isSecure(false)            // allow HTTP as well (for demo)
                .isHttpOnly(false)          // readable by JS (for demo)
                .expiresOn(expiresIn5Min)   // set expiry
                .build();
        driver.manage().addCookie(persistentCookie);

        // Fetch them back
        Cookie fetchedSess = driver.manage().getCookieNamed("sessNoExpiry");
        Cookie fetchedPersist = driver.manage().getCookieNamed("persist5m");
        Assert.assertNotNull(fetchedSess, "Session cookie missing");
        Assert.assertNotNull(fetchedPersist, "Persistent cookie missing");

        // --- Print attributes, including getExpiry() and isHttpOnly() ---
        System.out.println("== Session Cookie ==");
        printCookieDetails(fetchedSess);
        System.out.println("getExpiry()  -> " + fetchedSess.getExpiry()); // expected: null
        System.out.println("isHttpOnly() -> " + fetchedSess.isHttpOnly()); // expected: true

        System.out.println("== Persistent Cookie ==");
        printCookieDetails(fetchedPersist);
        System.out.println("getExpiry()  -> " + fetchedPersist.getExpiry()); // expected: ~5 mins in future
        System.out.println("isHttpOnly() -> " + fetchedPersist.isHttpOnly()); // expected: false

        // --- Assertions ---
        Assert.assertNull(fetchedSess.getExpiry(), "Session cookie should have null expiry");
        Assert.assertTrue(fetchedSess.isHttpOnly(), "Expected session cookie to be HttpOnly");

        Assert.assertNotNull(fetchedPersist.getExpiry(), "Persistent cookie should have a non-null expiry");
        Assert.assertFalse(fetchedPersist.isHttpOnly(), "Expected persistent cookie to be non-HttpOnly for this demo");

        // Cleanup
        driver.manage().deleteCookie(fetchedSess);
        driver.manage().deleteCookie(fetchedPersist);
    }

    /** Helper: pretty-print all key cookie attributes including expiry */
    private static void printCookieDetails(Cookie c) {
        System.out.printf(
            "Cookie{name='%s', value='%s', domain='%s', path='%s', secure=%s, httpOnly=%s, expiry=%s}%n",
            c.getName(), c.getValue(), c.getDomain(), c.getPath(), c.isSecure(), c.isHttpOnly(), c.getExpiry()
        );
    }

    /** Helper: returns a java.util.Date X minutes in the future */
    private static Date dateFromNowMinutes(long minutes) {
        Instant future = Instant.now().plus(minutes, ChronoUnit.MINUTES);
        return Date.from(future);
    }
}
