package com.example.demo;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/files")
public class FileUploadController {
	private final S3Service s3Service;
	private final ProcessStatusTracking process;
	
	public FileUploadController(S3Service s3Service, ProcessStatusTracking process) {
		this.s3Service = s3Service;
		this.process = process;
	}
	
	@PostMapping("/upload")
	public String uploadFile(@RequestParam("file") MultipartFile file) throws Exception{
		int pId = process.generateId();
		return s3Service.uploadFile(file, pId);
	}
	
	@PostMapping("/uploadStockTrackingFiles")
	public String uploadStockTrackingFiles(@RequestParam("file") MultipartFile file) throws Exception{
		
		int pId = process.generateId();
		return s3Service.uploadStockFiles(file, pId);
	}
	
//	@PostMapping("/sale-tracking")
//	public int uploadMTDSales(@RequestParam("file") MultipartFile file) throws Exception{
//		
//		int pId = process.generateId();
//		process.createProcess(pId);
//		
//		String status = "Queued...";
//		process.setProcessStatus(pId, status);	
//		System.out.println("Process: "+ pId + ", " + process.getProcessStatus(pId));
//		s3Service.uploadSaleTrackingFile(file, pId);
//		return pId;
//	}
	
	@PostMapping("/sale-tracking")
	public int uploadMTDSales(@RequestParam("file") MultipartFile file) throws Exception {
	    int pId = process.generateId();
	    process.createProcess(pId);
	    
	    String status = "Queued...";
	    process.setProcessStatus(pId, status);
	    System.out.println("Process: " + pId + ", " + process.getProcessStatus(pId));
	    
	    byte[] fileBytes = file.getBytes();
	    String fileName = file.getOriginalFilename();
	    String contentType = file.getContentType();
	    
	    try {
	        Thread.sleep(2000); // 2-sec test delay
	    } catch (InterruptedException e) {
	        Thread.currentThread().interrupt();
	        throw new RuntimeException("Thread was interrupted during sleep", e);
	    }
	    
	    // Pass data to async method
	    s3Service.uploadSaleTrackingFile(fileBytes, fileName, contentType, pId);
	    
	    return pId;
	}

	
	@GetMapping("/getReportStatus")
	public String getReportStatus(@RequestParam("pId") int pId) throws Exception{
		String status = process.getProcessStatus(pId);
		return status;
	}
	
	@GetMapping("/returnCurrentProcesses")
	public int getTotalProcesses() throws Exception{
		return process.getNumberOfProcesses();
	}
	
	@PostMapping("/deleteAllProcesses")
	public String deleteTotalProcesses() throws Exception{
		String status = process.deleteAllProcessIds();
		return status;
	}
	
}
