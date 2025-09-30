package photos.view;

import javafx.fxml.FXML;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;
import photos.model.*;
import photos.app.Photos;

import java.util.ArrayList;

public class adminController {
    @FXML Button add;
    @FXML Button delete;
    @FXML Button logout;
    @FXML ListView<User> adminView;

    private ObservableList<User> adminList;

    /**
     * Creates a new user account for the app with the specified name.
     * Does not allow for users with the existing names to be created.
     * Name field is inputted using a TextInputDialog.
     * Name field cannot be blank.
     * @param e ActionEvent of pressing the Add New User button
     */
    public void add(ActionEvent e) {
        Data app = Photos.getApp();
        TextInputDialog capInput = new TextInputDialog();
        capInput.setHeaderText("Enter a name:");
        capInput.showAndWait();
        String user = capInput.getEditor().getText();
        if (!user.isBlank()) {
            app.getUser(user);
        }
        adminController ad = Photos.getAdminController();
        ad.start(Photos.getStage());
        try{
            Data.writeApp(app);
        }
        catch(Exception ex){
            System.out.println(ex);
        }
        //System.out.println("Clicked add");
    }

    /**
     * Deletes the account of the selected user.
     * User is selected using the listview.
     * Does not do anything if no user is selected.
     * @param e ActionEvent of pressing the Delete Selected User button
     */
    public void delete(ActionEvent e){
        int selected = adminView.getSelectionModel().getSelectedIndex();
        User selUser = adminView.getSelectionModel().getSelectedItem();
        Data app = Photos.getApp();
        if(selected != -1){
            adminView.getItems().remove(selected);
            app.deleteUser(selUser);
            adminView.getSelectionModel().clearSelection();
            //app = Photos.getApp();
            try{
                Data.writeApp(app);
            }
            catch(Exception ex){
                System.out.println(ex);
            } 
        } 
    }

    /**
     * Logs out of the app.
     * Returns back to the login scene.
     * @param e ActionEvent of pressing the Log Out button
     */
    public void logout(ActionEvent e){
        Stage stage = Photos.getStage();
        stage.setScene((Photos.getScenes()).get(0));
        adminView.getSelectionModel().clearSelection();
    }
    
    /**
     * Gets the list of users of the app and populates the listview with them.
     * Users are listed by their name.
     * @param mainstage the stage the application takes place in
     */
    public void start(Stage mainstage){
        //set items
        adminList = FXCollections.observableArrayList();
        Data app = Photos.getApp();
            if(app.getUsers().isEmpty() == false){
            ArrayList<User> userList = app.getUsers();
            for(User u:userList){
                adminList.add(u);
            }
        }
        adminView.setItems(adminList);
        //select first item
        //openalbum.getSelectionModel().select(0);
        //set listener for items
        //openalbum.getSelectionModel().selectedIndexProperty().addListener((obs, oldVal, newVal) -> showItem(mainstage));
    }
}
