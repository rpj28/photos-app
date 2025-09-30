package photos.view;

import javafx.fxml.FXML;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import photos.model.*;
import photos.app.Photos;
import javafx.stage.FileChooser;
import javafx.scene.control.ListCell;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import java.util.ArrayList;
import java.util.Optional;
import java.io.*;

public class albumController {
    @FXML Button add;
    @FXML Button open;
    @FXML Button remove;
    @FXML Button back;
    @FXML Button copy;
    @FXML Button move;
    @FXML ListView<Photo> images;
    private ObservableList<Photo> photoList;
    private FileChooser choosePhoto = new FileChooser();

    /**
     * Goes back to the scene listing the user's albums.
     * @param e ActionEvent of pressing the Back button
     */
    public void back(ActionEvent e){
        Photos.changeAlbum(null);
        Stage stage = Photos.getStage();
        openController oc = Photos.getOpenController();
        oc.start(stage);
        stage.setScene((Photos.getScenes()).get(2));
        images.getSelectionModel().clearSelection();
    }

    /**
     * Adds a new photo to the album based on the specified file path.
     * The file path of the photo is inputted using a FileChooser.
     * File path is absolute and depends on the user's system.
     * Does not do anything if a duplicate file is inputted.
     * Files with the same image but different file paths are allowed, but are contained in different Photo objects.
     * If the user has a photo object with the same file in a different album, uses that photo instead.
     * @param e ActionEvent of pressing the Add Photo button
     */
    public void add(ActionEvent e){
        images.getSelectionModel().clearSelection();
        File file = choosePhoto.showOpenDialog(Photos.getStage());
        if(file != null){
            boolean hasPhoto = false;
            User u = Photos.getCurrentUser();
            for(Album i : u.getAlbums()){
                for(Photo j : i.getPhotos()){
                    if(j.getPhotoFile().getPath().equals(file.getPath())){
                        hasPhoto = true;
                        Album a = Photos.getCurrentAlbum();
                        a.addPhoto(j);
                        break;
                    }
                }
            }
            if(!hasPhoto){
                Album a = Photos.getCurrentAlbum();
                a.addPhoto(file.getPath());
            }
        }
        Data app = Photos.getApp();
        try{
            Data.writeApp(app);
        }
        catch(Exception ex){
            System.out.println(ex);
        }
        albumController al = Photos.getAlbumController();
        al.start(Photos.getStage());
    }

    /**
     * Removes the selected photo from the album.
     * Photo is selected using the listview.
     * Doesn't do anything if no photo is selected.
     * @param e ActionEvent of pressing the Remove Selected Photo button
     */
    public void remove(ActionEvent e){
        int selected = images.getSelectionModel().getSelectedIndex();
        Photo selPhoto = images.getSelectionModel().getSelectedItem();
        if(selected != -1){
            images.getItems().remove(selected);
            Photos.getCurrentAlbum().removePhoto(selPhoto);
        }
        images.getSelectionModel().clearSelection();
        Data app = Photos.getApp();
        try{
            Data.writeApp(app);
        }
        catch(Exception ex){
            System.out.println(ex);
        }
    }

    /**
     * Opens the selected photo and transitions to the Photo view scene.
     * Photo is selected using the Listview.
     * Doesn't do anything if no photo is selected.
     * @param e ActionEvent of pressing the Open Selected Photo button.
     */
    public void open(ActionEvent e){
        int selected = images.getSelectionModel().getSelectedIndex();
        Photo selPhoto = images.getSelectionModel().getSelectedItem();
        if(selected != -1){
            int selIndex = Photos.getCurrentAlbum().getPhotos().indexOf(selPhoto);
            picController pc = Photos.getpicController();
            pc.changeCurrentPhoto(selPhoto);
            pc.changeCurrentIndex(selIndex);
            pc.fromSearch = false;
            Stage stage = Photos.getStage();
            pc.start(stage);
            images.getSelectionModel().clearSelection();
            stage.setScene((Photos.getScenes()).get(4));
        }
        
    }

