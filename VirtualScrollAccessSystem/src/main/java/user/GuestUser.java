package user;

import java.util.logging.Level;
import java.util.logging.Logger;

public class GuestUser extends User {
    private static final Logger logger = Logger.getLogger(GuestUser.class.getName());
    private boolean inConstructor;

    public GuestUser() {
        super("Guest", "", "Guest user.User", "guest@example.com", 0);
        inConstructor = true;
        setLoggedIn(false);
        inConstructor = false;
    }

    @Override
    public void setLoggedIn(boolean loggedIn) {
        if (!inConstructor) {
            logger.log(Level.WARNING, "Attempt to change loggedIn field of GuestUser ignored");
        }
    }
}