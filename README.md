# ArtVault - Digital Art Gallery (Task 3)

Full stack: **Android (Java)** app + **Node.js / Express / SQLite** backend.

## 1. Run the backend (port 3000)
```
cd backend
npm install
npm start
```
Test: open http://localhost:3000/api/artworks (7 sample artworks are seeded automatically).
Uploaded images are saved in `backend/uploads/`.

## 2. Run the Android app
1. Open the `android` folder in **Android Studio** (Hedgehog or newer, JDK 17) and let Gradle sync.
2. Emulator: nothing to change (`10.0.2.2` = your PC).
   Real phone: set your PC's Wi-Fi IP in `ApiClient.java` -> `BASE_URL = "http://192.168.x.x:3000/"` (same Wi-Fi, allow port 3000 in the firewall).
3. Run the app.

## API
| Method | URL | What it does |
|---|---|---|
| GET | /api/artworks?category=&q=&saved=1 | list / search / filter |
| GET | /api/artworks/:id | one artwork |
| POST | /api/artworks (multipart: title, artist, category, description, image) | upload |
| POST | /api/artworks/:id/like | like |
| POST | /api/artworks/:id/save | toggle save |

## Screens
Explore (grid + search + category chips) -> Artwork Detail (like, save, contact artist) -> Upload.
Saved = bottom tab. Profile tab is a placeholder.
Note: no login - "saved" is shared on the server (kept simple for the internship task).
