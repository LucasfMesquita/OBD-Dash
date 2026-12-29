package com.obddash.obd

/** The OBD-II protocols an ELM327 speaks, by the number it knows them as (ATSP). */
enum class ObdProtocol(val number: String, val label: String) {
    AUTO("0", "Automatic"),
    CAN_11_500("6", "CAN 11-bit 500k"),
    CAN_29_500("7", "CAN 29-bit 500k"),
    CAN_11_250("8", "CAN 11-bit 250k"),
    CAN_29_250("9", "CAN 29-bit 250k"),
    KWP_FAST("5", "KWP2000 fast"),
    KWP_SLOW("4", "KWP2000 5-baud"),
    ISO_9141("3", "ISO 9141-2"),
    J1850_PWM("1", "J1850 PWM"),
    J1850_VPW("2", "J1850 VPW");

    companion object {
        fun of(number: String): ObdProtocol? = entries.find { it.number == number }
    }
}
