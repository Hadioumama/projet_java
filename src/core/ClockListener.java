
package core;

import java.time.LocalDateTime;

/**
 * Interface utilisée par les composants qui souhaitent
 * recevoir une notification à chaque changement de seconde.
 */
public interface ClockListener {

    void onSecondChanged(LocalDateTime dateActuelle);

}
