package com.YatraAssignment;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeoutException;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class YatraAutomationScript {

	public static void main(String[] args) throws InterruptedException {
		ChromeOptions chromeOptions = new ChromeOptions();
		chromeOptions.addArguments("--disable-notifications");

		// Launch the Browser
		WebDriver wd = new ChromeDriver(chromeOptions);
		// Synchrosing the web driver--Web Driver wait is a class
		WebDriverWait wait = new WebDriverWait(wd, Duration.ofSeconds(20));
		wd.get("https://yatra.com");

		// Max window
		wd.manage().window().maximize();

		// check for popup
		By popUpLocator = By.xpath("//div[contains(@class,\"style_popup\")][1]");
		try {
			WebElement popUpElement = wait.until(ExpectedConditions.visibilityOfElementLocated(popUpLocator));
			WebElement CrossButton = popUpElement.findElement(By.xpath(".//img[@alt=\"cross\"][1]"));
			CrossButton.click();
		} catch (Exception e) {
			System.out.println("popup not shown on the screen");
		}

		// date type of locater is BY -By is a static class
		By departureDateButtonLocator = By.xpath("//div[@class=\"position-relative css-qf1gji\"]");

		// WebElement departureDateButton=wd.findElement(departureDateButtonLocator);
		WebElement departureDateButton = wait
				.until(ExpectedConditions.elementToBeClickable(departureDateButtonLocator));
		departureDateButton.click();

		WebElement currentMonthWebElement= selectMonthFroCalendar(wait, 0);
		WebElement nextMonthWebElement = selectMonthFroCalendar(wait, 1);

		Thread.sleep(4000);
		String lowestPriceforCurrentMonth = getLowestPrice(currentMonthWebElement);
		String lowestPriceForNextMonth = getLowestPrice(nextMonthWebElement);
		System.out.println(lowestPriceforCurrentMonth);
		System.out.println(lowestPriceForNextMonth);

		compareTwoMonthsPrices(lowestPriceforCurrentMonth,lowestPriceForNextMonth);

	}

	public static String getLowestPrice(WebElement monthWebElemnt) {
		// find price for each day
		By priceLocator = By.xpath(".//span[contains(@class,\"custom-day-content\")]");
		List<WebElement> priceList = monthWebElemnt.findElements(priceLocator);
		int lowestPrice = Integer.MAX_VALUE;
		WebElement priceElement = null;
		for (WebElement price : priceList) {
			// find lowest price
			String priceString = price.getText();
			if (priceString.length() > 0) {
				priceString = priceString.replace("₹", "").replace(",", "");

				// convert the string into integer using wrapper class
				int priceInt = Integer.parseInt(priceString);
				if (priceInt < lowestPrice) {
					lowestPrice = priceInt;
					priceElement = price;
				}
			}
		}
		// System.out.println(lowestPrice);
		// chaining the webelement; //span[contains(@class,"custom-day-content")]
		// /../..(./../..)
		WebElement dateElement = priceElement.findElement(By.xpath("./../.."));
		// System.out.println(dateElement.getAttribute("aria-label"));
		String result = dateElement.getAttribute("aria-label") + "------ Price is Rs " +lowestPrice;
		return result;
	}

	public static WebElement selectMonthFroCalendar(WebDriverWait wait, int index) {
		By calenderMonthsLocator = By.xpath(".//div[@class=\"react-datepicker__month-container\"]");
		// List<WebElement> calenderMonthsList = wd.findElements(calenderMonthsLocator);
		List<WebElement> calenderMonthsList = wait
				.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(calenderMonthsLocator));
		System.out.println(calenderMonthsList.size());

		WebElement monthCalendrewebElement = calenderMonthsList.get(index);
		return monthCalendrewebElement;

	}

	public static void compareTwoMonthsPrices(String currentmonPrice,String nextMonPrice) {
		int currentmonthRSPrice = currentmonPrice.indexOf("Rs");
		int nextmonthRSPrice = nextMonPrice.indexOf("Rs");
		//System.out.println(currentmonthRSPrice);
		//System.out.println(nextmonthRSPrice);

		String currentPrice = currentmonPrice.substring(currentmonthRSPrice+3);
		String nextPrice = nextMonPrice.substring(nextmonthRSPrice+3);
		System.out.println(currentPrice);
		System.out.println(nextPrice);

		int current = Integer.parseInt(currentPrice);
		int next = Integer.parseInt(nextPrice);

		if (current<next) {
			System.out.println("The lowest price for the two months is : " +current);

		} else if (current==next) {
			System.out.println("price for both the months are same choose whatever you want ");

		} else {
			System.out.println("The lowest price for the two months is : "+next);
		}
	}

}
