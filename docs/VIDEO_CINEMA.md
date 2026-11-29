# PenguinOS Video and Free Russian-Language Cinema

## Video platforms
- YouTube (mobile web experience)
- Twitch
- VK Video
- RuTube

Provider pages are displayed inside the PenguinOS video area using Android WebView. Provider accounts, playback, ads, DRM, regional availability and subscriptions remain controlled by each provider. No access restrictions are bypassed.

## Free Russian-language cinema sources
The Cinema tab curates official/legal sources that offer free Russian-language content:
- Mosfilm official channel
- Smotrim
- Star Media official channel
- Lenfilm official channel
- VK Video and RuTube free catalogs

A source being free does not mean every title is free. Catalogs, language tracks, registration, advertising and country availability can change. Users should check the title's audio/subtitle options and the rights/source before watching.

## UI and loading improvements
- Consistent PenguinOS black/purple styling for tabs, provider cards and the in-app header.
- Animated transitions between Video and Cinema sections.
- Mobile YouTube entry point and standard WebView caching (LOAD_DEFAULT), DOM storage and media settings.
- No forced desktop mode or user-agent spoofing.

## Limitations
WebView cannot make a provider's servers or the user's network faster. YouTube startup can still depend on network quality, WebView/Android System WebView version, ads, account state, codecs and provider-side changes. This is a polished in-app web experience, not a native YouTube SDK player.
