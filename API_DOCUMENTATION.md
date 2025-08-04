# Psychology Evaluation API Documentation

## Overview
The Psychology Evaluation API analyzes user stories about pictures and returns psychological insights using AI-powered evaluation techniques.

## Base URL
```
Production: https://your-api-gateway-url/Prod
Local Testing: Use lambda_handler.py
```

## Authentication
- **API Key**: Include in request headers (if enabled)
- **CORS**: Enabled for web and mobile applications

## Endpoints

### POST /evaluate
Analyzes a user's story and returns psychological evaluation.

#### Request
```http
POST /evaluate
Content-Type: application/json

{
  "story": "A boy is standing in front of a broken window with a ball in his hand...",
  "user_id": "user_123",
  "picture_id": "pic_001"
}
```

#### Parameters
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `story` | string | Yes | User's story about the picture (max 2000 chars) |
| `user_id` | string | No | Unique identifier for the user |
| `picture_id` | string | No | Identifier for the picture being analyzed |

#### Response
```json
{
  "success": true,
  "evaluation": {
    "emotional_tone": "fear",
    "emotional_intensity": 0.8,
    "personality_indicators": {
      "openness": "low",
      "conscientiousness": "moderate",
      "extraversion": "low",
      "agreeableness": "moderate",
      "neuroticism": "high"
    },
    "cognitive_patterns": [
      "perception",
      "interpretation",
      "symbolism"
    ],
    "key_themes": [
      "fear",
      "deception",
      "reality vs. illusion"
    ],
    "brief_analysis": "The boy's fearful expression and the broken window symbolize...",
    "confidence_score": 0.9,
    "red_flags": [],
    "metadata": {
      "model": "gpt-3.5-turbo",
      "knowledge_version": "2025-07-27T14:22:31.379527"
    }
  },
  "metadata": {
    "user_id": "user_123",
    "picture_id": "pic_001",
    "evaluation_time_seconds": 1.71,
    "lambda_request_id": "abc-123"
  }
}
```

#### Response Fields

##### Evaluation Object
| Field | Type | Description |
|-------|------|-------------|
| `emotional_tone` | string | Primary emotion identified (e.g., "fear", "joy", "sadness") |
| `emotional_intensity` | number | Intensity level 0.0-1.0 |
| `personality_indicators` | object | Big Five personality traits assessment |
| `cognitive_patterns` | array | Identified thinking patterns |
| `key_themes` | array | Main psychological themes |
| `brief_analysis` | string | 2-3 sentence summary |
| `confidence_score` | number | AI confidence level 0.0-1.0 |
| `red_flags` | array | Potential concerns (if any) |

##### Personality Indicators
| Trait | Values | Description |
|-------|---------|-------------|
| `openness` | "high", "moderate", "low" | Openness to experience |
| `conscientiousness` | "high", "moderate", "low" | Organization and responsibility |
| `extraversion` | "high", "moderate", "low" | Social energy and outgoingness |
| `agreeableness` | "high", "moderate", "low" | Cooperation and trust |
| `neuroticism` | "high", "moderate", "low" | Emotional stability |

### OPTIONS /evaluate
Returns CORS headers for preflight requests.

#### Response
```http
200 OK
Access-Control-Allow-Origin: *
Access-Control-Allow-Methods: POST, OPTIONS
Access-Control-Allow-Headers: Content-Type
```

## Error Responses

### 400 Bad Request
```json
{
  "success": false,
  "error": "Missing required field: story"
}
```

### 500 Internal Server Error
```json
{
  "success": false,
  "error": "Evaluation failed: OpenAI API error"
}
```

## Rate Limits
- **Requests**: 10 per second per IP
- **Burst**: 100 requests per minute
- **Daily**: 10,000 requests per API key

## Android Integration

