package com.example.microsleep.history

data class DetectionEvent(
    val id: String = java.util.UUID.randomUUID().toString(),
    val timestamp: String,
    val type: String, // "Microsleep Warning" or "Drowsiness Alert"
    val details: String
)

object DetectionHistory {
    private val events = mutableListOf<DetectionEvent>(
        DetectionEvent(timestamp = "10:42 AM", type = "System Started", details = "Monitoring initialized successfully."),
        DetectionEvent(timestamp = "10:45 AM", type = "Microsleep Warning", details = "Eyes closed for > 1.2s. Alarm triggered.")
    )

    fun getEvents(): List<DetectionEvent> = events.toList()

    fun addEvent(type: String, details: String) {
        val sdf = java.text.SimpleDateFormat("h:mm:ss a", java.util.Locale.getDefault())
        val timeStr = sdf.format(java.util.Date())
        events.add(0, DetectionEvent(timestamp = timeStr, type = type, details = details))
    }

    fun clear() {
        events.clear()
    }
}
