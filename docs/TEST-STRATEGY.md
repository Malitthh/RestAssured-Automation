# Test strategy

## Who uses the API

- **A shop worker** adds pets, changes them and marks them as sold.
- **A customer** looks for a pet and orders it, through an app or a website.
- **A developer** builds that app and trusts the API documentation.
- **The owner** wants nobody else to change the stock or read a password.

## Risks

We test what would hurt these people. Every test names its risk as a TestNG group, so `-Dgroups=R3-order` runs the tests of one risk.

| Risk | What could go wrong | How bad | Test class | Tests |
| --- | --- | --- | --- | --- |
| R1-stock | A pet is stored with other details than the worker typed | High: the shop sells from wrong data | `PetTest` | 7 |
| R2-sale | A sold pet is still offered, or a pet for sale can't be found | High: angry customers, lost sales | `FindByStatusTest` | 3 |
| R3-order | An order gets lost, changed or makes no sense | Very high: money | `OrderTest` | 7 |
| R4-user | The details of a user get lost or mixed up | Medium: can be repaired by hand | `UserTest` | 3 |
| R5-access | A stranger gets in or reads private data | Very high: private data and stock | `AccessTest` | 4 |
| R6-contract | A field gets another name or type | High: every app breaks at once | `ContractTest` | 4 |
| R7-errors | A wrong request crashes the server or gets a wrong answer | Medium: developers lose hours | `WrongRequestTest` | 8 |

The total is 36. A row of test data counts as one test.

## Techniques, with an example from this repo

- **State changes.** A pet goes from pending to sold. `FindByStatusTest.soldPetChangesList` checks that it appears in the new list and also that it leaves the old one.
- **Boundary values.** `OrderTest` orders 1 and 2147483647 pets, the smallest and the largest quantity, and then 0 and -1, just outside.
- **Equivalence classes.** `pet-store.json` has four kinds of pets: with one picture, with several tags, with a name in Sinhala letters, and with only the required fields.
- **Contract checks.** `ContractTest` compares the answers with a JSON schema. The schema also refuses unknown fields, so a renamed field can't slip through.
- **Compare the whole object.** `PetTest.petCanBeUpdatedWithAForm` changes two fields and compares the complete pet. That finds a field that was lost on the way.
- **Negative tests.** Each test in `WrongRequestTest` breaks one rule only, so a failure has one possible reason.

## How we deal with a shared, live API

- Every test makes its own data with a random id, and deletes it at the end. We never check data that somebody else made.
- The Petstore runs on several servers. A new pet can be missing for a moment, so the tests ask again until it is there, for 30 seconds at most.
- A 502, 503 or 504 comes from the network in front of the API, so the request is sent again. Every other wrong answer fails the test.

## What we don't test, and why

- **Speed and load:** the server belongs to somebody else. Never send load to an API that isn't yours.
- **`findByTags`:** the documentation calls it deprecated. It is step 5 of the learning path.
- **`createWithArray` and `createWithList`:** they do the same as `POST /user`, with a list.
- **Picture upload:** the API doesn't keep the picture, so there is nothing to check but the answer. It is step 3 of the learning path.

## Known issues

The test says what should happen and has the mark `@KnownIssue`. While the fault is there, the test is reported as skipped. When the fault is fixed, the test fails and tells us to remove the mark. "Expected" comes from the [API documentation](https://petstore.swagger.io) unless it says something else.

**KI-1: A search for a status that doesn't exist is accepted.** `FindByStatusTest.unknownStatusIsRefused`
`GET /pet/findByStatus?status=nonsense`. Expected: 400. Actual: 200 with an empty list. A typing mistake looks like "no pets for sale".

**KI-2: An order for zero or fewer pets is accepted.** `OrderTest.impossibleQuantityIsRefused`
`POST /store/order` with a quantity of 0 or -1. Expected: 400, invalid order. Actual: 200, and the order is stored.

**KI-3: Every password is right.** `AccessTest.wrongPasswordIsRefused`
`GET /user/login` with a wrong password. Expected: 400. Actual: 200 and a session.

**KI-4: Anybody can read a password.** `AccessTest.passwordIsNotReadable`
`GET /user/{username}`. Expected, as in every safe system: no password in the answer. Actual: the password, in plain text.

**KI-5: A stranger can delete a pet.** `AccessTest.strangerCannotDeleteAPet`
`DELETE /pet/{petId}` without a token. The documentation asks for one. Expected: 401. Actual: 200, and the pet is gone.

**KI-6: Text as an id crashes the server.** `WrongRequestTest.textAsIdIsRefused`
`POST /pet` with `"id": "abc"`. Expected: 400, because the caller made the mistake. Actual: 500, "something bad happened".

**KI-7: A wrong id in the address gives the wrong error.** `WrongRequestTest.wrongIdInTheAddressIsRefused`
`GET /pet/abc`. Expected: 400. Actual: 404, and the message shows a Java exception from inside the server.

**KI-8: A pet without a name is accepted.** `WrongRequestTest.petWithoutANameIsRefused`
`POST /pet` without `name`, which the documentation calls required. Expected: 405. Actual: 200, and the pet is stored.

**KI-9: An update creates a pet that didn't exist.** `WrongRequestTest.unknownPetCannotBeUpdated`
`PUT /pet` with an unknown id. Expected: 404. Actual: 200, and there is a new pet.

## When are we done

A change can be merged when `mvnw verify` passes: no failed test, no code rule broken, and every skipped test is a known issue from the list above. The same command runs on GitHub for each pull request.
