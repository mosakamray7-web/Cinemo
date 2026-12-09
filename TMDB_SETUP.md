# TMDB setup

Create a TMDB API Read Access Token in your TMDB account settings. Do not paste the token into source files or commit it to GitHub.

For a local Android Studio build, add this line to the ignored root-level `local.properties` file:

```properties
TMDB_READ_ACCESS_TOKEN=YOUR_TMDB_READ_ACCESS_TOKEN
```

The app sends the token as an Authorization Bearer header. Without a token, catalog calls will not authenticate.

TMDB supplies metadata, posters, backdrops, search, and discovery—not movie/video stream URLs. The app must display TMDB attribution and follow TMDB's current terms. Check commercial-use requirements before monetizing Cinemo.
