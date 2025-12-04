package com.pluralsight;

import org.apache.commons.dbcp2.BasicDataSource;

import javax.sql.DataSource;
import java.util.List;
import java.util.Scanner;

public class App {

    public static void main(String[] args) {

        if (args.length < 2) {
            System.out.println("Application needs username and password");
            System.exit(1);
        }

        String username = args[0];
        String password = args[1];

        DataSource dataSource = createDataSource(username, password);
        DataManager dataManager = new DataManager(dataSource);

        try (Scanner scanner = new Scanner(System.in)) {

            // 1) search for actor by last name
            System.out.print("Enter a LAST name of an actor to search: ");
            String lastName = scanner.nextLine();

            List<Actor> actors = dataManager.findActorsByLastName(lastName);

            if (actors.isEmpty()) {
                // message already printed in DataManager, just exit
                return;
            }

            System.out.println();
            System.out.println("Matching actors:");
            for (Actor a : actors) {
                System.out.println(a);  // uses Actor.toString()
            }

            // 2) ask for actor id
            System.out.print("\nEnter an actor id to see their movies: ");
            while (!scanner.hasNextInt()) {
                System.out.print("Please enter a valid number: ");
                scanner.nextLine();
            }
            int actorId = scanner.nextInt();
            scanner.nextLine(); // consume newline

            // 3) get films by that actor id and display
            List<Film> films = dataManager.getFilmsByActorId(actorId);

            if (films.isEmpty()) {
                // DataManager already printed "No films found..."
                return;
            }

            System.out.println();
            System.out.println("Movies this actor has appeared in:\n");
            for (Film f : films) {
                System.out.println(f);  // uses Film.toString()
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // DataSource for Sakila DB
    private static DataSource createDataSource(String username, String password) {
        BasicDataSource ds = new BasicDataSource();
        ds.setUrl("jdbc:mysql://localhost:3306/sakila");
        ds.setUsername(username);
        ds.setPassword(password);

        ds.setMinIdle(2);
        ds.setMaxIdle(5);
        ds.setMaxTotal(10);

        return ds;
    }
}
