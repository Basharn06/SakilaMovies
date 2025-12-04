package com.pluralsight;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DataManager {

    private DataSource dataSource;

    public DataManager(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // Search actors by LAST NAME, return a list of Actor objects
    public List<Actor> findActorsByLastName(String lastName) {
        List<Actor> actors = new ArrayList<>();

        String query =
                "SELECT actor_id, first_name, last_name " +
                        "FROM actor " +
                        "WHERE last_name = '" + lastName + "'";

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(query)) {

            // use the first call to next() to see if there are records
            if (results.next()) {
                System.out.println("\nYour matches are:\n");

                // if there are, you are already sitting on the first one so
                // switch your loop to using a do/while
                do {
                    int id = results.getInt("actor_id");
                    String first = results.getString("first_name");
                    String last = results.getString("last_name");

                    actors.add(new Actor(id, first, last));
                } while (results.next());
            }
            else {
                System.out.println("\nNo matches!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return actors;
    }

    // Get all films for a given actorId
    public List<Film> getFilmsByActorId(int actorId) {
        List<Film> films = new ArrayList<>();

        String query =
                "SELECT f.film_id, f.title, f.description, f.release_year, f.length " +
                        "FROM film f " +
                        "JOIN film_actor fa ON f.film_id = fa.film_id " +
                        "WHERE fa.actor_id = " + actorId;

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(query)) {

            // again, handle “no records” scenario
            if (results.next()) {
                System.out.println("\nFilms for actor id " + actorId + ":\n");

                do {
                    int filmId = results.getInt("film_id");
                    String title = results.getString("title");
                    String description = results.getString("description");
                    int year = results.getInt("release_year");
                    int length = results.getInt("length");

                    films.add(new Film(filmId, title, description, year, length));
                } while (results.next());
            } else {
                System.out.println("\nNo films found for that actor id.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return films;
    }
}
