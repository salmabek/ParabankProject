package test;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;

import AddUser.PasswordGenerator;
import AddUser.UserGenerator;
import Pages.HomePage;
import Pages.LoginPage;
import Pages.RegisterPage;



import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import static java.sql.DriverManager.println;

public class ParabankTestReport {
    public static void main(String[] args) {
        // Initialisation du rapport
        ExtentReports extent = ExtentManager.getInstance();
        ExtentTest test = extent.createTest("Parabank End-to-End Test", "Création de compte, login et transfert");

        WebDriver driver = new ChromeDriver();
        test.log(Status.INFO, "Ouverture du navigateur");

        driver.get("https://parabank.parasoft.com/");
        test.log(Status.INFO, "Accès au site Parabank");

        try {
            // Étape 1 : Création de compte
           
        	 HomePage homePage = new HomePage(driver);
             RegisterPage registerPage = homePage.goToRegisterPage();
             String passwordUser = PasswordGenerator.generatePassword(12);
             String user = UserGenerator.generateUsername();
             println(user);
             println(passwordUser);
             /*Register User *****/
             registerPage.registerUser(driver,"salma","bekkali","11 rue mamsmouda Hay El Hana","Casablanca","Casablanca","25000","0667676767","67/KLKKJJHHD/90", user ,passwordUser, passwordUser);
             /*Log Out ************/
             LoginPage loginPage =homePage.goToLogOut();
             /*Login   ***********/
             loginPage.LoginUser(driver,user,passwordUser);
             test.pass("Compte créé avec succès");

        } catch (Exception e) {
            test.fail("Erreur rencontrée : " + e.getMessage());
        } finally {
            driver.quit();
            test.log(Status.INFO, "Fermeture du navigateur");
            extent.flush(); // Génère le rapport HTML
        }
    }
}
