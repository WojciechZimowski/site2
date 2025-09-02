package org.example;

import auth.Account;
import auth.AccountManager;
import database.DatabaseConnection;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        DatabaseConnection db = new DatabaseConnection();
        db.connect("test2.db");
        AccountManager manager = new AccountManager(db);

        System.out.println("Register:");
        boolean register = manager.register("jan","haslobruh2");
        System.out.println("OK "+register);
        //ok
        System.out.println("Login:"+manager.authenticate("jan","haslobruh2"));
        //err
        System.out.println("Login:"+manager.authenticate("jan","haslobruh3"));

        Account account = manager.getAccount("jan");
        if(account != null){
            System.out.println("Login:"+manager.authenticate("jan","haslobruh2"));
        }
        db.disconnect();

//        try{
//            Connection con = db.getConnection();
//            Statement stmt = con.createStatement();

//            String createTable = "CREATE TABLE IF NOT EXISTS users " +
//                    "(id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
//                    "        username TEXT NOT NULL,\n" +
//                    "        password TEXT NOT NULL)";
//            stmt.execute(createTable);
//
//            ResultSet rs = stmt.executeQuery("SELECT * FROM users");
//            while(rs.next()){
//                System.out.println(rs.getInt("id") + " " + rs.getString("name") + " " + rs.getString("email"));
//            }
//            stmt.close();
//        } catch (SQLException e) {
//            throw new RuntimeException(e);
//        }finally {
//            db.disconnect();
//        }
    }
}