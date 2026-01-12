package org.example.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.example.Produs;

import java.util.List;

public class ProdusRepository {

    private EntityManagerFactory emf = Persistence.createEntityManagerFactory("restaurantPU");

    public void adaugaProdus(Produs produs) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();

        em.persist(produs);

        em.getTransaction().commit();
        em.close();
    }

    public List<Produs> getToateProdusele() {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();

        List<Produs> produse = em.createQuery("FROM Produs", Produs.class).getResultList();

        em.getTransaction().commit();
        em.close();

        return produse;
    }

    public void actualizeazaProdus(Produs produs) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();

        em.merge(produs);

        em.getTransaction().commit();
        em.close();
    }

    public void stergeProdus(Produs produs) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Produs deSters = em.merge(produs);
            em.remove(deSters);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Nu se poate sterge produsul! Este folosit in comenzi istorice.");
        } finally {
            em.close();
        }
    }

    public void close() {
        emf.close();
    }
}
