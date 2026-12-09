# Cinemo

**Your Entertainment Universe**

Cinemo is an Android app focused only on Movies, Series, and Anime. Sports and Live TV are intentionally excluded.

## Implemented in the current foundation
- Kotlin + Jetpack Compose Android app scaffold
- Dark home screen with Home, Movies, Series, Anime and Profile navigation
- TMDB Retrofit client and repository
- Trending movie and TV catalogs
- Movie and TV discovery/search/detail API methods
- Anime discovery using animation genre + Japanese original language
- Poster/backdrop URL mapping
- Content-source registry for the services identified in the inspected APK

## Content-source integration status
TMDB is the working metadata/catalog integration once a read token is configured. MovieBox, MLBD, Bioscope, Vidnest, Vixsrc, Flaxfer, Cinefreak, 4KHDHub, Movie Sources and TMDB Stream resolver are registered as source adapters to integrate next. Some of those services had no reliable base URL or request/response schema recoverable from the compiled APK, so they are not falsely marked as operational. BanglaSub is tracked as a subtitle-only service.

TMDB provides metadata and artwork, not playable video streams. The player and stream playback are intentionally deferred to the next milestone (Media3/ExoPlayer first, VLC fallback after testing).

## TMDB setup
See [TMDB_SETUP.md](TMDB_SETUP.md). Do not commit API credentials. A token embedded in a distributed APK can still be extracted; for production, use a small backend proxy if the token must remain private.

## Build
The GitHub Actions workflow is configured to build a debug APK on pushes to the main branch and upload it as an artifact. Open the repository's Actions tab to check the build result and download the artifact.

## Important
Use only content sources and streams you are authorized to access. Review each provider's API terms, availability, and response schema before enabling it. Review TMDB's current terms and attribution requirements before public release or monetization.
