module com.amigos.amigosjavafx {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;


    opens com.amigos.amigosjavafx to javafx.fxml;
    exports com.amigos.amigosjavafx;
}