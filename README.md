# Adventure Book REST API
## Build & Run

Use Maven to build and run the application:
```bash
mvn clean install
mvn test
mvn spring-boot:run
```

# The Adventure Book will start at http://localhost:8080

### AVAILABLE API Endpoints IN THE APP
##### Retrieve all books or filter them using query parameters
http://localhost:8080/adventureBook/getAll
http://localhost:8080/adventureBook/getAll?adventureBookTitle=...&&adventureBookAuthor=...&&adventureBookDifficulty=....&&adventureBookCategory=....
# Optional parameters:
# adventureBookTitle
# adventureBookAuthor
# adventureBookDifficulty
# adventureBookCategory

# Get Adventure book details or Add/remove categories for an adventure book.
http://localhost:8080/adventureBook/title?adventureBookTitle=...
{
"addCategory" : ["A", "B"],
"deleteCategory" : ["B"]
}

# Authenticate a player
http://localhost:8080/adventureBook/auth?adventureBookPlayerId=adventureBookPlayer&adventureBookPlayerPw=adventureBook
# Reading an Adventure book
http://localhost:8080/adventureBook/read?adventureBookTitle
http://localhost:8080/adventureBook/read?adventureBookTitle=...&&adventureBookSectionId=...&&adventureBookOption=....

# Add a new Adventure book
http://localhost:8080/adventureBook/add
{
"adventuroBook": {
"title": "Pirates of the Jade Sea",
"author": "Marina Blackwood",
"difficulty": "MEDIUM",
"type": "",
"sections": [
{
"id": 1,
"text": "The salty breeze carries the cries of distant gulls as your ship sails across the shimmering Jade Sea.",
"type": "BEGIN",
"options": [
{
"description": "Take the helm and steer toward the Isle of Serpents",
"gotoId": 666
},
{
"description": "Interrogate the captured pirate in the brig",
"gotoId": 999
}
]
},
{
"id": 20,
"text": "The captured pirate snarls but whispers about a secret cove.",
"type": "NODE",
"options": [
{
"description": "Threaten him for more information",
"gotoId": 200
},
{
"description": "Leave him and return to the deck",
"gotoId": 1
}
]
}
]
}
}