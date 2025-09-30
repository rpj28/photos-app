package photos.model;

import java.io.*;
import java.util.ArrayList;

public class User implements Serializable{
    private ArrayList<Album> albums;
    private String name;

    /**
     * Creates a new User using the specified name.
     * A new user initially as no albums.
     * @param n name of the new User
     */
    public User(String n){
        name = n;
        albums = new ArrayList<Album>();
    }

    /**
     * Adds the specified Album to the Album list.
     * Does not allow for duplicate album names.
     * @param a Album to be added
     * @return String containing message result of trying to add album
     */
    public String addAlbum(Album a){
        for(Album i:albums){
            if(i.getName().equals(a.getName())){
                return (a.getName() + " already exists");
            }
        }
        albums.add(a);
        return ("created album " + a.getName());
    }

    /**
     * Deletes an album from the Album list.
     * Deleted albums cannot be accessed.
     * @param a Album to be deleted
     */
    public void deleteAlbum(Album a){
        albums.remove(a);
    }

    /**
     * Gets the Album list of the user
     * @return ArrayList of Albums
     */
    public ArrayList<Album> getAlbums(){
        return albums;
    }
    
    /**
     * Gets the name of the user
     * @return name
     */
    public String getName(){
        return name;
    }

    /**
     * Returns the name of the user for printing and displaying purposes
     */
    public String toString(){
        return name;
    }
}
