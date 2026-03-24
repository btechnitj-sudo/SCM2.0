package com.scm;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.scm.services.EmailService;

@SpringBootTest
class ApplicationTests {

	@Test
	void contextLoads() {
	}

	@Autowired
	private EmailService emailService;

	
	@Test
	public void testSendEmail() {
		// emailService.sendEmail(
		// 	to:"btechnitj@gmail.com",
		// 	subject:"just testing",
		// 	body:"this is scm project working on");
		emailService.sendEmail("codewithnaveen15@gmail.com", "Subject", "this is testing");
	}
	}

