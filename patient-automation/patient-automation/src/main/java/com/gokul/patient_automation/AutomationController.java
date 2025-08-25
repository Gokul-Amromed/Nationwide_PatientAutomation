package com.gokul.patient_automation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.ui.Model;

@Controller
public class AutomationController {
	

	    @Autowired
	    private AutomationService automationService;

	    @GetMapping("/")
	    public String index() {
	        return "index"; // Make sure index.html is in src/main/resources/templates
	    }

	    @PostMapping("/run-automation")
	    public String runAutomation(
	            @RequestParam("email") String email,
	            @RequestParam("password") String password,
	            @RequestParam("practice") String practice,
	            @RequestParam("excelFile") MultipartFile excelFile,
	            Model model
	    ) {
	        try {
	            automationService.startSeleniumAutomation(email, password, practice, excelFile);
	            model.addAttribute("message", "Automation started! Check console logs for progress.");
	        } catch (Exception e) {
	            e.printStackTrace();
	            model.addAttribute("message", "Error starting automation: " + e.getMessage());
	        }
	        return "index"; 
	    }
	}
