
# MusicNetwork
<!-- START doctoc generated TOC please keep comment here to allow auto update -->
<!-- DON'T EDIT THIS SECTION, INSTEAD RE-RUN doctoc TO UPDATE -->
**Table of Contents**  *generated with [DocToc](https://github.com/thlorenz/doctoc)*

- [Design](#design)
  - [General principle](#general-principle)
    - [Basic Data Model](#basic-data-model)
    - [Database model](#database-model)
    - [Spotify API specifics](#spotify-api-specifics)
    - [Overall interaction](#overall-interaction)
      - [Load a track](#load-a-track)
      - [Load an album](#load-an-album)
      - [Load an artist](#load-an-artist)
- [Generating diagrams](#generating-diagrams)
- [Backing up the DB](#backing-up-the-db)
  - [Database](#database)
  - [Table](#table)
  - [Package](#package)

<!-- END doctoc generated TOC please keep comment here to allow auto update -->

## Design

### General principle

#### Basic Data Model

A simple data model would represent artists as having many albums (incuding singles...), and each album having many tracks. Tracks must belong to an album, if only for historical reasons.

![img](./media/1.svg)

This doesn't account for some corner cases:

- Albums can have different authors.
- Tracks can have different authors.
- Compilations aren't strictly authored by their artists.

![img](./media/2.svg)

Finally, users can create playlists, which are simply list of tracks.

![img](./media/3.svg)

All classes share common attributes: a name and a spotify ID. It makes sense to derive from a base class. Also, a track has tags (at least to identify listened tracks from new tracks), while the other classes have a counter of new tracks.

![img](./media/4.svg)

In practice, the Completable class only serve as optimisation to avoid computing the number of new items everytime an item is displayed. Instead, the upstream items to the Track must be updated when the Track tag changes.

#### Database model

The code relies on ORMLite to map Java classes to database object, as directly serializing Java objects is memory expensive, and having a database basically offers all features required to start with, such as queries, transationcs and so on. The database structure uses typical (?) tables to match e.g. all tracks related to an artist.

![img](./media/5.svg)

The Album table directly references Tracks, since album tracks do not change over time.

#### Spotify API specifics

The Spotify API can return full data or simplified data.

|Goal|Endpoint|Downstream Types|
|--|--|--|
|Get an artist information|/artists/{id}|-|
|Get list of SimplifiedAlbums for an Artist|/artists/{id}/albums|SimplifiedAlbum|
|Get an album information including tracks|/albums/{id}|Tracks|
|Get the TrackSimplified for an album|/albums/{id}/tracks|TracksSimplified|
|Get the tracks for a given playlist|/playlists/{playlist_id}|Tracks|

To interface with the Spotify API, a SpotifyService class provides the following:

- Conversion of Spotify objects into MN objects (e.g. Spotify Album into MN Album)
- Handling paging, e.g. paged tracks for a given albums.

The minimal process to get all tracks for a given Artist is therefore:

- Get the list of albums for the artist.
- Get the album information one by one.

#### Overall interaction

A Controller class handles the business logic and other glue code between the user requests (from the UI, e.g. "find all tracks for a given artist"), the SpotifyService wrapper, and the database (Model).

As mentioned previously, some corner cases require special handling: in particular, an Album or Track can relate to an artist not existing yet. A track can be loaded, but the album hasn't be loaded yet.

Album might have uncredited artists in the album'S Spotify json data. Therefore, albums must be linked to the artist found from the tracks one by one, rather than linking only based on the Spotify data.

##### Load a track

- Get or make the track in the model
- Link the track to all authoring artist
- Save a shorthand to authoring artists as string (to prevent querying the model when showing this information).

##### Load an album

- Get or make the album in the model
- Load all tracks
- Map all artists to the album

##### Load an artist

- Get or make the artist in the model
-

## Generating diagrams

`java -jar gen-puml.jar ./src/main/ mn`

## Backing up the DB

### Database

- If needed, create a "mn_jpn" database.
- Create a user admin:admin

### Table

- Start MusicNetwork once with "reset" TRUE, to drop and create all tables. Set it back to False afterwards.

### Package

`mvn package -Dmaven.test.skip`
