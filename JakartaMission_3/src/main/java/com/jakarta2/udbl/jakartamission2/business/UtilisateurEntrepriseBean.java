package com.jakarta2.udbl.jakartamission2.business;

import com.jakarta2.udbl.jakartamission2.entities.Utilisateur;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

@Stateless
public class UtilisateurEntrepriseBean {

    @PersistenceContext
    private EntityManager em;

    @Transactional
    public void ajouterUtilisateurEntreprise(String username, String email, String password, String description) {
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        Utilisateur utilisateur = new Utilisateur(username, email, hashedPassword, description);
        em.persist(utilisateur);
    }

    public List<Utilisateur> listerTousLesUtilisateurs() {
        return em.createQuery("SELECT u FROM Utilisateur u", Utilisateur.class).getResultList();
    }

    @Transactional
    public void supprimerUtilisateur(Long id) {
        Utilisateur utilisateur = em.find(Utilisateur.class, id);
        if (utilisateur != null) {
            em.remove(utilisateur);
        }
    }

    public Utilisateur trouverUtilisateurParId(Long id) {
        return em.find(Utilisateur.class, id);
    }

    public Utilisateur trouverUtilisateurParEmail(String email) {
        try {
            return em.createQuery("SELECT u FROM Utilisateur u WHERE u.email = :email", Utilisateur.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }

    public boolean verifierMotDePasse(String motDePasse, String motDePasseHashe) {
        return BCrypt.checkpw(motDePasse, motDePasseHashe);
    }

    public Utilisateur authentifier(String email, String motDePasse) {
        Utilisateur utilisateur = trouverUtilisateurParEmail(email);
        if (utilisateur != null && verifierMotDePasse(motDePasse, utilisateur.getPasswordHash())) {
            return utilisateur;
        }
        return null;
    }
    
    @Transactional
    public void modifierUtilisateur(Utilisateur utilisateur) {
        em.merge(utilisateur);
    }
}
