/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.jakarta2.udbl.jakartamission2.beans;

import com.jakarta2.udbl.jakartamission2.business.LieuEntrepriseBean;
import com.jakarta2.udbl.jakartamission2.business.SessionManager;
import com.jakarta2.udbl.jakartamission2.business.UtilisateurEntrepriseBean;
import com.jakarta2.udbl.jakartamission2.entities.Lieu;
import com.jakarta2.udbl.jakartamission2.entities.Utilisateur;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.IOException;
import java.io.Serializable;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

/**
 *
 * @author leona
 */
@Named(value = "navigationController")
@SessionScoped
public class NavigationBean implements Serializable {

    private static final long serialVersionUID = 1L;
    
    @Inject
    private SessionManager sessionManager;
    
    @Inject
    private LieuEntrepriseBean lieuService;
    
    @Inject
    private UtilisateurEntrepriseBean utilisateurService;
    
    private String lieuNom;
    private String lieuDescription;
    private double lieuLatitude;
    private double lieuLongitude;
    private boolean showDetails = false;
    private List<Lieu> lieux;
    private boolean isEditing = false;
    private Lieu lieuEnEdition;
    
    // Variables pour le profil utilisateur
    private String userUsername;
    private String userEmail;
    private String userDescription;
    private String newPassword;
    private String confirmPassword;
    private Utilisateur currentUser;

    @PostConstruct
    public void init() {
        loadUserProfile();
    }

    private void loadLieux() {
        if (lieuService != null) {
            try {
                lieux = lieuService.listerTousLesLieux();
            } catch (Exception e) {
                e.printStackTrace();
                lieux = new java.util.ArrayList<>();
            }
        } else {
            lieux = new java.util.ArrayList<>();
        }
    }

