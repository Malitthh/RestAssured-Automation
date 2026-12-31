package petstore.data;

import petstore.model.User;

public final class UserData {

    private UserData() {}

    /** A made-up person. example.com is reserved for examples, so nobody gets mail from these tests. */
    public static User newUser() {
        long id = Ids.newId();
        return new User(id, "nimal" + id, "Nimal", "Perera", "nimal@example.com", "demo-" + id, "0110000000", 1);
    }
}
