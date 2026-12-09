# TMDB setup

Create a TMDB API Read Access Token in your TMDB account settings. Do not paste the token into source files or commit it to GitHub.

## For a local Android Studio build
Add this line to the ignored root-level `local.properties` file:

```properties
TMDB_READ_ACCESS_TOKEN=YOUR_TMDB_READ_ACCESS_TOKEN
```

## For the GitHub Actions APK build
In the Cinemo repository, open **Settings → Secrets and variables → Actions → New repository secret**. Set the name to `TMDB_READ_ACCESS_TOKEN` and paste the TMDB API Read Access Token as the value. The workflow reads this secret during the build.

The app sends the token as an Authorization Bearer header. Without a token, catalog calls will not authenticate. A token embedded in a distributed APK can still be extracted, so use a backend proxy if it must remain private.

## TMDB limits and attribution
TMDB provides metadata, posters, backdrops, search, and discovery—not movie/video stream URLs. Add the official approved TMDB logo and this notice in the app's About/Credits section:

"This product uses the TMDB API but is not endorsed or certified by TMDB."

TMDB's free API use is for non-commercial purposes with attribution. If Cinemo is intended to generate revenue, obtain the appropriate commercial permission from TMDB before release.
