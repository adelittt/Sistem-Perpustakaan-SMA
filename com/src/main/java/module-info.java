module com {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    // jBCrypt is provided on the classpath (unnamed module). Some environments
    // may require adding 'requires org.mindrot.jbcrypt;' if jBCrypt provides
    // an automatic module name. If compilation still fails, remove this
    // module-info.java to compile on the classpath.

    opens example.controllers to javafx.fxml;
    opens example to javafx.fxml;
    opens example.utils to javafx.fxml;

    exports example;
    exports example.controllers;
}