    public void voirApropos(){
        try {
            FacesContext.getCurrentInstance().getExternalContext()
                    .redirect("a_propos.xhtml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public void ajouterLieu() {
        try {
            FacesContext.getCurrentInstance().getExternalContext()
                    .redirect("lieu.xhtml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void ajouterLieuAction() {
        if (lieuService != null && lieuNom != null && !lieuNom.isEmpty() && lieuDescription != null && !lieuDescription.isEmpty()) {
            try {
                lieuService.ajouterLieuEntreprise(lieuNom, lieuDescription, lieuLatitude, lieuLongitude);
                // Reset fields after adding
                lieuNom = "";
                lieuDescription = "";
                lieuLatitude = 0.0;
                lieuLongitude = 0.0;
                // Force reload on next access
                lieux = null;
                // Redirect to lieu page to see the updated list
                FacesContext.getCurrentInstance().getExternalContext()
                        .redirect("lieu.xhtml");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void retourAccueil() {
        try {
            FacesContext.getCurrentInstance().getExternalContext()
                    .redirect("home.xhtml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void masquerDetails() {
        showDetails = false;
        lieuNom = "";
        lieuDescription = "";
        lieuLatitude = 0.0;
        lieuLongitude = 0.0;
        isEditing = false;
        lieuEnEdition = null;
    }

    public void editerLieu(Lieu lieu) {
        lieuEnEdition = lieu;
        lieuNom = lieu.getNom();
        lieuDescription = lieu.getDescription();
        lieuLatitude = lieu.getLatitude();
        lieuLongitude = lieu.getLongitude();
        isEditing = true;
        showDetails = false; // hide details if shown
    }

    public void sauvegarderEdition() {
        if (lieuEnEdition != null && lieuService != null) {
            lieuEnEdition.setNom(lieuNom);
            lieuEnEdition.setDescription(lieuDescription);
            lieuEnEdition.setLatitude(lieuLatitude);
            lieuEnEdition.setLongitude(lieuLongitude);
            try {
                lieuService.modifierLieu(lieuEnEdition);
                // Reset fields
                masquerDetails();
                // Reload list
                lieux = null;
                // Redirect to lieu page
                FacesContext.getCurrentInstance().getExternalContext()
                        .redirect("lieu.xhtml");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void supprimerLieu(int id) {
        if (lieuService != null) {
            try {
                lieuService.supprimerLieu(id);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        loadLieux();
    }

    // Getters and setters
    public String getLieuNom() {
        return lieuNom;
    }

    public void setLieuNom(String lieuNom) {
        this.lieuNom = lieuNom;
    }

    public String getLieuDescription() {
        return lieuDescription;
    }

    public void setLieuDescription(String lieuDescription) {
        this.lieuDescription = lieuDescription;
    }

    public double getLieuLatitude() {
        return lieuLatitude;
    }

    public void setLieuLatitude(double lieuLatitude) {
        this.lieuLatitude = lieuLatitude;
    }

    public double getLieuLongitude() {
        return lieuLongitude;
    }

    public void setLieuLongitude(double lieuLongitude) {
        this.lieuLongitude = lieuLongitude;
    }

    public boolean isShowDetails() {
        return showDetails;
    }

    public List<Lieu> getLieux() {
        if (lieux == null) {
            loadLieux();
        }
        return lieux;
    }

    public boolean isEditing() {
        return isEditing;
    }
    
    // Méthodes pour gérer le profil utilisateur
    private void loadUserProfile() {
        try {
            String email = sessionManager.getValueFromSession("email");
            if (email != null) {
                List<Utilisateur> users = utilisateurService.listerTousLesUtilisateurs();
                for (Utilisateur u : users) {
                    if (u.getEmail().equals(email)) {
                        currentUser = u;
                        userUsername = u.getUsername();
                        userEmail = u.getEmail();
                        userDescription = u.getDescription();
                        break;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public String seDeconnecter() {
        sessionManager.invalidateSession();
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Déconnexion réussie", null));
        try {
            FacesContext.getCurrentInstance().getExternalContext().redirect("index.xhtml");
        } catch (IOException e) {
            e.printStackTrace();
        }
        return "index";
    }
    
    public String modifierProfil() {
        try {
            // Vérifier si le mot de passe doit être modifié
            if (newPassword != null && !newPassword.isEmpty()) {
                // Vérifier que les mots de passe correspondent
                if (!newPassword.equals(confirmPassword)) {
                    FacesContext.getCurrentInstance().addMessage(null, 
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Les mots de passe ne correspondent pas", null));
                    return null;
                }
                
                // Vérifier la force du mot de passe
                if (!isPasswordStrong(newPassword)) {
                    FacesContext.getCurrentInstance().addMessage(null, 
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                            "Le mot de passe doit contenir au moins 6 caractères, une majuscule, un chiffre et un caractère spécial", null));
                    return null;
                }
                
                String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
                currentUser.setPasswordHash(hashedPassword);
            }
            
            // Mettre à jour la description
            currentUser.setDescription(userDescription);
            
            // Persister les modifications
            utilisateurService.modifierUtilisateur(currentUser);
            
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Profil modifié avec succès", null));
            
            // Réinitialiser les champs de mot de passe
            newPassword = "";
            confirmPassword = "";
            
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur lors de la modification du profil", null));
            return null;
        }
    }
    
    private boolean isPasswordStrong(String password) {
        return password.matches("^(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&]).{6,}$");
    }
    
    // Getters et Setters
    public String getUserUsername() {
        return userUsername;
    }
    
    public void setUserUsername(String userUsername) {
        this.userUsername = userUsername;
    }
    
    public String getUserEmail() {
        return userEmail;
    }
    
    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }
    
    public String getUserDescription() {
        return userDescription;
    }
    
    public void setUserDescription(String userDescription) {
        this.userDescription = userDescription;
    }
    
    public String getNewPassword() {
        return newPassword;
    }
    
    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
    
    public String getConfirmPassword() {
        return confirmPassword;
    }
    
    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}

