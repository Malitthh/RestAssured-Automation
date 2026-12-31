package petstore.tests;

import org.testng.annotations.AfterClass;

import petstore.api.PetClient;

public abstract class BaseTest {

	protected final PetClient pets = new PetClient();

	@AfterClass(alwaysRun = true)
	public void cleanUp() {
		pets.deleteCreatedPets();
	}
}
