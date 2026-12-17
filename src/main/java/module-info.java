module com.morsecode.translator {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.morsecode.translator to javafx.fxml;
    exports com.morsecode.translator;
}
