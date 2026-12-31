package petstore.model;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

/** Test data. Everybody shares the Petstore, so every pet gets a random id that nobody else is likely to use. */
public final class PetData {

	private static final String FILE = "/testdata/pet-store.json";

	private PetData() {
	}

	/** The pets from pet-store.json, each with its own new id. */
	public static List<Pet> petsFromFile() {
		try (InputStream json = PetData.class.getResourceAsStream(FILE)) {
			List<Pet> pets = new ObjectMapper().readValue(json, new TypeReference<List<Pet>>() {
			});
			return pets.stream().map(pet -> pet.withId(newId())).toList();
		} catch (IOException e) {
			throw new UncheckedIOException("Could not read " + FILE, e);
		}
	}

	/** One pet for a test that needs any pet. */
	public static Pet newPet() {
		return petsFromFile().get(0);
	}

	public static long newId() {
		return ThreadLocalRandom.current().nextLong(1_000_000_000_000L, 9_000_000_000_000_000L);
	}
}
