package com.klef.fsad.exam;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.Date;
import java.util.List;

public class ClientDemo {

    public static void main(String[] args) {
        SessionFactory sessionFactory = HibernateUtil.getSessionFactory();

        // I. Insert records using persistent object
        insertMovies(sessionFactory);

        // Display all movies before update
        System.out.println("\n=== Movies Before Update ===");
        displayAllMovies(sessionFactory);

        // II. Update fields using HQL with positional parameters
        updateMovieWithPositionalParams(sessionFactory, 1, "Updated Inception", "Released");
        updateMovieWithPositionalParams(sessionFactory, 2, "The Dark Knight Rises", "Blockbuster");

        // Display all movies after update
        System.out.println("\n=== Movies After Update ===");
        displayAllMovies(sessionFactory);

        sessionFactory.close();
    }

    private static void insertMovies(SessionFactory sessionFactory) {
        Session session = null;
        Transaction transaction = null;

        try {
            session = sessionFactory.openSession();
            transaction = session.beginTransaction();

            Movie movie1 = new Movie("Inception", new Date(), "Upcoming", "Christopher Nolan", 8.8, 148);
            Movie movie2 = new Movie("The Dark Knight", new Date(), "Released", "Christopher Nolan", 9.0, 152);
            Movie movie3 = new Movie("Interstellar", new Date(), "Coming Soon", "Christopher Nolan", 8.6, 169);
            Movie movie4 = new Movie("Tenet", new Date(), "In Production", "Christopher Nolan", 7.5, 150);

            session.save(movie1);
            session.save(movie2);
            session.save(movie3);
            session.save(movie4);

            transaction.commit();
            System.out.println("4 Movies inserted successfully!");

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }

    private static void updateMovieWithPositionalParams(SessionFactory sessionFactory,
                                                        int movieId,
                                                        String newName,
                                                        String newStatus) {
        Session session = null;
        Transaction transaction = null;

        try {
            session = sessionFactory.openSession();
            transaction = session.beginTransaction();

            String hql = "UPDATE Movie SET name = ?, status = ? WHERE id = ?";
            Query query = session.createQuery(hql);

            query.setParameter(0, newName);
            query.setParameter(1, newStatus);
            query.setParameter(2, movieId);

            int result = query.executeUpdate();

            transaction.commit();
            System.out.println("Updated " + result + " movie(s) with ID: " + movieId);

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }

    private static void displayAllMovies(SessionFactory sessionFactory) {
        Session session = null;

        try {
            session = sessionFactory.openSession();

            Query<Movie> query = session.createQuery("FROM Movie", Movie.class);
            List<Movie> movies = query.list();

            for (Movie movie : movies) {
                System.out.println(movie);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }
}