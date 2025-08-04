# Picture Perception Psychological Evaluation API - Project Plan

## Project Overview
Build a REST API service using CrewAI and LangGraph that receives user stories (based on picture perception) and returns psychological evaluations in JSON format for consumption by an Android application.

## Architecture Overview

```
Android App → AWS API Gateway → AWS Lambda → CrewAI/LangGraph → S3/DynamoDB → JSON Response
                    ↓
            Audio/Text Story
                    ↓
         [AWS API Gateway (REST)]
                    ↓
         [Lambda Function Handler]
                    ↓
         [CrewAI Agents in Lambda]
                    ↓
         [DynamoDB + S3 Storage]
                    ↓
            JSON Response
```

### AWS Services Architecture
- **API Gateway**: REST API endpoint management
- **Lambda**: Serverless compute for CrewAI processing
- **DynamoDB**: Store evaluation results and metadata
- **S3**: Store user stories, audio files, and large reports
- **ElastiCache**: Redis caching for processed book chunks
- **CloudWatch**: Monitoring and logging
- **Cognito**: User authentication and authorization
- **SQS**: Queue for async processing of large evaluations

## Lambda Function Architecture

### Function Organization
```
/lambda-functions/
├── evaluate-story/           # Main evaluation Lambda
│   ├── lambda_handler.py
│   ├── crew_agents.py
│   └── requirements.txt
├── process-audio/           # Audio transcription Lambda
│   └── lambda_handler.py
├── get-evaluation/          # Retrieve results Lambda
│   └── lambda_handler.py
└── layers/
    ├── langchain-layer/     # Shared dependencies
    └── psychology-books/    # Pre-processed book embeddings
```

### Lambda Configuration
- **Memory**: 3008 MB (for LLM processing)
- **Timeout**: 15 minutes (900 seconds)
- **Environment Variables**:
  - `OPENAI_API_KEY`
  - `DYNAMODB_TABLE`
  - `S3_BUCKET`
  - `REDIS_ENDPOINT`

## Phase 1: Core API Development (Week 1-2)

### 1.1 AWS API Gateway & Lambda Setup
- [ ] Create AWS API Gateway REST API
- [ ] Configure Lambda function with Python 3.10 runtime
- [ ] Set up Lambda layers for dependencies (LangChain, CrewAI)
- [ ] Configure API Gateway Lambda integration
- [ ] Set up CORS for Android app communication
- [ ] Create API documentation in API Gateway
- [ ] Implement request validation in API Gateway

### 1.2 API Endpoints
```python
POST /api/v1/evaluate
{
  "story": "string",
  "picture_id": "string (optional)",
  "user_id": "string (optional)",
  "metadata": {}
}

Response:
{
  "evaluation_id": "uuid",
  "timestamp": "iso-datetime",
  "psychological_assessment": {
    "emotional_tone": "string",
    "personality_traits": [],
    "mental_state_indicators": {},
    "confidence_scores": {}
  },
  "detailed_analysis": "string",
  "recommendations": []
}
```

### 1.3 Lambda Function Structure
```python
# lambda_handler.py
import json
import boto3
from crew_agents import GRAPH, chunk_pdf

def lambda_handler(event, context):
    # Parse request from API Gateway
    body = json.loads(event['body'])
    story = body['story']
    
    # Process with CrewAI
    # Store results in DynamoDB
    # Return JSON response
```

### 1.4 AWS Service Integration
- [ ] Configure DynamoDB tables for evaluations
- [ ] Set up S3 buckets for story storage
- [ ] Implement API Gateway throttling
- [ ] Configure Lambda timeout (15 minutes max)
- [ ] Set up SQS for async processing

