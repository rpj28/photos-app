package photos.model;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.io.*;
import java.util.ArrayList;
import java.util.function.*;

import photos.app.Photos;


public class Album implements Serializable{
    private ArrayList<Photo> photos;
    private String name;
    private static final long serialVersionUID = 2L;

    /**
     * Creates a new album with the given name.
     * Photo list is initially empty.
     * @param n name of the new album
     */
    public Album(String n){
        name = n;
        photos = new ArrayList<Photo>();
    }

    
    /**
     * Adds a photo to the album using the file path of the photo.
     * Does not allow for photos with duplicate file paths.
     * Returns "Photo is already in album" when the album contains a photo with the same path.
     * Returns "Added photo" when the photo was added to the album successfully.
     * @param s file path of the photo
     * @return String containing message result of trying to add photo
     */
    public String addPhoto(String s){
        boolean hasPhoto = false;
        for(Photo p : photos){
            if(p.getPhotoFile().getPath().equals(s)){
                hasPhoto = true;
                return "Photo is already in album";
            }
        }
        if(!hasPhoto){
            Photo nPhoto = new Photo(s);
            photos.add(nPhoto);
        }
        return "Added photo";
    }

    /**
     * Adds a photo to the album using an existing Photo object.
     * does not allow for duplicate photo objects.
     * Returns false if the album already contains the photo.
     * Returns true if the photo was added to the album successfully.
     * @param p photo to be added
     * @return boolean result of trying to add photo
     */
    public boolean addPhoto(Photo p){
        if(!photos.contains(p)){
            photos.add(p);
            return true;
        }
        return false;
    }

    /**
     * Removes a photo from the album.
     * Photos that are removed can still be viewed if they are in another Album.
     * @param p photo to be removed
     */
    public void removePhoto(Photo p){
        photos.remove(p);
    }

    /**
     * Changes the name of the album.
     * Cannot change the name to an album name that already exists.
     * Returns "Album with that name already exists" if an existing album shares a name with the new name
     * Returns "Changed album name" if the album name was changed successfully
     * @param s new name of the album
     * @return message result of trying to change name
     */
    public String changeName(String s){
        User cUser = Photos.getCurrentUser();
        ArrayList<Album> cAlbums = cUser.getAlbums();
        boolean hasName = false;
        for(Album a : cAlbums){
            if(a.getName().equals(s)){
                hasName = true;
                return "Album with that name already exists";
            }
        }
        if(!hasName){
            name = s;
        }
        return "Changed album name";
    }

    /**
     * Finds the earliest date taken out of all photos in the album.
     * Returns N/A if album does not contain any photos.
     * @return earliest date taken
     */
    public LocalDateTime earliestDate(){
        LocalDateTime min = null;
        for(Photo p : photos){
            LocalDateTime temp = p.getDateTaken();
            if(min == null){
                min = temp;
            }
            else if(temp.isBefore(min)){
                min = temp;
            }
        }
        return min;
    }
    
    /**
     * Finds the latest date taken out of all photos in the album.
     * Returns N/A if the album does not contain any photos.
     * @return latest date taken
     */
    public LocalDateTime latestDate(){
        LocalDateTime max = null;
        for(Photo p : photos){
            LocalDateTime temp = p.getDateTaken();
            if(max == null){
                max = temp;
            }
            else if(temp.isAfter(max)){
                max = temp;
            }
        }
        return max;
    }

    /**
     * Filters photos from a provided Photo list based on the specified condition.
     * @param list Photo list to be filtered
     * @param p condition for filtering
     * @return list of Photo objects fulfilling the condition
     */
    public static ArrayList<Photo> filter(ArrayList<Photo> list, Predicate<Photo> p){
        ArrayList<Photo> result = new ArrayList<Photo>();
        for(Photo t : list){
            if(p.test(t)){
                result.add(t);
            }
        }
        return result;
    }
    
    /**
     * Gets the Photo list of the album
     * @return Photo list
     */
    public ArrayList<Photo> getPhotos(){
        return photos;
    }

    /**
     * Gets the name of the album
     * @return album name
     */
    public String getName(){
        return name;
    }

    /**
     * Formats the properties of the album in "name - number of pictures - earliest date taken - latest date taken" format.
     * Used for open album scene to display necessary album properties.
     * @return album properties in "name - number of pictures - earliest date taken - latest date taken" format
     */
    public String openString(){
        DateTimeFormatter dtformat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String minDate = "N/A";
        String maxDate = "N/A";
        if(earliestDate() != null){minDate = earliestDate().format(dtformat);}
        if(latestDate() != null){maxDate = latestDate().format(dtformat);}
        String amount = String.valueOf(photos.size());
        return name + "    Number of Pictures: " + amount + "    Earliest Photo: " + minDate + "    Latest Photo: " + maxDate;
    }

    /**
     * Returns the name of the album for printing and displaying purposes
     */
    public String toString(){
        return name;
    }
}
