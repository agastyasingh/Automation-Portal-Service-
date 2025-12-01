package com.example.demo;
import java.util.Collections.*;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

@Service
public class ProcessStatusTracking {
	ConcurrentHashMap<Integer, String> allProcesses = new ConcurrentHashMap<>(32, 0.75f, 8);
	
	public String createProcess(int pId) {
		
		try {
			String status = "Report Added.";
			allProcesses.put(pId, status);
			return "New process created with Id:" + pId;
		}catch(Exception e) {
			e.printStackTrace();
			return "Error Occurred while creating process with";
		}
		
	}
	
	public void setProcessStatus(int pId, String status) {
			allProcesses.put(pId, status);
	}
	
	
	public String getProcessStatus(int pId) {
		
		try {
			
			if(allProcesses.containsKey(pId)) {
				String status = allProcesses.get(pId);
				return status;
			}else {
				return "Your report status does not exist.";
			}
		}catch(Exception e) {
			e.printStackTrace();
			return "Error occurred while fetching process status";
		}
		
	}
	
	public int getNumberOfProcesses() {
		return allProcesses.size();
	}
	
	public String deleteAllProcessIds() {
		try {
			allProcesses.clear();
			return "Successfully cleared all garbage processes";
		}catch(Exception e) {
			e.printStackTrace();
			return "Error while deleting processes";
		}
	}
	
	public static int generateId() {
	    long timestamp = System.currentTimeMillis();
	    return (int) (timestamp % Integer.MAX_VALUE);
	}

}

