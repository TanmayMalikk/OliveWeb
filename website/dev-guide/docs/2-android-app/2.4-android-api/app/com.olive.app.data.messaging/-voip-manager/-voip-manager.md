//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[VoipManager](index.md)/[VoipManager](-voip-manager.md)

# VoipManager

[release]\
constructor(apiBaseUrl: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = BuildConfig.VOIP_API_BASE_URL, httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .callTimeout(45, java.util.concurrent.TimeUnit.SECONDS)
        .build(), bearerTokenProvider: suspend () -&gt; [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? = {
        FirebaseAuth.getInstance().currentUser?.getIdToken(false)?.await()?.token
    }, refreshedBearerTokenProvider: suspend () -&gt; [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? = {
        FirebaseAuth.getInstance().currentUser?.getIdToken(true)?.await()?.token
    })