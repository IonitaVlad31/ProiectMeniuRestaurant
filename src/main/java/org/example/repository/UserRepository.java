package org.example.repository;

import jakarta.persistence.*;
import org.example.User;
import org.example.UserRole;
import java.util.List;

public class UserRepository {

    private EntityManagerFactory emf;

    public UserRepository() {
        this.emf = Persistence.createEntityManagerFactory("restaurantPU");
    }

    public void adaugaUser(User user) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(user);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public User gasesteDupaUsername(String username) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<User> query = em.createQuery(
                    "SELECT u FROM User u WHERE u.username = :user", User.class);
            query.setParameter("user", username);

            return query.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    public List<User> getTotiOspatarii() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT u FROM User u WHERE u.role = :rol", User.class)
                    .setParameter("rol", UserRole.OSPATAR)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public void stergeUser(User user) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            User deSters = em.merge(user);
            em.remove(deSters);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public void close() {
        emf.close();
    }
}
