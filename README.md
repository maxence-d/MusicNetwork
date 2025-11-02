# MusicNetwork

## Design

### General principle

A simple data model would represent artists as having many albums (incuding singles...), and each album having many tracks. Tracks must belong to an album, if only for historical reasons.

![img](./media/1.svg)

This doesn't account for some corner cases:

* Albums can have different authors.
* Tracks can have different authors.
* Compilations aren't strictly authored by their artists.

![img](./media/2.svg)

Finally, users can create playlists, which are simply list of tracks.

![img](./media/3.svg)

All classes share common attributes: a name and a spotify ID. It makes sense to derive from a base class. Also, a track has tags (at least to identify listened tracks from new tracks), while the other classes have a counter of new tracks.

![img](./media/4.svg)

In practice, the Completable class only serve as optimisation to avoid computing the number of new items everytime an item is displayed. Instead, the upstream items to the Track must be updated when the Track tag changes.

## Generating diagrams
`java -jar gen-puml.jar ./src/main/ mn`
## Backing up the DB

### Database
* If needed, create a "mn_jpn" database.
* Create a user admin:admin

### Table
* Start MusicNetwork once with "reset" TRUE, to drop and create all tables. Set it back to False afterwards.

### Package
`mvn package -Dmaven.test.skip`


