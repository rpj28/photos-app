package photos.view;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.DatePicker;
import javafx.stage.Stage;
import photos.app.Photos;
import photos.model.*;

import java.time.*;
import java.util.*;

public class searchController {

    @FXML Button date;
    @FXML Button back;
	@FXML DatePicker start;
    @FXML DatePicker end;
    @FXML TextField name1;
    @FXML TextField value1;
    @FXML TextField name2;
    @FXML TextField value2;
    @FXML ComboBox<String> searchtype;

    /**
     * Searches within the album to get photos with dates taken between the specified start and end dates.
     * Start and end date are inputted using datepickers.
     * Start date must be before end date.
     * Displays the scene containing the results of the search.
     * @param e ActionEvent of pressing the Search by Date button
     */
    public void date(ActionEvent e){
        LocalDateTime sdate = start.getValue().atStartOfDay();
        LocalDateTime edate = end.getValue().atStartOfDay();
        if((sdate != null && edate != null) && (sdate.isBefore(edate))){
            ArrayList<Photo> plist = Photos.getCurrentAlbum().getPhotos();
            ArrayList<Photo> res = Album.filter(plist, (Photo p) -> {
                LocalDateTime pdate = p.getDateTaken();
                return pdate.isAfter(sdate) && pdate.isBefore(edate);
            });
            resultController rc = Photos.getResultController();
            rc.changeSearch(res);
            Stage stage = Photos.getStage();
            rc.start(stage);
            stage.setScene((Photos.getScenes()).get(7));
        }
    }

    /**
     * Goes back to the scene displaying the album.
     * @param e ActionEvent of pressing the Back button
     */
    public void back(ActionEvent e){
        Stage stage = Photos.getStage();
        stage.setScene((Photos.getScenes()).get(3));
        name1.setText(null);
        value1.setText(null);
        name2.setText(null);
        value2.setText(null);
    }

    /**
     * Searches the album for photos that contain a tag with the specified name and value.
     * Name and value are inputted using textfields.
     * Name and value cannot be blank.
     * The tag must match both name and value.
     * Displays the scene containing the results of the search.
     * @param e ActionEvent of pressing the Search with 1 Tag button
     */
    public void search1(ActionEvent e){
        String n1 = name1.getText();
        String v1 = value1.getText();
        if(!n1.isEmpty() && !v1.isEmpty()){
            ArrayList<Photo> plist = Photos.getCurrentAlbum().getPhotos();
            ArrayList<Photo> res = Album.filter(plist, (Photo p) -> {
                boolean match = false;
                for(Tag t : p.getTags()){
                    if(t.getName().equals(n1) && t.getValue().equals(v1)){
                        match = true;
                        break;
                    }
                }
                return match;
            });
            resultController rc = Photos.getResultController();
            rc.changeSearch(res);
            Stage stage = Photos.getStage();
            rc.start(stage);
            stage.setScene((Photos.getScenes()).get(7));
        }
        
    }

    /**
     * Searches the album for photos using 2 tag name and value fields.
     * Search can either be conjunctive (AND) or disjunctive (OR).
     * Names and values are inputted using textfields.
     * Names and values cannot be blank.
     * Search type must be either "AND" or "OR".
     * The tag must match both name and value to match the specified tags.
     * For a conjunctive search, the photo must contain at least 2 tags, one matching the first name and value and the other matching the second name and value.
     * For a disjunctive search, the photo must contain a tag that matches either name and value pair.
     * Displays the scene containing the results of the search.
     * @param e ActionEvent of pressing the Search with 2 Tags button
     */
    public void search2(ActionEvent e){
        String n1 = name1.getText();
        String v1 = value1.getText();
        String n2 = name2.getText();
        String v2 = value2.getText();
        String stype = searchtype.getSelectionModel().getSelectedItem();
        if(!n1.isEmpty() && !v1.isEmpty() && !n2.isEmpty() && !v2.isEmpty() && stype != null){
            ArrayList<Photo> plist = Photos.getCurrentAlbum().getPhotos();
            ArrayList<Photo> res = Album.filter(plist, (Photo p) -> {
                boolean match = false;
                boolean has1 = false;
                boolean has2 = false;
                for(Tag t : p.getTags()){
                    if(stype.equals("OR")){
                        if((t.getName().equals(n1) && t.getValue().equals(v1)) || (t.getName().equals(n2) && t.getValue().equals(v2))){
                            match = true;
                            break;
                        }
                    }
                    else{
                        if(t.getName().equals(n1) && t.getValue().equals(v1)){
                            has1 = true;
                        }
                        if(t.getName().equals(n2) && t.getValue().equals(v2)){
                            has2 = true;
                        }
                    }
                }
                if(has1 == true && has2 == true){
                    match = true;
                }
                return match;
            });
            resultController rc = Photos.getResultController();
            rc.changeSearch(res);
            Stage stage = Photos.getStage();
            rc.start(stage);
            stage.setScene((Photos.getScenes()).get(7));
        }
    }

	
}