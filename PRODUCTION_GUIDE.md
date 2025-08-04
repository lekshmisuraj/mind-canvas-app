# Psychology Evaluation API - Production Guide

## 🎉 Deployment Complete!

Your Psychology Evaluation API is now live and ready for production use.

## 📋 API Details

### Endpoint
```
POST https://[your-api-id].execute-api.[region].amazonaws.com/Prod/evaluate
```

### Request Format
```json
{
  "story": "User's story about the picture",
  "user_id": "optional_user_id",
  "picture_id": "optional_picture_id"
}
```

### Response Format
```json
{
  "success": true,
  "evaluation": {
    "emotional_tone": "primary emotion",
    "emotional_intensity": 0.0-1.0,
    "personality_indicators": {
      "openness": "high/moderate/low",
      "conscientiousness": "high/moderate/low",
      "extraversion": "high/moderate/low",
      "agreeableness": "high/moderate/low",
      "neuroticism": "high/moderate/low"
    },
    "cognitive_patterns": ["pattern1", "pattern2"],
    "key_themes": ["theme1", "theme2", "theme3"],
    "brief_analysis": "2-3 sentence psychological analysis",
    "confidence_score": 0.0-1.0,
    "red_flags": []
  },
  "metadata": {
    "user_id": "user_id",
    "picture_id": "picture_id",
    "evaluation_time_seconds": 2.1,
    "lambda_request_id": "request_id"
  }
}
```

## 🔧 Configuration

### Current Settings
- **Lambda Memory**: 512 MB (can increase to 1024 MB for faster response)
- **Timeout**: 30 seconds
- **API Throttling**: 10 requests/second, 20 burst
- **OpenAI Model**: gpt-3.5-turbo
- **Estimated Cost**: $0.002 per evaluation

## 📊 Monitoring

### CloudWatch Logs
```bash
aws logs tail /aws/lambda/[function-name] --follow
```

### View Metrics
1. Go to AWS CloudWatch Console
2. Navigate to Metrics → Lambda
3. Monitor:
   - Invocations
   - Duration
   - Errors
   - Throttles

### Set Up Alarms
```bash
# Alarm for high error rate
aws cloudwatch put-metric-alarm \
  --alarm-name "PsychEval-HighErrorRate" \
  --alarm-description "Alert when error rate exceeds 5%" \
  --metric-name Errors \
  --namespace AWS/Lambda \
  --statistic Sum \
  --period 300 \
  --threshold 5 \
  --comparison-operator GreaterThanThreshold \
  --evaluation-periods 1
```

## 🔒 Security Best Practices

1. **API Key Rotation**
   - Rotate OpenAI API key every 90 days
   - Use AWS Secrets Manager for key storage

2. **Access Control**
   - Consider adding API Gateway API keys
   - Implement rate limiting per user

3. **Data Privacy**
   - No user stories are stored
   - All processing is stateless
   - Consider GDPR compliance for EU users

## 💰 Cost Optimization

### Current Costs (per 1000 requests)
- **Lambda**: ~$0.20
- **API Gateway**: ~$3.50
- **OpenAI API**: ~$2.00
- **Total**: ~$5.70 per 1000 evaluations

### Optimization Tips
1. Cache common evaluations in the app
2. Batch similar requests
3. Use request/response compression
4. Monitor for unnecessary retries

## 🚨 Troubleshooting

### Common Issues

1. **502 Bad Gateway**
   - Check Lambda logs
   - Verify OpenAI API key is valid
   - Ensure Lambda has internet access

2. **Timeout Errors**
   - Increase Lambda timeout
   - Optimize prompt length
   - Consider async processing for long stories

3. **Rate Limit Errors**
   - Implement exponential backoff
   - Add request queuing in app
   - Consider upgrading OpenAI tier

## 📱 Android Integration

### Kotlin Example
```kotlin
class PsychEvalAPI(private val apiUrl: String) {
    suspend fun evaluateStory(story: String): EvaluationResult {
        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
            
        val request = Request.Builder()
            .url(apiUrl)
            .post(
                """{"story": "$story"}"""
                    .toRequestBody("application/json".toMediaType())
            )
            .build()
            
        val response = client.newCall(request).await()
        return Json.decodeFromString(response.body!!.string())
    }
}
```

### Best Practices
1. Implement retry logic with exponential backoff
2. Cache evaluations locally
3. Show loading state (typically 2-3 seconds)
4. Handle offline scenarios

## 🔄 Updates & Maintenance

### To Update the Lambda Function
```bash
# Update code
zip lambda_update.zip lambda_handler_openai.py
aws lambda update-function-code --function-name [function-name] --zip-file fileb://lambda_update.zip

# Update configuration
aws lambda update-function-configuration --function-name [function-name] --memory-size 1024
```

### To View Current Configuration
```bash
aws lambda get-function-configuration --function-name [function-name]
```

## 📈 Next Steps

1. **Add Custom Domains**
   ```bash
   # Use Route 53 and ACM for custom domain
   api.yourapp.com → API Gateway
   ```

2. **Implement Caching**
   - Add ElastiCache for common stories
   - Implement CloudFront for global distribution

3. **Enhanced Features**
   - Multi-language support
   - Voice-to-text integration
   - Batch processing endpoint

## 🆘 Support

### AWS Support
- Check CloudWatch Logs first
- AWS Support Console for infrastructure issues
- Stack Overflow for implementation questions

### API Issues
- Verify API key is valid
- Check request format matches specification
- Monitor rate limits

---

**Congratulations! Your Psychology Evaluation API is production-ready!** 🎉

For questions or issues, refer to the CloudWatch logs first, as they contain detailed error information.