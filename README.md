# Feed App

A modern Android social media feed application built with Jetpack Compose and Clean Architecture.

## Features

- Browse posts with images and videos
- Like and comment on posts
- Pagination support (loads 10 posts at a time)
- Offline-first architecture with Room database
- Dark mode support
- Pull-to-refresh
- Double-tap to like (Instagram style)
- Video auto-play when 50% visible
- Haptic feedback on interactions

## Setup Instructions

### Prerequisites

- Android Studio Hedgehog or newer
- JDK 11 or higher
- Android SDK 24+

### Steps to Run

1. Clone the repository

```bash
git clone git@github.com:Vivek995378/Post-Feed.git
cd Feed
```

2. Open project in Android Studio
    - File → Open → Select the project folder

3. Sync Gradle
    - Android Studio will automatically sync
    - Or click "Sync Now" if prompted

4. Run the app
    - Click the green play button
    - Or press Shift + F10

That's it! The app should build and run on your device/emulator.

### Troubleshooting

**Build fails?**

- Clean project: Build → Clean Project
- Rebuild: Build → Rebuild Project

**Gradle sync issues?**

- File → Invalidate Caches → Invalidate and Restart

## Architecture Decisions

### Why Clean Architecture?

I chose Clean Architecture because it keeps code organized and testable. The app is divided into
three layers:

**1. Domain Layer** (`domain/`)

- Contains business logic and models
- No Android dependencies
- Easy to test
- Use cases handle single responsibilities

**2. Data Layer** (`data/`)

- Handles data from API and database
- Repository pattern for data abstraction
- Room for local caching
- Retrofit for network calls

**3. Presentation Layer** (`presentation/`)

- Jetpack Compose for UI
- MVVM pattern with ViewModels
- StateFlow for reactive updates

### Why These Technologies?

**Jetpack Compose**

- Modern UI toolkit
- Less boilerplate than XML
- Easier animations
- Better performance

**Room Database**

- Offline-first approach
- Users can see posts without internet
- Faster loading (cache first, then network)

**Hilt for DI**

- Less manual dependency injection
- Easier to test
- Standard in Android development

**Coroutines + Flow**

- Better than callbacks
- Easy async operations
- Reactive data streams

### Key Design Decisions

**1. Offline-First**

- Database is single source of truth
- API data is saved to DB first
- UI reads from DB only
- Works without internet after first load

**2. Pagination Strategy**

- Loads 10 posts per page
- Triggers at position (total - 2)
- Example: At 8th item, loads next 10
- Prevents multiple API calls with AtomicBoolean

**3. Video Playback**

- Auto-plays when 50% visible
- Pauses when scrolled away
- Custom User-Agent for HLS streams
- VideoPlayerManager prevents multiple players

**4. State Management**

- ViewModel holds UI state
- StateFlow for reactive updates
- Single state object (FeedUiState)
- Immutable state for predictability

**5. Testing Approach**

- Unit tests for business logic
- MockK for mocking dependencies
- Turbine for Flow testing
- ~90% code coverage

### Project Structure

```
app/src/main/java/com/labs/feed/
├── data/
│   ├── local/          # Room database
│   ├── remote/         # Retrofit API
│   ├── repository/     # Data sources
│   └── mapper/         # DTO to Domain mapping
├── domain/
│   ├── model/          # Business models
│   ├── repository/     # Repository interfaces
│   └── usecase/        # Business logic
├── presentation/
│   └── feed/           # Feed screen + ViewModel
├── di/                 # Dependency injection
└── ui/theme/           # Colors, typography
```

### What I Learned

- Pagination is tricky - need proper state management
- Video playback needs careful lifecycle handling
- Testing makes refactoring much easier
- Clean Architecture helps in large projects
- Compose animations are powerful but need optimization

### Future Improvements

- Add user profiles
- Implement post creation
- Add image upload
- Real-time updates with WebSocket
- Share functionality
- Better error handling UI

## Testing

Run unit tests:

```bash
./gradlew test
```

Run on device:

```bash
./gradlew installDebug
```

## Tech Stack

- Kotlin
- Jetpack Compose
- Room Database
- Retrofit
- Hilt
- Coroutines + Flow
- ExoPlayer (video)
- Coil (images)
- Material 3

## API

Using mocki.io for mock data:

- Endpoint: `https://mocki.io/v1/2305f392-8413-43c9-bd3c-2223e17d1183`
- Returns 55 posts total
- Supports pagination with `page` and `pageSize` params

You need to paste the below api response on https://mocki.io/ and need to tap on Create Api CTA.
This will generate a link similar to https://mocki.io/v1/2305f392-8413-43c9-bd3c-2223e17d1183 you
need to replace
'2305f392-8413-43c9-bd3c-2223e17d1183' with the end point you get from the website in PostApi class.
Screenshot attached.

