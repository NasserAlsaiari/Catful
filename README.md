# Catful

REST API that matches lost cats to found cats, even when they're described differently.

**Live demo:** https://catful.onrender.com/swagger-ui/index.html

The demo runs on a free server, so it may take a minute or two to load the first time.

Built with Java, Spring Boot, PostgreSQL, Docker, Spring AI, and the Gemini API.

## How it works

When a cat is added:

1. Gemini reads the description and returns the color, breed, markings, and collar. Each one has to be from a fixed list, so "ginger" and "orange" both become `ORANGE`
2. Nominatim (OpenStreetMap) converts the address to latitude and longitude
3. The cat is saved in PostgreSQL

If Gemini or Nominatim fails, the cat is still saved, and whatever is missing scores 0.5 later.

When matches are requested:

1. All found cats are loaded from the database
2. Each one is scored against the lost cat
3. A priority queue sorts them and the top 10 are returned

Gemini and Nominatim are only called when a cat is added or updated. Matching doesn't call any APIs, so it's fast and the same two cats always get the same score.

## Scoring

Each found cat is compared to the lost cat on 7 attributes. Each one is scored from 0 to 1, and the average is the final score out of 100.

- Location: calculates the miles between the two cats. 0 miles is 1, dropping evenly to 0 at 15 miles
- Last seen: calculates the days between the two dates. Same day is 1, dropping evenly to 0 at 50 days
- Age: calculates the difference in years. Same age is 1, dropping evenly to 0 at 10 years
- Markings: number of shared markings / number of markings on whichever cat has more
- Color, breed, name: 1 if they match, 0 if they don't

If either cat is missing an attribute, it scores 0.5. Skipping missing attributes made cats with barely any info score higher than the actual match.

If the cat was found more than 2 days before the lost cat was last seen, the final score is 0. The 2 days allow for people getting the date wrong.

## Accuracy

`AccuracyTest.java` adds 30 made-up pairs of lost and found cats and checks where the right match ranks. The correct cat came first in 28 of 30.

To run it, start the app, then run `java AccuracyTest.java`.

## Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| POST | `/catcentral/cats` | Add a lost or found cat |
| GET | `/catcentral/cats/lostcats` | Get all lost cats |
| GET | `/catcentral/cats/foundcats` | Get all found cats |
| GET | `/catcentral/cats/{id}/matches` | Get the top 10 matches for a lost cat |
| PATCH | `/catcentral/cats/{id}` | Update a cat. Only the fields you send change |
| DELETE | `/catcentral/cats/{id}` | Delete a cat |

Example POST body:

```json
{
  "catType": "LOST",
  "name": "Luna",
  "age": 4,
  "lastSeen": "2026-12-10",
  "lastLocation": "Sterling, VA",
  "description": "black cat with white paws and a torn ear"
}
```

`catType` is `LOST` or `FOUND`.

## Setup

Requires Java 25, PostgreSQL, and a Gemini API key.

1. Create a database called `catful`
2. Set `GEMINI_API_KEY` and `DB_PASSWORD` as environment variables
3. Run `./mvnw spring-boot:run`

Sample cats are added the first time it runs.

Tests: `./mvnw test -Dtest=CatScorerTest`

Location data © OpenStreetMap contributors
