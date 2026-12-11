module com.freshmart {
    // javafx ui modules
    requires javafx.controls;

    // jdbc and sqlite driver
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    // export app package to javafx
    exports com.freshmart;
}
