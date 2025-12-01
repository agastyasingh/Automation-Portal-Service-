package com.example.demo;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Service
public class S3Service {
	
	private final S3Client s3Client;
	private final String bucketName;
	private final ProcessStatusTracking processCreation;
	
	public S3Service(
			@Value("${aws.accessKeyId}") String accessKey,
            @Value("${aws.secretAccessKey}") String secretKey,
            @Value("${aws.region}") String region,
            @Value("${aws.s3.bucket}") String bucketName,
            ProcessStatusTracking processCreation) {
		this.bucketName = bucketName;
		this.processCreation = processCreation;

        AwsBasicCredentials creds = AwsBasicCredentials.create(accessKey, secretKey);
        this.s3Client = S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(creds))
                .build();
	}
	
	// Uploads Other Depot sales files to ecom/input/ folder in niinebucket (S3)
	public String uploadFile(MultipartFile file, int pId) throws IOException{
		validateFile(file, pId);

        String key = "ecom/input/" + file.getOriginalFilename();

        // Save to S3
        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(key)
                        .contentType(file.getContentType())
                        .build(),
                RequestBody.fromBytes(file.getBytes())
        );

        return "File validated and uploaded successfully to: " + key;
	}
	
	
	// Uploads Stock Tracking files to ecom/stock tracking/ folder in niinebucket (S3)
	public String uploadStockFiles(MultipartFile file, int pId) throws IOException{
		validateStockTrackingFile(file, pId);
		
		String key = "ecom/stocktracking/" + file.getOriginalFilename();
		
		// Save to S3
        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(key)
                        .contentType(file.getContentType())
                        .build(),
                RequestBody.fromBytes(file.getBytes())
        );
        
        return "File validated and uploaded successfully to: " + key;
	}
	
	//Upload MTD Sales to ecom/saleTracker/ folder in niinebucket (S3)
//	@Async
//	public void uploadSaleTrackingFile(MultipartFile file, int pId) throws IOException{
//		
//		validateSaleTrackingFile(file, pId);
//		
//		String key = "ecom/saleTracker/" + file.getOriginalFilename();
//		
//		//Save
//		s3Client.putObject(
//                PutObjectRequest.builder()
//                        .bucket(bucketName)
//                        .key(key)
//                        .contentType(file.getContentType())
//                        .build(),
//                RequestBody.fromBytes(file.getBytes())
//        );
//		
//		String status = "File Uploaded Successfully to S3 bucket (niinebucket/ecom/saleTracker/)";
//		processCreation.setProcessStatus(pId, status);
//		System.out.println("Process: "+ pId + ", " + processCreation.getProcessStatus(pId));
//		
//	}
	
	@Async
	public void uploadSaleTrackingFile(byte[] fileBytes, String fileName, String contentType, int pId) {
	    try {
	        System.out.println("Process: " + pId + ", Starting validation...");
	        processCreation.setProcessStatus(pId, "Starting validation...");
	        
	        // Validate using bytes and filename
	        validateSaleTrackingFile(fileBytes, fileName, pId);
	        
	        System.out.println("Process: " + pId + ", Uploading to S3...");
	        processCreation.setProcessStatus(pId, "Uploading to S3...");
	        
	        String key = "ecom/saleTracker/" + fileName;
	        
	        // Upload to S3 using bytes
	        s3Client.putObject(
	            PutObjectRequest.builder()
	                .bucket(bucketName)
	                .key(key)
	                .contentType(contentType)
	                .build(),
	            RequestBody.fromBytes(fileBytes)
	        );
	        
	        String status = "File Uploaded Successfully to S3 bucket (niinebucket/ecom/saleTracker/)";
	        processCreation.setProcessStatus(pId, status);
	        System.out.println("Process: " + pId + ", " + processCreation.getProcessStatus(pId));
	        
	    } catch (IllegalArgumentException e) {
	        String errorStatus = "Validation Failed: " + e.getMessage();
	        processCreation.setProcessStatus(pId, errorStatus);
	        System.err.println("Process: " + pId + ", " + errorStatus);
	        
	    } catch (Exception e) {
	        String errorStatus = "Upload Failed: " + e.getMessage();
	        processCreation.setProcessStatus(pId, errorStatus);
	        System.err.println("Process: " + pId + ", " + errorStatus);
	        e.printStackTrace();
	    }
	}

	
	// Validates Other Depot Sales files
	private void validateFile(MultipartFile file, int pId) throws IOException {
		processCreation.createProcess(pId);
		
        validateFileExtension(file);
        validateFileSize(file, pId);
        
        String status = "File Validated, uploading to S3...";
		processCreation.setProcessStatus(pId, status);
    }
	
	// Validates Stock Tracking file
	private void validateStockTrackingFile(MultipartFile file, int pId) throws IOException{
		processCreation.createProcess(pId);
		
		validateStockFileExtension(file);
		validateFileSize(file, pId);
		
		String status = "File Validated, uploading to S3...";
		processCreation.setProcessStatus(pId, status);
	}
	
	// Validates Sale Tracking file
//	private void validateSaleTrackingFile(MultipartFile file, int pId) throws IOException{
//		
//		validateSaleFileExtension(file, pId);
//		
//		validateFileSize(file, pId);
//		
//		String status = "File Validated, uploading to S3...";
//		processCreation.setProcessStatus(pId, status);
//		System.out.println("Process: "+ pId + ", " + processCreation.getProcessStatus(pId));
//	}	
	
	private void validateSaleTrackingFile(byte[] fileBytes, String fileName, int pId) {
	    validateSaleFileExtension(fileName, pId);
	    validateSaleFileSize(fileBytes, pId);
	    
	    String status = "File validation completed";
	    processCreation.setProcessStatus(pId, status);
	    System.out.println("Process: " + pId + ", " + status);
	}
	
	// Validates Sale Tracking file
