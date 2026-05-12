module com.solosystem.solo_play {
    requires javafx.controls;
    requires javafx.fxml;
    opens com.solosystem.solo_play to javafx.graphics, javafx.fxml;
    exports com.solosystem.solo_play;
}