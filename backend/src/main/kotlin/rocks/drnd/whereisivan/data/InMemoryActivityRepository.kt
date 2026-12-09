package rocks.drnd.whereisivan.data

import rocks.drnd.whereisivan.model.Activity
import java.util.*

/**
 * In-memory implementation of the ActivityRepository interface.
 * This is not thread safe implementation.
 */
class InMemoryActivityRepository : ActivityRepository {
    private var activityMap = Collections.synchronizedMap(hashMapOf<String, Activity>())

    override fun save(activity: Activity): Activity {
        activityMap.putIfAbsent(activity.activityId, activity)
        if (activity.isStopped()) {
            activityMap.remove(activity.activityId)
        }
        return activity
    }

    override fun get(id: String): Activity? {
        return activityMap[id]
    }

    override fun list(): List<Activity> {
        return activityMap.values.toList()
    }
}