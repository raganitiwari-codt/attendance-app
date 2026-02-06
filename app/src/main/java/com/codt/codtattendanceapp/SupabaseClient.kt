package com.codt.codtattendanceapp

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseClient {
    val client=createSupabaseClient(
        supabaseUrl=("https://hvkxpyggaaocltmhvcws.supabase.co"),
        supabaseKey=("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Imh2a3hweWdnYWFvY2x0bWh2Y3dzIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjYxMTQ2NzksImV4cCI6MjA4MTY5MDY3OX0.YQIrF0OUSW0pNqpMOyxT5m37g_5otTpnL9mJmXUnFkQ")
    ){
        //val session = supabase.auth.signInWithPassword()
        install(Auth)
        install(Postgrest)
    }

}