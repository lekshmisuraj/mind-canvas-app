# Picture Perception Android App - Implementation Plan

## Project Overview
Picture Perception is a psychological assessment app that uses AI-powered analysis of user stories about images to provide personality insights and emotional state assessments.

## Architecture Overview

### Clean Architecture Pattern
We'll implement a clean architecture with three main layers:
- **Presentation Layer**: UI components (XML layouts), ViewModels, Data Binding
- **Domain Layer**: Business logic, use cases, repository interfaces
- **Data Layer**: Repository implementations, API clients, database

### Tech Stack
- **Language**: Kotlin
- **UI Framework**: XML Layouts with Data Binding + View Binding
- **Architecture**: MVVM + Repository Pattern
- **Dependency Injection**: Hilt
- **Networking**: Retrofit + OkHttp
- **Local Database**: Room
- **Image Loading**: Glide
- **Navigation**: Navigation Component
- **Async Operations**: Coroutines + Flow + LiveData
- **Audio Recording**: MediaRecorder
- **Testing**: JUnit, Mockito, Espresso

## Required Dependencies

### Core Android Dependencies
```gradle
// Android Core
implementation("androidx.core:core-ktx:1.12.0")
implementation("androidx.appcompat:appcompat:1.6.1")
implementation("com.google.android.material:material:1.11.0")
implementation("androidx.constraintlayout:constraintlayout:2.1.4")

// Activity & Fragment
implementation("androidx.activity:activity-ktx:1.8.2")
implementation("androidx.fragment:fragment-ktx:1.6.2")

// Lifecycle & ViewModel
implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")

// Navigation
implementation("androidx.navigation:navigation-fragment-ktx:2.7.6")
implementation("androidx.navigation:navigation-ui-ktx:2.7.6")

// Data Binding (enabled in build features)
// View Binding (enabled in build features)
```

### Dependency Injection
```gradle
// Hilt
implementation("com.google.dagger:hilt-android:2.48")
implementation("androidx.hilt:hilt-navigation-compose:1.1.0")
kapt("com.google.dagger:hilt-compiler:2.48")
```

### Networking
```gradle
// Retrofit
implementation("com.squareup.retrofit2:retrofit:2.9.0")
implementation("com.squareup.retrofit2:converter-gson:2.9.0")
implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

// Serialization
implementation("com.google.code.gson:gson:2.10.1")
```

### Database
```gradle
// Room
implementation("androidx.room:room-runtime:2.6.1")
implementation("androidx.room:room-ktx:2.6.1")
kapt("androidx.room:room-compiler:2.6.1")
```

### Media & Permissions
```gradle
// Image Loading
implementation("com.github.bumptech.glide:glide:4.16.0")
kapt("com.github.bumptech.glide:compiler:4.16.0")

// Permissions
implementation("pub.devrel:easypermissions:3.0.0")

// Audio
implementation("androidx.media3:media3-exoplayer:1.2.1")
```

### Additional Libraries
```gradle
// DataStore (for preferences)
implementation("androidx.datastore:datastore-preferences:1.0.0")

// Charts (for personality visualization)
implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")

// RecyclerView
implementation("androidx.recyclerview:recyclerview:1.3.2")

// CardView
implementation("androidx.cardview:cardview:1.0.0")

// Testing
testImplementation("junit:junit:4.13.2")
testImplementation("org.mockito:mockito-core:5.5.0")
testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
testImplementation("androidx.arch.core:core-testing:2.2.0")
androidTestImplementation("androidx.test.ext:junit:1.1.5")
androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
androidTestImplementation("androidx.test:rules:1.5.0")
androidTestImplementation("androidx.test:runner:1.5.2")
```

