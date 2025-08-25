# Nationwide_PatientAutomation
Automation project using Java, Selenium, Apache POI, and PDFBox to streamline patient data uploads on NationwideLog. Reads details from Excel, extracts DOS &amp; names from PDFs, searches/creates patients, uploads documents, updates status in Excel, and logs errors with retry handling.


# NationwideLog Patient Automation

##  Project Overview
This project automates the process of uploading **patient data and documents** to the [NationwideLog](https://example.com) portal.  
It uses **Java + Selenium WebDriver + Apache POI + PDFBox** to handle the following tasks:
- Login to the NationwideLog portal.
- Read patient details from an **Excel file**.
- Extract **Date of Service (DOS) & patient name** from **PDF files**.
- Search for an existing patient or create a new one.
- Upload patient documents with proper tagging.
- Update execution status back into the Excel file.
- Log errors and skipped records for later review.

---

##  Tech Stack
- **Language:** Java 11+  
- **Automation:** Selenium WebDriver  
- **Build Tool:** Maven  
- **Excel Handling:** Apache POI  
- **PDF Handling:** Apache PDFBox  
- **GUI:** Java Swing (for user input and execution log)  



