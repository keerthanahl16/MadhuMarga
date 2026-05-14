package com.madhumarga.app.core

class DecisionEngine {

    companion object {

        fun analyze(
            queenSeen: Boolean,
            honeyFlow: String,
            mites: Boolean,
            activity: String,
            lowActivityStreak: Int
        ): String {

            if (!queenSeen && activity == "Low")
                return "ALERT: Possible Queen Loss – inspect immediately."

            if (mites)
                return "ALERT: Mites detected – apply treatment protocol."

            if (lowActivityStreak >= 3)
                return "INTERVENTION: Low activity 3+ days – supplemental feeding needed."

            if (honeyFlow == "High" && activity == "High")
                return "RECOMMENDATION: Prepare for harvest in 7–10 days."

            if (honeyFlow == "Medium" && activity == "Medium")
                return "INFO: Colony is stable. Continue regular monitoring."

            return "INFO: Log more observations for a recommendation."
        }
    }
}