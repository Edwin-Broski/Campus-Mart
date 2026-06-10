package com.example.campusmart.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage

object SupabaseModule {

    private const val SUPABASE_URL = "https://ugvuutdkwvdmvaebfigq.supabase.co"
    private const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InVndnV1dGRrd3ZkbXZhZWJmaWdxIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzQxODMwNDQsImV4cCI6MjA4OTc1OTA0NH0.TneLSfeR8pS0eoB0zjQcK5EJtHRcJSM04tJINJC_uig"

    val client: SupabaseClient = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_ANON_KEY
    ) {
        install(Auth)
        install(Postgrest)
        install(Storage)
        install(Realtime)
    }
}
