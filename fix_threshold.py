import sys

with open("app/src/main/java/com/example/util/HealthThresholdHelper.kt", "r") as f:
    content = f.read()

part1 = """    const val BP_SAFE_RANGE_TEXT = "90 - 119 / 60 - 79 mmHg"

    // =========================================================================
    // 2. GULA DARAH (BLOOD GLUCOSE) - mg/dL"""
replacement1 = """    const val BP_SAFE_RANGE_TEXT = "90 - 119 / 60 - 79 mmHg"

    // =========================================================================
    // 1b. DETAK JANTUNG (HEART RATE) - bpm
    // =========================================================================
    const val HEART_RATE_MIN_SAFE = 60
    const val HEART_RATE_MAX_SAFE = 100
    const val HEART_RATE_SAFE_RANGE_TEXT = "60 - 100 bpm"

    // =========================================================================
    // 2. GULA DARAH (BLOOD GLUCOSE) - mg/dL"""

content = content.replace(part1, replacement1)

with open("app/src/main/java/com/example/util/HealthThresholdHelper.kt", "w") as f:
    f.write(content)
