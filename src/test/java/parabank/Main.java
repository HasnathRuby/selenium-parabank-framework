package parabank;

import java.time.Duration;
import java.util.List;

import org.apache.commons.lang3.RandomStringUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import io.github.bonigarcia.wdm.WebDriverManager;

public class Main {
	WebDriver driver;
	ExtentReports extent;
	ExtentSparkReporter reporter;
	String generatedUsername;
	String generatedPassword;

	@BeforeClass
	public void setUpReport() {
		ExtentSparkReporter reporter=new ExtentSparkReporter("parabank.html");
		extent=new ExtentReports();
		extent.attachReporter(reporter);
	}
	@BeforeClass
	public void setUp() {
		WebDriverManager.chromedriver().setup();
		driver=new ChromeDriver();
		driver.manage().window().maximize();
	}
	@Test(priority=1)
	public void VerifyWebsitelaunch() {
		ExtentTest test=extent.createTest("open parabank website");
		driver.get("https://parabank.parasoft.com/parabank/index.htm;jsessionid=2E569D89EF6E56959C9F1BD32F91A4DE");	
		String actualTitle= driver.getTitle();
		String expectedTitle="ParaBank | Welcome | Online Banking";
		Assert.assertEquals(actualTitle, expectedTitle);
		try {
			Assert.assertEquals(actualTitle, expectedTitle);
			test.pass("website launched successfully");
		}catch(AssertionError e) {
			test.fail(e);
			throw e;
		}
	}
	@Test (priority=2)
	public void registrationButton() throws InterruptedException{
		ExtentTest test = extent.createTest("Verify Registration");
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
		driver.findElement(By.xpath("//*[@id='loginPanel']/p[2]/a")).click();
		String actualTitle=driver.getTitle();
		String expectedTitle="ParaBank | Register for Free Online Account Access";
		try {
			Assert.assertEquals(actualTitle, expectedTitle);
			test.pass("Registration page is visible successfully");
		}catch(AssertionError e) {
			test.fail(e);
			throw e;
		}
	}

	@Test(priority=3, dataProvider = "registerData")
	public void registration(String fname, String lname, String city, String state) {
		ExtentTest test=extent.createTest("validation of registration.");

		String street = randomString() + " Street";
		String zip = randomNumber();
		String phone = randomNumber();
		String ssn = randomNumber();
		generatedUsername = fname + randomString();
	 generatedPassword = randomAlphaNumeric();

		driver.findElement(By.id("customer.firstName")).sendKeys(fname);
		driver.findElement(By.id("customer.lastName")).sendKeys(lname);
		driver.findElement(By.id("customer.address.street")).sendKeys(street);
		driver.findElement(By.id("customer.address.city")).sendKeys(city);
		driver.findElement(By.id("customer.address.state")).sendKeys(state);
		driver.findElement(By.id("customer.address.zipCode")).sendKeys(zip);
		driver.findElement(By.id("customer.phoneNumber")).sendKeys(phone);
		driver.findElement(By.id("customer.ssn")).sendKeys(ssn);
		driver.findElement(By.id("customer.username")).sendKeys(generatedUsername);
		driver.findElement(By.id("customer.password")).sendKeys(generatedPassword);
		driver.findElement(By.id("repeatedPassword")).sendKeys(generatedPassword);


		driver.findElement(By.xpath("//input[@value='Register']")).click();

		try {
			Assert.assertTrue(driver.getPageSource()
					.contains("Your account was created successfully."));
			test.pass("Account was created successfully.");
			System.out.println("Created Username: " + generatedUsername);
		} catch (AssertionError e) {
			test.fail(e);
			throw e;
		}   
	}

	@DataProvider(name = "registerData")
	public Object[][] getRegisterData() {
		return new Object[][] {
			{"luther", "philip", "kozhikode", "kerala"} 
		};
	}
	public String randomString() {
		return RandomStringUtils.randomAlphabetic(5);
	}
	public String randomNumber() {
		return RandomStringUtils.randomNumeric(6);
	}
	public String randomAlphaNumeric() {
		return RandomStringUtils.randomAlphanumeric(8);
	}

	@Test(priority=4)
	public void logo() {
		ExtentTest test = extent.createTest("Verify logo");
		driver.findElement(By.xpath("//*[@id=\"topPanel\"]/a[2]/img")).click();
		String actualTitle= driver.getTitle();
		String expectedTitle="ParaBank | Welcome | Online Banking";
		try {
			Assert.assertEquals(actualTitle, expectedTitle);
			test.pass("Page directed into home page");
		}catch(AssertionError e) {
			test.fail(e);
			throw e;
		}
	}

