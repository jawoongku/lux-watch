# Watch4 Muse Companion

The `watch4-muse` branch keeps the original Lux app and face available and adds an optional clock-free **Muse Companion** watch face. The optimized diagnostic APK uses a separate Android package so it can be installed next to the upstream APK and paired independently.

- Select Muse Companion from the system watch-face picker.
- The central avatar is the tap target; single tap begins a voice message, double tap requests a realtime call, just like Lux.
- With Always On Display enabled, the face renders a dim, still avatar in ambient mode with a small pixel shift. The system can show its own status icons and disable the screen under power-saving conditions.
- Settings → Messages from Muse keeps the connection active and retries disconnected sessions; it costs more battery.
- Settings → Get my avatar requests the account's own clips through the supported Muse command. No private clips, credentials, or account-specific files are committed to this repository.

## Realtime call diagnostics

The branch matches the current documented SDK voice-start message (without a legacy device class), avoids opening the microphone before call admission, bounds the Noise handshake, and exposes HTTP errors. See the upstream [voice-call 404 issue](https://github.com/meta/muse-gadget-sdk/issues/310). The branch does not bypass a server-side refusal.

The original upstream application and regular Lux watch face remain independently selectable.
