package com.universite.gestion.cucumber;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.fr.Alors;
import io.cucumber.java.fr.Quand;
import io.cucumber.java.fr.Soit;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.beans.factory.annotation.Value;

public class UiSteps {

    @Value("${local.server.port}")
    private int port;

    private WebDriver driver;
    private HomePage accueil;

    @Before("@ui or @smoke")
    public void ouvrirLeNavigateur() {
        ChromeOptions options = new ChromeOptions();
        if (!"false".equals(System.getProperty("headless"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1280,900");
        driver = new ChromeDriver(options);
        accueil = new HomePage(driver, baseUrl());
    }

    @After("@ui or @smoke")
    public void fermerLeNavigateur(Scenario scenario) {
        if (driver == null) {
            return;
        }
        if (scenario.isFailed()) {
            byte[] capture = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            scenario.attach(capture, "image/png", "capture-echec");
        }
        driver.quit();
    }

    @Soit("je suis sur la page d'accueil")
    public void jeSuisSurLaPageDAccueil() {
        accueil.ouvrir();
    }

    @Quand("j'ajoute depuis l'interface l'étudiant {string} avec l'email {string}")
    public void jAjouteDepuisLInterface(String nom, String email) {
        accueil.ajouter(nom, email);
    }

    // Exercice 4.5.3
    @Quand("je recharge la page")
    public void jeRechargeLaPage() {
        accueil.recharger();
    }

    @Alors("l'étudiant {string} apparaît dans la liste affichée")
    public void lEtudiantApparait(String nom) {
        accueil.attendreEtudiant(nom);
    }

    @Alors("le message affiché est {string}")
    public void leMessageAfficheEst(String message) {
        accueil.attendreMessage(message);
    }

    // Atelier 7 : étapes du smoke test (@smoke)
    private String nomAjoute;

    @Quand("j'ajoute depuis l'interface un étudiant avec un email unique")
    public void jAjouteUnEtudiantUnique() {
        String suffixe = String.valueOf(System.currentTimeMillis());
        nomAjoute = "Smoke " + suffixe;
        saisir("nom", nomAjoute);
        saisir("email", "smoke" + suffixe + "@univ.ma");
        driver.findElement(By.id("ajouter")).click();
    }

    @Alors("l'étudiant ajouté apparaît dans la liste affichée")
    public void lEtudiantAjouteApparait() {
        lEtudiantApparait(nomAjoute);
    }

    private void saisir(String identifiant, String valeur) {
        if (!valeur.isEmpty()) {
            driver.findElement(By.id(identifiant)).sendKeys(valeur);
        }
    }

    private String baseUrl() {
        String externe = System.getProperty("app.baseUrl");
        return externe != null ? externe : "http://localhost:" + port;
    }
}