### 1.5 DynamoDB Schema Design
```json
{
  "TableName": "PsychEvaluations",
  "PartitionKey": "user_id",
  "SortKey": "evaluation_id",
  "Attributes": {
    "user_id": "String",
    "evaluation_id": "String (UUID)",
    "timestamp": "String (ISO)",
    "story_text": "String",
    "s3_audio_path": "String",
    "evaluation_result": "Map",
    "processing_status": "String",
    "ttl": "Number"
  },
  "GlobalSecondaryIndexes": [{
    "IndexName": "StatusIndex",
    "PartitionKey": "processing_status",
    "SortKey": "timestamp"
  }]
}

## Phase 2: CrewAI Agent Enhancement (Week 2-3)

### 2.1 Agent Specialization
- [ ] **Clinical Psychologist Agent**: Analyze for DSM-5 indicators
- [ ] **Personality Analyst Agent**: Extract Big Five personality traits
- [ ] **Emotional Intelligence Agent**: Assess emotional awareness
- [ ] **Narrative Therapist Agent**: Evaluate storytelling patterns
- [ ] **Risk Assessment Agent**: Flag concerning patterns

### 2.2 Psychological Frameworks Integration
- [ ] Implement TAT (Thematic Apperception Test) scoring
- [ ] Add Murray's needs assessment
- [ ] Include emotional valence analysis
- [ ] Integrate cognitive pattern recognition

### 2.3 Book Knowledge Enhancement
- [ ] Process psychology textbooks into embeddings
- [ ] Store embeddings in AWS OpenSearch or S3
- [ ] Load embeddings into Lambda memory at cold start
- [ ] Implement ElastiCache for frequently accessed chunks
- [ ] Create S3 lifecycle policies for book data

## Phase 3: Evaluation Engine (Week 3-4)

### 3.1 Structured Output Generation
```json
{
  "personality_profile": {
    "openness": 0.75,
    "conscientiousness": 0.60,
    "extraversion": 0.45,
    "agreeableness": 0.80,
    "neuroticism": 0.35
  },
  "emotional_analysis": {
    "primary_emotion": "anxiety",
    "secondary_emotions": ["fear", "uncertainty"],
    "emotional_intensity": 0.7,
    "emotional_coherence": 0.85
  },
  "cognitive_patterns": {
    "problem_solving_approach": "avoidant",
    "decision_making_style": "cautious",
    "attribution_style": "external"
  },
  "themes_identified": [
    {
      "theme": "conflict_resolution",
      "strength": 0.8,
      "examples": ["broken window incident"]
    }
  ],
  "clinical_indicators": {
    "anxiety_markers": 0.6,
    "depression_markers": 0.2,
    "stress_indicators": 0.7
  }
}
```

### 3.2 Scoring Algorithms
- [ ] Implement weighted scoring system
- [ ] Add confidence intervals
- [ ] Create normalization functions
- [ ] Build validation checks

## Phase 4: Performance & Scalability (Week 4-5)

### 4.1 Lambda Optimization
- [ ] Implement ElastiCache for caching
- [ ] Optimize cold start performance
- [ ] Use Lambda SnapStart for Java runtime
- [ ] Implement connection pooling for DynamoDB
- [ ] Add Lambda Provisioned Concurrency

### 4.2 AWS Infrastructure
- [ ] Configure Lambda auto-scaling
- [ ] Set up API Gateway caching
- [ ] Implement CloudFront for global distribution
- [ ] Configure X-Ray for distributed tracing
- [ ] Set up CloudWatch dashboards

### 4.3 AWS Cost Management
- [ ] Set up AWS Cost Explorer tracking
- [ ] Implement Lambda cost allocation tags
- [ ] Configure CloudWatch billing alerts
- [ ] Use S3 Intelligent-Tiering
- [ ] Implement DynamoDB on-demand pricing
- [ ] Set up AWS Budgets

## Phase 5: Security & Compliance (Week 5-6)

### 5.1 AWS Security
- [ ] Configure Cognito user pools
- [ ] Implement API Gateway API keys
- [ ] Set up AWS WAF for API protection
- [ ] Enable S3 encryption at rest
- [ ] Configure DynamoDB encryption
- [ ] Implement CloudTrail for audit logging
- [ ] Use AWS Secrets Manager for API keys

### 5.2 Privacy Compliance
- [ ] HIPAA compliance checklist
- [ ] Data retention policies
- [ ] User consent management
- [ ] Right to deletion implementation

### 5.3 Content Moderation
- [ ] Add inappropriate content detection
- [ ] Implement safety filters
- [ ] Create flagging system

## Phase 6: Testing & Quality Assurance (Week 6-7)

### 6.1 Testing Strategy
- [ ] Unit tests for each agent
- [ ] Integration tests for workflow
- [ ] Load testing with Locust/JMeter
- [ ] End-to-end API tests

### 6.2 Validation Dataset
- [ ] Create test story corpus
- [ ] Establish ground truth evaluations
- [ ] Build accuracy metrics
- [ ] Implement A/B testing framework

### 6.3 Quality Metrics
- [ ] Response time < 3 seconds
- [ ] 99.9% uptime SLA
- [ ] Evaluation consistency > 85%
- [ ] User satisfaction tracking

## Phase 7: Deployment & DevOps (Week 7-8)

### 7.1 CI/CD Pipeline
- [ ] Set up AWS CodePipeline
- [ ] Configure CodeBuild for Lambda packaging
- [ ] Implement SAM (Serverless Application Model)
- [ ] Create CloudFormation templates
- [ ] Set up GitHub integration with CodePipeline

### 7.2 Lambda Deployment
- [ ] Create SAM template for Lambda functions
- [ ] Configure Lambda environment variables
- [ ] Set up Lambda aliases for versioning
- [ ] Implement blue/green deployments
- [ ] Create rollback procedures

### 7.3 AWS Monitoring & Logging
- [ ] Configure CloudWatch Logs for Lambda
- [ ] Set up X-Ray tracing
- [ ] Create CloudWatch alarms
- [ ] Build CloudWatch dashboard
- [ ] Implement SNS notifications
- [ ] Set up AWS Systems Manager

## Technical Stack

### AWS Services
- **Compute**: Lambda (Python 3.10 runtime)
- **API**: API Gateway (REST)
- **Database**: DynamoDB (NoSQL)
- **Storage**: S3 (objects), ElastiCache (Redis)
- **Queue**: SQS (message queue)
- **Auth**: Cognito (user management)
- **Search**: OpenSearch (vector store)

### Application Stack
- **Language**: Python 3.10+
- **AI/ML**: LangChain, CrewAI, LangGraph
- **IaC**: CloudFormation/SAM
- **Monitoring**: CloudWatch, X-Ray
- **Security**: IAM, Secrets Manager, WAF

### Development Tools
- **Version Control**: Git
- **CI/CD**: GitHub Actions
- **Testing**: pytest, Locust
- **Documentation**: Sphinx, Swagger

## Android Integration Requirements

### API Client SDK
```kotlin
class PsychEvalClient {
    suspend fun evaluateStory(
        story: String,
        pictureId: String? = null
    ): PsychologicalEvaluation
    
