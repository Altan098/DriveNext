package ru.mtuci.drivenext.di

import android.content.Context
import ru.mtuci.drivenext.BuildConfig
import ru.mtuci.drivenext.data.local.AppPreferences
import ru.mtuci.drivenext.data.local.ImageReader
import ru.mtuci.drivenext.data.local.db.AppDatabase
import ru.mtuci.drivenext.data.network.SupabaseAuthApi
import ru.mtuci.drivenext.data.network.SupabaseClient
import ru.mtuci.drivenext.data.network.SupabaseDataApi
import ru.mtuci.drivenext.data.repository.AuthRepositoryImpl
import ru.mtuci.drivenext.data.repository.BookingRepositoryImpl
import ru.mtuci.drivenext.data.repository.FavoritesRepositoryImpl
import ru.mtuci.drivenext.data.repository.CarRepositoryImpl
import ru.mtuci.drivenext.data.repository.NetworkRepositoryImpl
import ru.mtuci.drivenext.data.repository.OnboardingRepositoryImpl
import ru.mtuci.drivenext.data.repository.ProfileRepositoryImpl
import ru.mtuci.drivenext.data.repository.TokenHelper
import ru.mtuci.drivenext.data.repository.UserCarRepositoryImpl
import ru.mtuci.drivenext.domain.repository.AuthRepository
import ru.mtuci.drivenext.domain.repository.BookingRepository
import ru.mtuci.drivenext.domain.repository.FavoritesRepository
import ru.mtuci.drivenext.domain.repository.CarRepository
import ru.mtuci.drivenext.domain.repository.NetworkRepository
import ru.mtuci.drivenext.domain.repository.OnboardingRepository
import ru.mtuci.drivenext.domain.repository.ProfileRepository
import ru.mtuci.drivenext.domain.repository.UserCarRepository
import ru.mtuci.drivenext.domain.usecase.CancelBookingUseCase
import ru.mtuci.drivenext.domain.usecase.CheckInternetUseCase
import ru.mtuci.drivenext.domain.usecase.CreateBookingUseCase
import ru.mtuci.drivenext.domain.usecase.GetBookingUseCase
import ru.mtuci.drivenext.domain.usecase.GetCarUseCase
import ru.mtuci.drivenext.domain.usecase.ObserveBookingsUseCase
import ru.mtuci.drivenext.domain.usecase.ObserveFavoritesUseCase
import ru.mtuci.drivenext.domain.usecase.ObserveIsFavoriteUseCase
import ru.mtuci.drivenext.domain.usecase.ToggleFavoriteUseCase
import ru.mtuci.drivenext.domain.usecase.CompleteGoogleSignInUseCase
import ru.mtuci.drivenext.domain.usecase.CompleteOnboardingUseCase
import ru.mtuci.drivenext.domain.usecase.GetGoogleAuthUrlUseCase
import ru.mtuci.drivenext.domain.usecase.GetLastEmailUseCase
import ru.mtuci.drivenext.domain.usecase.GetStartDestinationUseCase
import ru.mtuci.drivenext.domain.usecase.GetAvatarUseCase
import ru.mtuci.drivenext.domain.usecase.GetCarsUseCase
import ru.mtuci.drivenext.domain.usecase.GetProfileUseCase
import ru.mtuci.drivenext.domain.usecase.SearchCarsUseCase
import ru.mtuci.drivenext.domain.usecase.UpdateAvatarUseCase
import ru.mtuci.drivenext.domain.usecase.LoginUseCase
import ru.mtuci.drivenext.domain.usecase.LogoutUseCase
import ru.mtuci.drivenext.domain.usecase.ObserveConnectivityUseCase
import ru.mtuci.drivenext.domain.usecase.RegisterUseCase
import ru.mtuci.drivenext.domain.usecase.ResetPasswordUseCase
import ru.mtuci.drivenext.domain.usecase.SaveCarPhotosUseCase
import ru.mtuci.drivenext.domain.usecase.SaveUserCarUseCase
import ru.mtuci.drivenext.domain.validation.FormValidator

