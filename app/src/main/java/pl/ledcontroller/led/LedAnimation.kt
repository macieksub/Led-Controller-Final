package pl.ledcontroller.led

//enum class LedAnimation(val id: Int, private var _speed: Int) {
enum class LedAnimation {
    STATIC,
    RAINBOW,
    CYLON,
    CONFETTI,
    BPM,
    JUGGLE,
    SINELON
}

//    // Getter for speed
//    val speed: Int
//        get() = _speed
//
//    // Setter for speed
//    fun setSpeed(newSpeed: Int) {
//        if (newSpeed in -10..10) {
//            _speed = newSpeed
//        }
//    }
//
//    companion object {
//        // Find animation by ID
//        fun findById(id: Int): LedAnimation? {
//            return values().find { it.id == id }
//        }
//    }
//}

//data class LedAnimation(
//    val type: AnimationType,
//    var speed: Float
//) {
//    // Optional: Add methods for safely modifying the speed if needed
//    fun changeSpeed(newSpeed: Float) {
//        speed = newSpeed
//    }
//}
//
///**
// * Enum class representing possible animation types
// */
//enum class AnimationType(val id: Int) {
//    STATIC(0),
//    RAINBOW(1),
//    CYLON(2),
//    CONFETTI(3),
//    BPM(4),
//    JUGGLE(5),
//    SINELON(1);
//}