package photos.view;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import photos.model.*;
import photos.app.Photos;

public class loginController {

    @FXML Button login;
	@FXML TextField username;
    @FXML Text loginres;

    /**
     * Logs into the application with the specified user.
     * User name is inputted using textfield.
     * Username field cannot be empty.
     * Creates a new user when a new username is inputted.
     * Has special usernames "admin" and "stock".
     * "admin" opens up the admin page.
     * "stock" has an album that contains the photos stored in the data folder.
     * Sets text to "Username cannot be empty" if username field is empty.
     * @param e ActionEvent of pressing the Log In button.
     */
	@FXML private void login(ActionEvent e) {
		String user = username.getText();
        if(user.equals("admin")){
            Stage stage = Photos.getStage();
            adminController ad = Photos.getAdminController();
            ad.start(stage);
            stage.setScene((Photos.getScenes()).get(5));
            loginres.setText("");
        } else if (user.isBlank()) {
            loginres.setText("Username cannot be empty!");
        } else {
            if (user.equals("stock")) {
                // check if stock user hasn't been deleted.
                // if not, then extract stock photos from application workspace and continue as normal
            }
            Data app = Photos.getApp();
            Photos.changeUser(app.getUser(user));
            try{
                Data.writeApp(app);
            }
            catch(Exception ex){
                System.out.println(ex);
            }
            loginres.setText("");
            Stage stage = Photos.getStage();
            openController oc = Photos.getOpenController();
            oc.start(stage);
            stage.setScene((Photos.getScenes()).get(2));
            //Data app = Photos.getApp();  
        }
	}
}