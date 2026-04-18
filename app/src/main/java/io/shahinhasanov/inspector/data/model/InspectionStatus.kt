package io.shahinhasanov.inspector.data.model

enum class InspectionStatus {
    Pending,
    InProgress,
    Cleared,
    Held,
    Seized;

    val isTerminal: Boolean
        get() = this == Cleared || this == Held || this == Seized
}
