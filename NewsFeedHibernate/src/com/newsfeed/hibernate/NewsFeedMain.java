package com.newsfeed.hibernate;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.util.List;
import java.util.Scanner;

public class NewsFeedMain {

    private static SessionFactory factory;

    public static void main(String[] args) {

        factory = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(Article.class)
                .buildSessionFactory();

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== NEWS FEED MENU ===");
            System.out.println("1. Add Article");
            System.out.println("2. View All Articles");
            System.out.println("3. Update Article");
            System.out.println("4. Delete Article");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> addArticle(sc);
                case 2 -> viewArticles();
                case 3 -> updateArticle(sc);
                case 4 -> deleteArticle(sc);
                case 5 -> {
                    factory.close();
                    System.exit(0);
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    private static void addArticle(Scanner sc) {
        System.out.print("Enter Title: ");
        String title = sc.nextLine();

        System.out.print("Enter Content: ");
        String content = sc.nextLine();

        System.out.print("Enter Author: ");
        String author = sc.nextLine();

        Article article = new Article(title, content, author);

        Session session = factory.openSession();
        Transaction tx = session.beginTransaction();

        session.persist(article);

        tx.commit();
        session.close();

        System.out.println("Article Added Successfully!");
    }

    private static void viewArticles() {
        Session session = factory.openSession();

        List<Article> list =
                session.createQuery("FROM Article", Article.class).list();

        System.out.println("\n--- ALL ARTICLES ---");
        list.forEach(System.out::println);

        session.close();
    }

    private static void updateArticle(Scanner sc) {
        System.out.print("Enter Article ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        Session session = factory.openSession();
        Transaction tx = session.beginTransaction();

        Article article = session.get(Article.class, id);

        if (article == null) {
            System.out.println("Article not found!");
            tx.rollback();
            session.close();
            return;
        }

        System.out.print("New Title: ");
        article.setTitle(sc.nextLine());

        System.out.print("New Content: ");
        article.setContent(sc.nextLine());

        System.out.print("New Author: ");
        article.setAuthor(sc.nextLine());

        session.merge(article);
        tx.commit();
        session.close();

        System.out.println("Article Updated!");
    }

    private static void deleteArticle(Scanner sc) {
        System.out.print("Enter Article ID to delete: ");
        int id = sc.nextInt();
        sc.nextLine();

        Session session = factory.openSession();
        Transaction tx = session.beginTransaction();

        Article article = session.get(Article.class, id);

        if (article == null) {
            System.out.println("Article Not Found!");
            tx.rollback();
            session.close();
            return;
        }

        session.remove(article);

        tx.commit();
        session.close();

        System.out.println("Article Deleted!");
    }
}
