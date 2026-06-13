package com.example.data

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class RawanRepository(private val rawanDao: RawanDao) {

    val allSaved: Flow<List<RawanSavedEntity>> = rawanDao.getAllSaved()

    fun getSavedByType(type: String): Flow<List<RawanSavedEntity>> = rawanDao.getSavedByType(type)

    suspend fun saveItem(entity: RawanSavedEntity): Long = withContext(Dispatchers.IO) {
        rawanDao.insertSaved(entity)
    }

    suspend fun deleteById(id: Long) = withContext(Dispatchers.IO) {
        rawanDao.deleteById(id)
    }

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        rawanDao.deleteAll()
    }

    /**
     * Calls Gemini API with action-specific system instructions
     */
    suspend fun generateContent(prompt: String, systemInstructionText: String? = null): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Error: Gemini API Key is missing. Please configure your GEMINI_API_KEY securely in the Secrets panel."
        }

        val requestPrompt = GeminiContent(parts = listOf(GeminiPart(text = prompt)))
        val systemInstructionContent = systemInstructionText?.let {
            GeminiContent(parts = listOf(GeminiPart(text = it)))
        }

        val request = GeminiRequest(
            contents = listOf(requestPrompt),
            systemInstruction = systemInstructionContent
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "No response received from RAWAN AI core intelligence."
        } catch (e: Exception) {
            "Network Transmission Error: ${e.localizedMessage ?: "Failed to reach RAWAN AI gateway"}. Ensure your internet connection is active."
        }
    }
}
