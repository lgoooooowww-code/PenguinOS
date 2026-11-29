# PenguinOS Video and Cinema

This is the first UI prototype for the Video area.

## Video platforms
- YouTube
- Twitch
- VK Video
- RuTube

Each entry opens the provider's official website or installed app using Android ACTION_VIEW. Playback remains within the provider, so its account, regional, subscription, advertising, and content restrictions remain in effect.

## Cinema
The Cinema tab currently links to official services:
- Kinopoisk
- IVI
- Okko
- Wink

This prototype does not aggregate catalogs, scrape provider content, bypass subscriptions/DRM/ads, or embed third-party players. Availability depends on country and provider terms. A unified catalog or in-app playback would require supported official APIs/SDKs and separate technical/legal review.

## Status
- UI prototype added on branch `video-cinema`.
- Provider launch actions are wired.
- Android build validation is pending.
- No unified search, watch history, account linking, or in-app playback is implemented yet.
