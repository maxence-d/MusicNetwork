# MusicNetwork

## Backing up the DB

### Database
* If needed, create a "mn_jpn" database.
* Create a user admin:admin

### Table
* Start MusicNetwork once with "reset" TRUE, to drop and create all tables. Set it back to False afterwards.

### Package
`mvn package -Dmaven.test.skip`