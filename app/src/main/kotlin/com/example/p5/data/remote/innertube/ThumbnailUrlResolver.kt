package com.example.p5.data.remote.innertube

object ThumbnailUrlResolver {

    private val googleSizeRegex = Regex("=[ws]\\d+(-h\\d+)?[^?&#]*")
    private val ytimgLowResRegex = Regex("/(default|mqdefault|hqdefault)\\.jpg(\\?.*)?$")

    fun upgradeUrl(rawUrl: String): String {
        if (rawUrl.isBlank()) return rawUrl

        val normalized = if (rawUrl.startsWith("//")) "https:$rawUrl" else rawUrl

        return when {
            normalized.contains("googleusercontent.com", ignoreCase = true) ||
                normalized.contains("ggpht.com", ignoreCase = true) -> {
                if (googleSizeRegex.containsMatchIn(normalized)) {
                    normalized.replace(googleSizeRegex, "=w544-h544-l90-rj")
                } else {
                    "$normalized=w544-h544-l90-rj"
                }
            }

            normalized.contains("i.ytimg.com/vi/", ignoreCase = true) -> {
                normalized.replace(ytimgLowResRegex, "/sddefault.jpg$2")
            }

            else -> normalized
        }
    }

    fun isWideVideoThumbnail(url: String): Boolean {
        return url.contains("i.ytimg.com/vi/", ignoreCase = true)
    }
}
