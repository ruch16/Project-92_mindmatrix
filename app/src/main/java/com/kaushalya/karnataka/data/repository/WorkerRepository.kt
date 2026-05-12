package com.kaushalya.karnataka.data.repository

import android.content.Context
import com.kaushalya.karnataka.data.db.Converters
import com.kaushalya.karnataka.data.db.dao.ReviewDao
import com.kaushalya.karnataka.data.db.dao.ServiceCardDao
import com.kaushalya.karnataka.data.db.dao.WorkerDao
import com.kaushalya.karnataka.data.db.entity.Review
import com.kaushalya.karnataka.data.db.entity.ServiceCard
import com.kaushalya.karnataka.data.db.entity.Worker
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkerRepository @Inject constructor(
    private val workerDao: WorkerDao,
    private val serviceCardDao: ServiceCardDao,
    private val reviewDao: ReviewDao,
    @ApplicationContext private val context: Context
) {
    private val converters = Converters()

    fun observeAllWorkers(): Flow<List<Worker>> = workerDao.observeAll()
    fun observeWorker(id: String): Flow<Worker?> = workerDao.observeById(id)
    fun searchWorkers(query: String): Flow<List<Worker>> = workerDao.search(query)
    suspend fun saveWorker(worker: Worker) = workerDao.upsert(worker)
    suspend fun deleteWorker(worker: Worker) = workerDao.delete(worker)

    suspend fun updateQrPath(workerId: String, path: String) =
        workerDao.updateQrPath(workerId, path)

    suspend fun addPhotoUri(worker: Worker, newUri: String) {
        val updated = (worker.photoUris + newUri).takeLast(10)
        val json = converters.fromStringList(updated)
        workerDao.updatePhotoUris(worker.id, json)
    }

    fun observeServiceCards(workerId: String): Flow<List<ServiceCard>> =
        serviceCardDao.observeByWorker(workerId)

    suspend fun getServiceCardById(id: String): ServiceCard? = serviceCardDao.getById(id)

    suspend fun saveServiceCard(card: ServiceCard) = serviceCardDao.upsert(card)
    suspend fun deleteServiceCard(card: ServiceCard) = serviceCardDao.delete(card)

    fun observeReviews(workerId: String): Flow<List<Review>> =
        reviewDao.observeByWorker(workerId)

    suspend fun submitReview(review: Review) {
        reviewDao.insert(review)
        val avg = reviewDao.averageRating(review.workerId) ?: 0f
        val count = reviewDao.countByWorker(review.workerId)
        workerDao.updateRating(review.workerId, avg, count)
    }

    suspend fun deleteReview(review: Review) = reviewDao.delete(review)
}