## Project Structure

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/pictureperception/app/
│   │   │   ├── PicturePerceptionApp.kt              # Application class
│   │   │   ├── MainActivity.kt                      # Single activity
│   │   │   │
│   │   │   ├── data/                               # Data Layer
│   │   │   │   ├── api/
│   │   │   │   │   ├── PsychEvalApiService.kt
│   │   │   │   │   ├── dto/
│   │   │   │   │   │   ├── EvaluationDto.kt
│   │   │   │   │   │   ├── PictureDto.kt
│   │   │   │   │   │   └── RequestDto.kt
│   │   │   │   │   └── interceptor/
│   │   │   │   │       └── AuthInterceptor.kt
│   │   │   │   │
│   │   │   │   ├── database/
│   │   │   │   │   ├── AppDatabase.kt
│   │   │   │   │   ├── dao/
│   │   │   │   │   │   ├── PictureDao.kt
│   │   │   │   │   │   ├── EvaluationDao.kt
│   │   │   │   │   │   └── PendingStoryDao.kt
│   │   │   │   │   └── entity/
│   │   │   │   │       ├── PictureEntity.kt
│   │   │   │   │       ├── EvaluationEntity.kt
│   │   │   │   │       └── PendingStoryEntity.kt
│   │   │   │   │
│   │   │   │   ├── repository/
│   │   │   │   │   ├── PictureRepositoryImpl.kt
│   │   │   │   │   ├── EvaluationRepositoryImpl.kt
│   │   │   │   │   └── UserRepositoryImpl.kt
│   │   │   │   │
│   │   │   │   └── preferences/
│   │   │   │       └── UserPreferencesManager.kt
│   │   │   │
│   │   │   ├── domain/                             # Domain Layer
│   │   │   │   ├── model/
│   │   │   │   │   ├── Picture.kt
│   │   │   │   │   ├── Evaluation.kt
│   │   │   │   │   ├── Story.kt
│   │   │   │   │   ├── PersonalityIndicators.kt
│   │   │   │   │   └── User.kt
│   │   │   │   │
│   │   │   │   ├── repository/
│   │   │   │   │   ├── PictureRepository.kt
│   │   │   │   │   ├── EvaluationRepository.kt
│   │   │   │   │   └── UserRepository.kt
│   │   │   │   │
│   │   │   │   └── usecase/
│   │   │   │       ├── GetPicturesUseCase.kt
│   │   │   │       ├── SubmitStoryUseCase.kt
│   │   │   │       ├── GetEvaluationHistoryUseCase.kt
│   │   │   │       └── ProcessPendingStoriesUseCase.kt
│   │   │   │
│   │   │   ├── presentation/                       # Presentation Layer
│   │   │   │   ├── base/
│   │   │   │   │   ├── BaseActivity.kt
│   │   │   │   │   ├── BaseFragment.kt
│   │   │   │   │   └── BaseViewModel.kt
│   │   │   │   │
│   │   │   │   ├── ui/
│   │   │   │   │   ├── onboarding/
│   │   │   │   │   │   ├── OnboardingFragment.kt
│   │   │   │   │   │   ├── OnboardingViewModel.kt
│   │   │   │   │   │   └── OnboardingAdapter.kt
│   │   │   │   │   │
│   │   │   │   │   ├── gallery/
│   │   │   │   │   │   ├── PictureGalleryFragment.kt
│   │   │   │   │   │   ├── PictureGalleryViewModel.kt
│   │   │   │   │   │   ├── PictureAdapter.kt
│   │   │   │   │   │   └── PictureViewHolder.kt
│   │   │   │   │   │
│   │   │   │   │   ├── story/
│   │   │   │   │   │   ├── StoryInputFragment.kt
│   │   │   │   │   │   ├── StoryInputViewModel.kt
│   │   │   │   │   │   └── AudioRecorderHelper.kt
│   │   │   │   │   │
│   │   │   │   │   ├── evaluation/
│   │   │   │   │   │   ├── EvaluationResultFragment.kt
│   │   │   │   │   │   ├── EvaluationResultViewModel.kt
│   │   │   │   │   │   └── PersonalityChartView.kt
│   │   │   │   │   │
│   │   │   │   │   └── profile/
│   │   │   │   │       ├── ProfileFragment.kt
│   │   │   │   │       ├── ProfileViewModel.kt
│   │   │   │   │       └── EvaluationHistoryAdapter.kt
│   │   │   │   │
│   │   │   │   ├── binding/
│   │   │   │   │   ├── BindingAdapters.kt
│   │   │   │   │   └── ViewBindingDelegate.kt
│   │   │   │   │
│   │   │   │   └── custom/                        # Custom Views
│   │   │   │       ├── LoadingView.kt
│   │   │   │       ├── EmptyStateView.kt
│   │   │   │       └── RecordButton.kt
│   │   │   │
│   │   │   ├── di/                                # Dependency Injection
│   │   │   │   ├── AppModule.kt
│   │   │   │   ├── NetworkModule.kt
│   │   │   │   ├── DatabaseModule.kt
│   │   │   │   └── RepositoryModule.kt
│   │   │   │
│   │   │   └── util/                              # Utilities
│   │   │       ├── AudioRecorder.kt
│   │   │       ├── NetworkMonitor.kt
│   │   │       ├── FileUtils.kt
│   │   │       ├── Extensions.kt
│   │   │       └── Constants.kt
│   │   │
│   │   └── res/
│   │       ├── layout/
│   │       │   ├── activity_main.xml
│   │       │   ├── fragment_onboarding.xml
│   │       │   ├── fragment_picture_gallery.xml
│   │       │   ├── fragment_story_input.xml
│   │       │   ├── fragment_evaluation_result.xml
│   │       │   ├── fragment_profile.xml
│   │       │   ├── item_picture.xml
│   │       │   ├── item_evaluation_history.xml
│   │       │   ├── view_loading.xml
│   │       │   └── view_empty_state.xml
│   │       ├── values/
│   │       │   ├── strings.xml
│   │       │   ├── themes.xml
│   │       │   ├── colors.xml
│   │       │   ├── dimens.xml
│   │       │   └── styles.xml
│   │       ├── drawable/
│   │       │   ├── ic_mic.xml
│   │       │   ├── ic_stop.xml
│   │       │   └── bg_rounded_button.xml
│   │       └── navigation/
│   │           └── nav_graph.xml
│   │
│   └── test/                                       # Unit tests
│       └── java/com/pictureperception/app/
│
└── build.gradle.kts
```

## Build Configuration

### App-level build.gradle.kts
```kotlin
android {
    namespace = "com.pictureperception.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.pictureperception.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
    }

    buildFeatures {
        dataBinding = true
        viewBinding = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
```

## Implementation Phases

### Phase 1: Project Setup & Core Architecture (Week 1)
1. Create Android project with Compose
2. Set up dependency injection with Hilt
3. Create basic navigation structure
4. Implement data models and database schema
5. Set up networking layer with Retrofit

### Phase 2: Core Features (Week 2-3)
1. Implement picture gallery with categories
2. Create story input screen with voice/text options
3. Implement API integration for evaluation
4. Create evaluation results display
5. Add offline support with pending story queue

### Phase 3: Polish & Additional Features (Week 4)
1. Implement user profile and history
2. Add analytics and crash reporting
3. Create onboarding flow
4. Implement subscription management
5. Polish UI/UX and animations

### Phase 4: Testing & Optimization (Week 5)
1. Write unit tests for business logic
2. Create UI tests for critical flows
3. Performance optimization
4. Security audit and hardening
5. Prepare for release

## Key Implementation Considerations

### 1. Audio Recording
- Request RECORD_AUDIO permission
- Handle recording states properly
- Implement proper error handling
- Consider file size limits
- Support background recording

### 2. Offline Support
- Queue stories when offline
- Sync when connection restored
- Handle partial uploads
- Manage local storage efficiently

### 3. Image Management
- Cache images efficiently with Coil
- Support different screen densities
- Implement proper loading states
- Handle network failures gracefully

### 4. State Management
- Use StateFlow for UI state
- Implement proper error handling
- Handle configuration changes
- Manage loading states consistently

### 5. Security
- Implement certificate pinning
- Encrypt sensitive data
- Use ProGuard for code obfuscation
- Validate all inputs
- Secure API keys

## API Endpoints

Based on the implementation guide, we'll need these endpoints:
- `POST /evaluate` - Submit story for evaluation
- `GET /pictures` - Get available pictures
- `GET /evaluations/{userId}` - Get user's evaluation history
- `POST /auth/login` - User authentication
- `GET /subscription/status` - Check subscription status

## Next Steps

1. **Confirm this plan** - Review the architecture and dependencies
2. **Set up the project** - Create the Android project with the specified structure
3. **Implement core models** - Start with data models and database
4. **Build UI screens** - Create the main screens with Compose
5. **Integrate API** - Connect to the backend service
6. **Test thoroughly** - Ensure quality and reliability

## Code Examples with Data Binding + View Binding

### Base Fragment with View Binding
```kotlin
abstract class BaseFragment<VB : ViewBinding> : Fragment() {
    private var _binding: VB? = null
    protected val binding get() = _binding!!
    
    abstract fun getViewBinding(inflater: LayoutInflater, container: ViewGroup?): VB
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = getViewBinding(inflater, container)
        return binding.root
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
```

### Picture Gallery Fragment with Data Binding
```kotlin
@AndroidEntryPoint
class PictureGalleryFragment : BaseFragment<FragmentPictureGalleryBinding>() {
    
    private val viewModel: PictureGalleryViewModel by viewModels()
    private lateinit var pictureAdapter: PictureAdapter
    
    override fun getViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ) = FragmentPictureGalleryBinding.inflate(inflater, container, false)
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        observeViewModel()
        
        binding.apply {
            lifecycleOwner = viewLifecycleOwner
            viewModel = this@PictureGalleryFragment.viewModel
        }
    }
    
    private fun setupRecyclerView() {
        pictureAdapter = PictureAdapter { picture ->
            findNavController().navigate(
                PictureGalleryFragmentDirections.actionGalleryToStoryInput(picture.id)
            )
        }
        
        binding.recyclerViewPictures.apply {
            adapter = pictureAdapter
            layoutManager = GridLayoutManager(context, 2)
        }
    }
    
    private fun observeViewModel() {
        viewModel.pictures.observe(viewLifecycleOwner) { pictures ->
            pictureAdapter.submitList(pictures)
        }
        
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.isVisible = isLoading
        }
    }
}
```

### Layout with Data Binding (fragment_picture_gallery.xml)
```xml
<layout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools">
    
    <data>
        <variable
            name="viewModel"
            type="com.pictureperception.app.presentation.ui.gallery.PictureGalleryViewModel" />
    </data>
    
    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent">
        
        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/recyclerViewPictures"
            android:layout_width="0dp"
            android:layout_height="0dp"
            android:padding="8dp"
            android:clipToPadding="false"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            tools:listitem="@layout/item_picture" />
        
        <ProgressBar
            android:id="@+id/progressBar"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:visibility="gone"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintEnd_toEndOf="parent" />
        
    </androidx.constraintlayout.widget.ConstraintLayout>
