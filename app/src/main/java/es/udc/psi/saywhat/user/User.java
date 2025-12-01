package es.udc.psi.saywhat.user;

import com.google.firebase.database.IgnoreExtraProperties;

@IgnoreExtraProperties
public class User {
    private String uid;
    private String name;
    private String email;

    public User(){}

    public User(String name, String email, String uid){
        this.name = name;
        this.email = email;
        this.uid = uid;
    }

    public String getUid(){return uid;}
    public String getName(){return name;}
    public String getEmail(){return email;}

    public void setUid(String uid){ this.uid = uid;}
    public void setName(String name){this.name = name;}
    public void setEmail(String email){this.email = email;}
}
