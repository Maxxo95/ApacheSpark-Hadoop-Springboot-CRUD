package com.example.YelpRev;
// Object class for users 
public class Users {
    private String rowNumber;
 
    private String username;
    private String password;
    
  
   // Constructor
    public Users() {
    }
    public String getusername() {
        return username;
    }

    public void setuserName(String username) {
        this.username = username;
    }
    public String getpassword() {
        return password;
    }

    public void setpassword(String password) {
        this.password = password;
    }


    
}