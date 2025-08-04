# Picture Perception API - Minimal Cost Project Plan

## Project Overview
Build a simple, cost-effective REST API using AWS Lambda that receives user stories and returns psychological evaluations without storing any data.

## Simplified Architecture

```
Android App → API Gateway → Lambda (with pre-loaded book data) → JSON Response
```

### Minimal AWS Services
- **API Gateway**: REST endpoint (Pay per request)
- **Lambda**: Single function for evaluation
- **Lambda Layer**: Pre-processed book embeddings (loaded once)

## Cost Optimization Strategy

### Near-Zero AWS Costs
1. **AWS Free Tier Coverage**:
   - Lambda: 1M free requests/month
   - API Gateway: 1M free API calls/month
   - No storage costs (stateless design)

2. **Pre-processing Strategy**:
   - Process psychology books locally once
   - Create embeddings/summaries
   - Package as Lambda layer (< 250MB)
   - No runtime processing of books

### Estimated Monthly Costs
- **AWS Services**: $0 (within free tier for < 1M requests)
- **OpenAI API**: ~$50-100 (using gpt-3.5-turbo)
- **Total**: $50-100/month

## Implementation Plan

### Phase 1: Book Pre-processing (Week 1)

#### 1.1 Local Book Processing
```python
# preprocess_books.py
import pickle
from langchain.text_splitter import RecursiveCharacterTextSplitter
from crew_agents import chunk_pdf

# Process books once locally
def preprocess_psychology_books():
    books = [
        "A_Psychology_of_Picture_Perception.pdf",
        # Add more psychology books
    ]
    
    all_themes = []
    for book in books:
        chunks = chunk_pdf(book)
        # Extract key themes/frameworks
        themes = extract_psychological_frameworks(chunks)
        all_themes.extend(themes)
    
    # Save as compact file
    with open('psychology_knowledge.pkl', 'wb') as f:
        pickle.dump(all_themes, f)
```

#### 1.2 Knowledge Compression
- [ ] Extract only essential psychological frameworks
- [ ] Create theme mappings and evaluation criteria
- [ ] Compress to < 50MB for fast Lambda loading
- [ ] Test loading speed

### Phase 2: Lambda Function (Week 1-2)

#### 2.1 Single Lambda Function
```python
# lambda_handler.py
import json
import pickle
from crew_agents import evaluate_story

# Load pre-processed knowledge at cold start
with open('/opt/psychology_knowledge.pkl', 'rb') as f:
    PSYCHOLOGY_KNOWLEDGE = pickle.load(f)

def lambda_handler(event, context):
    try:
        # Parse request
        body = json.loads(event['body'])
        user_story = body['story']
        
        # Evaluate using pre-loaded knowledge
        evaluation = evaluate_story(user_story, PSYCHOLOGY_KNOWLEDGE)
        
        # Return evaluation directly (no storage)
        return {
            'statusCode': 200,
            'headers': {
                'Content-Type': 'application/json',
                'Access-Control-Allow-Origin': '*'
            },
            'body': json.dumps({
                'success': True,
                'evaluation': evaluation
            })
        }
    except Exception as e:
        return {
            'statusCode': 500,
            'body': json.dumps({'error': str(e)})
        }
```

#### 2.2 Simplified CrewAI Agents
- [ ] Single evaluation agent (combine all roles)
- [ ] Minimal token usage with focused prompts
- [ ] Remove retrieval step (use pre-loaded knowledge)
- [ ] Direct evaluation without intermediate steps

### Phase 3: API Setup (Week 2)

#### 3.1 API Gateway Configuration
- [ ] Single POST endpoint: `/evaluate`
- [ ] Enable CORS for Android
- [ ] Set throttling: 10 requests/second
- [ ] No authentication (add API key if needed)

#### 3.2 Lambda Deployment
```yaml
# serverless.yml
service: psych-eval-api

provider:
  name: aws
  runtime: python3.10
  region: us-east-1
  memorySize: 512  # Reduced from 3008
  timeout: 30      # Reduced from 900

functions:
  evaluate:
    handler: lambda_handler.lambda_handler
    layers:
      - arn:aws:lambda:${aws:region}:xxx:layer:psychology-knowledge:1
    environment:
      OPENAI_API_KEY: ${env:OPENAI_API_KEY}
    events:
      - http:
          path: evaluate
          method: post
          cors: true
```

### Phase 4: Optimization (Week 3)

#### 4.1 Response Time Optimization
- [ ] Minimize cold starts with smaller package
- [ ] Use connection pooling for OpenAI
- [ ] Implement request/response caching in Android app
- [ ] Batch multiple evaluations if needed

#### 4.2 Cost Monitoring
- [ ] Set up billing alerts at $25, $50, $100
- [ ] Monitor OpenAI token usage
- [ ] Track Lambda invocations
- [ ] Implement client-side rate limiting

## Simplified JSON Response

```json
{
  "success": true,
  "evaluation": {
    "emotional_tone": "anxious",
    "confidence": 0.85,
    "key_themes": ["fear", "guilt", "responsibility"],
    "personality_indicators": {
      "conscientiousness": "high",
      "neuroticism": "moderate"
    },
    "brief_analysis": "The story suggests anxiety about consequences and responsibility...",
    "red_flags": []
  }
}
```

## Android Integration

### Simple API Client
```kotlin
class PsychEvalAPI {
    private val baseUrl = "https://api.execute-api.region.amazonaws.com/prod"
    
    suspend fun evaluateStory(story: String): EvaluationResult {
        val response = httpClient.post("$baseUrl/evaluate") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("story" to story))
        }
        return response.body()
    }
}
```

### Client-Side Optimizations
1. Cache evaluations locally
2. Implement retry with exponential backoff
3. Queue requests when offline
4. Show previous evaluations while waiting

## Development Steps

### Week 1
1. Process psychology books locally
2. Create knowledge extraction script
3. Generate compact knowledge file
4. Test with sample stories

### Week 2
1. Create Lambda function
2. Deploy to AWS
3. Configure API Gateway
4. Test end-to-end

### Week 3
1. Integrate with Android app
2. Optimize performance
3. Add error handling
4. Deploy to production

## Maintenance & Updates

### Monthly Tasks
- Review OpenAI API usage
- Check for free tier limits
- Update psychology knowledge if needed
- Monitor error rates

### Scaling Considerations
If usage grows beyond free tier:
1. Add API key authentication
2. Implement usage quotas per user
3. Consider caching common evaluations
4. Move to paid tier gradually

## Success Metrics
- API response time < 2 seconds
- OpenAI costs < $100/month
- 99% uptime (Lambda SLA)
- Zero AWS costs (free tier)

## Risk Mitigation
1. **OpenAI Rate Limits**: Implement client-side queuing
2. **Lambda Cold Starts**: Keep function small, use provisioned concurrency if needed
3. **Cost Overruns**: Set hard limits on API Gateway
4. **Knowledge Updates**: Version Lambda layers

## Summary
This minimal approach eliminates all storage costs and keeps infrastructure costs at zero by staying within AWS free tier limits. The main ongoing cost is OpenAI API usage, which can be controlled through client-side rate limiting and efficient prompts.

Total estimated cost: **$50-100/month** (OpenAI only)