{
"success": true,
"totalCount": 55,
"data": {
"posts": [
{
"id": "post_001",
"user": {
"id": "user_1",
"name": "Rahul Sharma",
"avatarUrl": "https://i.pravatar.cc/150?img=11"
},
"type": "IMAGE",
"content": "Weekend getaway to Nandi Hills! Bangalore weather is just perfect ☀️🌄",
"mediaUrl": "https://picsum.photos/800/600?random=10",
"likeCount": 342,
"commentCount": 28,
"isLiked": true,
"timestamp": "2026-02-14T08:15:00.000Z",
"comments": []
},
{
"id": "post_002",
"user": {
"id": "user_2",
"name": "Priya Menon",
"avatarUrl": "https://i.pravatar.cc/150?img=5"
},
"type": "TEXT",
"content": "Finally tried the famous butter chicken at Moti Mahal, Daryaganj! Worth the hype 🔥",
"mediaUrl": null,
"likeCount": 127,
"commentCount": 15,
"isLiked": false,
"timestamp": "2026-02-14T10:30:00.000Z",
"comments": []
},
{
"id": "post_003",
"user": {
"id": "user_3",
"name": "Arjun Patel",
"avatarUrl": "https://i.pravatar.cc/150?img=12"
},
"type": "VIDEO",
"content": "My morning ride through India Gate 🏛️ Delhi mornings hit different!",
"
mediaUrl": "https://videocdn.adda247.com/short-videos/paywall/1765373014383/76c7fd02-6826-45c9-9a01-286d921ae754/hls/masterpl.m3u8",
"likeCount": 456,
"commentCount": 42,
"isLiked": true,
"timestamp": "2026-02-14T06:45:00.000Z",
"comments": []
},
{
"id": "post_004",
"user": {
"id": "user_4",
"name": "Sneha Reddy",
"avatarUrl": "https://i.pravatar.cc/150?img=9"
},
"type": "TEXT",
"content": "Metro from MG Road to Indiranagar is finally working smoothly! Bangalore infrastructure
is improving 🚇",
"mediaUrl": null,
"likeCount": 89,
"commentCount": 12,
"isLiked": false,
"timestamp": "2026-02-14T05:20:00.000Z",
"comments": []
},
{
"id": "post_005",
"user": {
"id": "user_5",
"name": "Vikram Singh",
"avatarUrl": "https://i.pravatar.cc/150?img=13"
},
"type": "IMAGE",
"content": "Connaught Place at sunset never disappoints! 📸 #DelhiDiaries",
"mediaUrl": "https://picsum.photos/800/600?random=11",
"likeCount": 234,
"commentCount": 19,
"isLiked": false,
"timestamp": "2026-02-13T18:30:00.000Z",
"comments": []
},
{
"id": "post_006",
"user": {
"id": "user_6",
"name": "Ananya Iyer",
"avatarUrl": "https://i.pravatar.cc/150?img=1"
},
"type": "VIDEO",
"content": "Trekking at Savandurga near Bangalore! What a view 🏔️",
"
mediaUrl": "https://videocdn.adda247.com/short-videos/paywall/1765373014383/76c7fd02-6826-45c9-9a01-286d921ae754/hls/masterpl.m3u8",
"likeCount": 567,
"commentCount": 51,
"isLiked": true,
"timestamp": "2026-02-13T16:45:00.000Z",
"comments": []
},
{
"id": "post_007",
"user": {
"id": "user_7",
"name": "Kabir Malhotra",
"avatarUrl": "https://i.pravatar.cc/150?img=14"
},
"type": "TEXT",
"content": "Just landed my dream job at a tech startup in Koramangala! Bangalore tech scene is
unbeatable 💻🚀",
"mediaUrl": null,
"likeCount": 412,
"commentCount": 67,
"isLiked": true,
"timestamp": "2026-02-13T14:20:00.000Z",
"comments": []
},
{
"id": "post_008",
"user": {
"id": "user_8",
"name": "Meera Khanna",
"avatarUrl": "https://i.pravatar.cc/150?img=23"
},
"type": "IMAGE",
"content": "Best parathas in town at Paranthe Wali Gali! Delhi street food = ❤️",
"mediaUrl": "https://picsum.photos/800/600?random=12",
"likeCount": 298,
"commentCount": 34,
"isLiked": false,
"timestamp": "2026-02-13T12:00:00.000Z",
"comments": []
},
{
"id": "post_009",
"user": {
"id": "user_9",
"name": "Rohan Desai",
"avatarUrl": "https://i.pravatar.cc/150?img=15"
},
"type": "VIDEO",
"content": "Exploring the vibrant streets of Chickpet Market! Shopping heaven 🛍️",
"
mediaUrl": "https://videocdn.adda247.com/short-videos/paywall/1765373014383/76c7fd02-6826-45c9-9a01-286d921ae754/hls/masterpl.m3u8",
"likeCount": 189,
"commentCount": 23,
"isLiked": false,
"timestamp": "2026-02-13T10:30:00.000Z",
"comments": []
},
{
"id": "post_010",
"user": {
"id": "user_10",
"name": "Divya Nair",
"avatarUrl": "https://i.pravatar.cc/150?img=24"
},
"type": "TEXT",
"content": "Stuck in Outer Ring Road traffic again 😅 Classic Bangalore moment!",
"mediaUrl": null,
"likeCount": 156,
"commentCount": 45,
"isLiked": true,
"timestamp": "2026-02-13T09:00:00.000Z",
"comments": []
}
]
}
}

## License

This is a personal project for learning purposes.

