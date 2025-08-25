package com.gokul.patient_automation;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import io.github.bonigarcia.wdm.WebDriverManager;

	
	@Service
	public class AutomationService {
		
		

				    @Async
				    public void startSeleniumAutomation(String email, String password, String practice, MultipartFile excelFile) throws Exception {
				        // Save uploaded Excel file to temp location
				    	File convFile = new File(System.getProperty("java.io.tmpdir") + "/" + excelFile.getOriginalFilename());
				    	try (FileOutputStream fos = new FileOutputStream(convFile)) {
				    	    fos.write(excelFile.getBytes());
				    	}

				        // Run Selenium automation
				        runSeleniumAutomation(email, password, practice, convFile);
				    }

				    private void runSeleniumAutomation(String email, String password, String practice, File file) {
				        WebDriverManager.chromedriver().setup();
				        WebDriver driver = new ChromeDriver();
				        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

				        try (FileInputStream fis = new FileInputStream(file); Workbook workbook = new XSSFWorkbook(fis)) {
				            Sheet sheet = workbook.getSheetAt(0);
				            int lastRow = sheet.getLastRowNum();

				            // Login
				            driver.get("https://nationwidelog.com/");
				            driver.manage().window().maximize();
				            driver.findElement(By.name("email")).sendKeys(email);
				            driver.findElement(By.name("password")).sendKeys(password);
				            driver.findElement(By.xpath("//button[text()='Sign in']")).click();

				            // Select practice
				            WebElement practiceDropdown = wait.until(ExpectedConditions.elementToBeClickable(
				                    By.xpath("//select[@class='form-select form-select-sm all_prc text-center']")));
				            practiceDropdown.click();
				            WebElement option = wait.until(ExpectedConditions.elementToBeClickable(
				                    By.xpath("//option[text()='" + practice + "']")));
				            option.click();

				            // Navigate to Patients section
				            new org.openqa.selenium.interactions.Actions(driver)
				                    .moveToElement(driver.findElement(By.xpath("//i[@class='ri-user-line']"))).perform();
				            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Patient(s)']"))).click();

				            // Process each row in Excel
				            for (int i = 1; i <= lastRow; i++) {
				                Row row = sheet.getRow(i);
				                if (row == null) continue;

				                String patientId = getCellStringValue(row.getCell(0));
				                String firstName = getCellStringValue(row.getCell(1));
				                String lastName = getCellStringValue(row.getCell(2));
				                String DOB = getDateCellValue(row.getCell(3));
				                String fileName = getCellStringValue(row.getCell(4));
				                String provider = getCellStringValue(row.getCell(5));
				                String fileType2 = getCellStringValue(row.getCell(6));
				                String dos = getDateCellValue(row.getCell(7));
				                String status = getCellStringValue(row.getCell(8));
				                String rangeStr = processRangeCell(row.getCell(9));

				                System.out.println("Processing Patient ID: " + patientId);

				                // Search patient by ID
				                Thread.sleep(1000);
				                WebElement patientIdField = driver.findElement(
				                        By.xpath("//input[@class='form-control form-control-sm common_selector f_account_number']"));
				                patientIdField.clear();
				                patientIdField.sendKeys(patientId);
				                patientIdField.sendKeys(Keys.ENTER);
				                Thread.sleep(1000);

				                // Enter First & Last Name and DOB for search
				                driver.findElement(By.xpath("//input[@class='form-control form-control-sm common_selector f_first_name']"))
				                        .clear();
				                driver.findElement(By.xpath("//input[@class='form-control form-control-sm common_selector f_first_name']"))
				                        .sendKeys(firstName);

				                driver.findElement(By.xpath("//input[@class='form-control form-control-sm common_selector f_last_name']"))
				                        .clear();
				                driver.findElement(By.xpath("//input[@class='form-control form-control-sm common_selector f_last_name']"))
				                        .sendKeys(lastName);

				                driver.findElement(By.xpath("//input[@class='form-control form-control-sm select_selector f_dob_reportrange']"))
				                        .clear();
				                driver.findElement(By.xpath("//input[@class='form-control form-control-sm select_selector f_dob_reportrange']"))
				                        .sendKeys(DOB);
				                driver.findElement(By.xpath("//input[@class='form-control form-control-sm select_selector f_dob_reportrange']"))
				                        .sendKeys(Keys.ENTER);

				                Thread.sleep(2000);

				                // Add patient if not found
				                try {
				                    wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//b[text()='INFO! ']")));
				                    System.out.println("Patient ID '" + patientId + "' not found. Adding...");
				                    driver.findElement(By.xpath("//a[@class='btn btn-sm btn-primary addpatient']")).click();
				                    Thread.sleep(1000);
				                    driver.findElement(By.xpath("(//input[@class='form-control form-control-sm'])[1]")).sendKeys(patientId);
				                    driver.findElement(By.xpath("(//input[@class='form-control form-control-sm'])[2]")).sendKeys(firstName);
				                    driver.findElement(By.xpath("(//input[@class='form-control form-control-sm'])[3]")).sendKeys(lastName);
				                    driver.findElement(By.xpath("(//input[@class='form-control form-control-sm'])[4]")).sendKeys(DOB);
				                    Thread.sleep(1000);
				                    driver.findElement(By.xpath("//button[@class='btn btn-primary save_patient']")).click();
				                    row.createCell(10).setCellValue("Added Successfully");
				                    System.out.println("Patient ID '" + patientId + "' added successfully!");
				                } catch (TimeoutException e) {
				                    row.createCell(10).setCellValue("Already Exists");
				                    System.out.println("Patient ID '" + patientId + "' already exists.");
				                } catch (Exception e) {
				                    row.createCell(10).setCellValue("Unexpected Error: " + e.getMessage());
				                    System.out.println("Unexpected error for Patient ID '" + patientId + "': " + e.getMessage());
				                }

				                // Add document if patient exists
				                try {
				                    WebElement id = driver.findElement(By.tagName("td"));
				                    id.click();
				                    Thread.sleep(1000);
				                    driver.findElement(By.xpath("//a[@class='btn btn-sm btn-primary adddoc']")).click();
				                    Thread.sleep(1000);
				                    new Select(driver.findElement(By.xpath("(//select[@class='form-select form-select-sm'])[1]"))).selectByVisibleText(fileName);
				                    new Select(driver.findElement(By.xpath("(//select[@class='form-select form-select-sm'])[2]"))).selectByVisibleText(provider);
				                    new Select(driver.findElement(By.xpath("(//select[@class='form-select form-select-sm'])[3]"))).selectByVisibleText(fileType2);
				                    driver.findElement(By.xpath("//input[@class='form-control form-control-sm date_input_add']")).sendKeys(dos);
				                    new Select(driver.findElement(By.xpath("(//select[@class='form-select form-select-sm'])[5]"))).selectByVisibleText(status);
				                    driver.findElement(By.xpath("(//input[@class='form-control form-control-sm'])[1]")).sendKeys(rangeStr);
				                    Thread.sleep(1000);
				                    driver.findElement(By.xpath("//button[@class='btn btn-primary submit_btn']")).click();
				                    row.createCell(11).setCellValue("Added Document Successfully");
				                    System.out.println("Successfully tagged document for Patient ID: " + patientId);
				                } catch (Exception e) {
				                    row.createCell(11).setCellValue("Error adding document: " + e.getMessage());
				                    System.out.println("Error adding document for Patient ID '" + patientId + "': " + e.getMessage());
				                }

				                driver.navigate().refresh();
				                Thread.sleep(2000);
				                new org.openqa.selenium.interactions.Actions(driver).moveToElement(driver.findElement(By.xpath("//i[@class='ri-user-line']"))).perform();
				                driver.findElement(By.xpath("//span[text()='Patient(s)']")).click();
				            }

				            // Save updated Excel
				            try (FileOutputStream fos = new FileOutputStream(file)) {
				                workbook.write(fos);
				            }
				            System.out.println("Automation process completed!");
				            driver.quit();

				        } catch (Exception e) {
				            e.printStackTrace();
				            driver.quit();
				        }
				    }

				    private String processRangeCell(Cell cell) {
				        if (cell == null) return "No data";
				        switch (cell.getCellType()) {
				            case NUMERIC: return String.valueOf((int) cell.getNumericCellValue());
				            case STRING: return cell.getStringCellValue().trim();
				            case BLANK: return "N/A";
				            default: return "Unknown Type";
				        }
				    }
				    

				    private String getCellStringValue(Cell cell) {
				        if (cell == null) return "";
				        if (cell.getCellType() == CellType.STRING) return cell.getStringCellValue().trim();
				        if (cell.getCellType() == CellType.NUMERIC) return String.valueOf((long) cell.getNumericCellValue());
				        return "";
				    }

				    private String getDateCellValue(Cell cell) {
				        if (cell == null) return "";
				        try {
				            if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
				                Date date = cell.getDateCellValue();
				                return new SimpleDateFormat("MM/dd/yyyy").format(date);
				            } else {
				                return cell.getStringCellValue();
				            }
				        } catch (Exception e) {
				            return "";
				        }
				    }
				}