### Kotlin Example
```kotlin
data class EvaluationRequest(
    val story: String,
    val user_id: String? = null,
    val picture_id: String? = null
)

data class EvaluationResponse(
    val success: Boolean,
    val evaluation: Evaluation?,
    val error: String?,
    val metadata: Metadata?
)

data class Evaluation(
    val emotional_tone: String,
    val emotional_intensity: Double,
    val personality_indicators: PersonalityIndicators,
    val cognitive_patterns: List<String>,
    val key_themes: List<String>,
    val brief_analysis: String,
    val confidence_score: Double,
    val red_flags: List<String>
)

class PsychEvalClient(private val baseUrl: String) {
    private val client = OkHttpClient()
    private val gson = Gson()
    
    suspend fun evaluateStory(request: EvaluationRequest): EvaluationResponse {
        val json = gson.toJson(request)
        val body = json.toRequestBody("application/json".toMediaType())
        
        val httpRequest = Request.Builder()
            .url("$baseUrl/evaluate")
            .post(body)
            .build()
        
        return withContext(Dispatchers.IO) {
            val response = client.newCall(httpRequest).execute()
            val responseBody = response.body?.string()
            gson.fromJson(responseBody, EvaluationResponse::class.java)
        }
    }
}
```

### Usage Example
```kotlin
class MainActivity : AppCompatActivity() {
    private val apiClient = PsychEvalClient("https://your-api-url/Prod")
    
    private fun evaluateUserStory(story: String) {
        lifecycleScope.launch {
            try {
                val request = EvaluationRequest(
                    story = story,
                    user_id = getCurrentUserId(),
                    picture_id = getCurrentPictureId()
                )
                
                val response = apiClient.evaluateStory(request)
                
                if (response.success) {
                    displayEvaluation(response.evaluation!!)
                } else {
                    showError(response.error ?: "Unknown error")
                }
            } catch (e: Exception) {
                showError("Network error: ${e.message}")
            }
        }
    }
}
```

## Best Practices

### For Android Developers

1. **Error Handling**
   ```kotlin
   // Implement retry with exponential backoff
   private suspend fun evaluateWithRetry(request: EvaluationRequest): EvaluationResponse {
       repeat(3) { attempt ->
           try {
               return apiClient.evaluateStory(request)
           } catch (e: Exception) {
               if (attempt == 2) throw e
               delay(1000 * (attempt + 1)) // Exponential backoff
           }
       }
       throw IllegalStateException("All retries failed")
   }
   ```

2. **Caching**
   ```kotlin
   // Cache evaluations locally
   class EvaluationCache {
       private val cache = mutableMapOf<String, EvaluationResponse>()
       
       fun get(storyHash: String): EvaluationResponse? = cache[storyHash]
       fun put(storyHash: String, response: EvaluationResponse) {
           cache[storyHash] = response
       }
   }
   ```

3. **Offline Support**
   ```kotlin
   // Queue requests when offline
   class OfflineRequestQueue {
       fun queueEvaluation(request: EvaluationRequest) {
           // Save to local database
           // Process when connection restored
       }
   }
   ```

4. **User Experience**
   ```kotlin
   // Show loading and progress
   fun showEvaluationProgress() {
       progressBar.visibility = View.VISIBLE
       evaluationText.text = "Analyzing your story..."
   }
   
   fun displayEvaluation(evaluation: Evaluation) {
       progressBar.visibility = View.GONE
       emotionalToneText.text = evaluation.emotional_tone
       confidenceBar.progress = (evaluation.confidence_score * 100).toInt()
       // Display other results...
   }
   ```

## Testing

### Local Testing
```bash
python3 test_api.py
```

### Production Testing
```bash
curl -X POST https://your-api-url/Prod/evaluate \
  -H "Content-Type: application/json" \
  -d '{
    "story": "A young woman sits alone at a cafe...",
    "user_id": "test_user",
    "picture_id": "test_pic"
  }'
```

## Limitations

1. **Story Length**: Maximum 2000 characters
2. **Rate Limits**: 10 requests/second
3. **Response Time**: Typically 1-3 seconds
4. **Languages**: English only (currently)
5. **Content**: Inappropriate content will be filtered

## Support

For technical support or questions:
- **Documentation**: This file
- **Testing**: Use `test_api.py` script
- **Issues**: Check CloudWatch logs for errors
- **Performance**: Monitor API Gateway metrics

## Security

- **Data Privacy**: Stories are not stored permanently
- **Encryption**: All data transmitted via HTTPS
- **API Keys**: Rotate regularly
- **Monitoring**: All requests logged for security analysis

## Changelog

### v1.0.0 (2025-07-27)
- Initial release
- Basic psychological evaluation
- Android-friendly JSON format
- CORS support
- Error handling