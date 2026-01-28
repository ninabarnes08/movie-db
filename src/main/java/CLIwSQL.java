import java.sql.*;
import java.util.Scanner;

public class CLIwSQL {
    public void loadScreen(){
            System.out.println("""
                    
                    ==== Sakila Database Query Menu ===
                      1. List all films
                      2. Find films longer than a given length
                      3. Show top 10 most rented films
                      4. Show number of films per category
                      5. List all customers from a selected city
                      6. Exit
                    """);
    }

    public void listAllFilms() throws SQLException{
        String url = "jdbc:sqlite:/Users/ninabarnes/downloads/Sakila (1)";
        try(
                Connection conn = DriverManager.getConnection(url);
                PreparedStatement sql = conn.prepareStatement("SELECT * FROM film;")
        ) {

            try(ResultSet result =sql.executeQuery()){
                while(result.next()){
                    int id = result.getInt("film_id");
                    String title = result.getString("title");
                    System.out.println("%d: %s".formatted(id,title));
                }

            }
        } catch (SQLException e) {
            System.out.println("Connection to DB unsuccessful - Not running task");
            throw new RuntimeException(e);
        }
    }

    public void selectLongerFilms(int desiredLength) throws SQLException{
        String url = "jdbc:sqlite:/Users/ninabarnes/downloads/Sakila (1)";
        try(
                Connection conn = DriverManager.getConnection(url);
                PreparedStatement sql = conn.prepareStatement("SELECT * FROM film WHERE length >"
                        + desiredLength + ";")
        ) {

            try(ResultSet result =sql.executeQuery()){

                while(result.next()){
                    int id = result.getInt("film_id");
                    String title = result.getString("title");
                    System.out.println("%d: %s".formatted(id,title));
                }
            }
        } catch (SQLException e) {
            System.out.println("Connection to DB unsuccessful - Not running task");
            throw new RuntimeException(e);
        }
    }

    public void topTenRented() throws SQLException{
        String url = "jdbc:sqlite:/Users/ninabarnes/downloads/Sakila (1)";
        try(
                Connection conn = DriverManager.getConnection(url);
                PreparedStatement sql = conn.prepareStatement("SELECT * FROM film" +
                        " WHERE rental_duration >= 7 LIMIT 10;")
        ) {

            try(ResultSet result =sql.executeQuery()){
                while(result.next()){
                    int id = result.getInt("film_id");
                    String title = result.getString("title");
                    System.out.println("%d: %s".formatted(id,title));
                }
            }
        } catch (SQLException e) {
            System.out.println("Connection to DB unsuccessful - Not running task");
            throw new RuntimeException(e);
        }
    }
    public void numberPerCategory(String category) throws SQLException{
        String url = "jdbc:sqlite:/Users/ninabarnes/downloads/Sakila (1)";
        try(
                Connection conn = DriverManager.getConnection(url);
                PreparedStatement sql= conn.prepareStatement(
                        "SELECT category.name, COUNT(*) as film_count FROM film " +
                                "INNER JOIN film_category ON film.film_id = film_category.film_id " +
                                "INNER JOIN category ON film_category.category_id = category.category_id " +
                                "WHERE category.name LIKE ? " +
                                "GROUP BY category.name;"
                )
        )
        {
            sql.setString(1, category);

            try(ResultSet result =sql.executeQuery()){

                while(result.next()){
                    String categoryName = result.getString("name");
                    int count = result.getInt("film_count");
                    System.out.println("%s: %d".formatted(categoryName, count));
                }
            }
        } catch (SQLException e) {
            System.out.println("Connection to DB unsuccessful - Not running task");
            throw new RuntimeException(e);
        }
    }

    public void customersFromCity(String city) throws SQLException{
        String url = "jdbc:sqlite:/Users/ninabarnes/downloads/Sakila (1)";
        try(
                Connection conn = DriverManager.getConnection(url);
                PreparedStatement sql= conn.prepareStatement(
                        "SELECT * FROM customer " +
                                "INNER JOIN address ON customer.address_id = address.address_id " +
                                "INNER JOIN city ON address.city_id = city.city_id " +
                                "WHERE city.city = ?;"
                )
        ) {
            sql.setString(1, city);
            try(ResultSet result =sql.executeQuery()){
                while(result.next()){
                    int customerId = result.getInt("customer_id");
                    String firstName = result.getString("first_name");
                    String lastName = result.getString("last_name");
                    System.out.println("%d: %s %s".formatted(customerId, firstName, lastName));
                }
            }
        } catch (SQLException e) {
            System.out.println("Connection to DB unsuccessful - Not running task");
            throw new RuntimeException(e);
        }
    }

    public void attempt(int num, Scanner scanner) throws SQLException{
        if(num == 1){
            listAllFilms();
        } else if(num == 2){
            System.out.println("Type a length in minutes you are looking for. Only type the number and nothing else.");
            int length = scanner.nextInt();
            selectLongerFilms(length);
        } else if(num == 3){
            topTenRented();
        } else if(num == 4){
            System.out.println("Enter a category you are looking for: ");
            String category = scanner.nextLine();
            numberPerCategory(category);
        } else {// if(num == 5){
            System.out.println("Enter a city you are looking for: ");
            String city = scanner.nextLine();
            customersFromCity(city);
        }
    }

    //main
    public static void main(String[] args) throws SQLException {
        CLIwSQL user = new CLIwSQL();
        Scanner input = new Scanner(System.in);
        int choice;
        while(true){
            user.loadScreen();
            choice = input.nextInt();
            input.nextLine();
            if(choice == 1 || choice == 2 || choice == 3 || choice == 4 || choice == 5){
                user.attempt(choice, input);
            } else {
                System.out.println("Goodbye.");
                break;
            }
        }
    }
}
