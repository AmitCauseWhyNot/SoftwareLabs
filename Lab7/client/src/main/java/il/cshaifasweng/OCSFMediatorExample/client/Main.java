package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.entities.State;
import javafx.application.Application;
import java.io.ObjectInputFilter;

public class Main {
    public static void main(String[] args) {
        if (ObjectInputFilter.Config.getSerialFilter() == null) {
            ObjectInputFilter.Config.setSerialFilter(ObjectInputFilter.Config.createFilter(
                    "maxdepth=2;" + State.class.getName() + ";!*"));
        }
        Application.launch(App.class, args);
    }
}