//	private void validateSaleFileExtension(MultipartFile file, int pId) {
//		String status = "Validating file extension...";
//		processCreation.setProcessStatus(pId, status);
//		System.out.println("Process: "+ pId + ", " + processCreation.getProcessStatus(pId));
//		
//		try {
//	        Thread.sleep(30000);
//	    } catch (InterruptedException e) {
//	        Thread.currentThread().interrupt();
//	        throw new RuntimeException("Thread was interrupted during sleep", e);
//	    }
//		
//		String fileName = file.getOriginalFilename();
//		String allowedName = "E-CommMTDSaleReport";
//		
//		if(fileName == null || (!fileName.endsWith(".xlsx"))) {
//			throw new IllegalArgumentException("Invalid file type. Only Excel Workbook files allowed (xlsx).");
//		}
//		
//		String baseName = fileName.substring(0, fileName.lastIndexOf('.'));
//		
//		if(!baseName.equals(allowedName)) {
//			throw new IllegalArgumentException("Invalid File Name. Allowed file name: " + allowedName);
//		}
//		
//		status = "File extension validated.";
//		processCreation.setProcessStatus(pId, status);
//		System.out.println("Process: "+ pId + ", " + processCreation.getProcessStatus(pId));		
//	}
	
	private void validateSaleFileExtension(String fileName, int pId) {
	    String status = "Validating file extension...";
	    processCreation.setProcessStatus(pId, status);
	    System.out.println("Process: " + pId + ", " + status);
	    
	    try {
	        Thread.sleep(2000); // 1-second test delay
	    } catch (InterruptedException e) {
	        Thread.currentThread().interrupt();
	        throw new RuntimeException("Thread was interrupted during sleep", e);
	    }
	    
	    String allowedName = "E-CommMTDSaleReport";
	    
	    if (fileName == null || (!fileName.endsWith(".xlsx"))) {
	        throw new IllegalArgumentException("Invalid file type. Only Excel Workbook files allowed (xlsx).");
	    }
	    
	    String baseName = fileName.substring(0, fileName.lastIndexOf('.'));
	    
	    if (!baseName.equals(allowedName)) {
	        throw new IllegalArgumentException("Invalid File Name. Allowed file name: " + allowedName);
	    }
	    
	    status = "File extension validated.";
	    processCreation.setProcessStatus(pId, status);
	    System.out.println("Process: " + pId + ", " + status);
	}
	
	
	// Validates Stock Tracking file
	private void validateStockFileExtension(MultipartFile file) {
		String fileName = file.getOriginalFilename();
		String allowedName = "EComPacketWiseStockTracking";
		
		if(fileName == null || (!fileName.endsWith(".xlsx"))) {
			throw new IllegalArgumentException("Invalid file type. Only Excel Workbook files allowed (xlsx).");
		}
		
		String baseName = fileName.substring(0, fileName.lastIndexOf('.'));
		
		if(!baseName.equals(allowedName)) {
			throw new IllegalArgumentException("Invalid File Name. Allowed file name: " + allowedName);
		}
	}
	
	// Validates Other Depot Sales files
	private void validateFileExtension(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (fileName == null || (!fileName.endsWith(".csv") && !fileName.endsWith(".xls") && !fileName.endsWith(".xlsx"))) {
            throw new IllegalArgumentException("Invalid file type. Only CSV or Excel allowed.");
        }
        
        List<String> allowedFiles = List.of("Sales Report - Flipkart", "Sales Report - Amazon", "Sales Report - Jio Mart", "Sales Report - Myntra SJIT");
        
        String baseName = fileName.substring(0, fileName.lastIndexOf('.'));

        if (!allowedFiles.contains(baseName)) {
            throw new IllegalArgumentException("Invalid file name. Allowed files: " + allowedFiles);
        }
    }
	
	private void validateFileSize(MultipartFile file, int pId) {
		String status = "Validating file size...";
		processCreation.setProcessStatus(pId, status);
		System.out.println("Process: "+ pId + ", " + processCreation.getProcessStatus(pId));
		
        long maxSize = 10 * 1024 * 1024; // 10 MB
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("File too large. Max allowed size is 10MB.");
        }
        
        status = "File size validated.";
		processCreation.setProcessStatus(pId, status);
		System.out.println("Process: "+ pId + ", " + processCreation.getProcessStatus(pId));
    }
	
	private void validateSaleFileSize(byte[] fileBytes, int pId) {
	    String status = "Validating file size...";
	    processCreation.setProcessStatus(pId, status);
	    System.out.println("Process: " + pId + ", " + status);
	    
	    try {
	        Thread.sleep(2000); // 2-second test delay
	    } catch (InterruptedException e) {
	        Thread.currentThread().interrupt();
	        throw new RuntimeException("Thread was interrupted during sleep", e);
	    }
	    
	    long maxSize = 10 * 1024 * 1024; // 10 MB
	    if (fileBytes.length > maxSize) {
	        throw new IllegalArgumentException("File too large. Max allowed size is 10MB.");
	    }
	    
	    status = "File size validated.";
	    processCreation.setProcessStatus(pId, status);
	    System.out.println("Process: " + pId + ", " + status);
	}
	
}
