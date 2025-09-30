package photos.model;

import java.io.*;

public class Tag implements Serializable{
    private String name;
    private String value;
    private static final long serialVersionUID = 4L;

    /**
     * Creates a new Tag object from the given name and value.
     * @param n name of the Tag
     * @param v value of the Tag
     */
    public Tag(String n, String v){
        name = n;
        value = v;
    }

    /**
     * Gets the name field of the Tag
     * @return name
     */
    public String getName(){
        return name;
    }
    
    /**
     * Gets the value field of the Tag
     * @return value
     */
    public String getValue(){
        return value;
    }

    /**
     * Returns the name and value of the Tag in "name: value" format for printing and displaying purposes
     */
    public String toString(){
        return name + ": " + value;
    }
}
