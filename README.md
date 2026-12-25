![Banner](/assets/banner-dcf777.jpg)   
[![License Apache 2.0](https://img.shields.io/badge/license-Apache%20License%202.0-green.svg)](http://www.apache.org/licenses/LICENSE-2.0)
[![Java 11+](https://img.shields.io/badge/java-11%2b-green.svg)](https://bell-sw.com/pages/downloads/#jdk-21-lts)   
[![Arthur's Acres Animal Sanctuary — donate](assets/arthur_sanctuary_banner.png)](https://www.arthursacresanimalsanctuary.org/donate)

# Central European Time DCF77 Soundwave Generator

## Foreword

If you've ever owned a radio-controlled wrist watch, you probably know how convenient it is to have a device that always shows
the exact time without manual adjustment. These watches synchronize themselves with atomic time broadcasts, one of the
most well-known of which is [DCF77](https://en.wikipedia.org/wiki/DCF77), a longwave time signal transmitted from Germany on a frequency of 77.5 kHz.

Unfortunately, for those of us living in places like [Estonia](https://en.wikipedia.org/wiki/Estonia), the [DCF77](https://en.wikipedia.org/wiki/DCF77) signal tends to be very weak or unreliable due
to distance and geographical interference. That was exactly my experience after getting a radio-controlled clock. I
quickly realized that it wasn’t going to sync reliably with the official signal.

Since version 1.1.0, the application supports the following time-signal formats:

- __DCF77:__ German longwave time signal broadcast from Mainflingen, used mainly in Europe.
- __JJY:__ Japanese time signal transmitted from two locations, covering Japan and nearby regions.
- __WWVB:__ U.S. longwave time signal from Colorado, widely used in North America.
- __BPC:__ Chinese time signal transmitted from Shangqiu, covering China and surrounding areas.

![DCF77 Europe map](assets/Europe_DCF77_de.jpg)

I looked into existing mobile apps that claim to generate DCF77-compatible signals by simulating the time code
acoustically. While a few options were available, I found them limited in features or simply not very reliable in
practice. That’s when I decided to build my own solution.

This project is a Java-based desktop application that can generate a time signal similar to [DCF77](https://en.wikipedia.org/wiki/DCF77), intended to be
interpreted by radio-controlled clocks. Since 77.5 kHz is well beyond the capabilities of consumer-grade sound cards,
the application uses an alternative approach: it generates an audio signal at a multiple of the original frequency,
leveraging harmonics to simulate the real [DCF77](https://en.wikipedia.org/wiki/DCF77) broadcast. This way, the wrist watch's receiver may still lock on to the
signal if placed near the audio source (like headphones or a speaker).

![Headphones as an antenna](assets/dcf77_application_in_action.jpg)

The result is a handy, free desktop utility that lets you synchronize your radio-controlled wrist watch without needing
a
strong over-the-air signal—particularly useful if you live in a region with
poor [DCF77](https://en.wikipedia.org/wiki/DCF77) reception or want to test clock
synchronization indoors.

## Application

![Application look](assets/applook.png)

The application is written in [Java](https://en.wikipedia.org/wiki/Java_%28programming_language%29) and
requires [Java 11](https://bell-sw.com/pages/downloads/#jdk-21-lts) or later to be installed on your computer. For
convenience,
there are also build versions that come bundled with a compatible Java runtime, so you don't have to install Java
separately if you don’t want to.

| OS                                             | Download link                                                                                                                                               | 
|------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------|
| ![Windows](assets/icons/win64x64.png)          | __[Archive with JRE for Windows amd64](https://github.com/raydac/dcf77-soundwave/releases/download/1.2.1/dcf77-soundwave-app-1.2.1-windows-jdk-amd64.zip)__ |
| ![Windows](assets/icons/win64x64.png)          | __[Archive without JRE for Windows](https://github.com/raydac/dcf77-soundwave/releases/download/1.2.1/dcf77-soundwave-app-1.2.1.exe)__                      |
| ![macOS](assets/icons/macos64x64.png)          | __[Archive with JRE for macOS amd64](https://github.com/raydac/dcf77-soundwave/releases/download/1.2.1/dcf77-soundwave-app-1.2.1-macos-jdk-amd64.zip)__     |
| ![macOS Arm64](assets/icons/macosarm64x64.png) | __[Archive with JRE for macOS arm64](https://github.com/raydac/dcf77-soundwave/releases/download/1.2.1/dcf77-soundwave-app-1.2.1-macos-jdk-aarch64.zip)__   |
| ![macOS](assets/icons/macos64x64.png)          | __[DMG package for macOS (no JRE)](https://github.com/raydac/dcf77-soundwave/releases/download/1.2.1/dcf77-soundwave-app_1.2.1.dmg)__                       |
| ![Linux](assets/icons/linux64x64.png)          | __[Archive with JRE for Linux amd64](https://github.com/raydac/dcf77-soundwave/releases/download/1.2.1/dcf77-soundwave-app-1.2.1-linux-jdk-amd64.tar.gz)__  |
| ![Linux](assets/icons/appimage64x64.png)       | __[AppImage for Linux amd64](https://github.com/raydac/dcf77-soundwave/releases/download/1.2.1/dcf77-soundwave-app-1.2.1-x86_64.AppImage)__                 |
| ![Java](assets/icons/java64x64.png)            | __[Cross-platform JAR file](https://github.com/raydac/dcf77-soundwave/releases/download/1.2.1/dcf77-soundwave-app-1.2.1.jar)__                              | 

__[Full set of latest pre-built applications](https://github.com/raydac/dcf77-soundwave/releases/latest)__

If you are building it yourself from source, you will need to have [Apache Maven](https://maven.apache.org/)
and [JDK 11+](https://bell-sw.com/pages/downloads/#jdk-21-lts) installed. In this case, the command line to build the
distributions will be:

- just to build the project

  ```bash
    mvn clean install
  ```

- build with distribution packages (bundled JRE, installers, etc.)

  ```bash
    mvn clean install -Ppublish,appimage
  ```

It runs as a standard desktop GUI application, offering a user-friendly interface where you can select key parameters
for signal generation. These include:

- __Signal waveform__ – This affects the harmonic profile and can influence how well your wrist watch picks up the generated
  signal. 
- __Carrier frequency__ – The audio carrier offered for the selected mode (a harmonic-related choice so the watch
  receiver can lock).
- __Sample rate__ – The audio output's sampling frequency, which impacts the fidelity and quality of the harmonics.

![GUI elements](assets/gui_elements.png)

### Menus and other features

- __Mode__ — Switch between __DCF77__, __JJY__, __WWVB__, and __BPC__; each mode exposes its own carrier frequencies and
  uses the correct civil time zone for “live” time (unless you override it below).
- __Settings → Time sources__ — Use the __local__ clock or an __NTP__ pool/server. The selected NTP server sets the
  clock used for the display and the signal. The window title shows the active host and how far the local clock is
  from that server. Pick a reliable source for stable encoding.
- __Settings → Output device__ — Choose the audio output line used for playback. Open the submenu to refresh the list of
  mixers/devices.
- __Settings → DST__ — Where the protocol carries daylight-saving flags (__DCF77__, __WWVB__): __DST auto detect__
  follows zone rules, or turn auto off and __Force DST__ on/off for testing.
- __Settings → Show seconds__ — Show seconds on the time display. The choice is remembered between launches
  (`-Ddcf77.showSecondsValue`).
- __Settings → Set delta__ — Shift the signal start by a precise offset within __±1 second__. Positive values start
  later, negative values start earlier. The choice is remembered between launches (`-Ddcf77.deltaMs`).
- __Right-hand toggles__ (beside waveform / sample rate / carrier):
  - __Custom time__ (`[`): pick a fixed date and time for encoding instead of the live clock (useful for tests).
  - __UTC__: use the same clock instant but expressed in __UTC__ for display and minute boundaries (pairs with custom
    time if you need a fixed UTC moment).
  - __Time shift__ (➕/➖): apply a constant offset up to __±24 hours__ to the time used for encoding and for __File →
    Save as…__.
- __File → Save as…__ — Write a __WAV__ file of __1–60__ consecutive encoded minutes with the same waveform, carrier,
  sample rate, and time options as live playback.
- __Help__ — Opens the built-in HTML guide (also covers the time source, seconds, signal start offset, UTC, time
  shift, and custom time in more detail).
- __Help → About__ — Shows the __application version__ from the build (not a hard-coded string).

Press the __play__ button to start live generation and again to stop. While playing, some settings are locked until you
stop. For output routing you can use __Settings → Output device__ or your OS sound preferences.

More detail on optional time controls is in the in-app __Help__; the same topics are summarized in the repository under
`dcf77-soundwave-app/src/main/resources/help/help.html`.
