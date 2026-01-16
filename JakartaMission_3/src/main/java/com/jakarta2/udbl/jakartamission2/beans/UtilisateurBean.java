/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.jakarta2.udbl.jakartamission2.beans;

import com.jakarta2.udbl.jakartamission2.business.SessionManager;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.io.Serializable;


/**
 *
 * @author joelm
 */
@Named("utilisateurBean")
@RequestScoped
public class UtilisateurBean implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private SessionManager sessionManager;

    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    @Size(min = 3, max = 50, message = "Le nom d'utilisateur doit avoir entre 3 et 50 caractères")
    private String username;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email doit être valide")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères")
    @Pattern(regexp = "(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&]).+", message = "Le mot de passe doit contenir au moins une majuscule, un chiffre et un caractère spécial")
    private String password;

    private String description;
    @NotBlank(message = "Veuillez confirmer votre mot de passe")
    private String confirmPassword;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
    
   
    public void ajouterUtilisateur(){
        FacesContext context = FacesContext.getCurrentInstance();
        if (password == null || !password.equals(confirmPassword)) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Les mots de passe ne correspondent pas", null));
            return;
        }

        // Ajout du message de succès
        context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Utilisateur ajouté avec succès", null));
        System.out.println("Utilisateur ajouté : " + username + " - " + email);

        // Réinitialisation des champs
        username = "";
        email = "";
        password = "";
        confirmPassword = "";
        description = "";
    }
    
    public String sAuthentifier() {
        // Authentification simple (à remplacer par une vraie logique de vérification)
        // Ici on vérifie juste que email et password sont renseignés
        if (email != null && !email.isEmpty() && password != null && !password.isEmpty()) {
            // Créer la session avec l'email de l'utilisateur
            sessionManager.createSession("email", email);
            sessionManager.createSession("userId", "1"); // ID fictif pour l'exemple
            
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Connexion réussie", null));
            
            return "home"; // Redirection vers home.xhtml
        } else {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Email ou mot de passe incorrect", null));
            return null;
        }
    }
    
    public String seDeconnecter() {
        sessionManager.invalidateSession();
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Déconnexion réussie", null));
        return "index"; // Redirection vers index.xhtml
    }
    
}
