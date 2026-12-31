package petstore.model;

/** A person who works in the pet store. */
public record User(
        long id,
        String username,
        String firstName,
        String lastName,
        String email,
        String password,
        String phone,
        int userStatus) {

    public User withPhone(String newPhone) {
        return new User(id, username, firstName, lastName, email, password, newPhone, userStatus);
    }
}
