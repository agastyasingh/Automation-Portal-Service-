package com.example.demo;

import org.springframework.context.annotation.Configuration;

@Configuration
public class ProcessDetails {
	private static int processId;
	
	private static String status;

	public static int getProcessId() {
		return processId;
	}

	public static void setProcessId(int processId) {
		ProcessDetails.processId = processId;
	}

	public static String getStatus() {
		return status;
	}

	public static void setStatus(String status) {
		ProcessDetails.status = status;
	}
}
