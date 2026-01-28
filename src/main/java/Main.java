
import java.sql.*;

public class Main {
//    public static void main(String[] args) throws SQLException{
//        String url = "jdbc:sqlite:/Users/ninabarnes/downloads/Sakila (1)";
//        int wantedLength = 180;
//        try(
//                Connection conn = DriverManager.getConnection(url);
//                PreparedStatement sql = conn.prepareStatement("SELECT * FROM film WHERE length >" + wantedLength + ";");
//        ) {
//                //sql.setString(1,"ACE GOLDFINGER");
//
//                try(ResultSet result =sql.executeQuery()){
//                    while(result.next()){
//                        int id = result.getInt("film_id");
//                        String title = result.getString("title");
//                        System.out.println("%d: %s".formatted(id,title));
//                    }
//                }
//            System.out.println("Connection to DB successful!");
//
//        } catch (SQLException e) {
//            System.out.println("Ruh-Roh - connection to DB was unsuccessful");
//            throw new RuntimeException(e);
//        }
//    }
    public static void main(String args[]) throws SQLException{
        String url = "jdbc:sqlite:/Users/ninabarnes/downloads/Sakila (1)";
        String category = "Animation";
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
                if(result.next()){
                    String categoryName = result.getString("name");
                    int count = result.getInt("film_count");
                    System.out.println("%s: %d".formatted(categoryName, count));
                } else {
                    System.out.println("I'm sorry, but Category '%s' does not exist. Try another.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Connection to DB unsuccessful - Not running task");
            throw new RuntimeException(e);
        }
    }
}

