package demo;

import java.util.List;
import java.util.Map;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.CapabilityType;
import org.testng.annotations.Test;


public class desiredCapabolities {
	@Test
	public void localCapabilites_demo() {
		ChromeOptions options = new ChromeOptions();
		options.addArguments("--start-maximized");
//		options.setAcceptInsecureCerts(true);
		
		WebDriver driver = new ChromeDriver(options);
		try {
			driver.get("https://the-internet.herokuapp.com/");
			
			Capabilities caps = ((HasCapabilities) driver).getCapabilities();
			System.out.println("Browser: " + caps.getBrowserName());
			System.out.println("Browser Version: " + caps.getBrowserVersion());
			System.out.println("Platform: " + caps.getPlatformName());
			
			Map<String, Object> chromeOpts = (Map<String, Object>) caps.getCapability("goog:chromeOptions");
			if (chromeOpts != null) {
			    System.out.println("Chrome options: " + chromeOpts);
			    // Example: detect headless
			    List<String> args = (List<String>) chromeOpts.get("args");
			    boolean isHeadless = args != null && args.stream().anyMatch(a -> a.contains("headless"));
			    System.out.println("Headless? " + isHeadless);
			}

//Booleans / simple values
System.out.println("Accept Insecure Certs: " + caps.getCapability(CapabilityType.ACCEPT_INSECURE_CERTS));
System.out.println("Page Load Strategy: " + caps.getCapability(CapabilityType.PAGE_LOAD_STRATEGY));
System.out.println("Unhandled Prompt Behavior: " + caps.getCapability(CapabilityType.UNHANDLED_PROMPT_BEHAVIOUR));
System.out.println("Proxy: " + caps.getCapability(CapabilityType.PROXY));

		} finally {
			driver.quit();
		}
		
	}

}
