# Diceritain

Diceritain is an Android application built with Kotlin that lets users share and discover stories using the Dicoding Story API.
It follows the MVVM architecture and showcases modern Android development with Coroutines, DataStore, Paging 3, Room, and
Google Maps. Users can register, log in, upload new stories with photos and optional location, browse a feed with offline
support, explore story locations on a map, switch themes and languages, and even view recent posts from a home screen widget.

## Features

- 👤 Register and log in to the Dicoding Story API
- 📰 Browse an endless timeline of community stories with offline caching
- 🔎 View full details for each story, including location information
- 📷 Upload stories with photos from the camera or gallery and optional location
- 🗺️ Explore story locations on an interactive map and switch map types
- ⚙️ Toggle dark mode and switch between multiple languages (English, Indonesian, Korean, Japanese, Chinese)
- 🏠 Home screen widget displaying recent stories

## Tech Stack

- **Language**: Kotlin
- **Architecture**: MVVM (Model-View-ViewModel)
- **Asynchronous**: Coroutines, LiveData
- **Networking**: Retrofit, OkHttp, Dicoding Story API
- **Persistence**: DataStore for session & preferences, Room for offline caching
- **Paging**: Paging 3 with RemoteMediator
- **Maps & Location**: Google Maps, Play Services Location, Geocoder
- **UI Components**: RecyclerView, View Binding, Material Components, AppWidget
- **Image Loading**: Glide

## Screenshot
<details><summary><b>Light Mode Screenshot</b></summary>
<br>
  <table>
    <tr>
      <th>Login Page</th>
      <th>Register Page</th>
      <th>Home Page</th>
    </tr>
    <tr>
      <td><img src="https://github.com/user-attachments/assets/6066768d-0a61-4562-8f8d-7e9c50975eab" width="300" alt="Login Page" /></td>
      <td><img src="https://github.com/user-attachments/assets/abfcdb56-1ba6-4236-b8f0-b44f5e56755f" width="300" alt="Register Page" /></td>
      <td><img src="https://github.com/user-attachments/assets/fa006d2b-9c4c-413e-8443-410c35299bf7" width="300" alt="Home Page" /></td>
    </tr>
    <tr>
      <th>Detail Page</th>
      <th>Upload Page</th>
      <th>Settings Page</th>
    </tr>
    <tr>
      <td><img src="https://github.com/user-attachments/assets/f5a3788a-3df1-44a0-92be-e6b7397019f3" width="300" alt="Story Detail Page" /></td>
      <td><img src="https://github.com/user-attachments/assets/41179cd1-de61-4aaa-9935-be9dacd7d9ec" width="300" alt="Upload a Story Page" /></td>
      <td><img src="https://github.com/user-attachments/assets/537830b1-dafa-4ad3-91ad-acd813f5051b" width="300" alt="Settings Page" /></td>
    </tr>
    <tr>
      <th>Maps Page</th>
    </tr>
    <tr>
      <td><img src="https://github.com/user-attachments/assets/cff667aa-0190-4cfe-9500-df0327d26f79" width="300" alt="Maps Page" /></td>
    </tr>
  </table>
</details>
<details><summary><b>Night Mode Screenshot</b></summary>
<br>
  <table>
    <tr>
      <th>Login Page</th>
      <th>Register Page</th>
      <th>Home Page</th>
    </tr>
    <tr>
      <td><img src="https://github.com/user-attachments/assets/82ddbee9-1149-4dfe-91e4-db7a66ebff99" width="300" alt="Login Page" /></td>
      <td><img src="https://github.com/user-attachments/assets/9d14adf2-2431-4cbb-a1d8-0847b26e0b6c" width="300" alt="Register Page" /></td>
      <td><img src="https://github.com/user-attachments/assets/95ab7bdc-81ec-4a7e-9847-21f351550209" width="300" alt="Home Page" /></td>
    </tr>
    <tr>
      <th>Detail Page</th>
      <th>Upload Page</th>
      <th>Settings Page</th>
    </tr>
    <tr>
      <td><img src="https://github.com/user-attachments/assets/ce15d277-c410-4887-8f41-c23a23012090" width="300" alt="Story Detail Page" /></td>
      <td><img src="https://github.com/user-attachments/assets/b842ce88-4853-4c23-9fb0-d068de0d4081" width="300" alt="Upload a Story Page" /></td>
      <td><img src="https://github.com/user-attachments/assets/6985686b-765d-4178-988b-34b7af57f550" width="300" alt="Settings Page" /></td>
    </tr>
    <tr>
      <th>Maps Page</th>
    </tr>
    <tr>
      <td><img src="https://github.com/user-attachments/assets/c15f2a6d-13a4-4ad2-a75b-a44cf2b865d1" width="300" alt="Maps Page" /></td>
    </tr>
  </table>
</details>

## Prerequisites

- **Android Studio** (latest stable version recommended)
- **Git** for cloning the repository

## Getting Started

1. Clone the repository:

   ```bash
   git clone https://github.com/khw315/Diceritain.git
   ```

2. Open the project in Android Studio:
   - Open Android Studio.
   - Select *Open an existing Android Studio project*.
   - Choose the cloned repository directory.

3. Build the project:
   - Android Studio will attempt to build automatically.
   - If it doesn't, select `Build > Make Project`.

4. Run the app:
   - Connect an Android device or use an emulator.
   - Click the Run button to launch the app.

## App Structure

- **Login & Register**: Access the service with your account.
- **Story List**: Browse stories shared by other users with infinite scroll and offline caching.
- **Story Detail**: Read a story's photo, description, and location.
- **Add Story**: Capture or pick a photo, optionally attach your current location, and publish your own story.
- **Maps**: View story locations on Google Maps and choose different map types.
- **Settings**: Switch dark mode, choose app language, and log out.
- **Home Screen Widget**: View recent stories directly from the widget.

## License

This project is distributed under the **MIT License**. See the [LICENSE](./LICENSE) file for more details.

## Contact

For questions or feedback, please contact [email](mailto:contact@alfaisal.my.id) or connect on [LinkedIn](https://www.linkedin.com/in/fafr/).

한국어 버전은 [README.ko.md](./README.ko.md) 파일에서 확인하세요.
日本語版は [README.ja.md](./README.ja.md) をご覧ください。

