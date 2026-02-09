import java.sql.*;
import java.util.Scanner;

public class QuizExam {

    static final String URL = "jdbc:mysql://localhost:3306/Quiz";
    static final String USER = "root";
    static final String PASS = "Dbms@2005";

    static Scanner sc = new Scanner(System.in);

    // Connection
    public static Connection getConnection() throws Exception {

        Class.forName("com.mysql.cj.jdbc.Driver");

        return DriverManager.getConnection(URL, USER, PASS);
    }

    // Register
    public static void register() {

        try (Connection con = getConnection()) {

            System.out.print("Enter Roll Number: ");
            int roll = sc.nextInt();
            sc.nextLine(); // clear buffer

            System.out.print("Enter Name: ");
            String name = sc.nextLine();

            System.out.print("Enter Password: ");
            String pass = sc.nextLine();

            String sql =
                    "INSERT INTO Students(Roll_No,Sname,passKEY) VALUES(?,?,?)";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, roll);
            ps.setString(2, name);
            ps.setString(3, pass);

            ps.executeUpdate();

            System.out.println("✅ Registration Successful!");

        } catch (Exception e) {

            System.out.println("❌ Roll Number already exists!");
        }
    }

    // Login
    public static int login() {

        try (Connection con = getConnection()) {

            System.out.print("Enter Roll number: ");
            int roll = sc.nextInt();
            sc.nextLine(); // clear buffer

            System.out.print("Enter Password: ");
            String pass = sc.nextLine();

            String sql =
                    "SELECT Roll_No FROM Students WHERE Roll_No=? AND passKEY=?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, roll);
            ps.setString(2, pass);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                System.out.println("✅ Login Successful!");
                return rs.getInt("Roll_No");
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        System.out.println("❌ Invalid Login!");
        return -1;
    }

    // Exam
    public static void startExam(int Roll_No) {

        int score = 0;

        try (Connection con = getConnection()) {

            String sql = "SELECT * FROM Questions";

            PreparedStatement ps = con.prepareStatement(sql);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                System.out.println("\n" + rs.getInt("qid") +
                        ". " + rs.getString("question"));

                System.out.println("A. " + rs.getString("optionA"));
                System.out.println("B. " + rs.getString("optionB"));
                System.out.println("C. " + rs.getString("optionC"));
                System.out.println("D. " + rs.getString("optionD"));

                System.out.print("Your Answer (A/B/C/D): ");
                String ans = sc.nextLine().toUpperCase();

                if (ans.length() > 0 &&
                        ans.charAt(0) ==
                                rs.getString("correct").charAt(0)) {

                    score++;
                }
            }

            saveResult(Roll_No, score);

            System.out.println("\n🎯 Your Score: " + score);

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    // Save Result
    public static void saveResult(int Roll_No, int score)
            throws Exception {

        Connection con = getConnection();

        String sql =
                "INSERT INTO Result(Roll_No,score) VALUES(?,?)";

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, Roll_No);
        ps.setInt(2, score);

        ps.executeUpdate();

        con.close();
    }

    // Main Menu
    public static void main(String[] args) {

        while (true) {

            System.out.println("\n===== ONLINE EXAM =====");
            System.out.println("1. Register");
            System.out.println("2. Login & Start Exam");
            System.out.println("3. Exit");

            System.out.print("Choose: ");
            int ch = sc.nextInt();
            sc.nextLine(); // clear buffer

            switch (ch) {

                case 1:
                    register();
                    break;

                case 2:
                    int Roll_No = login();

                    if (Roll_No != -1) {

                        startExam(Roll_No);
                    }
                    break;

                case 3:
                    System.out.println("Thank You!");
                    System.exit(0);
            }
        }
    }
}
