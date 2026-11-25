package core;

import  java.time.LocalDateTime;

public interface ClockListener{
    void onSecondChanged(LocalDateTime dateActuelle);
}