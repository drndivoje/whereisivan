package rocks.drnd.whereisivan.impl

import junit.framework.TestCase.assertEquals
import rocks.drnd.whereisivan.data.GpxExporter
import rocks.drnd.whereisivan.data.InMemoryActivityRepository
import rocks.drnd.whereisivan.model.Activity
import rocks.drnd.whereisivan.service.TrackingService
import java.nio.file.Files
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.time.Clock

class InMemoryActivityRepositoryTest {

    @Test
    fun shouldSaveActivity() {
        val inMemoryActivityRepository = InMemoryActivityRepository()
        val activity = Activity(Clock.System.now())
        val savedActivity = inMemoryActivityRepository.save(activity)

        val retrievedActivity = inMemoryActivityRepository.get(savedActivity.activityId)
        assertEquals(retrievedActivity, savedActivity)
    }

    @Test
    fun concurrentSavesAndListsAreThreadSafe() {
        val repository = InMemoryActivityRepository()
        val threads = 32
        val iterationsPerThread = 1000
        val totalActivities = threads * iterationsPerThread
        val errorCount = AtomicInteger(0)
        val executor = Executors.newFixedThreadPool(threads)

        repeat(threads) { threadIndex ->
            executor.submit {
                repeat(iterationsPerThread) { iteration ->
                    try {
                        val startTime = threadIndex.toLong() * iterationsPerThread + iteration
                        val activity = Activity(kotlin.time.Instant.fromEpochMilliseconds(startTime))
                        repository.save(activity)
                        // interleave list() calls on every other iteration
                        if (iteration % 2 == 0) repository.list()
                    } catch (e: Exception) {
                        errorCount.incrementAndGet()
                    }
                }
            }
        }

        executor.shutdown()
        executor.awaitTermination(30, TimeUnit.SECONDS)

        assertEquals(0, errorCount.get())
        assertEquals(totalActivities, repository.list().size)
    }

    @Test
    fun concurrentStartTrackingWithSameStartTimeYieldsOneRepositoryEntry() {
        val repository = InMemoryActivityRepository()
        val gpxFolder = Files.createTempDirectory("gpx-concurrent")
        val service = TrackingService(repository, GpxExporter(gpxFolder))
        val sharedStartTime = 42_000L
        val threads = 32
        val returnedIds = CopyOnWriteArrayList<String>()
        val errorCount = AtomicInteger(0)
        val executor = Executors.newFixedThreadPool(threads)

        repeat(threads) {
            executor.submit {
                try {
                    val activity = service.startTracking(sharedStartTime)
                    returnedIds.add(activity.activityId)
                } catch (e: Exception) {
                    errorCount.incrementAndGet()
                }
            }
        }

        executor.shutdown()
        executor.awaitTermination(10, TimeUnit.SECONDS)

        assertEquals(0, errorCount.get())
        assertEquals(threads, returnedIds.size)
        // All returned activityIds must be identical (same startTime → same deterministic id)
        assertEquals(1, returnedIds.toSet().size)
        // Repository must hold exactly one entry
        assertEquals(1, repository.list().size)
    }

    @Test
    fun shouldRemoveStoppedActivity() {
        val inMemoryActivityRepository = InMemoryActivityRepository()
        val activity = Activity(Clock.System.now())
        val savedActivity = inMemoryActivityRepository.save(activity)

        savedActivity.stop()
        inMemoryActivityRepository.save(savedActivity)

        val retrievedActivity = inMemoryActivityRepository.get(savedActivity.activityId)
        assertEquals(retrievedActivity, null)
    }
}