package org.example.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.example.Comanda;
import org.example.User;

import java.util.List;

public class ComandaRepository {
    private EntityManagerFactory emf;

    public ComandaRepository() {
        this.emf = Persistence.createEntityManagerFactory("restaurantPU");
    }

    public void salveazaComanda(Comanda comanda) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            if (comanda.getUser() != null) {
                comanda.setUser(em.merge(comanda.getUser()));
            }
            em.persist(comanda);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public List<Comanda> getToateComenzile() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT c FROM Comanda c", Comanda.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Comanda> getComenziDupaUser(User user) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT c FROM Comanda c WHERE c.user = :user", Comanda.class)
                    .setParameter("user", user)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
