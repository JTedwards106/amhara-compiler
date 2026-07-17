module com.amhara {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.amhara to javafx.fxml;

    exports com.amhara;
}
