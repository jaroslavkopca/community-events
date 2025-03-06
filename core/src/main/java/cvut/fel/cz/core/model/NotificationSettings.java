package cvut.fel.cz.core.model;

import jakarta.persistence.Embeddable;

// Just idea for now.
@Embeddable
public class NotificationSettings {

    private boolean emailNotifications = true;
    private boolean pushNotifications = true;

}
