package com.mdelattre.music_network;

import java.util.concurrent.TimeUnit;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import madeutils.MadeUtils;

public class TestGetDiscoveredOn {

	public static void main(String[] args) {
// TODO Auto-generated method stub

//setting the driver executable
		System.setProperty("webdriver.chrome.driver", "D:\\chromedriver.exe");

//Initiating your chromedriver
		WebDriver driver = new ChromeDriver();

//Applied wait time
		driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);
//maximize window
		driver.manage().window().maximize();

//open browser with desried URL
		driver.get("https://open.spotify.com/artist/7Il739Q5W4yJUYC3hfnX6z/discovered-on");

		try {
			Thread.sleep(5000);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		MadeUtils.setLogger(MadeUtils.getLogger());
		MadeUtils.writeFile("d:\\out.html", driver.getPageSource());

		driver.close();

	}

}