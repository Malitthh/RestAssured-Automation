package petstore.data;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.stream.Stream;
import petstore.model.Pet;

/** The pets for the tests. They come from pet-store.json, so a tester can add one without touching the code. */
public final class PetData {

    private static final String FILE = "/testdata/pet-store.json";

    private PetData() {}

    /** The pets from the file, each with its own new id. */
    public static List<Pet> petsFromFile() {
        try (InputStream json = PetData.class.getResourceAsStream(FILE)) {
            Pet[] pets = new ObjectMapper().readValue(json, Pet[].class);
            return Stream.of(pets).map(pet -> pet.withId(Ids.newId())).toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + FILE, e);
        }
    }

    /** One pet for a test that needs any pet. */
    public static Pet newPet() {
        return petsFromFile().get(0);
    }
}