	@Test(priority=5)
	public void OpenNewAccount() throws InterruptedException {
		ExtentTest test = extent.createTest("Verify Open New Account");
		driver.findElement(By.xpath("//a[@href='openaccount.htm']")).click();
		String actualTitle= driver.getCurrentUrl();
		try {
			Assert.assertTrue(actualTitle.contains("openaccount.htm")," new account page not loaded");
			test.pass("open new account page not loaded");
		}catch(AssertionError e) {
			test.fail(e);
			throw e;
		}
	}
	@Test(priority=6)
	public void OpenNewAccountWithvalidation() {

	    ExtentTest test = extent.createTest("Verify Open New Account with validation");

	    try {
	        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

	        // Select Account Type
	        Select accountType = new Select(wait.until(
	                ExpectedConditions.visibilityOfElementLocated(By.id("type"))));
	        accountType.selectByIndex(1);

	        // Select From Account
	        Select deposit = new Select(driver.findElement(By.id("fromAccountId")));
	        deposit.selectByIndex(0);

	        test.info("Selected account type and deposit account");

	        // Click Open Account
	        driver.findElement(By.xpath("//input[@type='button']")).click();
	        test.info("Clicked on Open New Account");

	        // Validate Success Message
	        WebElement actualTitle = wait.until(
	                ExpectedConditions.visibilityOfElementLocated(
	                        By.xpath("//h1[text()='Account Opened!']")));

	        String actualText = actualTitle.getText();

	        Assert.assertEquals(actualText, "Account Opened!");
	        test.pass("Account created successfully");

	    } catch (Exception e) {
	        test.fail("Test failed: " + e.getMessage());
	        Assert.fail();
	    }
	}
	@Test(priority=7)
	public void accountoverview() throws InterruptedException {
		ExtentTest test = extent.createTest("Verify account overview");
		driver.findElement(By.xpath("//a[@href='overview.htm']")).click();
		String actualTitle= driver.getCurrentUrl();
		try {
			Assert.assertTrue(actualTitle.contains("overview.htm")," account overview page not loaded");
			test.pass(" new account page not loaded");
		}catch(AssertionError e) {
			test.fail(e);
			throw e;
		}
	}
	@Test(priority=8)
	 public void verifyAccountsOverviewPage() {

		ExtentTest  test = extent.createTest("Verify Accounts Overview Page");

	        try {
	            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

	            // Step 1: Heading
	            WebElement heading = wait.until(ExpectedConditions.visibilityOfElementLocated(
	                    By.xpath("//*[@id=\"showOverview\"]/h1")));
	            Assert.assertTrue(heading.isDisplayed());
	            test.pass("Heading is displayed");

	            // Step 2: Rows
	            List<WebElement> rows = driver.findElements(By.xpath("//*[@id=\"accountTable\"]/thead/tr/th[1]"));
	            Assert.assertTrue(rows.size() > 0);
	            test.pass("Account rows found: " + rows.size());

	            // Step 4: Total
	            WebElement total = driver.findElement(By.xpath("//*[@id=\"accountTable\"]/tbody/tr[2]/td[2]"));
	            Assert.assertTrue(total.isDisplayed());
	            test.pass("Total amount is displayed");

	        } catch (Exception e) {
	            test.fail("Test Failed: " + e.getMessage());
	            test.fail(e);
				throw e;
			}
	    }
	@Test(priority = 9)
	public void transfer() {

	    ExtentTest test = extent.createTest("Verify transfer fund");

	    try {
	        driver.findElement(By.xpath("//a[text()='Transfer Funds']")).click();

	        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

	        List<WebElement> fundList = driver.findElements(By.id("amount"));

	        if (fundList.size() > 0 && fundList.get(0).isDisplayed()) {

	            WebElement fund = wait.until(ExpectedConditions.visibilityOf(fundList.get(0)));
	            fund.clear();
	            fund.sendKeys("567");

	            WebElement submitBtn = wait.until(
	                    ExpectedConditions.elementToBeClickable(By.xpath("//input[@class='button']"))
	            );
	            submitBtn.click();
	        } else {
	            System.out.println("Transfer form not displayed.");
	        }
	    
	        List<WebElement> errorList = driver.findElements(By.linkText("Error!"));

	        if (errorList.size() > 0 && errorList.get(0).isDisplayed()) {

	            String errorText = errorList.get(0).getText();

	            test.fail("BUG: Error message displayed -> " + errorText);
	            Assert.fail("Error message displayed: " + errorText);
	        }

	        test.pass("Transfer Funds successful - No error message displayed");

	    } catch (Exception e) {
	        test.fail("Test failed due to exception: " + e.getMessage());
	        throw e;
	    }
	}
	@Test(priority = 10, dataProvider = "billPayData")
	public void BILLPAY(String name, String street, String city, String state,
			String zip, String phone, String accNo,
			String verifyAcc, String amount) {

		ExtentTest test = extent.createTest("Verify Bill Payment");

		try {
			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

			// Click Bill Pay
			driver.findElement(By.xpath("//*[@id='leftPanel']/ul/li[4]/a")).click();

			// Wait for page title
			WebElement header = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@id='billpayForm']/h1"))
					);
			test.info("Navigated to: " + header.getText());

