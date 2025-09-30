package photos.view;

import javafx.fxml.FXML;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;
import photos.model.*;
import photos.app.Photos;

import java.util.ArrayList;
import java.util.Optional;

public class openController {
    @FXML Button create;
    @FXML Button open;
    @FXML Button delete;
    @FXML Button rename;
    @FXML Button logout;
    @FXML ListView<Album> openalbum;

    private ObservableList<Album> albumList;

    /**
     * Opens the create album scene.
     * @param e ActionEvent of pressing the New Album button
     */
    public void create(ActionEvent e){
        Stage stage = Photos.getStage();
        stage.setScene((Photos.getScenes()).get(1));
    }

    /**
     * Opens the selected album and transitions to the album view scene.
     * Album is selected using the Listview.
     * Doesn't do anything if no album is selected.
     * @param e ActionEvent of pressing the Open Selected Album button.
     */
    public void open(ActionEvent e){
        int selected = openalbum.getSelectionModel().getSelectedIndex();
        Album selAlbum = openalbum.getSelectionModel().getSelectedItem();
        if(selected != -1){
            albumController ac = Photos.getAlbumController();
            Photos.changeAlbum(selAlbum);
            Stage stage = Photos.getStage();
            ac.start(stage);
            openalbum.getSelectionModel().clearSelection();
            stage.setScene((Photos.getScenes()).get(3));
        }
    }

    /**
     * Deletes the selected album.
     * Album is selected using the listview.
     * Doesn't do anything if no album is selected.
     * @param e ActionEvent of pressing the Delete Selected Album button
     */
    public void delete(ActionEvent e){
        int selected = openalbum.getSelectionModel().getSelectedIndex();
        Album selAlbum = openalbum.getSelectionModel().getSelectedItem();
        if(selected != -1){
            openalbum.getItems().remove(selected);
            Photos.getCurrentUser().deleteAlbum(selAlbum);
            openalbum.getSelectionModel().clearSelection();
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
     * Renames the selected album to the specified name.
     * Name is inputted using a TextInputDialog.
     * Name cannot be blank.
     * Name cannot be a duplicate.
     * Album is selected using the listview.
     * Doesn't do anything if no album is selected.
     * @param e ActionEvent of pressing the Rename Selected Album button
     */
    public void rename(ActionEvent e){
        int selected = openalbum.getSelectionModel().getSelectedIndex();
        Album selAlbum = openalbum.getSelectionModel().getSelectedItem();
        if(selected != -1){
            TextInputDialog capInput = new TextInputDialog();
            capInput.setHeaderText("Enter new name:");
            Optional<String> result = capInput.showAndWait();
            if(result.isPresent()){
                if(!capInput.getEditor().getText().isEmpty()){
                    selAlbum.changeName(capInput.getEditor().getText());
                    openController oc = Photos.getOpenController();
                    oc.start(Photos.getStage());
                    Data app = Photos.getApp();
                    try{
                        Data.writeApp(app);
                    }
                    catch(Exception ex){
                        System.out.println(ex);
                    }
                }
            }
        }
    }

    /**
     * Logs the user out of the application.
     * Returns back to the login scene.
     * @param e ActionEvent of pressing Log Out button
     */
    public void logout(ActionEvent e) {
        Data app = Photos.getApp();
        try{
            Data.writeApp(app);
        }
        catch(Exception ex){
            System.out.println(ex);
        }
        //Photos.readApp();
        Photos.changeUser(null);
        Stage stage = Photos.getStage();
        stage.setScene((Photos.getScenes()).get(0));
	}

    /**
     * Gets the list of albums of the user and populates the listview with them.
     * Album name is listed along with number of photos, earliest date taken, and latest date taken.
     * If the album contains no photos, date taken is "N/A"
     * @param mainstage the stage the application takes place in
     */
    public void start(Stage mainstage){
        //set items
        albumList = FXCollections.observableArrayList();
            if(Photos.getCurrentUser() != null){
            ArrayList<Album> albums = Photos.getCurrentUser().getAlbums();
            if(albums != null){
                for(Album a:albums){
                    albumList.add(a);
                }
            }
        }
        openalbum.setItems(albumList);
        if(albumList.size() > 0){
            //create cell factory for thumbnail
            openalbum.setCellFactory(l -> new ListCell<Album>() {
                @Override
                public void updateItem(final Album a, final boolean empty) {
                    super.updateItem(a, empty);
                    if (empty) {
                        setText("");
                    } else {
                        setText(a.openString());
                    }
                }
            });
        }
    }
}
