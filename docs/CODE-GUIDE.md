# Code guide

How the code in this repo is written, and why. The examples called "weak" come from the first version of this project.

## Principles, and where to see them

| Principle | In one sentence | See it in |
| --- | --- | --- |
| Single responsibility | A client changes when the API changes, a test when the rule changes. | `PetClient` and `PetTest` |
| Don't repeat yourself | The address and the time limits stand in one place. | `Petstore` |
| Keep it simple | A client is a list of short methods. It has no base class and no interface, because there is only one Petstore. | `OrderClient` |
| Build only what you need | The clients have only the requests that a test sends. | `UserClient` |
| Composition over inheritance | A client gets the connection and the clean-up. It doesn't inherit from them. | `PetClient` |
| Pass things in | The clients of one test class share one clean-up, because `BaseTest` hands it to them. | `BaseTest` |
| Data doesn't change | `withStatus` returns a new pet, so a test always has the old and the new one to compare. | `Pet` |
| Fail with a reason | Each wait has a description, and a failed check prints the request and the answer. | `Petstore.waitUntil` |
| No magic numbers | The strange upper limit for ids has a name and a reason. | `Ids` |
| Arrange, act, assert | A test prepares, does one thing, then checks. Empty lines show the parts. | `OrderTest` |
| FIRST tests | Fast, independent, repeatable, self-checking, and written in time. Four tests run at once, in any order. | all of `tests/` |

## Weak code made better

### 1. Don't catch the failure

Weak:

```java
try {
    // send the request and check the status code
} catch (Exception e) {
    e.printStackTrace();
}
```

If the file is missing or the request can't be sent, the error is printed and the test is green. A test that hides a problem is worse than no test.

Better: no `try` at all. An exception stops the test and shows where. If a method must catch a checked exception, it throws it again with a reason, as in `PetData`:

```java
} catch (IOException e) {
    throw new UncheckedIOException("Could not read " + FILE, e);
}
```

### 2. Every test makes its own data

Weak:

```java
@Test(dependsOnMethods = { "createPetsAndStoreIDs" }) // Ensure createPetsAndStoreIDs runs first
void updateExistingPet() {
    updatedPetData.put("id", 5); // Update pet with ID number 1
```

The test can't run alone, and pet 5 belongs to everybody who uses the Petstore. The comment and the code don't even agree on the number.

Better, from `PetTest`:

```java
public void petCanBeUpdated() {
    Pet pet = PetData.newPet();
    pets.create(pet).then().statusCode(200);
```

### 3. Check what you sent, not what happens to be there

Weak:

```java
.get("https://petstore.swagger.io/v2/pet/findByStatus?status=")
.then()
    .body("status", Matchers.hasItem("available"))
    .body("id", Matchers.notNullValue());
```

This passes when one pet out of a thousand has the right status. `notNullValue` on a list is true even for an empty list.

Better, from `FindByStatusTest`:

```java
found.then().body("status", everyItem(is("pending")));
assertThat(found.jsonPath().getObject("find { it.id == " + pet.id() + "L }", Pet.class)).isEqualTo(pet);
```

Now every pet must have the right status, and our own pet must be there with all its details.

### 4. Objects, not text

Weak:

```java
request.body("{ \"id\": 7, \"category\": { \"id\": 5, \"name\": \"Bravo\" }, \"name\": \"Bravo\" }");
```

One missing quote breaks it, and the answer can't be compared with it.

Better, from `PetClient` and `PetTest`:

```java
return petstore.send(request -> request.body(pet).post("/pet"));

assertThat(created).isEqualTo(pet);
```

### 5. Tests don't write into the source folder

Weak:

```java
FileWriter file = new FileWriter("src/test/resources/pet-ids.json");
```

Each run changed a file that is under version control, and two runs at once destroyed each other's file. The ids live in memory now, and `CleanUp` uses them to delete the pets.

### 6. Delete what you don't use

Weak: the first test in the old class was there twice, once in comments. Nobody could tell which one was right. The build now stops on code in comments.

## Comments

Good names come first. A comment is for what the code can't say: a reason, a trap, or a strange answer of the API.

- A comment has at most 2 lines of 120 characters. The header above a class may have 5.
- It says why, not what.
- No history, no names, no dates, no code in comments, no notes for later.

Weak: `// specify the status`, next to `queryParam("status", "available")`. The code already says so.

Better, from `Ids`: `// Above 2^53 many JSON tools round a number, and the API would then answer with a different id.` Without this comment, somebody would "simplify" the limit one day.

## Rules that the build checks

Run all of them with `.\mvnw.cmd verify`, or without the tests: `.\mvnw.cmd verify -DskipTests`. A broken rule stops the build.

| Rule | Checked by |
| --- | --- |
| The format of the code. Fix it with `.\mvnw.cmd spotless:apply` | Spotless |
| No line above 120 characters | Checkstyle |
| Comments: at most 2 lines, headers 5, no code in comments, no notes for later | Checkstyle |
| No `Thread.sleep`, no `printStackTrace`, no empty or too general `catch` | Checkstyle |
| Methods up to 30 lines, 5 parameters and 8 paths | Checkstyle |
| No unused imports or variables, no numbers without a name in the main code | Checkstyle |
| No compiler warnings | the compiler, with `-Xlint:all` |

The rules are in [`config/checkstyle.xml`](../config/checkstyle.xml). Try it: write a comment with three lines and run the check.
