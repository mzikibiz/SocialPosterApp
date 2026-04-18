package com.realtorwako.socialposter.data.remote

import android.content.Context
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.GoTrue
import io.github.jan.supabase.postgrest.Postgrest
import io.ktor.client.engine.android.Android

object SupabaseClient {
    private var instance: SupabaseClient? = null
    
    fun getInstance(context: Context): SupabaseClient {
        if (instance == null) {
            instance = createSupabaseClient(
                supabaseUrl = Constants.SUPABASE_URL,
                supabaseKey = Constants.SUPABASE_ANON_KEY
            ) {
                install(GoTrue)
                install(Postgrest)
                defaultHttpEngine = Android.create()
            }
        }
        return instance!!
    }
}

object Constants {
    const val SUPABASE_URL = "https://your-project.supabase.co"
    const val SUPABASE_ANON_KEY = "your-anon-key"
    const val FACEBOOK_GRAPH_API_BASE = "https://graph.facebook.com/v19.0"
    const val WHATSAPP_API_BASE = "https://graph.facebook.com/v19.0"
}