</layout>
```

### Binding Adapters
```kotlin
object BindingAdapters {
    
    @JvmStatic
    @BindingAdapter("imageUrl")
    fun loadImage(imageView: ImageView, url: String?) {
        url?.let {
            Glide.with(imageView.context)
                .load(it)
                .placeholder(R.drawable.placeholder_image)
                .error(R.drawable.error_image)
                .centerCrop()
                .into(imageView)
        }
    }
    
    @JvmStatic
    @BindingAdapter("visible")
    fun setVisible(view: View, visible: Boolean) {
        view.visibility = if (visible) View.VISIBLE else View.GONE
    }
    
    @JvmStatic
    @BindingAdapter("personalityScore")
    fun setPersonalityScore(progressBar: ProgressBar, score: Double) {
        progressBar.progress = (score * 100).toInt()
    }
}
```

### ViewModel with LiveData
```kotlin
@HiltViewModel
class PictureGalleryViewModel @Inject constructor(
    private val getPicturesUseCase: GetPicturesUseCase
) : ViewModel() {
    
    private val _pictures = MutableLiveData<List<Picture>>()
    val pictures: LiveData<List<Picture>> = _pictures
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    
    init {
        loadPictures()
    }
    
    fun loadPictures(category: PictureCategory? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                getPicturesUseCase(category).collect { pictureList ->
                    _pictures.value = pictureList
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error occurred"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
```

Please confirm if you'd like to proceed with this Data Binding + View Binding implementation plan, and I'll start setting up the Android project structure and dependencies.