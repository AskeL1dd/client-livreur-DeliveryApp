package com.livreur.di

import android.content.Context
import com.livreur.data.local.AppDatabase
import com.livreur.data.local.OrderDao
import com.livreur.data.local.RestaurantDao
import com.livreur.data.local.ReviewDao
import com.livreur.data.local.UserDao
import com.livreur.data.repository.DeliveryRepositoryImpl
import com.livreur.domain.repository.DeliveryRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }

    @Provides
    fun provideUserDao(database: AppDatabase): UserDao {
        return database.userDao()
    }

    @Provides
    fun provideRestaurantDao(database: AppDatabase): RestaurantDao {
        return database.restaurantDao()
    }

    @Provides
    fun provideOrderDao(database: AppDatabase): OrderDao {
        return database.orderDao()
    }

    @Provides
    fun provideReviewDao(database: AppDatabase): ReviewDao {
        return database.reviewDao()
    }

    @Provides
    @Singleton
    fun provideRepository(
        userDao: UserDao,
        restaurantDao: RestaurantDao,
        orderDao: OrderDao,
        reviewDao: ReviewDao
    ): DeliveryRepository {
        return DeliveryRepositoryImpl(userDao, restaurantDao, orderDao, reviewDao)
    }
}
