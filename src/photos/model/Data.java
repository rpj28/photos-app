package photos.model;

import java.util.ArrayList;

import java.io.*;

public class Data implements Serializable{
    private ArrayList<User> users;

    public static final String storeFile = "src\\photos\\app\\data.dat";
    private static final long serialVersionUID = 1L;

    /**
     * Writes the Data class for the app into the binary file stored in src/photos/app/data.dat
     * @param dapp Data class containing the users and user data
     * @throws IOException If an I/O error occurs
     */
    public static void writeApp(Data dapp) throws IOException {
        ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(storeFile));
        oos.writeObject(dapp);
    }

    /**
     * Reads the Data class data from the binary file stored in src/photos/app/data.dat
     * @return Data class containing the stored data
     * @throws IOException If an I/O error occurs
     * @throws ClassNotFoundException The class of a serialized object cannot be found
     */
    public static Data readApp() throws IOException, ClassNotFoundException {
        ObjectInputStream ois = new ObjectInputStream(new FileInputStream(storeFile));
        Data dapp = (Data)ois.readObject();
        return dapp;
    }

    /**
     * Gets the list of users for the app
     * @return list of app users
     */
    public ArrayList<User> getUsers() {
        if(users == null){
            users = new ArrayList<User>();
        }
        return users;
    }

    /**
     * Deletes the account of a specified user from the app
     * @param u user to be deleted
     */
    public void deleteUser(User u) {
        users.remove(u);
    }
    
    /**
     * Creates a new app account for a user
     * @param u user to be added
     */
    public void addUser(User u){
        if(users == null){
            users = new ArrayList<User>();
            users.add(u);
        }
        else{
            users.add(u);
        }
    }

    /**
     * Gets a user from the list of app users.
     * If a new user logs in, creates a new account for the user.
     * A new user cannot have the same name as an existing one.
     * @param n name of the user
     * @return the User object of the user
     */
    public User getUser(String n){
        if(users == null){
            User newUser = new User(n);
            addUser(newUser);
            return newUser;
        }
        else{
            boolean oldUser = false;
            for(User u:users){
                if(u.getName().equals(n)){
                    oldUser = true;
                    return u;
                }
            }
            if(!oldUser){
                User newUser = new User(n);
                addUser(newUser);
                return newUser;
            }
        }
        return null;
    }
    /* 
    public static void main(String[] args) {

        Data app = new Data();
        User s = new User("stock");
        app.addUser(s);
        System.out.println(app.users);
        try{
            writeApp(app);
            System.out.println("ffff");
        }
        catch(Exception e){
            System.out.println(e);
        }


        try{
            Data rapp = Data.readApp();
            System.out.println(rapp.users);
        }
        catch(Exception e){
            System.out.println(e);
        }

    } */
}
