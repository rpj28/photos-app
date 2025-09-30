package photos.view;

import javafx.fxml.FXML;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.scene.control.ListView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import photos.model.*;
import photos.app.Photos;
import javafx.scene.control.ListCell;
import javafx.scene.control.Button;
import java.util.ArrayList;
import java.util.Optional;

public class resultController {
    @FXML Button open;
    @FXML Button create;
    @FXML Button back;
    @FXML ListView<Photo> images;
    private ObservableList<Photo> photoList;
    private ArrayList<Photo> search = null;

    /**
     * Goes back to the search photos in album scene.
     * @param e ActionEvent of pressing the Back button
     */
    public void back(ActionEvent e){
        Stage stage = Photos.getStage();
        stage.setScene((Photos.getScenes()).get(6));
        images.getSelectionModel().clearSelection();
        search = null;
    }

    /**
     * Opens the selected photo and transitions to the Photo view scene.
     * Photo is selected using the Listview.
     * Doesn't do anything if no photo is selected.
     * @param e ActionEvent of pressing the View Selected Photo button.
     */
    public void open(ActionEvent e){
        int selected = images.getSelectionModel().getSelectedIndex();
        Photo selPhoto = images.getSelectionModel().getSelectedItem();
        if(selected != -1){
            int selIndex = Photos.getCurrentAlbum().getPhotos().indexOf(selPhoto);
            picController pc = Photos.getpicController();
            pc.changeCurrentPhoto(selPhoto);
            pc.changeCurrentIndex(selIndex);
            pc.fromSearch = true;
            Stage stage = Photos.getStage();
            pc.start(stage);
            images.getSelectionModel().clearSelection();
            stage.setScene((Photos.getScenes()).get(4));
        }
        
    }

    /**
     * Creates a new album containing copies of the results of the search.
     * Opens the album scene of the new album.
     * Album name is inputted using a TextInputDialog.
     * Does not do anything if album name is blank or album name is duplicate.
     * @param e ActionEvent of pressing the Create Album with Photos button
     */
    public void create(ActionEvent e){
        TextInputDialog albumInput = new TextInputDialog();
        albumInput.setHeaderText("Enter Album Name:");
        Optional<String> result = albumInput.showAndWait();
        if(result.isPresent()){
            if(!albumInput.getEditor().getText().isEmpty()){
                Album a = new Album(albumInput.getEditor().getText());
                
                boolean exists = false;
                User u = Photos.getCurrentUser();
                for(Album i:u.getAlbums()){
                    if(i.getName().equals(a.getName())){
                        exists = true;
                        break;
                    }
                }
                if(!exists){
                    for(Photo p : search){
                        a.addPhoto(p);
                    }
                    u.addAlbum(a);
                    Data app = Photos.getApp();
                    try{
                        Data.writeApp(app);
                    }
                    catch(Exception ex){
                        System.out.println(ex);
                    }
                    albumController ac = Photos.getAlbumController();
                    Photos.changeAlbum(a);
                    Stage stage = Photos.getStage();
                    ac.start(stage);
                    stage.setScene((Photos.getScenes()).get(3));
                    search = null;
                }
            }
        }
    }

    /**
     * Gets the list of photos in the search results and populates the listview with them.
     * Photos are listed with a thumbnail image and caption.
     * Thumbnail does not preserve aspect ratio.
     * @param mainstage the stage the application takes place in
     */
    public void start(Stage mainstage){
        //set items
        photoList = FXCollections.observableArrayList();
        if(search != null){
            if(search.size() != 0){
                for(Photo p : search){
                    photoList.add(p);
                }
            }
        }
        images.setItems(photoList);
        if(photoList.size() > 0){
            //create cell factory for thumbnail
            images.setCellFactory(l -> new ListCell<Photo>() {
                @Override
                public void updateItem(final Photo p, final boolean empty) {
                    super.updateItem(p, empty);
                    if (empty) {
                        setText("");
                        setGraphic(null);
                    } else {
                        ImageView thumbnail = new ImageView();
                        thumbnail.setImage(new Image(p.getPhotoFile().toURI().toString(), 50, 50, false, false));
                        setText(p.getCaption());
                        setGraphic(thumbnail);
                    }
                }
            });
        }
    }

    /**
     * Changes the Photo ArrayList to contain the results of the most recent search.
     * @param res Photo ArrayList of the results of the search
     */
    public void changeSearch(ArrayList<Photo> res){
        search = res;
    }
}
