Car Tracker - Quick info
--------------------------------
This minimal Android project listens for incoming SMS with the exact body:
    location?

When such an SMS is received, it starts a foreground service that fetches a single high-accuracy
GPS fix and replies to the sender with:
    a) Google maps link
    b) accuracy up to X meters
    c) speed in km/h
    d) timestamp in format: 25 Oct 2025 at 1430 hours

IMPORTANT NOTES / LIMITATIONS:
- This app requests sensitive permissions (RECEIVE_SMS, SEND_SMS, ACCESS_FINE_LOCATION).
  Google Play restricts apps that request SMS permissions unless they meet strict policies.
  For personal testing, install the APK via sideloading (ADB or direct install) on your own device.
- On Android 8+ the service runs as a foreground service while fetching location.
- SMS sending/receiving behaviour may vary by OEM/carrier and Android version.
- This project is provided as-is for your personal testing on your own phone in your vehicle.