/**
 * Ручное внедрение зависимостей: здесь создаются реализации из слоя data
 * и use case'ы из слоя domain. ViewModel получают зависимости только отсюда.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    private val preferences by lazy { AppPreferences(appContext) }
    private val supabaseClient by lazy { SupabaseClient(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_ANON_KEY) }

    private val networkRepository: NetworkRepository by lazy { NetworkRepositoryImpl(appContext) }
    private val onboardingRepository: OnboardingRepository by lazy { OnboardingRepositoryImpl(preferences) }
    private val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(preferences, SupabaseAuthApi(supabaseClient))
    }
    private val dataApi by lazy { SupabaseDataApi(supabaseClient) }
    private val imageReader by lazy { ImageReader(appContext) }
    private val tokenHelper by lazy { TokenHelper(authRepository) }
    private val profileRepository: ProfileRepository by lazy {
        ProfileRepositoryImpl(dataApi, imageReader, tokenHelper)
    }
    private val carRepository: CarRepository by lazy { CarRepositoryImpl(dataApi, tokenHelper) }

    // Лаба 4: локальная база Room
    private val database by lazy { AppDatabase.getInstance(appContext) }
    private val favoritesRepository: FavoritesRepository by lazy {
        FavoritesRepositoryImpl(database.favoriteDao(), authRepository)
    }
    private val bookingRepository: BookingRepository by lazy {
        BookingRepositoryImpl(database.bookingDao(), authRepository)
    }

    // Лаба 5
    private val userCarRepository: UserCarRepository by lazy {
        UserCarRepositoryImpl(dataApi, imageReader, tokenHelper)
    }

    val formValidator by lazy { FormValidator() }

    val checkInternetUseCase by lazy { CheckInternetUseCase(networkRepository) }
    val observeConnectivityUseCase by lazy { ObserveConnectivityUseCase(networkRepository) }
    val completeOnboardingUseCase by lazy { CompleteOnboardingUseCase(onboardingRepository) }
    val getStartDestinationUseCase by lazy {
        GetStartDestinationUseCase(networkRepository, onboardingRepository, authRepository)
    }

    val loginUseCase by lazy { LoginUseCase(authRepository) }
    val registerUseCase by lazy { RegisterUseCase(authRepository, profileRepository) }
    val getGoogleAuthUrlUseCase by lazy { GetGoogleAuthUrlUseCase(authRepository) }
    val completeGoogleSignInUseCase by lazy { CompleteGoogleSignInUseCase(authRepository) }
    val resetPasswordUseCase by lazy { ResetPasswordUseCase(authRepository) }
    val getLastEmailUseCase by lazy { GetLastEmailUseCase(authRepository) }
    val logoutUseCase by lazy { LogoutUseCase(authRepository) }

    // Лаба 3
    val getCarsUseCase by lazy { GetCarsUseCase(carRepository) }
    val searchCarsUseCase by lazy { SearchCarsUseCase(carRepository) }
    val getProfileUseCase by lazy { GetProfileUseCase(profileRepository) }
    val getAvatarUseCase by lazy { GetAvatarUseCase(profileRepository) }
    val updateAvatarUseCase by lazy { UpdateAvatarUseCase(profileRepository) }

    // Лаба 4
    val getCarUseCase by lazy { GetCarUseCase(carRepository) }
    val observeFavoritesUseCase by lazy { ObserveFavoritesUseCase(favoritesRepository) }
    val observeIsFavoriteUseCase by lazy { ObserveIsFavoriteUseCase(favoritesRepository) }
    val toggleFavoriteUseCase by lazy { ToggleFavoriteUseCase(favoritesRepository) }
    val createBookingUseCase by lazy { CreateBookingUseCase(bookingRepository) }
    val observeBookingsUseCase by lazy { ObserveBookingsUseCase(bookingRepository) }
    val getBookingUseCase by lazy { GetBookingUseCase(bookingRepository) }
    val cancelBookingUseCase by lazy { CancelBookingUseCase(bookingRepository) }

    // Лаба 5
    val saveUserCarUseCase by lazy { SaveUserCarUseCase(userCarRepository) }
    val saveCarPhotosUseCase by lazy { SaveCarPhotosUseCase(userCarRepository) }
}
