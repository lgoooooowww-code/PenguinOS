# Video, free cinema and VPN entry gate

This branch adds an experimental entry gate and in-app web viewing.

## VPN entry
- Opens the installed SpeedTop Android app using package id `io.speedtop.app`; if absent, opens its Google Play listing.
- After returning, the user taps the check button.
- The check detects whether Android reports an active VPN transport.
- Android does not expose a public API for this app to prove that the active VPN belongs specifically to SpeedTop. Therefore another active VPN can also satisfy the gate.
- Server selection remains inside SpeedTop; PenguinOS does not control its server list or guarantee three selectable locations.
- This is an app entry gate, not a system-wide kill switch. It does not route PenguinOS traffic itself.

## In-app video
- YouTube, Twitch, VK Video and RuTube load in Android WebView inside PenguinOS.
- Legal free cinema links include ARD Mediathek, ZDF, ARTE, Joyn, Pluto TV, Netzkino and Rakuten TV.
- Providers may restrict playback in embedded WebViews, require login, use DRM, or limit content by region. PenguinOS does not bypass those restrictions.
- Some services may require opening their official app/browser if they do not support WebView playback.

## Security
- No VPN credentials, server keys, or traffic are handled by PenguinOS.
- No TLS certificate errors are ignored.
- SpeedTop privacy claims are provider statements and have not been independently audited by this project.
