package es.udc.psi.saywhat.user;

import com.google.firebase.database.IgnoreExtraProperties;

@IgnoreExtraProperties
public class User {
    private String uid;
    private String username;
    private String email;

    public User(){}

    public User(String username, String email, String uid){
        this.username = username;
        this.email = email;
        this.uid = uid;
    }

    public String getUid(){return uid;}
    public String getName(){return username;}
    public String getEmail(){return email;}

    public void setUid(String uid){ this.uid = uid;}
    public void setUsername(String username){this.username = username;}
    public void setEmail(String email){this.email = email;}
}