    suspend fun getEvaluationStatus(
        evaluationId: String
    ): EvaluationStatus
}
```

### Required Features
1. Offline queue for stories
2. Retry mechanism
3. Response caching
4. Progress indicators
5. Error handling

## Success Metrics

1. **Performance**
   - API response time < 3s (p95)
   - Support 1000 concurrent users
   - 99.9% uptime

2. **Accuracy**
   - 85%+ agreement with clinical assessments
   - Consistent evaluations for similar stories
   - Low false positive rate for clinical indicators

3. **User Experience**
   - Clear, actionable insights
   - Professional language
   - Culturally sensitive responses

4. **Business**
   - Cost per evaluation < $0.10
   - Scalable to 100K+ daily evaluations
   - Multi-language support roadmap

## Risk Mitigation

1. **Technical Risks**
   - LLM API outages → Implement fallback models
   - Token limit exceeded → Smart chunking strategies
   - Slow response times → Caching and optimization

2. **Clinical Risks**
   - Misdiagnosis concerns → Clear disclaimers
   - Harmful content → Safety filters
   - Cultural bias → Diverse training data

3. **Business Risks**
   - High API costs → Usage limits and tiers
   - Data breaches → Encryption and compliance
   - Scalability issues → Cloud-native architecture

## Timeline Summary

- **Week 1-2**: Core API Development
- **Week 2-3**: CrewAI Enhancement
- **Week 3-4**: Evaluation Engine
- **Week 4-5**: Performance & Scale
- **Week 5-6**: Security & Compliance
- **Week 6-7**: Testing & QA
- **Week 7-8**: Deployment & Launch

## Next Steps

1. Set up development environment
2. Create GitHub repository with project structure
3. Implement basic API with single endpoint
4. Test with Android app prototype
5. Iterate based on feedback

## AWS Resources & Costs (Estimated Monthly)

### Lambda Costs
- **Compute**: 100K requests × $0.20/1M = $0.02
- **Duration**: 100K × 3s × 512MB = ~$250
- **Provisioned Concurrency**: ~$100 (optional)

### Storage & Database
- **DynamoDB**: ~$25 (on-demand pricing)
- **S3**: ~$5 (stories and reports)
- **ElastiCache**: ~$50 (t3.micro Redis)

### API & Network
- **API Gateway**: 100K calls × $3.50/1M = $0.35
- **CloudFront**: ~$10
- **Data Transfer**: ~$20

### Other Services
- **OpenAI API**: ~$300-500
- **CloudWatch**: ~$10
- **Cognito**: ~$5

**Total Estimated**: $750-950/month

## AWS Account Requirements

- [ ] AWS Account with billing enabled
- [ ] IAM roles for Lambda execution
- [ ] Service quotas increase for Lambda concurrency
- [ ] AWS Organizations for cost management
- [ ] AWS Support plan (Developer minimum)

## Contact & Responsibilities

- **Project Lead**: [Name]
- **Backend Developer**: [Name]
- **Android Developer**: [Name]
- **Psychology Consultant**: [Name]
- **DevOps Engineer**: [Name]

---

*Last Updated: [Date]*
*Version: 1.0*