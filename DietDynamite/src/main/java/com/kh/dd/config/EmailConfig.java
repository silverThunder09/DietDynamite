package com.kh.dd.config;

import java.util.Properties;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.mail.javamail.JavaMailSenderImpl;

@Configuration
public class EmailConfig {

	// Gmail 계정 정보는 환경변수(또는 JVM -D 시스템 프로퍼티)에서 읽는다.
	// 필요한 키: GMAIL_USERNAME, GMAIL_APP_PASSWORD
	@Autowired
	private Environment env;

	@Bean
	public JavaMailSenderImpl mailSender() {
		JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
		mailSender.setHost("smtp.gmail.com");
		mailSender.setPort(587);
		mailSender.setUsername(env.getRequiredProperty("GMAIL_USERNAME"));
		mailSender.setPassword(env.getRequiredProperty("GMAIL_APP_PASSWORD"));

		Properties props = mailSender.getJavaMailProperties();
		props.put("mail.transport.protocol", "smtp");
		props.put("mail.smtp.auth", "true");
		props.put("mail.smtp.starttls.enable", "true");
		props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
		props.put("mail.smtp.ssl.protocols", "TLSv1.2");

		return mailSender;
	}
}
