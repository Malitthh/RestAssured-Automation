# REST Assured Automation

A test framework for the API of the [Swagger Petstore](https://petstore.swagger.io), a demo pet shop. Apps and websites use an API like this to show the pets in stock, sell them and take orders. Nobody sees an API, but if it loses an order or lets a stranger in, every app on top of it is broken. These tests check what the API promises in its documentation.

You will practise planning tests from product risks, small API clients, JSON schemas, waiting for slow changes, known issues and code rules that a tool checks.

## What you need

| Tool | Check it with |
| --- | --- |
| [Java JDK 17 or newer](https://adoptium.net) | `java -version` |
| [Git](https://git-scm.com/downloads) | `git --version` |

You don't need to install Maven. The Maven wrapper in this project downloads it.

## Quick start

Windows PowerShell:

```powershell
git clone https://github.com/Malitthh/RestAssured-Automation.git
cd RestAssured-Automation
.\mvnw.cmd verify
start target\surefire-reports\emailable-report.html
```

macOS, Linux or Git Bash:

```bash
git clone https://github.com/Malitthh/RestAssured-Automation.git
cd RestAssured-Automation
./mvnw verify
```

Then open `target/surefire-reports/emailable-report.html` in your browser.

The first run takes a few minutes because it downloads the libraries. Later runs take about a minute. You should see:

```
Tests run: 36, Failures: 0, Errors: 0, Skipped: 10
BUILD SUCCESS
```

The 10 skipped tests are faults that the Petstore has today. They are listed as [known issues](docs/TEST-STRATEGY.md#known-issues).

## Walk the product first

Do this by hand once. Then you know what the tests do, and why. Open [petstore.swagger.io](https://petstore.swagger.io). To send a request, open it, press "Try it out", fill in the values and press Execute.

1. `POST /pet`: create a pet with a long number of your own as the id. Read the answer.
2. `GET /pet/{petId}`: read your pet back with that id.
3. `GET /pet/findByStatus`: is your pet in the list?
4. `GET /pet/{petId}` with an id that nobody uses. Which status code do you get?
5. `POST /store/order`: order your pet with a quantity of -5. What should happen, and what does happen?
6. `GET /user/login`: use any name and a wrong password. What does the API say?
7. `DELETE /pet/{petId}`: delete your pet. Did the API ask who you are?

In steps 5, 6 and 7 you found the known issues KI-2, KI-3 and KI-5.

## How it is laid out

```
src/main/java/petstore/       HOW to talk to the API
  api/         PetClient, OrderClient and UserClient: one method for each request
               Petstore: the address, the time limits and the waiting
               CleanUp: deletes what the tests made
  model/       Pet, Order and User, as they look in JSON
src/test/java/petstore/       WHAT is right
  tests/       one class per risk
  data/        makes pets, orders and users with ids that nobody else has
  report/      the known issues
src/test/resources/
  testdata/pet-store.json     the pets, one test for each
  schemas/                    the shape of the answers
config/checkstyle.xml         the code rules
docs/                         the test strategy and the code guide
```

A test calls a client, and the client only sends. The test decides what the right answer is.

## Daily commands

On macOS and Linux, use `./mvnw` in place of `.\mvnw.cmd`.

| I want to | Command |
| --- | --- |
| Run everything that GitHub runs | `.\mvnw.cmd verify` |
| Run only the tests | `.\mvnw.cmd test` |
| Run the 6 smoke tests | `.\mvnw.cmd test "-Dgroups=smoke"` |
| Run the tests of one risk | `.\mvnw.cmd test "-Dgroups=R3-order"` |
| Run one class | `.\mvnw.cmd test "-Dtest=PetTest"` |
| Run one test | `.\mvnw.cmd test "-Dtest=WrongRequestTest#brokenJsonIsRefused"` |
| Check only the code rules | `.\mvnw.cmd verify -DskipTests` |
| Fix the formatting | `.\mvnw.cmd spotless:apply` |

## Write your first test

A customer cancels an order and then presses the button again. Which bug could hide here? The API could say "done" twice, and the shop would pay the money back twice. Add this test to [`OrderTest.java`](src/test/java/petstore/tests/OrderTest.java), above the last `}`:

```java
    @Test(groups = Risk.ORDER, description = "An order can't be cancelled twice")
    public void orderCannotBeCancelledTwice() {
        Order order = OrderData.newOrder();
        orders.place(order).then().statusCode(200);
        petstore.waitUntil("the new order", () -> orders.get(order.id()), response -> response.statusCode() == 200);

        orders.delete(order.id()).then().statusCode(200);

        petstore.waitUntil(
                "404 for the second cancel", () -> orders.delete(order.id()), response -> response.statusCode() == 404);
    }
```

The three blocks are arrange, act and assert: prepare, do one thing, check. Run it:

```powershell
.\mvnw.cmd test "-Dtest=OrderTest#orderCannotBeCancelledTwice"
```

Now make it fail on purpose: change 404 to 410 and run it again. It gives up after 30 seconds and says what it was waiting for. A test that you never saw fail proves nothing. Then change it back, and run `.\mvnw.cmd verify`.

## Learning path

From easy to hard. Each one adds a check that isn't there yet.

1. **A new pet.** Add a pet with a very long name to `pet-store.json`. *Good looks like:* one new entry, no change in the code, and you can say which bug this pet could find.
2. **Two statuses at once.** `findByStatus` takes a list such as `available,sold`. *Good looks like:* a test with your own two pets that checks both are found, and that no pending pet is in the list.
3. **A picture for a pet.** Test `POST /pet/{petId}/uploadImage` with a small file. *Good looks like:* one new method in `PetClient`, and a check on more than the status code.
4. **The largest quantity plus one.** Order 2147483648 pets. `Order` can't hold that number, so how do you send it? *Good looks like:* a raw request as in `WrongRequestTest`, the right expected answer from the API docs, and a new known issue with a bug report if the API gets it wrong.
5. **Search by tag.** The docs call `findByTags` deprecated. *Good looks like:* you can explain whether it still needs a test, and the answer is in the strategy.
6. **Two users at once.** Two workers change the same pet at the same time. *Good looks like:* a new row in the risk table first, then a test that says who should win, or a reason why this API can't promise it.

## If something goes wrong

- **`java` is not found or `JAVA_HOME` is not set:** install the JDK, then open a new terminal.
- **`release version 17 not supported`:** your Java is older than 17. Check `java -version`.
- **`Condition ... didn't complete within 30 seconds`:** the Petstore is slow or down. Open [petstore.swagger.io](https://petstore.swagger.io) in a browser, wait a few minutes and run again.
- **502, 503 or 504 answers:** the Petstore is a free service and is busy at times. The tests try again for 30 seconds before they give up.
- **`KI-... looks fixed`:** the Petstore repaired a known fault. Remove `@KnownIssue` from that test and the entry from the strategy.
- **`format violations`:** run `.\mvnw.cmd spotless:apply`.

## Read more

- [Test strategy](docs/TEST-STRATEGY.md): the risks, the techniques and the known issues
- [Code guide](docs/CODE-GUIDE.md): the principles, the rules, and weak code made better
- [REST Assured usage guide](https://github.com/rest-assured/rest-assured/wiki/Usage) and [Petstore API](https://petstore.swagger.io)
- [TestNG](https://testng.org), [AssertJ](https://assertj.github.io/doc/), [Awaitility](https://github.com/awaitility/awaitility/wiki/Usage) and [JSON Schema](https://json-schema.org/learn/getting-started-step-by-step)

## Contributing

Pull requests are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) first. For a question or a problem, open an [issue](https://github.com/Malitthh/RestAssured-Automation/issues).
