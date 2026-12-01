# BitBeat ECG

Android app for a live single-lead ECG from an **ESP32-S3** and an **AD8232** sensor.
The phone shows the ECG in real time, detects every heartbeat, calculates the heart rate,
warns when an electrode is disconnected and identifies the heart rhythm.

> **Educational project. Tested only with a patient simulator (Fluke ProSim 8).**
> This is not a medical device and it does not give a medical diagnosis.

## How it works

```text
ProSim 8 → AD8232 → ESP32-S3 (12-bit ADC, 250 Hz) → Wi-Fi access point + WebSocket → Android app
```

- The ESP32-S3 only reads and sends the signal: one WebSocket text message per sample,
  `t_ms,adc,lo_plus,lo_minus`, at `ws://192.168.4.1:81` (Wi-Fi `BITBEAT_ECG`).
- **All the processing happens on the phone.** There is no server and no internet: the health data never leaves the phone.

## Features

- **Live ECG** chart (5 s sweep, ADC counts) with a dot and a beep on every detected beat.
- **Heart rate** from the ESP32 timestamps (mean of the last 6 RR intervals) with
  bradycardia / normal / tachycardia labels.
- **Signal quality:** lead-off warning (LO+ / LO−), 5 s wait after the electrodes are reconnected,
  gap and saturation detection.
- **Rhythm analysis** every 5 s on the last 10 s of clean signal: normal sinus rhythm, sinus bradycardia
  and tachycardia, sinus arrhythmia, SVT, paroxysmal tachycardia, atrial fibrillation, atrial flutter,
  missed beat, PVCs (isolated, couplets, multifocal, bigeminy, trigeminy), ventricular tachycardia,
  chaotic rhythm (VF), asystole and bundle branch block.
- **"About this rhythm"** learning cards: definition, ECG features and treatment for 27 rhythms.

## Validation

| Test | Result |
|---|---|
| Data transport on the phone | 250–253 samples/s, 0 gaps, 0 invalid messages |
| Kotlin analyzer vs. Python reference | **270/270 windows identical** |
| Correct rhythm windows (24 real ProSim recordings) | **268/270** |
| Live heart rate | Correct for every organised rhythm from 30 to 242 bpm |

## Tech

Kotlin · Jetpack Compose · OkHttp · Android 8.0+ (API 26) · ESP32-S3-N16R8 · AD8232 · PlatformIO

## Team

| Member | GitHub | Role |
|---|---|---|
| Rommel | [@RoyalMejia90](https://github.com/RoyalMejia90) | Android app: signal processing, rhythm analysis, validation and documentation |
| Emilia | [@emiliaveronica14-ia](https://github.com/emiliaveronica14-ia) | ESP32-S3 firmware: 250 Hz acquisition, Wi-Fi + WebSocket, v1 protocol, recording tools |
| Natasha | [@natashaipiales7-afk](https://github.com/natashaipiales7-afk) | Hardware: AD8232 and ESP32 assembly, electrodes and ProSim 8 tests |

## Safety

This prototype is not isolated or certified. Use it only with a patient simulator.
Do not connect a person to it.

## Credits

Font: [Space Grotesk](https://github.com/floriankarsten/space-grotesk) (SIL Open Font License 1.1, see `SpaceGrotesk_OFL.txt`).
