package photos.view;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import photos.model.*;
import photos.app.Photos;

public class createController {

    @FXML Button create;
    @FXML Button back;
    @FXML TextField albumname;
    @FXML Text createres;

    /**
     * Creates a new album with the specified name for the user.
     * Name is inputted using the textfield.
     * Name field cannot be blank.
     * Cannot create albums with duplicate names.
     * Sets the text to the output of trying to create a new album.
     * Text is "Created album {name}" if album was created successfully.
     * Text is "Name cannot be blank" if name field is blank.
     * Text is "{Name} already exists" if trying to create an album with an existing name.
     * @param e ActionEvent of pressing the Create button
     */
    public void create(ActionEvent e){
        String name = albumname.getText();
        if(name.isEmpty()){
            createres.setText("Name cannot be blank");
        }
        else{
            User u = Photos.getCurrentUser();
            Album a = new Album(name);
            String res = u.addAlbum(a);
            createres.setText(res);
            Data app = Photos.getApp();
            try{
                Data.writeApp(app);
            }
            catch(Exception ex){
                System.out.println(ex);
            }
        }
    }

    /**
     * Goes back to the scene listing the user's albums
     * @param e ActionEvent of pressing the Back button
     */
    public void back(ActionEvent e){
        createres.setText("");
        albumname.setText("");
        Stage stage = Photos.getStage();
        openController oc = Photos.getOpenController();
        oc.start(stage);
        stage.setScene((Photos.getScenes()).get(2));
    }
    
}
