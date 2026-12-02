package com.kaleem.castlestream.data

enum class MediaCategory(val label: String) {
    ALL("All"),
    ANIMATION("Animation"),
    SCI_FI("Sci-Fi"),
    ACTION("Action"),
    LIVE_TV("Live TV")
}

data class MediaItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val synopsis: String,
    val category: MediaCategory,
    val durationText: String,
    val rating: String,
    val year: String,
    val streamUrl: String,
    val posterUrl: String,
    val isLive: Boolean = false,
    val isShort: Boolean = false,
    val tags: List<String> = emptyList()
)

data class CricketMatch(
    val id: String,
    val tournament: String,
    val teamA: String,
    val teamACode: String,
    val teamAScore: String,
    val teamAOvers: String,
    val teamB: String,
    val teamBCode: String,
    val teamBScore: String,
    val teamBOvers: String,
    val statusText: String,
    val runRate: String,
    val venue: String,
    val isLive: Boolean,
    val highlightStreamUrl: String
)

object CastleCatalog {
    val featuredItems: List<MediaItem> = listOf(
        MediaItem(
            id = "sintel",
            title = "Sintel",
            subtitle = "Blender Open Movie • 4K Master",
            synopsis = "A lonely young woman, Sintel, helps and befriends a dragon whom she calls Scales. But when he is kidnapped by an adult dragon, Sintel decides to embark on a dangerous quest to find her lost friend.",
            category = MediaCategory.ANIMATION,
            durationText = "14:48",
            rating = "8.4",
            year = "2010",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
            posterUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/Sintel.jpg",
            tags = listOf("Fantasy", "Adventure", "Open Movie")
        ),
        MediaItem(
            id = "tears_of_steel",
            title = "Tears of Steel",
            subtitle = "Sci-Fi Live Action & VFX",
            synopsis = "In an apocalyptic Amsterdam, a group of warriors and scientists gather at the Oude Kerk to stage a crucial event from the past in a desperate attempt to rescue the world from destructive robots.",
            category = MediaCategory.SCI_FI,
            durationText = "12:14",
            rating = "7.9",
            year = "2012",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
            posterUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/TearsOfSteel.jpg",
            tags = listOf("Sci-Fi", "Cyberpunk", "VFX")
        ),
        MediaItem(
            id = "big_buck_bunny",
            title = "Big Buck Bunny",
            subtitle = "Classic Animated Short",
            synopsis = "A giant, kind-hearted rabbit faces off against three mischievous rodents who relentlessly harass the woodland creatures around his peaceful meadow.",
            category = MediaCategory.ANIMATION,
            durationText = "09:56",
            rating = "8.1",
            year = "2008",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            posterUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/BigBuckBunny.jpg",
            tags = listOf("Comedy", "Family", "HD")
        ),
        MediaItem(
            id = "mux_hls_live",
            title = "Castle Live Showcase",
            subtitle = "Adaptive HLS Broadcast Stream",
            synopsis = "Continuous adaptive-bitrate HLS test broadcast demonstrating instant seek, low-latency buffering, and crisp playback via Android Media3.",
            category = MediaCategory.LIVE_TV,
            durationText = "LIVE",
            rating = "9.0",
            year = "2026",
            streamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
            posterUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerBlazes.jpg",
            isLive = true,
            tags = listOf("HLS", "Adaptive", "24/7")
        ),
        MediaItem(
            id = "for_bigger_blazes",
            title = "For Bigger Blazes",
            subtitle = "Action Teaser • Quick Watch",
            synopsis = "High-energy action showcase built for instant mobile streaming and crisp HDR contrast.",
            category = MediaCategory.ACTION,
            durationText = "00:15",
            rating = "7.6",
            year = "2024",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            posterUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerBlazes.jpg",
            isShort = true,
            tags = listOf("Action", "Short")
        ),
        MediaItem(
            id = "for_bigger_escapes",
            title = "For Bigger Escapes",
            subtitle = "Adventure Reel • Quick Watch",
            synopsis = "Fast-paced escape sequences optimized for vertical discovery and instant one-tap playback.",
            category = MediaCategory.ACTION,
            durationText = "00:15",
            rating = "7.8",
            year = "2024",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
            posterUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerEscapes.jpg",
            isShort = true,
            tags = listOf("Adventure", "Short")
        ),
        MediaItem(
            id = "for_bigger_fun",
            title = "For Bigger Fun",
            subtitle = "Creator Reel • Quick Watch",
            synopsis = "Vibrant bite-sized entertainment clip with zero ad interruptions and smooth Media3 scrubbing.",
            category = MediaCategory.ANIMATION,
            durationText = "01:00",
            rating = "7.5",
            year = "2024",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
            posterUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerFun.jpg",
            isShort = true,
            tags = listOf("Reel", "Short")
        ),
        MediaItem(
            id = "subaru_outback",
            title = "Subaru Outback On Street",
            subtitle = "Automotive Docu-Short",
            synopsis = "An open-road documentary reel following rugged terrain handling and coastal highway cruising.",
            category = MediaCategory.LIVE_TV,
            durationText = "09:54",
            rating = "7.4",
            year = "2023",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4",
            posterUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/SubaruOutbackOnStreetAndDirt.jpg",
            tags = listOf("Auto", "Documentary")
        )
    )

    val cricketMatches: List<CricketMatch> = listOf(
        CricketMatch(
            id = "ind_aus_t20",
            tournament = "T20 INTERNATIONAL SERIES • MATCH 3",
            teamA = "India",
            teamACode = "IND",
            teamAScore = "184/4",
            teamAOvers = "18.2",
            teamB = "Australia",
            teamBCode = "AUS",
            teamBScore = "179/7",
            teamBOvers = "20.0",
            statusText = "IND need 12 runs from 10 balls",
            runRate = "CRR 10.04 • RRR 7.20",
            venue = "Wankhede Stadium, Mumbai",
            isLive = true,
            highlightStreamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
        ),
        CricketMatch(
            id = "pak_eng_odi",
            tournament = "CHAMPIONS ODI • GROUP A",
            teamA = "Pakistan",
            teamACode = "PAK",
            teamAScore = "268/6",
            teamAOvers = "46.4",
            teamB = "England",
            teamBCode = "ENG",
            teamBScore = "Yet to bat",
            teamBOvers = "0.0",
            statusText = "1st Innings • Death overs underway",
            runRate = "CRR 5.74",
            venue = "Gaddafi Stadium, Lahore",
            isLive = true,
            highlightStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
        ),
        CricketMatch(
            id = "sa_nz_test",
            tournament = "WORLD TEST CHAMPIONSHIP • DAY 2",
            teamA = "South Africa",
            teamACode = "SA",
            teamAScore = "312/8",
            teamAOvers = "88.0",
            teamB = "New Zealand",
            teamBCode = "NZ",
            teamBScore = "245",
            teamBOvers = "74.3",
            statusText = "Starts Today • 19:30 IST",
            runRate = "Lead by 67 runs",
            venue = "Newlands, Cape Town",
            isLive = false,
            highlightStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
        )
    )
}
