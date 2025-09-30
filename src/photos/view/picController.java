package photos.view;

import javafx.fxml.FXML;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Pair;
import photos.model.*;
import photos.app.Photos;
import javafx.scene.control.Button;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Optional;
import java.time.format.DateTimeFormatter;

public class picController {
    @FXML ImageView image;
    @FXML Text caption;
    @FXML Text date;
    @FXML Button change;
    @FXML Button add;
    @FXML Button delete;
    @FXML Button back;
    @FXML Button prev;
    @FXML Button next;
    @FXML ListView<Tag> tags;
    private ObservableList<Tag> tagList;
    private static Photo currentPhoto = null;
    private static int currentIndex = 0;
    boolean fromSearch = false;

    /**
     * Goes back to the scene displaying the album.
     * @param e ActionEvent of pressing the Back button
     */
    public void back(ActionEvent e){
        if(fromSearch){
            Stage stage = Photos.getStage();
            resultController rc = Photos.getResultController();
            rc.start(stage);
            stage.setScene((Photos.getScenes()).get(7));
            currentPhoto = null;
            currentIndex = 0;
        }
        else{
            Stage stage = Photos.getStage();
            albumController ac = Photos.getAlbumController();
            ac.start(stage);
            stage.setScene((Photos.getScenes()).get(3));
            currentPhoto = null;
            currentIndex = 0;
        }
    }

    /**
     * Recaptions the photo with the specified caption.
     * Caption is inputted using a TextInputDialog.
     * Can also be used to remove the caption by leaving the input blank.
     * @param e ActionEvent of pressing the Change Caption button
     */
    public void change(ActionEvent e){
        TextInputDialog capInput = new TextInputDialog();
        capInput.setHeaderText("Enter new caption:");
        Optional<String> result = capInput.showAndWait();
        if(result.isPresent()){
            currentPhoto.changeCaption(capInput.getEditor().getText());
            caption.setText(currentPhoto.getCaption());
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
     * Adds the a tag with the specified name and value to the photo.
     * Name and value are inputted using a Dialog containing 2 textfields.
     * Both name and value cannot be blank.
     * Tag cannot be a duplicate.
     * @param e Action event of pressing the Add Tag button
     */
    public void add(ActionEvent e){
        Dialog<Pair<String, String>> tagInput = new Dialog<>();
        tagInput.setTitle("New Tag");
        tagInput.setHeaderText("Enter new tag:");
        DialogPane dPane = tagInput.getDialogPane();
        dPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        TextField name = new TextField();
        name.setPromptText("Name:");
        TextField value = new TextField();
        value.setPromptText("Value:");
        dPane.setContent(new VBox(10, name, value));
        tagInput.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                return new Pair<>(name.getText(), value.getText());
            }
            return null;
        });
        Optional<Pair<String, String>> res = tagInput.showAndWait();
        res.ifPresent(pair -> {
            if(!(pair.getKey().isEmpty()) && !(pair.getValue().isEmpty())){
                Tag t = new Tag(pair.getKey(), pair.getValue());
                currentPhoto.addTag(t);
                picController pc = Photos.getpicController();
                Stage stage = Photos.getStage();
                pc.start(stage);
                Data app = Photos.getApp();
                try{
                    Data.writeApp(app);
                }
                catch(Exception ex){
                    System.out.println(ex);
                }
            }
        });

    }

    /**
     * Deletes the selected tag from the photo.
     * Tag is selected using the listview.
     * Doesn't do anything if no tag is selected.
     * @param e Action Event of pressing the Delete Tag button
     */
    public void delete(ActionEvent e){
        int selected = tags.getSelectionModel().getSelectedIndex();
        Tag selTag = tags.getSelectionModel().getSelectedItem();
        if(selected != -1){
            tags.getItems().remove(selected);
            currentPhoto.removeTag(selTag);
        }
        tags.getSelectionModel().clearSelection();
        Data app = Photos.getApp();
        try{
            Data.writeApp(app);
        }
        catch(Exception ex){
            System.out.println(ex);
        }
    }

    /**
     * Displays the previous photo in the album.
     * Loops around to the last photo if the current photo is the first photo in the album.
     * Used for manual slideshow mode.
     * @param e Action Event of pressing the Previous button
     */
    public void prev(ActionEvent e){
        if(!fromSearch){
            int selIndex = currentIndex;
            if(currentIndex > 0){
                selIndex = currentIndex - 1;
                
            }
            else{
                selIndex = Photos.getCurrentAlbum().getPhotos().size() - 1;
            }
            Photo selPhoto = Photos.getCurrentAlbum().getPhotos().get(selIndex);
            changeCurrentPhoto(selPhoto);
            changeCurrentIndex(selIndex);
            Stage stage = Photos.getStage();
            start(stage);
            stage.setScene((Photos.getScenes()).get(3));
            stage.setScene((Photos.getScenes()).get(4));
        }
    }

    /**
     * Displays the next photo in the album.
     * Loops around to the first photo if the current photo is the last photo in the album.
     * Used for manual slideshow mode.
     * @param e Action Event of pressing the Next button
     */
    public void next(ActionEvent e){
        if(!fromSearch){
            int selIndex = currentIndex;
            if(currentIndex < (Photos.getCurrentAlbum().getPhotos().size() - 1)){
                selIndex = currentIndex + 1;
                
            }
            else{
                selIndex = 0;
            }
            Photo selPhoto = Photos.getCurrentAlbum().getPhotos().get(selIndex);
            changeCurrentPhoto(selPhoto);
            changeCurrentIndex(selIndex);
            Stage stage = Photos.getStage();
            start(stage);
            stage.setScene((Photos.getScenes()).get(3));
            stage.setScene((Photos.getScenes()).get(4));
        }
    }

    /**
     * Gets the photo to be displayed and gets the caption, date taken, and tag list.
     * Photo is diplayed at its original size with preserved aspect ratio.
     * Date taken is displayed in "yyyy-MM-dd HH:mm:ss" format.
     * Tags are displayed in "name: value" format.
     * @param Mainstage the stage the application takes place in
     */
    public void start(Stage Mainstage){
        //set items
        tagList = FXCollections.observableArrayList();
        if(currentPhoto != null){
            ArrayList<Tag> tlist = currentPhoto.getTags();
            if(tlist.size() != 0){
                for(Tag t : tlist){
                    tagList.add(t);
                }
            }
                image.setImage(new Image(currentPhoto.getPhotoFile().toURI().toString()));
            caption.setText(currentPhoto.getCaption());
            DateTimeFormatter dtformat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            date.setText(currentPhoto.getDateTaken().format(dtformat));
        }
        tags.setItems(tagList);
        tags.setPrefHeight(100);
    }

    /**
     * Changes the current photo being displayed.
     * @param p Photo to be displayed
     */
    public void changeCurrentPhoto(Photo p){
        currentPhoto = p;
    }

    /**
     * Changes the current index of the album that is currently being displayed.
     * Changing the current index also changes the current photo.
     * @param i Index within the album
     */
    public void changeCurrentIndex(int i){
        currentIndex = i;
    }
}