    /**
     * Copies the selected photo into the specified album.
     * Album is inputted using a ChoiceDialog.
     * Can only copy to existing albums.
     * Doesn't do anything if no photo is selected or the chosen album already contains a copy of the photo.
     * @param e ActionEvent of pressing the Copy to Another Album button
     */
    public void copy(ActionEvent e){
        int selected = images.getSelectionModel().getSelectedIndex();
        Photo selPhoto = images.getSelectionModel().getSelectedItem();
        if(selected != -1){
            ArrayList<Album> alist = Photos.getCurrentUser().getAlbums();
            alist.remove(Photos.getCurrentAlbum());
            ChoiceDialog<Album> cAlbum = new ChoiceDialog<>(alist.get(0), alist);
            cAlbum.setHeaderText("Choose album to copy to");
            cAlbum.setContentText("Album");
            Optional<Album> result = cAlbum.showAndWait();
            if(result.isPresent()){
                Album selAlbum = cAlbum.getSelectedItem();
                selAlbum.addPhoto(selPhoto);
                albumController ac = Photos.getAlbumController();
                ac.start(Photos.getStage());
                Data app = Photos.getApp();
                try{
                    Data.writeApp(app);
                }
                catch(Exception ex){
                    System.out.println(ex);
                }
            }
            alist.add(Photos.getCurrentAlbum());
        }
    }

    /**
     * Moves the selected photo into the specified album.
     * Album is inputted using a ChoiceDialog.
     * Can only move to existing albums.
     * Photo is deleted from the current album after moving.
     * Doesn't do anything if no photo is selected or the chosen album already contains a copy of the photo.
     * @param e ActionEvent of pressing the Move to Another Album button
     */
    public void move(ActionEvent e){
        int selected = images.getSelectionModel().getSelectedIndex();
        Photo selPhoto = images.getSelectionModel().getSelectedItem();
        if(selected != -1){
            ArrayList<Album> alist = Photos.getCurrentUser().getAlbums();
            alist.remove(Photos.getCurrentAlbum());
            ChoiceDialog<Album> cAlbum = new ChoiceDialog<>(alist.get(0), alist);
            cAlbum.setHeaderText("Choose album to move to");
            cAlbum.setContentText("Album");
            Optional<Album> result = cAlbum.showAndWait();
            if(result.isPresent()){
                Album selAlbum = cAlbum.getSelectedItem();
                boolean success = selAlbum.addPhoto(selPhoto);
                if(success){
                    Photos.getCurrentAlbum().removePhoto(selPhoto);
                    albumController ac = Photos.getAlbumController();
                    ac.start(Photos.getStage());
                    Data app = Photos.getApp();
                    try{
                        Data.writeApp(app);
                    }
                    catch(Exception ex){
                        System.out.println(ex);
                    }
                }
            }
            alist.add(Photos.getCurrentAlbum());
        }
    }

    /**
     * Opens the search scene for the album.
     * Only searches for photos within an album.
     * @param e ActionEvent of pressing the Search Photos button
     */
    public void search(ActionEvent e){
        Stage stage = Photos.getStage();
        images.getSelectionModel().clearSelection();
        stage.setScene((Photos.getScenes()).get(6));
    }

    /**
     * Switches to a manual slideshow of the photo view of the photos in the album.
     * Initially displays the first album in the photo.
     * @param e ActionEvent of pressing the Change View button
     */
    public void view(ActionEvent e){
        picController pc = Photos.getpicController();
        pc.changeCurrentPhoto(Photos.getCurrentAlbum().getPhotos().get(0));
        pc.changeCurrentIndex(0);
        Stage stage = Photos.getStage();
        pc.start(stage);
        images.getSelectionModel().clearSelection();
        stage.setScene((Photos.getScenes()).get(4));
    }

    /**
     * Gets the list of photos in the album and populates the listview with them.
     * Photos are listed with a thumbnail image and caption.
     * Thumbnail does not preserve aspect ratio.
     * @param mainstage the stage the application takes place in
     */
    public void start(Stage mainstage){
        //set items
        photoList = FXCollections.observableArrayList();
        if(Photos.getCurrentAlbum() != null){
            ArrayList<Photo> photos = Photos.getCurrentAlbum().getPhotos();
            if(photos.size() != 0){
                for(Photo p : photos){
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
}
