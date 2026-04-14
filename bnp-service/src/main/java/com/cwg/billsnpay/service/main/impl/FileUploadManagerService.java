package com.cwg.billsnpay.service.main.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
* @author : Josiah Adetayo
* @email : josiah.adetayo@cwg-plc.com, j.adetayo@bcs.org.uk
* @created : Jul 3, 2015 9:32:09 AM
*
*/

@Service
public class FileUploadManagerService implements com.cwg.billsnpay.custom.FileUploadManagerService{
	
	Logger LOGGER = LoggerFactory.getLogger(FileUploadManagerService.class);

	@Value("${profile.image.path}")
	private String IMAGE_PATH;// = "resources/main/images/permitlogo";

	@Override
	public String saveSelectedFile(InputStream inpustream,  String rootPath,
			final String name, final String fileExt) throws Exception {

		String finalFileName = name;

		byte[] data = new byte[1024]; //Load 1KB at every read
		
		// Create a File Directory
		File directory = new File(rootPath + IMAGE_PATH + File.separator + name);
		LOGGER.info("**********  "+directory.getAbsolutePath());

	   	try {
	   		// Declare and retrieve the IO resource
	   		FileOutputStream fos = new FileOutputStream(directory.getAbsolutePath() +  fileExt, true);

			LOGGER.info("****************** Writing to the specified folder ******************************");
	   		while(inpustream.read(data) != -1) {
	   			fos.write(data); // Write to file in temporary location
	   		}
	   		fos.flush();
	   		fos.close();
	   		inpustream.close();

			finalFileName += fileExt;

			return finalFileName;
	   		
	   	}catch(IOException ioe) {
	   		ioe.printStackTrace();
	   		return null;
	   	}
	}

	@Override
	public String retrieveFileByName(String path, String name) throws Exception {
		// Create a File Directory
		File directory = new File(path + File.separator + IMAGE_PATH + File.separator + name);
		LOGGER.info(directory.getAbsolutePath());
		
		if(directory.exists()) {
			String[] files = directory.list();
			LOGGER.info("================ Retrieved Files: "+(files != null && files.length > 0?files[0]:"../default.jpg"));
			return name + File.separator + (files != null && files.length > 0?files[0]:"../default.jpg");
		}
		return "default.jpg";
	}
	
	private void deleteFile(String path) {
		(new File(path)).delete();
	}

}
