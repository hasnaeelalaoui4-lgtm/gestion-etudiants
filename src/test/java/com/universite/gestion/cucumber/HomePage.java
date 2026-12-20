package com.universite.gestion.cucumber;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * PageObject de la page d'accueil (exercice 4.5.2) :
 * les localisateurs et les actions sont regroupés ici, les étapes restent lisibles.
 */
public class HomePage {

    private static final By NOM = By.id("nom");
    private static final By EMAIL = By.id("email");
    private static final By AJOUTER = By.id("ajouter");
    private static final By MESSAGE = By.id("message");
    private static final By ETUDIANTS = By.cssSelector("#liste .etudiant");

    private final WebDriver driver;
    private final String url;

    public HomePage(WebDriver driver, String url) {
        this.driver = driver;
        this.url = url;
    }

    public HomePage ouvrir() {
        driver.get(url);
        return this;
    }

    public HomePage recharger() {
        driver.navigate().refresh();
        return this;
    }

    public void ajouter(String nom, String email) {
        saisir(NOM, nom);
        saisir(EMAIL, email);
        driver.findElement(AJOUTER).click();
    }

    public List<String> noms() {
        return driver.findElements(ETUDIANTS).stream().map(WebElement::getText).toList();
    }

    public void attendreEtudiant(String nom) {
        attendre().until(d -> noms().stream().anyMatch(texte -> texte.contains(nom)));
    }

    public void attendreMessage(String message) {
        attendre().until(d -> message.equals(d.findElement(MESSAGE).getText()));
    }

    private void saisir(By champ, String valeur) {
        if (!valeur.isEmpty()) {
            driver.findElement(champ).sendKeys(valeur);
        }
    }

    // La liste est redessinée après chaque ajout : on ignore les éléments devenus obsolètes
    private WebDriverWait attendre() {
        WebDriverWait attente = new WebDriverWait(driver, Duration.ofSeconds(5));
        attente.ignoring(StaleElementReferenceException.class);
        return attente;
    }
}
