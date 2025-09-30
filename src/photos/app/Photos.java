package photos.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import photos.model.Data;
import photos.model.Album;
import photos.model.User;
import photos.view.*;

import java.util.ArrayList;

public class Photos extends Application {

    private static ArrayList<Scene> sceneList = new ArrayList<Scene>();
    private static Stage stage = new Stage();
    private static User currentUser = null;
    private static openController opcontroller = null;
    private static albumController alcontroller = null;
    private static picController pcontroller = null;
    private static adminController adcontroller = null;
    private static resultController recontroller = null;
    private static Data app;
    private static Album currentAlbum = null;

    
    /** 
     * Runs the application.
     * Initializes and loads controllers, scenes and stage, and populates arraylist with scenes.
     * The application shows the login scene when launched.
     * @param primaryStage the stage the application takes place in, which the scenes are set on
     * @throws Exception any exception that may cause the app to not launch properly
     */
    @Override
    public void start(Stage primaryStage) throws Exception{
        stage = primaryStage;
        //get data file
        Photos.readApp();
        // create FXML loader
		FXMLLoader loader = new FXMLLoader();
		loader.setLocation(getClass().getResource("/photos/view/login.fxml"));
        // load fmxl, root layout manager in fxml file is GridPane
		GridPane root = (GridPane)loader.load();
        // set scene to root
		Scene loginScene = new Scene(root);
        //create album page
        loader = new FXMLLoader();
		loader.setLocation(getClass().getResource("/photos/view/create.fxml"));
        Scene createScene = new Scene((GridPane)loader.load());
        //open album page
        loader = new FXMLLoader();  
		loader.setLocation(getClass().getResource("/photos/view/open.fxml"));
        Scene openScene = new Scene((GridPane)loader.load());
        opcontroller = loader.getController();
        opcontroller.start(stage);
        //album photos page
        loader = new FXMLLoader();  
		loader.setLocation(getClass().getResource("/photos/view/album.fxml"));
        Scene albumScene = new Scene((GridPane)loader.load());
        alcontroller = loader.getController();
        alcontroller.start(stage);
        //single photo page
        loader = new FXMLLoader();  
		loader.setLocation(getClass().getResource("/photos/view/pic.fxml"));
        Scene picScene = new Scene((GridPane)loader.load());
        pcontroller = loader.getController();
        pcontroller.start(stage);
        //admin page
        loader = new FXMLLoader();  
		loader.setLocation(getClass().getResource("/photos/view/admin.fxml"));
        Scene adminScene = new Scene((GridPane)loader.load());
        adcontroller = loader.getController();
        adcontroller.start(stage);
        //search page
        loader = new FXMLLoader();  
		loader.setLocation(getClass().getResource("/photos/view/search.fxml"));
        Scene searchScene = new Scene((GridPane)loader.load());
        //results page
        loader = new FXMLLoader();  
		loader.setLocation(getClass().getResource("/photos/view/result.fxml"));
        Scene resultScene = new Scene((GridPane)loader.load());
        recontroller = loader.getController();
        recontroller.start(stage);
        //add scenes to scenelist
        sceneList.add(loginScene); // 0
        //sceneList.add(introScene);
        sceneList.add(createScene); // 1
        sceneList.add(openScene); // 2

        sceneList.add(albumScene); // 3
        sceneList.add(picScene); // 4
        sceneList.add(adminScene); // 5
        sceneList.add(searchScene); //6
        sceneList.add(resultScene); //7
        //start off with login page
		primaryStage.setScene(loginScene);
		primaryStage.setResizable(false);
		primaryStage.show();
    }
    /**
     * Changes the current user of the app.
     * @param u new current user
     */
    public static void changeUser(User u){
        currentUser = u;
    }
    /**
     * Changes the current album that is opened by the user.
     * @param a current opened album
     */
    public static void changeAlbum(Album a){
        currentAlbum = a;
    }
    /**
     * Reads the binary data file to access data from previous sessions.
     * If no file is found, a new file is created.
     */
    public static void readApp(){
        try{
            app = Data.readApp();
        }
        catch(Exception e){
            Data napp = new Data();
            try{
                Data.writeApp(napp);
                app = napp;
            }
            catch(Exception f){
                System.out.println(f);
            }
        }
    }
    /**
     * Gets the list of initialized scenes.
     * In order, the scenes in the list are login, create album, view albums, delete album, album content view, photo view, admin view, search, and search results
     * @return arraylist of scenes
     */
    public static ArrayList<Scene> getScenes(){
        return sceneList;
    }
    /**
     * Gets the stage of the app
     * @return stage of the app
     */
    public static Stage getStage(){
        return stage;
    }
    /**
     * Gets the current user of the app.
     * Is null when no user is logged in.
     * @return current user
     */
    public static User getCurrentUser(){
        return currentUser;
    }
    /**
     * Gets the current album opened by the user.
     * Is null when the user does not have an album open.
     * @return current opened album
     */
    public static Album getCurrentAlbum(){
        return currentAlbum;
    }
    /**
     * Gets the initialized open album scene controller
     * @return open album scene controller
     */
    public static openController getOpenController(){
        return opcontroller;
    }
    /**
     * Gets the initialized album view scene controller
     * @return album view scene controller
     */
    public static albumController getAlbumController(){
        return alcontroller;
    }
    /**
     * Gets the initialized picture view scene controller
     * @return picture view scene controller
     */
    public static picController getpicController(){
        return pcontroller;
    }
    /**
     * Gets the initialized admin page scene controller
     * @return admin page scene controller
     */
    public static adminController getAdminController(){
        return adcontroller;
    }
    /**
     * Gets the initialized search result scene controller
     * @return search result scene controller
     */
    public static resultController getResultController(){
        return recontroller;
    }
    /**
     * Gets the Data object that contains the user list and read and write functions
     * @return Data object being used by the app
     */
    public static Data getApp(){
        return app;
    }

    public static void main(String[] args) {
        launch(args);
    }
}