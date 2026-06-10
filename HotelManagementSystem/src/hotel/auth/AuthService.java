package hotel.auth;

import hotel.model.User;
import hotel.service.HotelService;

import java.util.Optional;

/**
 * Manages user authentication sessions.
 */
public class AuthService {

    private final HotelService hotelService;
    private User currentUser;

    public AuthService(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    public boolean login(String username, String password) {
        Optional<User> user = hotelService.authenticate(username, password);
        user.ifPresent(u -> currentUser = u);
        return user.isPresent();
    }

    public void logout() { currentUser = null; }

    public boolean isLoggedIn()  { return currentUser != null; }
    public boolean isAdmin()     { return isLoggedIn() && currentUser.getRole() == User.Role.ADMIN; }
    public boolean isCustomer()  { return isLoggedIn() && currentUser.getRole() == User.Role.CUSTOMER; }
    public User getCurrentUser() { return currentUser; }
    public String getLinkedCustomerId() {
        return currentUser != null ? currentUser.getLinkedCustomerId() : null;
    }
}
