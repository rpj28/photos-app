package photos.model;

import java.time.*;
import java.io.*;
import java.util.ArrayList;

public class Photo implements Serializable{
    private File photofile;
    private LocalDateTime datetaken;
    private ArrayList<Tag> tags;
    private String caption;
    private static final long serialVersionUID = 3L;

    /**
     * Creates a new photo from the specified file path.
     * The date taken is based on the last modified date of the file.
     * Tags and caption are initialized to be empty and must be added by the user.
     * @param s String containing the file path of the photo
     */
    public Photo(String s){
        File file = new File(s);
        photofile = file;
        datetaken = LocalDateTime.ofInstant(Instant.ofEpochMilli(file.lastModified()), ZoneId.systemDefault());
        tags = new ArrayList<Tag>();
        caption = "";
    }

    /**
     * Adds a Tag object to the Photo.
     * Does not allow for duplicate tags.
     * @param t Tag object to be added
     */
    public void addTag(Tag t){
        boolean isdupe = false;
        for(Tag i : tags){
            if((i.getName().equals(t.getName())) && (i.getValue().equals(t.getValue()))){
                isdupe = true;
                break;
            }
        }
        if(!isdupe){
            tags.add(t);
        }
    }

    /**
     * Removes a tag from the Photo.
     * The removed tag cannot be accessed, but a new tag with the same name and value can be created.
     * @param t Tag object to be removed
     */
    public void removeTag (Tag t){
        tags.remove(t);
    }

    /**
     * Changes the caption of the Photo.
     * Can be used to both add, remove, or recaption a caption
     * @param s String containing the new caption
     */
    public void changeCaption(String s){
        caption = s;
    }

    /**
     * Returns the caption of the photo for printing and displaying purposes
     */
    public String toString(){
        return caption;
    }

    /**
     * Gets the list of Tags for the Photo
     * @return ArrayList of Tag objects
     */
    public ArrayList<Tag> getTags(){
        return tags;
    }

    /**
     * Gets the caption of the Photo
     * @return caption
     */
    public String getCaption(){
        return caption;
    }

    /**
     * Gets the date taken of the Photo
     * @return date taken
     */
    public LocalDateTime getDateTaken(){
        return datetaken;
    }

    /**
     * Gets the file path of the Photo
     * @return file path
     */
    public File getPhotoFile(){
        return photofile;
    }
}
