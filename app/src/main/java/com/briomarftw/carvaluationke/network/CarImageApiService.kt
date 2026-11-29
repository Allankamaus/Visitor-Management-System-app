package com.briomarftw.carvaluationke.network

import android.content.Context
import com.briomarftw.carvaluationke.R
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class CarWikiMedia(
    val bitmap: Bitmap?,
    val summary: String
)

object CarImageApiService {

    private const val USER_AGENT = "CarValuationKE"

    private val cache = LruCache<String, CarWikiMedia>(20)

    suspend fun fetchCarMedia(context: Context,wikiTitle: String): CarWikiMedia? = withContext(Dispatchers.IO) {
        cache.get(wikiTitle)?.let { return@withContext it}

        try {
            val encodedTitle = URLEncoder.encode(wikiTitle, "UTF-8")
            val apiUrl = context.getString(R.string.wiki_api_url, encodedTitle)
            val jsonText = httpGetText(apiUrl) ?: return@withContext null
            val pages = JSONObject(jsonText).getJSONObject("query").getJSONObject("pages")
            val firstPageKey = pages.keys().asSequence().firstOrNull() ?: return@withContext null
            val pageObj = pages.getJSONObject(firstPageKey)
            val extract = pageObj.optString("extract", "")
                .lineSequence()
                .firstOrNull { it.isNotBlank() }
                ?.take(220)
                ?.let { if (it.length == 220) "$it…" else it }
                ?: "Kenyan market specification model."
            val thumbUrl = pageObj.optJSONObject("thumbnail")?.optString("source")
            val bitmap = if(!thumbUrl.isNullOrBlank()) downloadBitmap(thumbUrl) else null
            val media = CarWikiMedia(bitmap = bitmap, summary = extract)
            if(bitmap != null){
                cache.put(wikiTitle, media)
            }
            media
        } catch(_: Exception){
            null
        }
    }

    private fun httpGetText(urlString: String): String? {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 7000
            readTimeout = 7000
            setRequestProperty("USer-Agent", USER_AGENT)
        }

        return try{
            if(conn.responseCode in 200..299){
                conn.inputStream.bufferedReader().use { it.readText() }
            } else null
        } finally {
            conn.disconnect()
        }
    }

    private fun downloadBitmap(imageUrl: String): Bitmap?{
        val conn = (URL(imageUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("User-Agent", USER_AGENT)
        }
        return try {
            if(conn.responseCode in 200..299){
                conn.inputStream.use { BitmapFactory.decodeStream(it)}
            } else null
        } finally {
            conn.disconnect()
        }
    }

}