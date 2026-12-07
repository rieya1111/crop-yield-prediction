Crop Yield Advisor

An Android app that helps farmers decide what to grow and how much to expect. The app collects soil, season and farm details, sends them to a machine learning backend, and shows the prediction on screen. It also shows live weather for any place in India.

Features
Crop Recommendation: enter soil nutrients (N, P, K), temperature, humidity, pH and rainfall to get a recommended crop.
Yield Prediction: choose crop, season and state, then enter area, annual rainfall, fertilizer and pesticide use to get a predicted yield.
Weather: search any city or village in India and see current temperature and humidity (Open-Meteo API, no API key needed).
Login / Register screens: basic UI flow (see Limitations).
Home dashboard: cards for Soil Moisture, Government Schemes, Market Prices and Farm Advisory are placeholders for upcoming modules.
How it works
Android app (Java)  --HTTP/JSON-->  Flask ML server  -->  trained model  -->  prediction
Screen	Endpoint	Input	Output
Crop Recommendation	POST /predict	N, P, K, temperature, humidity, pH, rainfall	recommended_crop
Yield Prediction	POST /predict_yield	Crop, Season, State, Area, Annual_Rainfall, Fertilizer, Pesticide	predicted_yield

Weather is fetched directly from the Open-Meteo geocoding and forecast APIs.

Tech stack
Android (Java), min SDK 24, Material Components, ConstraintLayout
HttpURLConnection with background threads for networking
org.json for request/response handling
Open-Meteo API for weather
Python Flask backend serving the ML models (see the backend section below)
Project structure
app/src/main/java/com/example/cropyieldadvisor/
├── LoginActivity.java
├── RegisterActivity.java
├── MainActivity.java      # home dashboard
├── CropActivity.java      # crop recommendation
├── YieldActivity.java     # yield prediction
└── WeatherActivity.java   # live weather
How to run
Clone the repo and open it in Android Studio.
Start the Flask backend on your laptop (see below).
In CropActivity.java and YieldActivity.java, set API_URL to your laptop's IP address (run ipconfig and use the IPv4 address).
Connect the phone and laptop to the same Wi-Fi network.
Run the app on a device or emulator.

The emulator cannot reach localhost; use 10.0.2.2 instead of your laptop IP when running on the emulator.

Backend

(Add this section: link or folder for your Flask server, the model files, and the datasets used. Mention which algorithm you used for each model and its accuracy.)

Limitations and future work
Login and registration currently only validate that fields are not empty; there is no real authentication or database yet.
The backend URL is hardcoded and uses plain HTTP, so it only works on a local network.
Soil Moisture, Government Schemes, Market Prices and Farm Advisory modules are not built yet.
Planned: deploy the backend to the cloud, add real user accounts, add IoT soil-moisture sensor integration.
Author

