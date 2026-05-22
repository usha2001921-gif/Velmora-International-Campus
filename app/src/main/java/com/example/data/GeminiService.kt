package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    
    // As per skill guidelines: OkHttp must have 60-second timeouts
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val mediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun getVlmChatResponse(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        
        // Check if key is empty or default placeholder
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY" || apiKey.contains("PLACEHOLDER")) {
            Log.w(TAG, "Gemini API Key is missing or placeholders used. Falling back to local educational simulator.")
            return@withContext getLocalSimulatedResponse(prompt)
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
        
        try {
            // Build the system instructions and user contents prompt payload
            val rootMsg = JSONObject()
            
            // Contents
            val contentsArr = JSONArray()
            val contentObj = JSONObject()
            contentObj.put("role", "user")
            
            val partsArr = JSONArray()
            val partObj = JSONObject()
            partObj.put("text", prompt)
            partsArr.put(partObj)
            
            contentObj.put("parts", partsArr)
            contentsArr.put(contentObj)
            rootMsg.put("contents", contentsArr)

            // System Instructions to act as Velmora Academic Advisor
            val sysInstructionObj = JSONObject()
            val sysPartsArr = JSONArray()
            val sysPartObj = JSONObject()
            sysPartObj.put("text", """
                You are Velma, the elite virtual AI assistant of Velmora International Campus.
                You are knowledgeable about:
                - Velmora courses (particularly software engineering SEC-301 and Global Management MGT-201).
                - Student registration and fee payments.
                - Quick study advice, code snippets (for software engineering), and strategic definitions (for management).
                - Mid-Year Graduation scheduled on July 10, 2026 at BMICH Colombo.
                Maintain a friendly, highly professional, encouraging university representative tone.
                Suggest Sri Lankan higher education perspectives where applicable since Velmora is an elite international campus.
                Try to keep responses constructive, highly readable, and formatted as clean paragraphs or markdown bullets.
            """.trimIndent())
            sysPartsArr.put(sysPartObj)
            sysInstructionObj.put("parts", sysPartsArr)
            rootMsg.put("systemInstruction", sysInstructionObj)

            val requestBodyJson = rootMsg.toString()
            val body = requestBodyJson.toRequestBody(mediaType)

            val request = Request.Builder()
                .url(url)
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errorMsg = response.body?.string() ?: "Unknown error"
                    Log.e(TAG, "Gemini REST API Failed: Code ${response.code}, Message: $errorMsg")
                    return@withContext "Hi there from Velmora! I encountered an API error (${response.code}). Let me share that: ${response.message}."
                }

                val responseString = response.body?.string()
                if (responseString != null) {
                    val rootResponse = JSONObject(responseString)
                    val candidates = rootResponse.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val firstCandidate = candidates.getJSONObject(0)
                        val content = firstCandidate.optJSONObject("content")
                        if (content != null) {
                            val parts = content.optJSONArray("parts")
                            if (parts != null && parts.length() > 0) {
                                return@withContext parts.getJSONObject(0).optString("text", "No response found.")
                            }
                        }
                    }
                }
                return@withContext "I processed your request, but could not retrieve text candidate. Please check back shortly!"
            }
        } catch (e: Exception) {
            Log.e(TAG, "Gemini network request crashed", e)
            return@withContext "Dear Student, I are experiencing minor server sync issues. Here is a simulated answer:\n\n${getLocalSimulatedResponse(prompt)}"
        }
    }

    private fun getLocalSimulatedResponse(prompt: String): String {
        val lowercase = prompt.lowercase()
        return when {
            lowercase.contains("hello") || lowercase.contains("hi") || lowercase.contains("hey") -> {
                "Ayubowan! Welcome to Velmora International Campus Academic Assistant. How can I help you today? Ask about SEC-301, MGT-201, assignments, or fee payment plans!"
            }
            lowercase.contains("sec-301") || lowercase.contains("software") || lowercase.contains("uml") -> {
                "SEC-301 (Software Engineering Principles) covers clean code development using Kotlin, MVVM design systems, and Room databases. Double check your Architecture Plan due on June 15, 2026!"
            }
            lowercase.contains("mgt-201") || lowercase.contains("strategy") || lowercase.contains("swot") -> {
                "MGT-201 (Global Strategic Management) covers business modeling, SWOT analysis, and enterprise entry strategies. Your first assignment involves writing an strategic analytical recommendation for an international enterprise!"
            }
            lowercase.contains("graduation") || lowercase.contains("certificate") || lowercase.contains("ceremony") -> {
                "Velmora's Mid-Year Convocation will be held on July 10, 2026, at the BMICH Conference Hall, Colombo. Students with an aggregate score greater than 80% and completed tuition balance will automatically be issued digital, downloadable certificates on their profile pages!"
            }
            lowercase.contains("fees") || lowercase.contains("payment") || lowercase.contains("installment") -> {
                "All student installment structures are tracked securely in our Admin database. Students can pay online via Credit/Debit card options. Term 2 installments of 120,000 LKR can be marked and reviewed instantly."
            }
            else -> {
                "Thank you for reaching out to Velmora Academic Support. Your question: \"$prompt\" has been logged! Our campus advisors also suggest checking the student discussion boards for immediate replies from peer groups!"
            }
        }
    }
}