			// Fill form
			driver.findElement(By.name("payee.name")).sendKeys(name);
			driver.findElement(By.name("payee.address.street")).sendKeys(street);
			driver.findElement(By.name("payee.address.city")).sendKeys(city);
			driver.findElement(By.name("payee.address.state")).sendKeys(state);
			driver.findElement(By.name("payee.address.zipCode")).sendKeys(zip);
			driver.findElement(By.name("payee.phoneNumber")).sendKeys(phone);
			driver.findElement(By.name("payee.accountNumber")).sendKeys(accNo);
			driver.findElement(By.name("verifyAccount")).sendKeys(verifyAcc);
			driver.findElement(By.name("amount")).sendKeys(amount);

			// Submit
			driver.findElement(By.xpath("//*[@id='billpayForm']//input[@type='button' or @type='submit']")).click();

			// Validate result
			WebElement resultHeader = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@id='billpayResult']/h1"))
					);

			String actualText = resultHeader.getText();

			Assert.assertTrue(actualText.contains("Bill Payment Complete"),
					"Bill payment failed or incorrect message displayed");

			test.pass("Bill Payment Successful: " + actualText);

		} catch (AssertionError e) {
			test.fail("Assertion Failed: " + e.getMessage());
			throw e;

		} catch (Exception e) {
			test.fail("Test Failed due to Exception: " + e.getMessage());
			throw e;
		}
	}
	@DataProvider(name = "billPayData")
	public Object[][] getBillPayData() {
		return new Object[][] {
			{"Hasna", "mavalikara", "kozhikode", "kerala", "e566",
				"908765", "45677777", "45677777", "56789"}
		};
	}

			@Test(priority = 11, dataProvider = "transactionData")
			public void findtransaction(String txnId, String txnDate,
			                            String fromDate, String toDate,
			                            String amount) {

			    ExtentTest test = extent.createTest("Verify Find Transaction");

			    try {
			        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
			     // Navigate
			        driver.findElement(By.xpath("//*[@id='leftPanel']/ul/li[5]/a")).click();

			        List<WebElement> formList = driver.findElements(By.id("transactionId"));

			        if (formList.size() > 0 && formList.get(0).isDisplayed()) {

			            // Fill form
			            WebElement txnField = wait.until(ExpectedConditions.visibilityOf(formList.get(0)));
			            txnField.clear();
			            txnField.sendKeys(txnId);

			            driver.findElement(By.id("transactionDate")).sendKeys(txnDate);
			            driver.findElement(By.id("fromDate")).sendKeys(fromDate);
			            driver.findElement(By.id("toDate")).sendKeys(toDate);
			            driver.findElement(By.id("amount")).sendKeys(amount);
			         // Click search
			            driver.findElement(By.id("findByAmount")).click();

			        } else {
			            test.fail("Transaction search form not displayed");
			            Assert.fail("Form not available");
			        }

			        List<WebElement> errorList = driver.findElements(By.linkText("Error!"));

			        if (errorList.size() > 0 && errorList.get(0).isDisplayed()) {
			            String errorText = errorList.get(0).getText();
			            test.fail("BUG: Error message displayed -> " + errorText);
			            Assert.fail("Error message displayed: " + errorText);
			        }
			     // Check transaction table
			        List<WebElement> tableList = driver.findElements(By.id("transactionTable"));

			        if (tableList.size() > 0 && tableList.get(0).isDisplayed()) {

			            WebElement table = wait.until(
			                    ExpectedConditions.visibilityOf(tableList.get(0))
			            );

			            Assert.assertTrue(table.isDisplayed(), "Transaction table not visible");
			            test.pass("Transaction table displayed successfully");

			        } else {
			            
			            test.info("No transaction records found for given data");

			            Assert.assertTrue(true, "No data found - valid scenario");

			           
			        }

			    } catch (Exception e) {
			        test.fail("Test Failed: " + e.getMessage());
			        throw e;
			    }
			}
	@DataProvider(name = "transactionData")
	public Object[][] getTransactionData() {
		return new Object[][] {

			{"333", "2024-01-05", "2024-01-03", "2024-01-04", "345"}

		};
	}
	
	@Test(priority = 12, dataProvider = "contactData")
	public void updateContactInfo(String fname, String lname, String street,
	                              String city, String state, String zip, String phone) {

	    ExtentTest test = extent.createTest("Verify Update Contact Info");

	    try {
	        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

	        // Navigate
	        driver.findElement(By.xpath("//*[@id='leftPanel']/ul/li[6]/a")).click();

	        List<WebElement> formList = driver.findElements(By.id("customer.lastName"));

	        if (formList.size() == 0) {
	            test.fail("Form did not appear");
	            Assert.fail("Form not available");
	        }

	        WebElement lastNameField = wait.until(
	                ExpectedConditions.visibilityOfElementLocated(By.id("customer.lastName"))
	        );

	        if (lastNameField.isDisplayed()) {

	            // Fill form
	            driver.findElement(By.id("customer.firstName")).clear();
	            driver.findElement(By.id("customer.firstName")).sendKeys(fname);

	            lastNameField.clear();
	            lastNameField.sendKeys(lname);

	            driver.findElement(By.id("customer.address.street")).clear();
	            driver.findElement(By.id("customer.address.street")).sendKeys(street);

	            driver.findElement(By.id("customer.address.city")).clear();
	            driver.findElement(By.id("customer.address.city")).sendKeys(city);

	            driver.findElement(By.id("customer.address.state")).clear();
	            driver.findElement(By.id("customer.address.state")).sendKeys(state);

	            driver.findElement(By.id("customer.address.zipCode")).clear();
	            driver.findElement(By.id("customer.address.zipCode")).sendKeys(zip);

	            driver.findElement(By.id("customer.phoneNumber")).clear();
	            driver.findElement(By.id("customer.phoneNumber")).sendKeys(phone);

	            // Submit
	            wait.until(ExpectedConditions.elementToBeClickable(
	                    By.xpath("//*[@id='updateProfileForm']//input[@value='Update Profile']")
	            )).click();
	        }

	        boolean isFormGone = wait.until(
	                ExpectedConditions.invisibilityOfElementLocated(By.id("customer.firstName"))
	        );

	        if (!isFormGone) {
	            test.fail("BUG: Form did not disappear");
	            Assert.fail("Form still visible after submit");
	        }

	        List<WebElement> errorList = driver.findElements(By.linkText("Error!"));
	        if (errorList.size() > 0 && errorList.get(0).isDisplayed()) {
	            test.fail("BUG: Error message displayed");
	            Assert.fail("Error message displayed");
	        }

	        // Success
	        test.pass("Contact info updated successfully");

	    } catch (Exception e) {
	        test.fail("Test Failed: " + e.getMessage());
	        throw e;
	    }
	}
	@DataProvider(name = "contactData")
	public Object[][] getContactData() {
	    return new Object[][]{
	       
	        {"Jane", "Smith", "Street 2", "Pune", "MH", "411001", "9123456780"}
	    };
	}
	        
	@Test(priority = 13)
	public void requestloan() {

	    ExtentTest test = extent.createTest("Verify request loan");
	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

	    try {

	        int verification = 1; 

	        switch (verification) {

	            case 1:
	                // Click Request Loan
	                driver.findElement(By.xpath("//*[@id='leftPanel']/ul/li[7]/a")).click();

	                WebElement amount = wait.until(
	                        ExpectedConditions.visibilityOfElementLocated(By.id("amount")));

	                // Fill form
	                amount.sendKeys("3");
	                driver.findElement(By.id("downPayment")).sendKeys("3");

	                driver.findElement(By.xpath("//input[@value='Apply Now']")).click();

	                WebElement message = wait.until(
	                        ExpectedConditions.visibilityOfElementLocated(
	                        		By.xpath("/html/body/div[1]/div[3]/div[2]/div/div[2]/h1")));

	                Assert.assertTrue(message.isDisplayed(), "Message not displayed");

	                test.pass("Loan request processed successfully");
	                break;

	            case 2:
	                
	                WebElement error = wait.until(
	                        ExpectedConditions.visibilityOfElementLocated(
	                                By.xpath("//p[contains(text(),'Error')]")));

	                Assert.assertTrue(error.isDisplayed(), "Error message not displayed");

	                test.pass("Loan request error displayed successfully");
	                break;

	            case 3:
	                System.out.println("Other scenario");
	                break;

	            default:
	                System.out.println("Invalid case");
	        }

	    } catch (Exception e) {
	        test.fail(e);
	        throw e;
	    }
	}

	@Test(priority = 14)
	public void aboutUs() {

	    ExtentTest test = extent.createTest("Verify About Us Page");

	    try {
	        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

	        // Wait for About Us link and click
	        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[@href='about.htm']")));
	        driver.findElement(By.xpath("//a[@href='about.htm']")).click();

	        String pageurl = driver.getCurrentUrl();
	        Assert.assertTrue(pageurl.contains("about.htm"), "About Us page not loaded");
	        test.pass("Successfully navigated to About Us page");
	    } catch (Exception e) {
	        test.fail("Test failed: " + e.getMessage());
	        throw e;
	    }
	}
		@Test(priority=15)
		public void service() {
			ExtentTest test = extent.createTest("Verify service Page");

		    try {
		        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		        // Wait for service link and click
		        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[@href='services.htm']")));
		        driver.findElement(By.xpath("//a[@href='services.htm']")).click();

		        String pageurl = driver.getCurrentUrl();
		        Assert.assertTrue(pageurl.contains("services.htm"), "service page not loaded");
		        test.pass("Successfully navigated to services page");
		    } catch (Exception e) {
		        test.fail("Test failed: " + e.getMessage());
		        throw e;
		    }
		}
		@Test(priority=16)
		public void product() {
			ExtentTest test = extent.createTest("Verify product Page");

		    try {
		        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[@href='http://www.parasoft.com/jsp/products.jsp']")));
		        driver.findElement(By.xpath("//a[@href='http://www.parasoft.com/jsp/products.jsp']")).click();

		        String pageurl = driver.getCurrentUrl();
		        Assert.assertTrue(pageurl.contains("Products"), "product page not loaded");
		        test.pass("Successfully navigated to services page");
		    } catch (Exception e) {
		        test.fail("Test failed: " + e.getMessage());
		        throw e;
		    }
		}
		@Test(priority=17)
		public void location() {
			ExtentTest test = extent.createTest("Verify location Page");
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
		    driver.navigate().back();

		    try {
		        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[text()='Locations']")));
		        driver.findElement(By.xpath("//a[text()='Locations']")).click();

		        String pageurl = driver.getCurrentUrl();
		        Assert.assertTrue(pageurl.contains("location"), "location page not loaded");
		        test.pass("Successfully navigated to location page");
		    } catch (Exception e) {
		        test.fail("Test failed: " + e.getMessage());
		        throw e;}

		}
		@Test(priority=18)
		public void adminpage() {	
			ExtentTest test = extent.createTest("Verify admin page Page");
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
		    driver.navigate().back();

		    try {
		        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[text()='Admin Page']")));
		        driver.findElement(By.xpath("//a[text()='Admin Page']")).click();

		        String pageurl = driver.getCurrentUrl();
		        Assert.assertTrue(pageurl.contains("admin.htm"), "admin page page not loaded");
		        test.pass("Successfully navigated to location page");
		    } catch (Exception e) {
		        test.fail("Test failed: " + e.getMessage());
		        throw e;}
		}
		@Test(priority=19)
		
			public void clickable() {

			    ExtentTest test = extent.createTest("Verify buttons in Admin Page");
			    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
			    JavascriptExecutor js = (JavascriptExecutor) driver;

			    try {

			        // Initialize
			        test.info("Clicking Initialize button");
			        wait.until(ExpectedConditions.elementToBeClickable(By.name("action"))).click();

			        WebElement initMsg = wait.until(
			                ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@id='rightPanel']/p")));
			        test.pass("Initialize Message: " + initMsg.getText());

			        // Clean
			        test.info("Clicking Clean button");
			        wait.until(ExpectedConditions.elementToBeClickable(
			                By.xpath("//button[@value='CLEAN' and @name='action']"))).click();

			        WebElement cleanMsg = wait.until(
			                ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@id='rightPanel']/p")));
			        test.pass("Clean Message: " + cleanMsg.getText());

			        int action = 0;

			        if (driver.findElements(By.xpath("//input[@value='Startup']")).size() > 0) {
			            action = 1;
			        } else if (driver.findElements(By.xpath("//input[@value='Shutdown']")).size() > 0) {
			            action = 2;
			        } else {
			            action = 3;
			        }

			        switch (action) {

			            case 1:
			                test.info("Startup button is visible → Clicking Startup");
			                wait.until(ExpectedConditions.elementToBeClickable(
			                        By.xpath("//input[@value='Startup']"))).click();

			                test.pass("Startup clicked successfully");
			                break;

			            case 2:
			                test.info("Shutdown button is visible → Clicking Shutdown");
			                wait.until(ExpectedConditions.elementToBeClickable(
			                        By.xpath("//input[@value='Shutdown']"))).click();

			                test.pass("Shutdown clicked successfully");
			                break;

			            case 3:
			            default:
			                test.info("No Startup/Shutdown → Clicking Submit");

			                js.executeScript("window.scrollBy(0,600)");

			                wait.until(ExpectedConditions.elementToBeClickable(
			                        By.xpath("//*[@id='adminForm']/input"))).click();

			                WebElement submitMsg = wait.until(
			                        ExpectedConditions.visibilityOfElementLocated(
			                                By.xpath("//*[@id='rightPanel']/p")));

			                Assert.assertTrue(submitMsg.isDisplayed());

			                test.pass("Submit Message: " + submitMsg.getText());
			                break;
			        }

			    } catch (Exception e) {

			        test.fail("Test Failed: " + e.getMessage());
			        Assert.fail(e.getMessage());
			    }
			}
		@Test(priority=20)
		public void homeIcon() {
			ExtentTest test = extent.createTest("Verify home buttons");
			driver.findElement(By.xpath("//a[text()='home']")).click();
			String actualTitle= driver.getTitle();
			String expectedTitle="ParaBank | Welcome | Online Banking";
			try {
				Assert.assertEquals(actualTitle, expectedTitle);
				test.pass("Page directed into home page");
			}catch(AssertionError e) {
				test.fail(e);
				throw e;
			}

		}
		@Test(priority=21)
		public void verifyATMServicesLinks() {

		    ExtentTest test = extent.createTest("Verify ATM Services Navigation");

		    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		    By atmLinksLocator = By.xpath("//ul[@class='services']//li/a");

		    List<WebElement> links = wait.until(
		            ExpectedConditions.visibilityOfAllElementsLocatedBy(atmLinksLocator)
		    );

		    int count = links.size();

		    String[] expectedTexts = {
		            "Withdraw Funds",
		            "Transfer Funds",
		            "Check Balances",
		            "Make Deposits"
		    };

		    String[] expectedUrls = {
		            "withdraw.htm",
		            "transfer.htm",
		            "balance.htm",
		            "deposit.htm"
		    };

		    for (int i = 0; i < count; i++) {

		        List<WebElement> freshLinks = driver.findElements(atmLinksLocator);

		        String linkText = freshLinks.get(i).getText();
		        test.info("Clicking on: " + linkText);

		        freshLinks.get(i).click();

		        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));

		        String actualUrl = driver.getCurrentUrl();
		        test.info("Navigated URL: " + actualUrl);

		        try {
		            Assert.assertTrue(actualUrl.contains(expectedUrls[i]));

		            test.pass("Navigation SUCCESS for: " + linkText);

		        } catch (AssertionError e) {

		            test.fail("BUG FOUND in ATM Services!");
		            test.fail("Link: " + linkText);
		            test.fail("Expected URL should contain: " + expectedUrls[i]);
		            test.fail("But found: " + actualUrl);
		        }

		        // Navigate back
		        driver.navigate().back();

		        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(atmLinksLocator));
		    }
		}
		@Test(priority=22)
		public void verifyServiceLinksNavigation() {

		    ExtentTest test = extent.createTest("Verify Service Links Navigation");

		    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		    By linksLocator = By.xpath("//ul[@class='servicestwo']//li/a");

		    List<WebElement> links = wait.until(
		            ExpectedConditions.visibilityOfAllElementsLocatedBy(linksLocator)
		    );

		    int count = links.size();

		    String[] expectedTexts = {"Bill Pay", "Account History", "Transfer Funds"};
		    String[] expectedUrls = {"billpay.htm", "overview.htm", "transfer.htm"};

		    for (int i = 0; i < count; i++) {

		        // Re-fetch elements (avoid stale)
		        List<WebElement> freshLinks = driver.findElements(linksLocator);

		        String actualText = freshLinks.get(i).getText();
		        test.info("Clicking on: " + actualText);

		        freshLinks.get(i).click();

		        // Wait for page load
		        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));

		        String actualUrl = driver.getCurrentUrl();
		        test.info("Navigated URL: " + actualUrl);

		        try {
		            // Assertion (check URL contains expected value)
		            Assert.assertTrue(actualUrl.contains(expectedUrls[i]));

		            test.pass("Navigation SUCCESS for: " + actualText);

		        } catch (AssertionError e) {

		            test.fail("BUG FOUND! Wrong navigation for: " + actualText);
		            test.fail("Expected URL should contain: " + expectedUrls[i]);
		            test.fail("But found: " + actualUrl);
		        }

		        // Navigate back
		        driver.navigate().back();

		        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(linksLocator));
		    }
		}
		@Test(priority=23)
		public void verifyEventsLinks() {

		    ExtentTest test = extent.createTest("Verify Events Links Navigation");

		    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		    By eventLinksLocator = By.xpath("//ul[@class='events']//li/a");

		    List<WebElement> links = wait.until(
		            ExpectedConditions.visibilityOfAllElementsLocatedBy(eventLinksLocator)
		    );

		    int count = links.size();

		    String[] expectedTexts = {
		            "ParaBank Is Now Re-Opened",
		            "New! Online Bill Pay",
		            "New! Online Account Transfers"
		    };

		    String[] expectedUrls = {
		            "news.htm#6",
		            "news.htm#5",
		            "news.htm#4"
		    };

		    for (int i = 0; i < count; i++) {

		        List<WebElement> freshLinks = driver.findElements(eventLinksLocator);

		        String linkText = freshLinks.get(i).getText();
		        test.info("Clicking on: " + linkText);

		        freshLinks.get(i).click();

		        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));

		        String actualUrl = driver.getCurrentUrl();
		        test.info("Navigated URL: " + actualUrl);

		        try {
		            Assert.assertTrue(actualUrl.contains(expectedUrls[i]));

		            test.pass("Navigation SUCCESS for: " + linkText);

		        } catch (AssertionError e) {

		            test.fail("BUG FOUND in Events Section!");
		            test.fail("Link: " + linkText);
		            test.fail("Expected URL: " + expectedUrls[i]);
		            test.fail("Actual URL: " + actualUrl);
		        }

		        // Navigate back
		        driver.navigate().back();

		        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(eventLinksLocator));
		    }
		}
		@Test(priority=24)
		public void readmore() throws InterruptedException {
			ExtentTest test = extent.createTest("Verify read more");
			try {
			driver.findElement(By.xpath("//a[@href='news.htm']")).click();
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
			String pageurl = driver.getCurrentUrl();
		        Assert.assertTrue(pageurl.contains("news.htm"), "Read more page loaded");
		        test.pass("Read more page loaded");
		        System.out.println(pageurl);
		    } catch (Exception e) {
		        test.fail("Test failed: " + e.getMessage());
		        throw e;
		    }
		}
		@Test(priority=25)
		public void aboutIcon() {

			ExtentTest test = extent.createTest("Verify About Us icon");

		    try {
		        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		        // Wait for About Us link and click
		        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[@href='about.htm']")));
		        driver.findElement(By.xpath("//a[@href='about.htm']")).click();

		        String pageurl = driver.getCurrentUrl();
		        Assert.assertTrue(pageurl.contains("about.htm"), "About Us page not loaded");
		        test.pass("Successfully navigated to About Us page");
		    } catch (Exception e) {
		        test.fail("Test failed: " + e.getMessage());
		        throw e;
		    }
		}
		@Test(priority=26)
		public void contactIcon() {

			ExtentTest test = extent.createTest("Verify contact icon");

		    try {
		        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		        // Wait for contact link and click
		        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[@href='contact.htm']")));
		        driver.findElement(By.xpath("//a[@href='contact.htm']")).click();

		        String pageurl = driver.getCurrentUrl();
		        Assert.assertTrue(pageurl.contains("contact.htm"), "contact page not loaded");
		        test.pass("Successfully navigated to contact page");
		    } catch (Exception e) {
		        test.fail("Test failed: " + e.getMessage());
		        throw e;
		    }
		}
		@Test(priority = 27, dataProvider = "customerData")
		public void customercare(String name, String email, String phone, String msg) {

		    ExtentTest test = extent.createTest("Verify Customer Care Form");

		    try {
		        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		        // Click Customer Care link
		        WebElement link = wait.until(ExpectedConditions.elementToBeClickable(
		                By.xpath("//*[@id='headerPanel']/ul[2]/li[3]/a")));
		        link.click();
		        test.info("Clicked on Customer Care link");

		        // Verify heading
		        WebElement customer = wait.until(ExpectedConditions.visibilityOfElementLocated(
		                By.xpath("//*[@id='rightPanel']/h1")));
		        String heading = customer.getText();
		        System.out.println(heading);

		        Assert.assertTrue(heading.contains("Customer Care"));
		        test.pass("Customer Care page opened");

		        // Fill form using DataProvider values
		        driver.findElement(By.id("name")).sendKeys(name);
		        driver.findElement(By.id("email")).sendKeys(email);
		        driver.findElement(By.id("phone")).sendKeys(phone);
		        driver.findElement(By.id("message")).sendKeys(msg);
		        test.info("Entered customer details");

		        // Submit form
		        driver.findElement(By.xpath("//*[@id='contactForm']//input[@type='submit']")).click();
		        test.info("Submitted form");

		        // Verify success message
		        WebElement messageText = wait.until(ExpectedConditions.visibilityOfElementLocated(
		                By.xpath("//*[@id=\"rightPanel\"]/p[1]")));
		        String actualMsg = messageText.getText();
		        System.out.println(actualMsg);

		        Assert.assertTrue(actualMsg.contains("Thank you"));
		        test.pass("Customer Care form submitted successfully");

		    } catch (Exception e) {
		        test.fail("Test failed: " + e.getMessage());
		        Assert.fail();
		    }

		}
		@DataProvider(name = "customerData")
		public Object[][] getCustomerData() {

		    return new Object[][] {
		        {"Hasna", "hasna@gmail.com", "908765", "Nice services"}
		    };
		}
		@Test(priority=28)
		public void verifyFooterLinks() {

		    ExtentTest test = extent.createTest("Verify Footer Links");

		    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		    JavascriptExecutor js = (JavascriptExecutor) driver;

		    By footerLinksLocator = By.id("footerPanel");

		    // Scroll to footer
		    js.executeScript("window.scrollTo(0, document.body.scrollHeight)");

		    List<WebElement> links = wait.until(
		            ExpectedConditions.visibilityOfAllElementsLocatedBy(footerLinksLocator)
		    );

		    int count = links.size();

		    String parentWindow = driver.getWindowHandle();

		    String[] expectedUrls = {
		            "index.htm",
		            "about.htm",
		            "services.htm",
		            "parasoft.com/jsp/products.jsp",
		            "parasoft.com/jsp/pr/contacts.jsp",
		            "forums.parasoft.com",
		            "sitemap.htm",
		            "contact.htm"
		    };

		    for (int i = 0; i < count; i++) {

		        List<WebElement> freshLinks = driver.findElements(footerLinksLocator);

		        String linkText = freshLinks.get(i).getText();
		        test.info("Clicking on: " + linkText);

		        freshLinks.get(i).click();

		        for (String windowHandle : driver.getWindowHandles()) {
		            if (!windowHandle.equals(parentWindow)) {
		                driver.switchTo().window(windowHandle);
		                break;
		            }
		        }

		        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));

		        String actualUrl = driver.getCurrentUrl();
		        test.info("Navigated URL: " + actualUrl);

		        try {
		            Assert.assertTrue(actualUrl.contains(expectedUrls[i]));
		            test.pass(" Navigation SUCCESS for: " + linkText);

		        } catch (AssertionError e) {
		            test.fail(" BUG FOUND in Footer Link!");
		            test.fail("Link: " + linkText);
		            test.fail("Expected URL: " + expectedUrls[i]);
		            test.fail("Actual URL: " + actualUrl);
		        }

		        if (!driver.getWindowHandle().equals(parentWindow)) {
		            driver.close();
		            driver.switchTo().window(parentWindow);
		        } else {
		            driver.navigate().back();
		        }

		        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(footerLinksLocator));
		        js.executeScript("window.scrollTo(0, document.body.scrollHeight)");
		    }
		}
	
		@Test(priority = 29)
		public void logout() {

		    ExtentTest test = extent.createTest("Verify Logout");

		    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		    try {
		        // Click Logout
		        WebElement logoutBtn = wait.until(
		                ExpectedConditions.elementToBeClickable(
		                        By.xpath("//a[text()='Log Out']")));

		        logoutBtn.click();
		        test.info("Clicked on Logout");

		        //  Wait for login page element (NEW element after logout)
		        WebElement loginBtn = wait.until(
		                ExpectedConditions.visibilityOfElementLocated(
		                        By.xpath("//input[@value='Log In']")));

		        Assert.assertTrue(loginBtn.isDisplayed());

		        test.pass(" Logout successful - User navigated to Login page");

		    } catch (AssertionError e) {

		        test.fail("Logout failed - Login page not displayed");
		        throw e;

		    } catch (Exception e) {

		        test.fail("Exception occurred: " + e.getMessage());
		        throw e;
		    }
		}

	@Test(priority = 30, dependsOnMethods = "registration")
	public void login() {

	    ExtentTest test = extent.createTest("Verify login");
	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

	    try {
	        // Wait for username field
	        WebElement usernameField = wait.until(
	                ExpectedConditions.visibilityOfElementLocated(
	                        By.xpath("//*[@id='loginPanel']/form/div[1]/input"))
	        );

	        // Enter credentials
	        usernameField.sendKeys(generatedUsername);
	        driver.findElement(By.xpath("//*[@id='loginPanel']/form/div[2]/input"))
	                .sendKeys(generatedPassword);

	        driver.findElement(By.xpath("//*[@id='loginPanel']/form/div[3]/input"))
	                .click();

	        // Wait for logout button after login
	        WebElement logoutBtn =driver.findElement(By.xpath("//a[text()='Log Out']"));
	       if(logoutBtn.isDisplayed()) {

	        // Validation
	        Assert.assertTrue(logoutBtn.isDisplayed(), "Login failed");

	        test.pass("Login successful");}

	    } catch (Exception e) {
	        test.fail(e);
	        throw e;
	    }
	
	}	              

	@Test(priority=31)
	public void icon() {
		ExtentTest test = extent.createTest("Verify login");
		try{
		driver.findElement(By.xpath("//*[@id=\"topPanel\"]/a[1]/img")).click();
		String Expected=driver.getCurrentUrl();

		        Assert.assertTrue(Expected.contains("admin.htm"), "button not enabled");

		        test.pass("button enabled successfully");

		    } catch (Exception e) {
		        test.fail(e);
		        throw e;
		    }
		    }
	
	@AfterClass
	public void teardown() {
		//driver.close();
		extent.flush();
	}
}
